"""
数据管道 - 去重、存储、附件下载
"""
import hashlib
import json
import logging
from datetime import datetime
from itemadapter import ItemAdapter
from pymongo import MongoClient
import redis

logger = logging.getLogger(__name__)


class DuplicatesPipeline:
    """去重管道 - 基于布隆过滤器和 Redis"""
    
    def __init__(self, redis_host, redis_port, redis_db, key_prefix):
        self.redis_client = redis.Redis(
            host=redis_host,
            port=redis_port,
            db=redis_db,
            decode_responses=True
        )
        self.key_prefix = key_prefix
        self.seen_key = f"{key_prefix}:seen_projects"
    
    @classmethod
    def from_crawler(cls, crawler):
        return cls(
            redis_host=crawler.settings.get('REDIS_HOST', 'localhost'),
            redis_port=crawler.settings.getint('REDIS_PORT', 6379),
            redis_db=crawler.settings.getint('REDIS_DB', 0),
            key_prefix=crawler.settings.get('REDIS_KEY_PREFIX', 'bidding_crawler')
        )
    
    def open_spider(self, spider):
        logger.info(f"DuplicatesPipeline opened for spider: {spider.name}")
    
    def close_spider(self, spider):
        self.redis_client.close()
        logger.info(f"DuplicatesPipeline closed for spider: {spider.name}")
    
    def process_item(self, item, spider):
        # 生成项目唯一标识
        project_id = self._generate_project_id(item)
        item['project_id'] = project_id
        
        # 检查是否重复
        is_duplicate = self.redis_client.sismember(self.seen_key, project_id)
        item['is_duplicate'] = is_duplicate
        
        if is_duplicate:
            logger.info(f"Duplicate project found: {item.get('title', 'N/A')}")
            # 标记为重复，但仍传递给后续管道（用于更新）
        else:
            # 添加到已见集合
            self.redis_client.sadd(self.seen_key, project_id)
            logger.info(f"New project found: {item.get('title', 'N/A')}")
        
        return item
    
    def _generate_project_id(self, item):
        """生成项目唯一 ID（基于标题 + 来源 URL+ 发布日期）"""
        adapter = ItemAdapter(item)
        title = str(adapter.get('title', ''))
        source_url = str(adapter.get('source_url', ''))
        publish_date = str(adapter.get('publish_date', ''))
        
        unique_str = f"{title}|{source_url}|{publish_date}"
        return hashlib.md5(unique_str.encode('utf-8')).hexdigest()


class MongoDBPipeline:
    """MongoDB 存储管道"""
    
    def __init__(self, mongo_uri, mongo_db):
        self.mongo_uri = mongo_uri
        self.mongo_db = mongo_db
        self.client = None
        self.db = None
        self.collection = None
    
    @classmethod
    def from_crawler(cls, crawler):
        return cls(
            mongo_uri=crawler.settings.get('MONGO_URI', 'mongodb://localhost:27017/'),
            mongo_db=crawler.settings.get('MONGO_DB', 'bidding_projects')
        )
    
    def open_spider(self, spider):
        self.client = MongoClient(self.mongo_uri)
        self.db = self.client[self.mongo_db]
        self.collection = self.db['projects']
        # 创建索引
        self.collection.create_index([('project_id', 1)], unique=True)
        self.collection.create_index([('source_url', 1)])
        self.collection.create_index([('publish_date', -1)])
        self.collection.create_index([('category', 1)])
        self.collection.create_index([('city', 1)])
        logger.info(f"MongoDBPipeline connected to {self.mongo_db}")
    
    def close_spider(self, spider):
        if self.client:
            self.client.close()
        logger.info(f"MongoDBPipeline closed")
    
    def process_item(self, item, spider):
        # 跳过重复项目（除非需要更新）
        if item.get('is_duplicate'):
            # 可以选择更新现有记录
            return item
        
        adapter = ItemAdapter(item)
        item_dict = dict(adapter)
        
        # 添加时间戳
        item_dict['crawl_time'] = datetime.utcnow().isoformat()
        item_dict['status'] = 'new'
        
        try:
            # 插入或更新（upsert）
            self.collection.update_one(
                {'project_id': item_dict['project_id']},
                {'$set': item_dict},
                upsert=True
            )
            logger.debug(f"Saved project: {item_dict.get('title', 'N/A')}")
        except Exception as e:
            logger.error(f"Failed to save project: {e}")
        
        return item


class RedisPipeline:
    """Redis 消息队列管道 - 用于异步处理"""
    
    def __init__(self, redis_host, redis_port, redis_db, key_prefix):
        self.redis_client = redis.Redis(
            host=redis_host,
            port=redis_port,
            db=redis_db,
            decode_responses=True
        )
        self.key_prefix = key_prefix
        self.queue_key = f"{key_prefix}:project_queue"
    
    @classmethod
    def from_crawler(cls, crawler):
        return cls(
            redis_host=crawler.settings.get('REDIS_HOST', 'localhost'),
            redis_port=crawler.settings.getint('REDIS_PORT', 6379),
            redis_db=crawler.settings.getint('REDIS_DB', 0),
            key_prefix=crawler.settings.get('REDIS_KEY_PREFIX', 'bidding_crawler')
        )
    
    def open_spider(self, spider):
        logger.info(f"RedisPipeline opened for spider: {spider.name}")
    
    def close_spider(self, spider):
        self.redis_client.close()
        logger.info(f"RedisPipeline closed for spider: {spider.name}")
    
    def process_item(self, item, spider):
        # 将项目信息推送到 Redis 队列，供 AI 筛选服务消费
        adapter = ItemAdapter(item)
        item_dict = dict(adapter)
        
        # 序列化并推送
        message = json.dumps(item_dict, ensure_ascii=False, default=str)
        self.redis_client.lpush(self.queue_key, message)
        
        logger.debug(f"Pushed project to Redis queue: {item_dict.get('title', 'N/A')}")
        return item


class AttachmentDownloadPipeline:
    """附件下载管道"""
    
    def __init__(self, save_dir):
        self.save_dir = save_dir
        self.downloaded_count = 0
    
    @classmethod
    def from_crawler(cls, crawler):
        return cls(
            save_dir=crawler.settings.get('ATTACHMENT_SAVE_DIR', './attachments')
        )
    
    def open_spider(self, spider):
        import os
        os.makedirs(self.save_dir, exist_ok=True)
        logger.info(f"AttachmentDownloadPipeline opened, save dir: {self.save_dir}")
    
    def close_spider(self, spider):
        logger.info(f"AttachmentDownloadPipeline closed, downloaded {self.downloaded_count} files")
    
    def process_item(self, item, spider):
        attachments = item.get('attachments', [])
        if not attachments:
            return item
        
        project_id = item.get('project_id', 'unknown')
        
        for attachment in attachments:
            try:
                # TODO: 实现真实的文件下载逻辑
                # 这里仅做示例
                file_name = attachment.get('name', 'unknown')
                file_url = attachment.get('url', '')
                
                if file_url:
                    # 模拟下载
                    save_path = f"{self.save_dir}/{project_id}/{file_name}"
                    logger.info(f"Would download: {file_url} -> {save_path}")
                    self.downloaded_count += 1
                    
                    # 更新附件状态
                    attachment['save_path'] = save_path
                    attachment['download_status'] = 'success'
            except Exception as e:
                logger.error(f"Failed to process attachment: {e}")
                attachment['download_status'] = 'failed'
                attachment['error_message'] = str(e)
        
        return item
