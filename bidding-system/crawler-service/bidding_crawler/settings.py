# Scrapy 配置 - 分布式爬虫核心配置
# 支持 Redis 去重、代理池、用户代理轮换

BOT_NAME = 'bidding_crawler'

SPIDER_MODULES = ['bidding_crawler.spiders']
NEWSPIDER_MODULE = 'bidding_crawler.spiders'

# Crawl responsibly by identifying yourself
#USER_AGENT = 'bidding_crawler (+http://www.yourdomain.com)'

# Obey robots.txt rules
ROBOTSTXT_OBEY = False

# Configure maximum concurrent requests performed by Scrapy (default: 16)
CONCURRENT_REQUESTS = 32

# Configure a delay for requests for the same website (default: 0)
DOWNLOAD_DELAY = 1
RANDOMIZE_DOWNLOAD_DELAY = True

# Disable cookies (enabled by default)
COOKIES_ENABLED = False

# Disable Telnet Console (enabled by default)
TELNETCONSOLE_ENABLED = False

# Override the default request headers:
DEFAULT_REQUEST_HEADERS = {
    'Accept': 'text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8',
    'Accept-Language': 'zh-CN,zh;q=0.9,en;q=0.8',
    'Accept-Encoding': 'gzip, deflate',
    'Connection': 'keep-alive',
}

# Enable or disable spider middlewares
SPIDER_MIDDLEWARES = {
    'bidding_crawler.middlewares.BiddingCrawlerSpiderMiddleware': 543,
}

# Enable or disable downloader middlewares
DOWNLOADER_MIDDLEWARES = {
    'bidding_crawler.middlewares.BiddingCrawlerDownloaderMiddleware': 543,
    'bidding_crawler.middlewares.RandomUserAgentMiddleware': 400,
    'bidding_crawler.middlewares.ProxyMiddleware': 350,
    'scrapy.downloadermiddlewares.useragent.UserAgentMiddleware': None,
}

# Enable or disable extensions
EXTENSIONS = {
    'scrapy.extensions.telnet.TelnetConsole': None,
}

# Configure item pipelines
ITEM_PIPELINES = {
    'bidding_crawler.pipelines.DuplicatesPipeline': 100,
    'bidding_crawler.pipelines.MongoDBPipeline': 300,
    'bidding_crawler.pipelines.RedisPipeline': 400,
    'bidding_crawler.pipelines.AttachmentDownloadPipeline': 500,
}

# Enable and configure the AutoThrottle extension
AUTOTHROTTLE_ENABLED = True
AUTOTHROTTLE_START_DELAY = 1
AUTOTHROTTLE_MAX_DELAY = 10
AUTOTHROTTLE_TARGET_CONCURRENCY = 2.0

# Enable showing throttling stats for every response received:
AUTOTHROTTLE_DEBUG = False

# Enable and configure HTTP caching
HTTPCACHE_ENABLED = True
HTTPCACHE_EXPIRATION_SECS = 86400
HTTPCACHE_DIR = 'httpcache'
HTTPCACHE_IGNORE_HTTP_CODES = [500, 502, 503, 504, 408, 429]
HTTPCACHE_STORAGE = 'scrapy.extensions.httpcache.FilesystemCacheStorage'

# ==================== Redis 配置 (分布式核心) ====================
REDIS_HOST = 'localhost'
REDIS_PORT = 6379
REDIS_PASSWORD = ''
REDIS_DB = 0

# Scrapy-Redis 配置
DUPEFILTER_CLASS = 'scrapy_redis.dupefilter.RFPDupeFilter'
SCHEDULER = 'scrapy_redis.scheduler.Scheduler'
SCHEDULER_PERSIST = True
SCHEDULER_QUEUE_CLASS = 'scrapy_redis.queue.SpiderPriorityQueue'

# Redis 键前缀
REDIS_KEY_PREFIX = 'bidding_crawler'

# ==================== MongoDB 配置 ====================
MONGO_URI = 'mongodb://localhost:27017/'
MONGO_DB = 'bidding_projects'

# ==================== 代理池配置 ====================
PROXY_POOL_URL = 'http://localhost:5555/get'
PROXY_ENABLED = True

# ==================== 用户代理配置 ====================
USER_AGENTS = [
    'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36',
    'Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36',
    'Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:121.0) Gecko/20100101 Firefox/121.0',
    'Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.2 Safari/605.1.15',
    'Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36',
]

# ==================== 抓取规则配置 ====================
# 浙江全省政府公共采购平台网站列表
TARGET_SITES = {
    'zhejiang_gov': {
        'name': '浙江省政府采购网',
        'base_url': 'https://zfcg.czt.zj.gov.cn',
        'enabled': True,
        'frequency': 300,  # 抓取频率（秒）
    },
    'hangzhou_gov': {
        'name': '杭州市公共资源交易中心',
        'base_url': 'https://hzctc.hangzhou.gov.cn',
        'enabled': True,
        'frequency': 600,
    },
    'ningbo_gov': {
        'name': '宁波市公共资源交易中心',
        'base_url': 'https://publicresource.ningbo.gov.cn',
        'enabled': True,
        'frequency': 600,
    },
    # 可继续添加其他地市平台
}

# 项目分类
PROJECT_CATEGORIES = [
    '房建',
    '市政',
    '水利',
    '装修',
    '道路',
    '其他',
]

# 金额阈值（400 万以下）
MAX_PROJECT_AMOUNT = 4000000

# ==================== 日志配置 ====================
LOG_ENABLED = True
LOG_LEVEL = 'INFO'
LOG_FILE = 'logs/crawler.log'
LOG_FORMAT = '%(asctime)s [%(levelname)s] %(name)s: %(message)s'
