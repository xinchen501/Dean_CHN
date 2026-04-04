-- 招投标管理系统数据库初始化脚本
-- MySQL 8.0+

CREATE DATABASE IF NOT EXISTS bidding_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE bidding_system;

-- ====================== 用户中心模块 ======================

-- 部门表
DROP TABLE IF EXISTS sys_dept;
CREATE TABLE sys_dept (
    dept_id BIGINT PRIMARY KEY COMMENT '部门ID',
    parent_id BIGINT DEFAULT 0 COMMENT '父部门ID',
    dept_name VARCHAR(100) NOT NULL COMMENT '部门名称',
    dept_code VARCHAR(50) COMMENT '部门编码',
    sort INT DEFAULT 0 COMMENT '排序',
    leader_id BIGINT COMMENT '负责人ID',
    phone VARCHAR(20) COMMENT '联系电话',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-正常',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标志：0-未删除，1-已删除',
    INDEX idx_parent_id (parent_id),
    INDEX idx_dept_code (dept_code)
) ENGINE=InnoDB COMMENT='部门表';

-- 角色表
DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    role_id BIGINT PRIMARY KEY COMMENT '角色ID',
    role_code VARCHAR(50) NOT NULL UNIQUE COMMENT '角色编码',
    role_name VARCHAR(100) NOT NULL COMMENT '角色名称',
    description VARCHAR(500) COMMENT '角色描述',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-正常',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标志：0-未删除，1-已删除',
    INDEX idx_role_code (role_code)
) ENGINE=InnoDB COMMENT='角色表';

-- 用户表
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    user_id BIGINT PRIMARY KEY COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码（加密存储）',
    salt VARCHAR(50) COMMENT '盐值',
    real_name VARCHAR(50) COMMENT '真实姓名',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    dept_id BIGINT COMMENT '部门ID',
    avatar VARCHAR(500) COMMENT '头像URL',
    gender TINYINT DEFAULT 1 COMMENT '性别：0-女，1-男',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-正常',
    last_login_time DATETIME COMMENT '最后登录时间',
    create_by BIGINT COMMENT '创建人ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by BIGINT COMMENT '更新人ID',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标志：0-未删除，1-已删除',
    INDEX idx_username (username),
    INDEX idx_phone (phone),
    INDEX idx_dept_id (dept_id)
) ENGINE=InnoDB COMMENT='用户表';

-- 用户角色关联表
DROP TABLE IF EXISTS sys_user_role;
CREATE TABLE sys_user_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_user_role (user_id, role_id),
    INDEX idx_user_id (user_id),
    INDEX idx_role_id (role_id)
) ENGINE=InnoDB COMMENT='用户角色关联表';

-- 菜单权限表
DROP TABLE IF EXISTS sys_menu;
CREATE TABLE sys_menu (
    menu_id BIGINT PRIMARY KEY COMMENT '菜单ID',
    parent_id BIGINT DEFAULT 0 COMMENT '父菜单ID',
    menu_name VARCHAR(100) NOT NULL COMMENT '菜单名称',
    menu_type TINYINT COMMENT '菜单类型：1-目录，2-菜单，3-按钮',
    path VARCHAR(200) COMMENT '路由路径',
    component VARCHAR(200) COMMENT '组件路径',
    perms VARCHAR(100) COMMENT '权限标识',
    icon VARCHAR(100) COMMENT '图标',
    sort INT DEFAULT 0 COMMENT '排序',
    visible TINYINT DEFAULT 1 COMMENT '是否可见：0-隐藏，1-显示',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-正常',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标志：0-未删除，1-已删除',
    INDEX idx_parent_id (parent_id),
    INDEX idx_perms (perms)
) ENGINE=InnoDB COMMENT='菜单权限表';

-- 角色菜单关联表
DROP TABLE IF EXISTS sys_role_menu;
CREATE TABLE sys_role_menu (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    role_id BIGINT NOT NULL COMMENT '角色ID',
    menu_id BIGINT NOT NULL COMMENT '菜单ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_role_menu (role_id, menu_id),
    INDEX idx_role_id (role_id),
    INDEX idx_menu_id (menu_id)
) ENGINE=InnoDB COMMENT='角色菜单关联表';

-- ====================== 企业信息模块 ======================

-- 企业基础信息表
DROP TABLE IF EXISTS enterprise_info;
CREATE TABLE enterprise_info (
    enterprise_id BIGINT PRIMARY KEY COMMENT '企业ID',
    enterprise_name VARCHAR(200) NOT NULL COMMENT '企业名称',
    unified_social_credit_code VARCHAR(50) UNIQUE COMMENT '统一社会信用代码',
    registered_capital DECIMAL(18,2) COMMENT '注册资本（万元）',
    establishment_date DATE COMMENT '成立日期',
    legal_representative VARCHAR(50) COMMENT '法定代表人',
    business_scope TEXT COMMENT '经营范围',
    register_address VARCHAR(500) COMMENT '注册地址',
    contact_person VARCHAR(50) COMMENT '联系人',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    contact_email VARCHAR(100) COMMENT '联系邮箱',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-正常',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标志：0-未删除，1-已删除',
    INDEX idx_credit_code (unified_social_credit_code)
) ENGINE=InnoDB COMMENT='企业基础信息表';

-- 资质证书表
DROP TABLE IF EXISTS enterprise_certificate;
CREATE TABLE enterprise_certificate (
    certificate_id BIGINT PRIMARY KEY COMMENT '证书ID',
    enterprise_id BIGINT NOT NULL COMMENT '企业ID',
    certificate_name VARCHAR(200) NOT NULL COMMENT '证书名称',
    certificate_type VARCHAR(50) COMMENT '证书类型：1-营业执照，2-资质证，3-人员证，4-社保证',
    certificate_no VARCHAR(100) COMMENT '证书编号',
    issuing_authority VARCHAR(200) COMMENT '发证机关',
    issue_date DATE COMMENT '发证日期',
    expiry_date DATE COMMENT '到期日期',
    file_url VARCHAR(500) COMMENT '文件URL',
    status TINYINT DEFAULT 1 COMMENT '状态：0-无效，1-有效，2-即将到期',
    reminder_days INT DEFAULT 30 COMMENT '提前提醒天数',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标志：0-未删除，1-已删除',
    INDEX idx_enterprise_id (enterprise_id),
    INDEX idx_expiry_date (expiry_date)
) ENGINE=InnoDB COMMENT='企业资质证书表';

-- 企业人员表
DROP TABLE IF EXISTS enterprise_personnel;
CREATE TABLE enterprise_personnel (
    personnel_id BIGINT PRIMARY KEY COMMENT '人员ID',
    enterprise_id BIGINT NOT NULL COMMENT '企业ID',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    gender TINYINT COMMENT '性别：0-女，1-男',
    id_card VARCHAR(50) COMMENT '身份证号',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    position VARCHAR(100) COMMENT '职位',
    professional_title VARCHAR(100) COMMENT '职称',
    certificate_no VARCHAR(100) COMMENT '执业资格证书号',
    certificate_type VARCHAR(50) COMMENT '证书类型',
    file_url VARCHAR(500) COMMENT '证书文件URL',
    status TINYINT DEFAULT 1 COMMENT '状态：0-离职，1-在职',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标志：0-未删除，1-已删除',
    INDEX idx_enterprise_id (enterprise_id)
) ENGINE=InnoDB COMMENT='企业人员表';

-- 下浮率配置表
DROP TABLE IF EXISTS enterprise_float_rate;
CREATE TABLE enterprise_float_rate (
    rate_id BIGINT PRIMARY KEY COMMENT '费率ID',
    enterprise_id BIGINT NOT NULL COMMENT '企业ID',
    project_type VARCHAR(50) NOT NULL COMMENT '项目类型：BUILDING-房建，MUNICIPAL-市政等',
    min_rate DECIMAL(5,2) COMMENT '最低下浮率（%）',
    max_rate DECIMAL(5,2) COMMENT '最高下浮率（%）',
    default_rate DECIMAL(5,2) COMMENT '默认下浮率（%）',
    description VARCHAR(500) COMMENT '说明',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标志：0-未删除，1-已删除',
    UNIQUE KEY uk_enterprise_type (enterprise_id, project_type)
) ENGINE=InnoDB COMMENT='企业下浮率配置表';

-- ====================== 项目管理模块 ======================

-- 项目信息表
DROP TABLE IF EXISTS project_info;
CREATE TABLE project_info (
    project_id BIGINT PRIMARY KEY COMMENT '项目ID',
    project_no VARCHAR(100) UNIQUE COMMENT '项目编号',
    project_name VARCHAR(500) NOT NULL COMMENT '项目名称',
    project_type VARCHAR(50) COMMENT '项目类型：BUILDING-房建，MUNICIPAL-市政，WATER_CONSERVANCY-水利，DECORATION-装修，ROAD-道路',
    budget_amount DECIMAL(18,2) COMMENT '预算金额（元）',
    tender_amount DECIMAL(18,2) COMMENT '招标金额（元）',
    region VARCHAR(100) COMMENT '所属区域',
    tenderer VARCHAR(200) COMMENT '招标人',
    tenderer_contact VARCHAR(100) COMMENT '招标人联系方式',
    agent_name VARCHAR(200) COMMENT '代理机构',
    agent_contact VARCHAR(100) COMMENT '代理机构联系方式',
    announcement_date DATE COMMENT '公告发布日期',
    registration_start_time DATETIME COMMENT '报名开始时间',
    registration_end_time DATETIME COMMENT '报名截止时间',
    qa_end_time DATETIME COMMENT '答疑截止时间',
    bid_end_time DATETIME COMMENT '投标截止时间',
    open_bid_time DATETIME COMMENT '开标时间',
    delivery_date VARCHAR(200) COMMENT '工期/交货期',
    quality_requirement VARCHAR(500) COMMENT '质量要求',
    project_manager VARCHAR(100) COMMENT '项目经理要求',
    qualification_requirement TEXT COMMENT '资质要求',
    source_website VARCHAR(200) COMMENT '来源网站',
    source_url VARCHAR(1000) COMMENT '原文链接',
    attachment_urls TEXT COMMENT '附件URL列表（JSON）',
    status TINYINT DEFAULT 0 COMMENT '状态：0-待审核，1-审核通过，2-审核拒绝，3-投标中，4-已开标，5-中标，6-未中标',
    ai_score DECIMAL(5,2) COMMENT 'AI匹配评分',
    ai_recommend_reason TEXT COMMENT 'AI推荐原因',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标志：0-未删除，1-已删除',
    INDEX idx_project_type (project_type),
    INDEX idx_region (region),
    INDEX idx_status (status),
    INDEX idx_announcement_date (announcement_date),
    INDEX idx_bid_end_time (bid_end_time)
) ENGINE=InnoDB COMMENT='项目信息表';

-- 项目审核表
DROP TABLE IF EXISTS project_review;
CREATE TABLE project_review (
    review_id BIGINT PRIMARY KEY COMMENT '审核ID',
    project_id BIGINT NOT NULL COMMENT '项目ID',
    reviewer_id BIGINT COMMENT '审核人ID',
    review_result TINYINT COMMENT '审核结果：0-待审核，1-通过，2-拒绝',
    review_opinion VARCHAR(1000) COMMENT '审核意见',
    review_time DATETIME COMMENT '审核时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_project_id (project_id),
    INDEX idx_reviewer_id (reviewer_id)
) ENGINE=InnoDB COMMENT='项目审核表';

-- 投标任务表
DROP TABLE IF EXISTS bid_task;
CREATE TABLE bid_task (
    task_id BIGINT PRIMARY KEY COMMENT '任务ID',
    project_id BIGINT NOT NULL COMMENT '项目ID',
    task_name VARCHAR(200) NOT NULL COMMENT '任务名称',
    task_type VARCHAR(50) COMMENT '任务类型：FINANCE-财务，BUSINESS-商务，TECHNICAL-技术',
    assignee_id BIGINT COMMENT '负责人ID',
    deadline DATETIME COMMENT '截止时间',
    status TINYINT DEFAULT 0 COMMENT '状态：0-待处理，1-处理中，2-已完成，3-已逾期',
    remark VARCHAR(1000) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_project_id (project_id),
    INDEX idx_assignee_id (assignee_id),
    INDEX idx_status (status)
) ENGINE=InnoDB COMMENT='投标任务表';

-- 标书文件表
DROP TABLE IF EXISTS bid_document;
CREATE TABLE bid_document (
    doc_id BIGINT PRIMARY KEY COMMENT '文档ID',
    project_id BIGINT NOT NULL COMMENT '项目ID',
    doc_name VARCHAR(200) NOT NULL COMMENT '文档名称',
    doc_type VARCHAR(50) COMMENT '文档类型：COMMERCIAL-商务标，TECHNICAL-技术标，PRICE-报价标',
    file_path VARCHAR(500) COMMENT '文件路径',
    file_size BIGINT COMMENT '文件大小（字节）',
    version VARCHAR(20) COMMENT '版本号',
    status TINYINT DEFAULT 1 COMMENT '状态：0-草稿，1-定稿',
    create_by BIGINT COMMENT '创建人ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_project_id (project_id)
) ENGINE=InnoDB COMMENT='标书文件表';

-- ====================== 预警提醒模块 ======================

-- 预警配置表
DROP TABLE IF EXISTS alert_config;
CREATE TABLE alert_config (
    config_id BIGINT PRIMARY KEY COMMENT '配置ID',
    alert_type VARCHAR(50) NOT NULL COMMENT '预警类型',
    alert_name VARCHAR(100) NOT NULL COMMENT '预警名称',
    advance_days INT DEFAULT 3 COMMENT '提前提醒天数',
    enabled TINYINT DEFAULT 1 COMMENT '是否启用：0-禁用，1-启用',
    channels VARCHAR(200) COMMENT '通知渠道（JSON数组）',
    receiver_ids VARCHAR(1000) COMMENT '接收人ID列表（逗号分隔）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB COMMENT='预警配置表';

-- 预警记录表
DROP TABLE IF EXISTS alert_record;
CREATE TABLE alert_record (
    record_id BIGINT PRIMARY KEY COMMENT '记录ID',
    alert_type VARCHAR(50) NOT NULL COMMENT '预警类型',
    target_id BIGINT COMMENT '目标ID（项目ID/证书ID等）',
    target_name VARCHAR(500) COMMENT '目标名称',
    alert_content TEXT COMMENT '预警内容',
    alert_time DATETIME NOT NULL COMMENT '预警时间',
    status TINYINT DEFAULT 0 COMMENT '状态：0-未读，1-已读，2-已处理',
    read_time DATETIME COMMENT '阅读时间',
    reader_id BIGINT COMMENT '阅读人ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_alert_type (alert_type),
    INDEX idx_status (status),
    INDEX idx_alert_time (alert_time)
) ENGINE=InnoDB COMMENT='预警记录表';

-- 消息推送记录表
DROP TABLE IF EXISTS message_push_log;
CREATE TABLE message_push_log (
    log_id BIGINT PRIMARY KEY COMMENT '日志ID',
    record_id BIGINT COMMENT '预警记录ID',
    channel VARCHAR(50) NOT NULL COMMENT '推送渠道',
    receiver VARCHAR(200) COMMENT '接收者',
    content TEXT COMMENT '推送内容',
    status TINYINT DEFAULT 0 COMMENT '状态：0-发送中，1-成功，2-失败',
    error_msg VARCHAR(1000) COMMENT '错误信息',
    push_time DATETIME COMMENT '推送时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_record_id (record_id),
    INDEX idx_channel (channel),
    INDEX idx_status (status)
) ENGINE=InnoDB COMMENT='消息推送记录表';

-- ====================== 系统日志模块 ======================

-- 登录日志表
DROP TABLE IF EXISTS sys_login_log;
CREATE TABLE sys_login_log (
    log_id BIGINT PRIMARY KEY COMMENT '日志ID',
    user_id BIGINT COMMENT '用户ID',
    username VARCHAR(50) COMMENT '用户名',
    ip_address VARCHAR(50) COMMENT 'IP地址',
    location VARCHAR(200) COMMENT '登录地点',
    browser VARCHAR(100) COMMENT '浏览器',
    os VARCHAR(100) COMMENT '操作系统',
    status TINYINT DEFAULT 1 COMMENT '状态：0-失败，1-成功',
    message VARCHAR(500) COMMENT '提示信息',
    login_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '登录时间',
    INDEX idx_user_id (user_id),
    INDEX idx_login_time (login_time)
) ENGINE=InnoDB COMMENT='登录日志表';

-- 操作日志表
DROP TABLE IF EXISTS sys_operation_log;
CREATE TABLE sys_operation_log (
    log_id BIGINT PRIMARY KEY COMMENT '日志ID',
    module VARCHAR(100) COMMENT '功能模块',
    business_type VARCHAR(50) COMMENT '业务类型',
    method VARCHAR(200) COMMENT '请求方法',
    request_url VARCHAR(500) COMMENT '请求URL',
    operator_id BIGINT COMMENT '操作人ID',
    operator_name VARCHAR(50) COMMENT '操作人',
    dept_name VARCHAR(100) COMMENT '部门名称',
    request_params TEXT COMMENT '请求参数',
    response_result TEXT COMMENT '返回结果',
    status TINYINT DEFAULT 1 COMMENT '状态：0-失败，1-成功',
    error_msg VARCHAR(1000) COMMENT '错误信息',
    cost_time BIGINT COMMENT '耗时（毫秒）',
    ip_address VARCHAR(50) COMMENT 'IP地址',
    operation_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    INDEX idx_operator_id (operator_id),
    INDEX idx_module (module),
    INDEX idx_operation_time (operation_time)
) ENGINE=InnoDB COMMENT='操作日志表';

-- 下载日志表
DROP TABLE IF EXISTS sys_download_log;
CREATE TABLE sys_download_log (
    log_id BIGINT PRIMARY KEY COMMENT '日志ID',
    file_name VARCHAR(200) NOT NULL COMMENT '文件名',
    file_path VARCHAR(500) COMMENT '文件路径',
    file_size BIGINT COMMENT '文件大小',
    downloader_id BIGINT COMMENT '下载人ID',
    downloader_name VARCHAR(50) COMMENT '下载人',
    download_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '下载时间',
    ip_address VARCHAR(50) COMMENT 'IP地址',
    INDEX idx_downloader_id (downloader_id),
    INDEX idx_download_time (download_time)
) ENGINE=InnoDB COMMENT='下载日志表';

-- ====================== 初始数据 ======================

-- 插入默认部门
INSERT INTO sys_dept (dept_id, parent_id, dept_name, dept_code, sort, status) VALUES 
(1, 0, '总公司', 'HEAD', 1, 1),
(2, 1, '市场部', 'MARKET', 1, 1),
(3, 1, '商务部', 'BUSINESS', 2, 1),
(4, 1, '财务部', 'FINANCE', 3, 1),
(5, 1, '工程部', 'ENGINEERING', 4, 1);

-- 插入默认角色
INSERT INTO sys_role (role_id, role_code, role_name, description, status) VALUES 
(1, 'ADMIN', '超级管理员', '系统超级管理员，拥有所有权限', 1),
(2, 'USER', '普通用户', '普通用户，拥有基本权限', 1),
(3, 'FINANCE', '财务人员', '负责投标保证金、财务相关资料', 1),
(4, 'BUSINESS', '商务人员', '负责商务标制作、资格审查资料', 1);

-- 插入默认管理员用户 (密码：admin123)
INSERT INTO sys_user (user_id, username, password, salt, real_name, phone, email, dept_id, gender, status) VALUES 
(1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lqkkO9QS3TzCjH3rS', '', '系统管理员', '13800138000', 'admin@bidding.com', 1, 1, 1);

-- 分配管理员角色
INSERT INTO sys_user_role (user_id, role_id) VALUES (1, 1);

-- 插入默认菜单
INSERT INTO sys_menu (menu_id, parent_id, menu_name, menu_type, path, component, perms, icon, sort, visible, status) VALUES 
(1, 0, '系统管理', 1, '/system', 'Layout', 'system', 'setting', 1, 1, 1),
(2, 1, '用户管理', 2, '/system/user', 'system/user/index', 'system:user:list', 'user', 1, 1, 1),
(3, 1, '角色管理', 2, '/system/role', 'system/role/index', 'system:role:list', 'peoples', 2, 1, 1),
(4, 1, '部门管理', 2, '/system/dept', 'system/dept/index', 'system:dept:list', 'tree-table', 3, 1, 1),
(5, 0, '企业信息', 1, '/enterprise', 'Layout', 'enterprise', 'company', 2, 1, 1),
(6, 5, '企业基础信息', 2, '/enterprise/info', 'enterprise/info/index', 'enterprise:info:list', 'profile', 1, 1, 1),
(7, 5, '资质证书', 2, '/enterprise/certificate', 'enterprise/certificate/index', 'enterprise:certificate:list', 'documentation', 2, 1, 1),
(8, 0, '项目管理', 1, '/project', 'Layout', 'project', 'list', 3, 1, 1),
(9, 8, '项目列表', 2, '/project/list', 'project/list/index', 'project:list:list', 'table', 1, 1, 1),
(10, 8, '项目审核', 2, '/project/review', 'project/review/index', 'project:review:list', 'audit', 2, 1, 1),
(11, 8, '投标任务', 2, '/project/task', 'project/task/index', 'project:task:list', 'clipboard', 3, 1, 1),
(12, 0, '预警中心', 1, '/alert', 'Layout', 'alert', 'bell', 4, 1, 1),
(13, 12, '预警配置', 2, '/alert/config', 'alert/config/index', 'alert:config:list', 'set', 1, 1, 1),
(14, 12, '预警记录', 2, '/alert/record', 'alert/record/index', 'alert:record:list', 'documentation', 2, 1, 1);

-- 分配角色菜单权限
INSERT INTO sys_role_menu (role_id, menu_id) SELECT 1, menu_id FROM sys_menu;
INSERT INTO sys_role_menu (role_id, menu_id) VALUES 
(2, 5), (2, 6), (2, 7), (2, 8), (2, 9), (2, 12), (2, 14),
(3, 8), (3, 9), (3, 10), (3, 11), (3, 12), (3, 14),
(4, 5), (4, 6), (4, 7), (4, 8), (4, 9), (4, 10), (4, 11), (4, 12), (4, 14);

-- 插入预警配置
INSERT INTO alert_config (config_id, alert_type, alert_name, advance_days, enabled, channels, receiver_ids) VALUES 
(1, 'REGISTRATION_DEADLINE', '报名截止提醒', 1, 1, '["SMS", "EMAIL", "DINGTALK"]', '1'),
(2, 'QA_DEADLINE', '答疑截止提醒', 1, 1, '["SMS", "EMAIL", "DINGTALK"]', '1'),
(3, 'BID_DEADLINE', '投标截止提醒', 2, 1, '["SMS", "EMAIL", "DINGTALK"]', '1'),
(4, 'DEPOSIT_DEADLINE', '保证金缴纳提醒', 1, 1, '["SMS", "EMAIL", "DINGTALK"]', '1'),
(5, 'CERTIFICATE_EXPIRY', '资质到期提醒', 30, 1, '["EMAIL", "DINGTALK"]', '1');

COMMIT;
