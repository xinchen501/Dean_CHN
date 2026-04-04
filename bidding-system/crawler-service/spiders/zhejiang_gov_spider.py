"""
浙江省政府采购网爬虫
目标网站：https://zfcg.czt.zj.gov.cn
"""
import scrapy
import json
import re
from datetime import datetime
from urllib.parse import urljoin
from bidding_crawler.items import ProjectItem, AttachmentItem


class ZhejiangGovSpider(scrapy.Spider):
    name = 'zhejiang_gov'
    allowed_domains = ['zfcg.czt.zj.gov.cn']
    base_url = 'https://zfcg.czt.zj.gov.cn'
    
    # 自定义配置
    custom_settings = {
        'DOWNLOAD_DELAY': 2,
        'CONCURRENT_REQUESTS_PER_DOMAIN': 4,
    }
    
    # 项目分类映射
    CATEGORY_MAP = {
        '房屋建筑工程': '房建',
        '市政公用工程': '市政',
        '水利水电工程': '水利',
        '装修装饰工程': '装修',
        '道路工程': '道路',
    }
    
    # 公告类型映射
    TYPE_MAP = {
        '招标公告': '招标公告',
        '资格预审公告': '资格预审',
        '中标公示': '中标公告',
        '成交公告': '成交公告',
        '变更公告': '变更公告',
        '终止公告': '终止公告',
    }
    
    def start_requests(self):
        """生成初始请求"""
        # 获取各分类的列表页 URL
        categories = [
            '/zcyAnnouncement1/ZcyAnnouncement/index.do?categoryCode=ZcyAnnouncement1001',  # 招标公告
            '/zcyAnnouncement1/ZcyAnnouncement/index.do?categoryCode=ZcyAnnouncement1002',  # 资格预审
            '/zcyAnnouncement1/ZcyAnnouncement/index.do?categoryCode=ZcyAnnouncement1003',  # 中标公示
        ]
        
        for category_url in categories:
            url = urljoin(self.base_url, category_url)
            # 分页请求（前 10 页）
            for page in range(1, 11):
                page_url = f"{url}&page={page}"
                yield scrapy.Request(
                    url=page_url,
                    callback=self.parse_list,
                    meta={'page': page, 'category': category_url},
                    dont_filter=True
                )
    
    def parse_list(self, response):
        """解析列表页"""
        try:
            # 提取项目列表（根据实际网页结构调整选择器）
            project_nodes = response.css('ul.notice-list li, div.list-item')
            
            if not project_nodes:
                self.logger.warning(f"No projects found on page {response.url}")
                return
            
            for node in project_nodes:
                # 提取标题和链接
                title = node.css('a::text').get(default='').strip()
                link = node.css('a::attr(href)').get(default='')
                
                if not title or not link:
                    continue
                
                # 提取发布时间
                publish_date = node.css('.date::text, .time::text, span::text').get(default='')
                publish_date = self._parse_date(publish_date)
                
                # 提取金额（如果有）
                amount_text = node.css('.amount::text').get(default='')
                budget_amount = self._parse_amount(amount_text)
                
                # 构建详情页 URL
                detail_url = urljoin(self.base_url, link)
                
                yield scrapy.Request(
                    url=detail_url,
                    callback=self.parse_detail,
                    meta={
                        'title': title,
                        'publish_date': publish_date,
                        'budget_amount': budget_amount,
                        'source_list_url': response.url
                    },
                    dont_filter=True
                )
        
        except Exception as e:
            self.logger.error(f"Error parsing list page: {e}")
    
    def parse_detail(self, response):
        """解析详情页"""
        try:
            meta = response.meta
            item = ProjectItem()
            
            # 基础信息
            item['title'] = meta.get('title', '')
            item['source_site'] = '浙江省政府采购网'
            item['source_url'] = response.url
            item['publish_date'] = meta.get('publish_date')
            item['budget_amount'] = meta.get('budget_amount')
            item['currency'] = 'CNY'
            
            # 提取正文内容
            content_html = response.css('div.detail-content, div.content, article').get(default='')
            item['content_html'] = content_html
            
            # 提取纯文本
            content_text = response.css('div.detail-content::text, div.content::text').getall()
            item['content_text'] = '\n'.join([t.strip() for t in content_text if t.strip()])
            
            # 提取项目分类
            category = self._extract_category(content_text)
            item['category'] = category
            
            # 提取区域信息
            location = self._extract_location(item['title'], content_text)
            item['province'] = '浙江省'
            item['city'] = location.get('city')
            item['district'] = location.get('district')
            
            # 提取业主信息
            purchaser_info = self._extract_purchaser(content_text)
            item['purchaser_name'] = purchaser_info.get('name')
            item['purchaser_contact'] = purchaser_info.get('contact')
            item['purchaser_phone'] = purchaser_info.get('phone')
            
            # 提取代理机构信息
            agent_info = self._extract_agent(content_text)
            item['agent_name'] = agent_info.get('name')
            item['agent_contact'] = agent_info.get('contact')
            item['agent_phone'] = agent_info.get('phone')
            
            # 提取截止时间
            deadline = self._extract_deadline(content_text)
            item['deadline'] = deadline
            
            # 提取资质要求
            qualifications = self._extract_qualifications(content_text)
            item['qualification_requirements'] = json.dumps(qualifications, ensure_ascii=False)
            
            # 提取附件
            attachments = self._extract_attachments(response)
            item['attachments'] = attachments
            
            # 项目类型判断
            item['project_type'] = self._determine_project_type(item['title'])
            
            # 状态标记
            item['status'] = 'new'
            item['crawl_time'] = datetime.utcnow().isoformat()
            
            yield item
            
            # 如果有附件，生成附件下载请求
            for attachment in attachments:
                att_item = AttachmentItem()
                att_item['file_name'] = attachment.get('name')
                att_item['file_url'] = attachment.get('url')
                att_item['file_type'] = attachment.get('type')
                att_item['project_id'] = item.get('project_id')
                yield att_item
        
        except Exception as e:
            self.logger.error(f"Error parsing detail page {response.url}: {e}")
    
    def _parse_date(self, date_str):
        """解析日期字符串"""
        if not date_str:
            return None
        
        # 尝试多种日期格式
        patterns = [
            r'(\d{4}-\d{2}-\d{2})',
            r'(\d{4}/\d{2}/\d{2})',
            r'(\d{4}年\d{2}月\d{2}日)',
        ]
        
        for pattern in patterns:
            match = re.search(pattern, date_str)
            if match:
                date_str_clean = match.group(1)
                # 转换为标准格式
                if '年' in date_str_clean:
                    date_str_clean = date_str_clean.replace('年', '-').replace('月', '-').replace('日', '')
                return date_str_clean
        
        return None
    
    def _parse_amount(self, amount_str):
        """解析金额"""
        if not amount_str:
            return None
        
        # 提取数字
        match = re.search(r'[\d,]+\.?\d*', amount_str.replace(',', ''))
        if match:
            try:
                amount = float(match.group().replace(',', ''))
                # 判断单位
                if '万' in amount_str:
                    amount *= 10000
                elif '亿' in amount_str:
                    amount *= 100000000
                return amount
            except:
                pass
        return None
    
    def _extract_category(self, content_text):
        """提取项目分类"""
        content = ''.join(content_text)
        for keyword, category in self.CATEGORY_MAP.items():
            if keyword in content:
                return category
        return '其他'
    
    def _extract_location(self, title, content_text):
        """提取区域信息"""
        content = ''.join(title + ''.join(content_text))
        
        # 浙江地市列表
        cities = ['杭州', '宁波', '温州', '嘉兴', '湖州', '绍兴', '金华', '衢州', '舟山', '台州', '丽水']
        
        city = None
        district = None
        
        for c in cities:
            if c in content:
                city = c
                break
        
        return {'city': city, 'district': district}
    
    def _extract_purchaser(self, content_text):
        """提取采购单位信息"""
        content = ''.join(content_text)
        
        # 简单的正则匹配
        patterns = {
            'name': r'(?:采购人|建设单位|业主)[：:]\s*([^\n，,]+)',
            'contact': r'(?:联系人)[：:]\s*([^\n，,]+)',
            'phone': r'(?:联系电话 | 电话 | 手机)[：:]\s*([\d\-]+)',
        }
        
        result = {}
        for key, pattern in patterns.items():
            match = re.search(pattern, content)
            result[key] = match.group(1).strip() if match else None
        
        return result
    
    def _extract_agent(self, content_text):
        """提取代理机构信息"""
        content = ''.join(content_text)
        
        patterns = {
            'name': r'(?:代理机构 | 招标代理)[：:]\s*([^\n，,]+)',
            'contact': r'(?:联系人)[：:]\s*([^\n，,]+)',
            'phone': r'(?:联系电话 | 电话 | 手机)[：:]\s*([\d\-]+)',
        }
        
        result = {}
        for key, pattern in patterns.items():
            match = re.search(pattern, content)
            result[key] = match.group(1).strip() if match else None
        
        return result
    
    def _extract_deadline(self, content_text):
        """提取截止时间"""
        content = ''.join(content_text)
        
        patterns = [
            r'(?:报名截止 | 投标截止 | 响应文件提交截止)[时间间][：:]\s*(\d{4}[-/年]\d{2}[-/月]\d{2}[日时]?\s*\d{0,2}:?\d{0,2})',
            r'(?:截至 | 截止)[:：]\s*(\d{4}[-/年]\d{2}[-/月]\d{2}[日时]?\s*\d{0,2}:?\d{0,2})',
        ]
        
        for pattern in patterns:
            match = re.search(pattern, content)
            if match:
                return match.group(1).strip()
        
        return None
    
    def _extract_qualifications(self, content_text):
        """提取资质要求"""
        content = ''.join(content_text)
        
        qualifications = []
        
        # 常见的资质关键词
        qual_keywords = [
            '建筑工程施工总承包',
            '市政公用工程施工总承包',
            '水利水电工程施工总承包',
            '装修装饰工程专业承包',
            '安全生产许可证',
            '项目经理',
            '建造师',
        ]
        
        for keyword in qual_keywords:
            if keyword in content:
                qualifications.append(keyword)
        
        return qualifications
    
    def _extract_attachments(self, response):
        """提取附件"""
        attachments = []
        
        # 查找附件链接
        attachment_nodes = response.css('a[href*=".pdf"], a[href*=".doc"], a[href*=".xls"], .attachment a')
        
        for node in attachment_nodes:
            name = node.css('::text').get(default='附件').strip()
            url = node.css('::attr(href)').get(default='')
            
            if url:
                file_type = url.split('.')[-1].lower() if '.' in url else 'unknown'
                attachments.append({
                    'name': name,
                    'url': urljoin(self.base_url, url),
                    'type': file_type,
                    'size': None
                })
        
        return attachments
    
    def _determine_project_type(self, title):
        """判断公告类型"""
        for keyword, proj_type in self.TYPE_MAP.items():
            if keyword in title:
                return proj_type
        return '招标公告'
