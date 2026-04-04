"""
通用爬虫基类 - 提供通用的抓取功能
支持配置化抓取规则
"""
import scrapy
import json
import re
from datetime import datetime
from urllib.parse import urljoin
from bidding_crawler.items import ProjectItem


class BaseBiddingSpider(scrapy.Spider):
    """通用招投标爬虫基类"""
    
    name = 'base_bidding'
    
    def __init__(self, site_config=None, *args, **kwargs):
        super(BaseBiddingSpider, self).__init__(*args, **kwargs)
        self.site_config = site_config or {}
        self.base_url = self.site_config.get('base_url', '')
    
    def start_requests(self):
        """根据配置生成初始请求"""
        list_url = self.site_config.get('list_url')
        if not list_url:
            self.logger.error("List URL not configured")
            return
        
        # 分页处理
        pagination = self.site_config.get('pagination', {})
        page_param = pagination.get('page_param', 'page')
        max_pages = pagination.get('max_pages', 10)
        page_pattern = pagination.get('pattern', 'param')  # 'param' or 'path'
        
        for page in range(1, max_pages + 1):
            if page_pattern == 'param':
                # URL 参数方式：?page=1
                url = f"{list_url}&{page_param}={page}" if '?' in list_url else f"{list_url}?{page_param}={page}"
            else:
                # 路径方式：/page/1
                url = list_url.rstrip('/') + f"/{page_param}/{page}"
            
            yield scrapy.Request(
                url=url,
                callback=self.parse_list,
                meta={'page': page},
                dont_filter=True
            )
    
    def parse_list(self, response):
        """解析列表页（根据配置提取）"""
        try:
            list_selector = self.site_config.get('list_selector', {})
            
            # 列表项选择器
            item_selector = list_selector.get('item', 'li, .item')
            project_nodes = response.css(item_selector)
            
            if not project_nodes:
                self.logger.warning(f"No projects found on page {response.url}")
                return
            
            # 字段映射
            title_sel = list_selector.get('title', 'a::text')
            link_sel = list_selector.get('link', 'a::attr(href)')
            date_sel = list_selector.get('date', '.date::text')
            amount_sel = list_selector.get('amount', '.amount::text')
            
            for node in project_nodes:
                title = node.css(title_sel).get(default='').strip()
                link = node.css(link_sel).get(default='')
                
                if not title or not link:
                    continue
                
                publish_date = node.css(date_sel).get(default='')
                amount_text = node.css(amount_sel).get(default='')
                
                detail_url = urljoin(self.base_url, link)
                
                yield scrapy.Request(
                    url=detail_url,
                    callback=self.parse_detail,
                    meta={
                        'title': title,
                        'publish_date': self._parse_date(publish_date),
                        'budget_amount': self._parse_amount(amount_text),
                        'source_list_url': response.url
                    },
                    dont_filter=True
                )
        
        except Exception as e:
            self.logger.error(f"Error parsing list page: {e}")
    
    def parse_detail(self, response):
        """解析详情页（根据配置提取）"""
        try:
            meta = response.meta
            item = ProjectItem()
            
            detail_selector = self.site_config.get('detail_selector', {})
            
            # 基础信息
            item['title'] = meta.get('title', '')
            item['source_site'] = self.site_config.get('site_name', 'Unknown')
            item['source_url'] = response.url
            item['publish_date'] = meta.get('publish_date')
            item['budget_amount'] = meta.get('budget_amount')
            item['currency'] = 'CNY'
            
            # 内容提取
            content_sel = detail_selector.get('content', 'div.content')
            content_html = response.css(content_sel).get(default='')
            item['content_html'] = content_html
            
            content_text = response.css(f'{content_sel}::text').getall()
            item['content_text'] = '\n'.join([t.strip() for t in content_text if t.strip()])
            
            # 其他字段提取
            category_sel = detail_selector.get('category')
            if category_sel:
                item['category'] = response.css(category_sel).get(default='其他')
            
            # 附件提取
            attachment_sel = detail_selector.get('attachments', 'a[href*=".pdf"], a[href*=".doc"]')
            attachments = []
            for node in response.css(attachment_sel):
                name = node.css('::text').get(default='附件').strip()
                url = node.css('::attr(href)').get(default='')
                if url:
                    attachments.append({
                        'name': name,
                        'url': urljoin(self.base_url, url),
                        'type': url.split('.')[-1].lower() if '.' in url else 'unknown'
                    })
            item['attachments'] = attachments
            
            # 状态标记
            item['status'] = 'new'
            item['crawl_time'] = datetime.utcnow().isoformat()
            
            yield item
        
        except Exception as e:
            self.logger.error(f"Error parsing detail page {response.url}: {e}")
    
    def _parse_date(self, date_str):
        """解析日期"""
        if not date_str:
            return None
        
        patterns = [
            r'(\d{4}-\d{2}-\d{2})',
            r'(\d{4}/\d{2}/\d{2})',
            r'(\d{4}年\d{2}月\d{2}日)',
        ]
        
        for pattern in patterns:
            match = re.search(pattern, date_str)
            if match:
                date_str_clean = match.group(1)
                if '年' in date_str_clean:
                    date_str_clean = date_str_clean.replace('年', '-').replace('月', '-').replace('日', '')
                return date_str_clean
        
        return None
    
    def _parse_amount(self, amount_str):
        """解析金额"""
        if not amount_str:
            return None
        
        match = re.search(r'[\d,]+\.?\d*', amount_str.replace(',', ''))
        if match:
            try:
                amount = float(match.group().replace(',', ''))
                if '万' in amount_str:
                    amount *= 10000
                elif '亿' in amount_str:
                    amount *= 100000000
                return amount
            except:
                pass
        return None
