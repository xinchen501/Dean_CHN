package com.bidding.common.constant;

/**
 * 系统常量定义
 */
public class SystemConstants {

    /**
     * 用户相关常量
     */
    public static class User {
        /**
         * 默认密码加密盐值长度
         */
        public static final int SALT_LENGTH = 8;
        
        /**
         * 管理员角色编码
         */
        public static final String ROLE_ADMIN = "ADMIN";
        
        /**
         * 普通用户角色编码
         */
        public static final String ROLE_USER = "USER";
        
        /**
         * 财务角色编码
         */
        public static final String ROLE_FINANCE = "FINANCE";
        
        /**
         * 商务角色编码
         */
        public static final String ROLE_BUSINESS = "BUSINESS";
    }

    /**
     * 项目类型常量
     */
    public static class ProjectType {
        /**
         * 房建
         */
        public static final String BUILDING = "BUILDING";
        
        /**
         * 市政
         */
        public static final String MUNICIPAL = "MUNICIPAL";
        
        /**
         * 水利
         */
        public static final String WATER_CONSERVANCY = "WATER_CONSERVANCY";
        
        /**
         * 装修
         */
        public static final String DECORATION = "DECORATION";
        
        /**
         * 道路
         */
        public static final String ROAD = "ROAD";
    }

    /**
     * 项目状态常量
     */
    public static class ProjectStatus {
        /**
         * 待审核
         */
        public static final Integer PENDING_REVIEW = 0;
        
        /**
         * 审核通过
         */
        public static final Integer APPROVED = 1;
        
        /**
         * 审核拒绝
         */
        public static final Integer REJECTED = 2;
        
        /**
         * 投标中
         */
        public static final Integer BIDDING = 3;
        
        /**
         * 已开标
         */
        public static final Integer OPENED = 4;
        
        /**
         * 中标
         */
        public static final Integer WON = 5;
        
        /**
         * 未中标
         */
        public static final Integer LOST = 6;
    }

    /**
     * 预警类型常量
     */
    public static class AlertType {
        /**
         * 报名截止提醒
         */
        public static final String REGISTRATION_DEADLINE = "REGISTRATION_DEADLINE";
        
        /**
         * 答疑截止提醒
         */
        public static final String QA_DEADLINE = "QA_DEADLINE";
        
        /**
         * 投标截止提醒
         */
        public static final String BID_DEADLINE = "BID_DEADLINE";
        
        /**
         * 保证金缴纳提醒
         */
        public static final String DEPOSIT_DEADLINE = "DEPOSIT_DEADLINE";
        
        /**
         * 资质到期提醒
         */
        public static final String CERTIFICATE_EXPIRY = "CERTIFICATE_EXPIRY";
    }

    /**
     * 消息推送渠道
     */
    public static class MessageChannel {
        /**
         * 短信
         */
        public static final String SMS = "SMS";
        
        /**
         * 邮件
         */
        public static final String EMAIL = "EMAIL";
        
        /**
         * 钉钉
         */
        public static final String DINGTALK = "DINGTALK";
        
        /**
         * WebSocket
         */
        public static final String WEBSOCKET = "WEBSOCKET";
    }

    /**
     * 文件类型常量
     */
    public static class FileType {
        /**
         * PDF
         */
        public static final String PDF = "PDF";
        
        /**
         * Word
         */
        public static final String WORD = "WORD";
        
        /**
         * Excel
         */
        public static final String EXCEL = "EXCEL";
        
        /**
         * 图片
         */
        public static final String IMAGE = "IMAGE";
        
        /**
         * 压缩包
         */
        public static final String ZIP = "ZIP";
    }

    /**
     * Redis Key前缀
     */
    public static class RedisKey {
        /**
         * 用户Token
         */
        public static final String USER_TOKEN = "bidding:user:token:";
        
        /**
         * 验证码
         */
        public static final String CAPTCHA = "bidding:captcha:";
        
        /**
         * 登录失败次数
         */
        public static final String LOGIN_FAIL_COUNT = "bidding:login:fail:";
        
        /**
         * 爬虫任务锁
         */
        public static final String CRAWLER_TASK_LOCK = "bidding:crawler:lock:";
        
        /**
         * 项目去重布隆过滤器
         */
        public static final String PROJECT_BLOOM = "bidding:bloom:project:";
    }
}
