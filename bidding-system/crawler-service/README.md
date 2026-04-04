# Scrapy 爬虫服务

基于 Scrapy + Redis 的分布式招投标信息爬虫系统，支持多网站配置化抓取、增量更新、智能去重。

## 📁 项目结构

```
crawler-service/
├── bidding_crawler/          # Python 包
│   ├── __init__.py
│   ├── settings.py           # Scrapy 配置文件
│   ├── items.py              # 数据项定义
│   ├── middlewares.py        # 中间件（用户代理/代理池）
│   └── pipelines.py          # 数据管道（去重/存储/下载）
├── spiders/                  # 爬虫脚本
│   ├── __init__.py
│   ├── base_spider.py        # 通用爬虫基类
│   └── zhejiang_gov_spider.py # 浙江省政府采购网爬虫
├── config/                   # 配置文件
├── logs/                     # 日志目录
├── attachments/              # 附件下载目录
├── requirements.txt          # Python 依赖
└── scrapy.cfg                # Scrapy 配置
```

## 🚀 快速开始

### 1. 环境准备

```bash
# 创建虚拟环境
python3 -m venv venv
source venv/bin/activate  # Windows: venv\Scripts\activate

# 安装依赖
pip install -r requirements.txt

# 启动 Redis（必需）
redis-server

# 启动 MongoDB（可选，用于数据存储）
mongod
```

### 2. 运行爬虫

```bash
# 运行浙江省政府采购网爬虫
scrapy crawl zhejiang_gov

# 带日志输出
scrapy crawl zhejiang_gov -o output.json

# 分布式模式（多节点）
scrapy crawl zhejiang_gov -s JOBDIR=crawl_state

# 测试单个页面
scrapy shell 'https://zfcg.czt.zj.gov.cn'
```

### 3. 查看抓取结果

```bash
# 查看 Redis 中的项目队列
redis-cli
> LRANGE bidding_crawler:project_queue 0 10

# 查看已抓取的项目数量
redis-cli
> SCARD bidding_crawler:seen_projects

# 查询 MongoDB 中的数据
mongo
> use bidding_projects
> db.projects.count()
> db.projects.find().limit(5)
```

## ⚙️ 核心功能

### 分布式架构
- **Redis 去重**: 基于布隆过滤器和 Redis Set 实现全局去重
- **任务队列**: Scrapy-Redis 共享请求队列，支持多节点并行抓取
- **断点续爬**: 持久化请求调度，支持中断后恢复

### 智能反爬
- **用户代理轮换**: 随机切换 User-Agent
- **代理池支持**: 自动使用代理 IP（需配置代理池服务）
- **请求限流**: AutoThrottle 自动调节抓取速度
- **反爬检测**: 自动识别验证码、IP 封禁等情况

### 数据提取
- **配置化规则**: 支持 CSS/XPath 选择器配置
- **多字段提取**: 标题、金额、日期、资质、附件等
- **智能分类**: 自动识别项目类型（房建/市政/水利等）
- **附件下载**: 自动下载 PDF/DOC 等招标文件

### 数据存储
- **MongoDB**: 结构化存储项目信息
- **Redis 队列**: 推送至 AI 筛选服务
- **本地文件**: 附件分类存储

## 📋 配置说明

### settings.py 主要配置

```python
# Redis 配置（分布式核心）
REDIS_HOST = 'localhost'
REDIS_PORT = 6379
DUPEFILTER_CLASS = 'scrapy_redis.dupefilter.RFPDupeFilter'
SCHEDULER = 'scrapy_redis.scheduler.Scheduler'

# MongoDB 配置
MONGO_URI = 'mongodb://localhost:27017/'
MONGO_DB = 'bidding_projects'

# 抓取频率控制
DOWNLOAD_DELAY = 1
CONCURRENT_REQUESTS = 32
AUTOTHROTTLE_ENABLED = True

# 目标网站配置
TARGET_SITES = {
    'zhejiang_gov': {
        'name': '浙江省政府采购网',
        'base_url': 'https://zfcg.czt.zj.gov.cn',
        'enabled': True,
        'frequency': 300,
    }
}
```

## 🔧 扩展新网站

### 方法 1: 继承基类（推荐）

```python
from spiders.base_spider import BaseBiddingSpider

class NewSiteSpider(BaseBiddingSpider):
    name = 'new_site'
    
    custom_settings = {
        'DOWNLOAD_DELAY': 2,
    }
    
    def __init__(self):
        site_config = {
            'site_name': '新网站名称',
            'base_url': 'https://example.com',
            'list_url': 'https://example.com/list',
            'pagination': {
                'page_param': 'page',
                'max_pages': 10,
                'pattern': 'param'
            },
            'list_selector': {
                'item': 'li.notice-item',
                'title': 'a::text',
                'link': 'a::attr(href)',
                'date': '.date::text',
                'amount': '.amount::text'
            },
            'detail_selector': {
                'content': 'div.content',
                'category': '.category::text',
                'attachments': 'a[href*=".pdf"]'
            }
        }
        super().__init__(site_config=site_config)
```

### 方法 2: 完全自定义

参考 `zhejiang_gov_spider.py` 实现完整爬虫逻辑。

## 📊 数据模型

### ProjectItem 字段

| 字段 | 说明 | 示例 |
|------|------|------|
| project_id | 项目唯一 ID（MD5） | a1b2c3d4e5f6... |
| title | 项目名称 | 杭州市某道路改造工程招标公告 |
| source_site | 来源网站 | 浙江省政府采购网 |
| source_url | 原始链接 | https://... |
| publish_date | 发布日期 | 2024-01-15 |
| deadline | 截止时间 | 2024-02-15 09:30 |
| category | 项目分类 | 市政/房建/水利等 |
| budget_amount | 预算金额（元） | 3500000 |
| city | 城市 | 杭州 |
| purchaser_name | 采购单位 | 杭州市住建局 |
| attachments | 附件列表 | [{name, url, type}] |

## 🔄 与后端集成

### 1. Redis 消息队列

爬虫将抓取的项目推送到 Redis 队列，后端 AI 服务消费：

```python
# 后端 Python 代码示例
import redis
import json

r = redis.Redis(host='localhost', port=6379)

# 从队列获取项目
message = r.rpop('bidding_crawler:project_queue')
if message:
    project = json.loads(message)
    # 调用 AI 筛选服务
    ai_service.process(project)
```

### 2. Spring Boot 集成

```java
// Java 代码示例
@Autowired
private RedisTemplate<String, String> redisTemplate;

public void processCrawledProject() {
    String projectJson = redisTemplate.opsForList()
        .rightPop("bidding_crawler:project_queue");
    if (projectJson != null) {
        Project project = JSON.parseObject(projectJson, Project.class);
        // 业务处理
    }
}
```

## 🛠️ 运维命令

```bash
# 监控爬虫状态
watch -n 1 'redis-cli INFO keyspace'

# 清理 Redis 去重集合（谨慎使用）
redis-cli DEL bidding_crawler:seen_projects

# 导出抓取数据
scrapy crawl zhejiang_gov -o projects.json -t json

# 定时任务（crontab）
*/30 * * * * cd /path/to/crawler && scrapy crawl zhejiang_gov >> logs/cron.log 2>&1
```

## ⚠️ 注意事项

1. **遵守 robots.txt**: 虽然配置中关闭了 robots.txt 检查，但实际部署应遵守目标网站规则
2. **抓取频率**: 根据网站承受能力调整 DOWNLOAD_DELAY 和 CONCURRENT_REQUESTS
3. **法律合规**: 仅抓取公开信息，不得用于非法用途
4. **IP 封禁**: 建议配置代理池，避免单 IP 高频访问
5. **动态网页**: 对于 JavaScript 渲染的页面，需使用 Selenium/Playwright

## 📝 待办事项

- [ ] 实现真实代理池 API 对接
- [ ] 添加更多地市公共资源交易中心爬虫
- [ ] 完善附件下载功能（支持大文件断点续传）
- [ ] 增加验证码识别模块
- [ ] 添加爬虫监控面板

## 📄 License

MIT License
