"""
数据项定义 - 招投标项目数据结构
"""
import scrapy


class ProjectItem(scrapy.Item):
    """招投标项目信息"""
    
    # 基础信息
    project_id = scrapy.Field()  # 项目唯一标识（MD5 生成）
    title = scrapy.Field()  # 项目名称
    source_site = scrapy.Field()  # 来源网站
    source_url = scrapy.Field()  # 原始链接
    publish_date = scrapy.Field()  # 发布日期
    deadline = scrapy.Field()  # 报名/投标截止时间
    
    # 项目分类
    category = scrapy.Field()  # 房建/市政/水利/装修/道路/其他
    sub_category = scrapy.Field()  # 子分类
    project_type = scrapy.Field()  # 公告类型（招标公告/中标公告/变更公告等）
    
    # 金额信息
    budget_amount = scrapy.Field()  # 预算金额（元）
    bid_amount = scrapy.Field()  # 中标金额（元）
    currency = scrapy.Field()  # 币种
    
    # 区域信息
    province = scrapy.Field()  # 省份
    city = scrapy.Field()  # 城市
    district = scrapy.Field()  # 区县
    address = scrapy.Field()  # 详细地址
    
    # 业主信息
    purchaser_name = scrapy.Field()  # 采购单位名称
    purchaser_contact = scrapy.Field()  # 联系人
    purchaser_phone = scrapy.Field()  # 联系电话
    purchaser_address = scrapy.Field()  # 地址
    
    # 代理机构信息
    agent_name = scrapy.Field()  # 代理机构名称
    agent_contact = scrapy.Field()  # 联系人
    agent_phone = scrapy.Field()  # 联系电话
    
    # 资质要求
    qualification_requirements = scrapy.Field()  # 资质要求（JSON 字符串）
    personnel_requirements = scrapy.Field()  # 人员要求（JSON 字符串）
    capital_requirements = scrapy.Field()  # 注册资本要求
    
    # 附件信息
    attachments = scrapy.Field()  # 附件列表（[{name, url, type, size}]）
    
    # 内容详情
    content_html = scrapy.Field()  # HTML 原文
    content_text = scrapy.Field()  # 纯文本内容
    summary = scrapy.Field()  # AI 生成的摘要
    
    # 系统字段
    crawl_time = scrapy.Field()  # 抓取时间
    update_time = scrapy.Field()  # 更新时间
    status = scrapy.Field()  # 状态（new/processed/archived）
    is_duplicate = scrapy.Field()  # 是否重复
    ai_score = scrapy.Field()  # AI 匹配评分
    ai_recommend = scrapy.Field()  # AI 是否推荐
    
    # 扩展字段
    extra_data = scrapy.Field()  # 扩展数据（JSON）


class AttachmentItem(scrapy.Item):
    """附件信息"""
    
    attachment_id = scrapy.Field()  # 附件 ID
    project_id = scrapy.Field()  # 关联项目 ID
    file_name = scrapy.Field()  # 文件名
    file_url = scrapy.Field()  # 下载链接
    file_type = scrapy.Field()  # 文件类型（pdf/doc/xls 等）
    file_size = scrapy.Field()  # 文件大小（字节）
    save_path = scrapy.Field()  # 本地保存路径
    download_status = scrapy.Field()  # 下载状态（pending/downloading/success/failed）
    download_time = scrapy.Field()  # 下载时间
    error_message = scrapy.Field()  # 错误信息


class SiteConfigItem(scrapy.Item):
    """网站配置信息"""
    
    site_code = scrapy.Field()  # 站点编码
    site_name = scrapy.Field()  # 站点名称
    base_url = scrapy.Field()  # 基础 URL
    list_url = scrapy.Field()  # 列表页 URL
    detail_url_pattern = scrapy.Field()  # 详情页 URL 模式
    enabled = scrapy.Field()  # 是否启用
    frequency = scrapy.Field()  # 抓取频率（秒）
    
    # 选择器配置
    list_selector = scrapy.Field()  # 列表选择器（JSON）
    detail_selector = scrapy.Field()  # 详情选择器（JSON）
    pagination_selector = scrapy.Field()  # 分页选择器（JSON）
    
    # 请求配置
    request_headers = scrapy.Field()  # 请求头（JSON）
    request_method = scrapy.Field()  # 请求方法（GET/POST）
    need_login = scrapy.Field()  # 是否需要登录
    
    update_time = scrapy.Field()  # 更新时间
