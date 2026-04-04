"""
中间件 - 用户代理轮换、代理池、请求处理
"""
import random
import logging
from scrapy import signals
from scrapy.downloadermiddlewares.useragent import UserAgentMiddleware
from scrapy.exceptions import NotConfigured

logger = logging.getLogger(__name__)


class RandomUserAgentMiddleware:
    """随机用户代理中间件"""
    
    def __init__(self, user_agents):
        self.user_agents = user_agents
    
    @classmethod
    def from_crawler(cls, crawler):
        # 从配置中读取用户代理列表
        user_agents = crawler.settings.getlist('USER_AGENTS')
        if not user_agents:
            raise NotConfigured('USER_AGENTS not configured')
        
        o = cls(user_agents)
        crawler.signals.connect(o.spider_opened, signal=signals.spider_opened)
        return o
    
    def process_request(self, request, spider):
        # 为每个请求随机选择一个用户代理
        user_agent = random.choice(self.user_agents)
        request.headers['User-Agent'] = user_agent
        logger.debug(f"Using User-Agent: {user_agent}")
        return None
    
    def spider_opened(self, spider):
        logger.info(f"Spider opened: {spider.name}")


class ProxyMiddleware:
    """代理池中间件"""
    
    def __init__(self, proxy_url, max_retries=3):
        self.proxy_url = proxy_url
        self.max_retries = max_retries
        self.proxies = []
    
    @classmethod
    def from_crawler(cls, crawler):
        proxy_url = crawler.settings.get('PROXY_POOL_URL')
        proxy_enabled = crawler.settings.getbool('PROXY_ENABLED', True)
        
        if not proxy_enabled or not proxy_url:
            raise NotConfigured('Proxy pool not configured or disabled')
        
        o = cls(proxy_url)
        crawler.signals.connect(o.spider_opened, signal=signals.spider_opened)
        return o
    
    def process_request(self, request, spider):
        # 获取代理并设置到请求中
        proxy = self._get_proxy()
        if proxy:
            request.meta['proxy'] = proxy
            logger.debug(f"Using proxy: {proxy}")
        return None
    
    def process_exception(self, request, exception, spider):
        # 请求失败时重试
        retries = request.meta.get('retry_times', 0)
        if retries < self.max_retries:
            request.meta['retry_times'] = retries + 1
            logger.warning(f"Request failed, retrying ({retries + 1}/{self.max_retries}): {request.url}")
            return request
        logger.error(f"Request failed after {self.max_retries} retries: {request.url}")
        return None
    
    def _get_proxy(self):
        """从代理池获取代理（简化版，实际可调用 API）"""
        # TODO: 实现真实的代理池 API 调用
        # 这里使用示例代理
        example_proxies = [
            'http://127.0.0.1:8080',
            'http://127.0.0.1:8081',
        ]
        return random.choice(example_proxies) if example_proxies else None
    
    def spider_opened(self, spider):
        logger.info(f"Proxy middleware started for spider: {spider.name}")


class BiddingCrawlerDownloaderMiddleware:
    """自定义下载器中间件 - 处理响应"""
    
    def process_response(self, request, response, spider):
        # 检查响应状态
        if response.status in [403, 404, 500]:
            logger.warning(f"Bad response status {response.status} for {request.url}")
        
        # 检查是否被反爬
        if self._is_blocked(response):
            logger.error(f"Request blocked by anti-crawling: {request.url}")
            # 可以选择重试或记录日志
        
        return response
    
    def _is_blocked(self, response):
        """检测是否被反爬机制拦截"""
        # 简单的检测逻辑，可根据实际情况扩展
        blocked_keywords = ['验证码', '访问过于频繁', 'IP 被封禁', 'access denied']
        text = response.text.lower()
        return any(keyword in text for keyword in blocked_keywords)


class BiddingCrawlerSpiderMiddleware:
    """爬虫中间件 - 处理爬取结果"""
    
    def process_spider_output(self, response, results, spider):
        # 处理爬虫输出
        for item in results:
            yield item
    
    def process_spider_exception(self, response, exception, spider):
        # 处理爬虫异常
        logger.error(f"Spider exception: {exception} for {response.url}")
        return []
