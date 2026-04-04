# 招投标管理系统 - 编码启动指南

## 项目结构

```
bidding-system/
├── backend/                          # 后端工程
│   ├── pom.xml                       # 父工程 POM
│   ├── common/                       # 公共模块
│   │   ├── pom.xml
│   │   └── src/main/java/com/bidding/common/
│   │       ├── result/               # 统一响应封装
│   │       ├── exception/            # 异常处理
│   │       ├── constant/             # 常量定义
│   │       └── utils/                # 工具类
│   ├── service-user/                 # 用户中心服务 (端口: 8081)
│   │   ├── pom.xml
│   │   └── src/main/
│   │       ├── java/com/bidding/user/
│   │       │   ├── UserServiceApplication.java
│   │       │   ├── entity/           # 实体类
│   │       │   ├── mapper/           # Mapper 接口
│   │       │   ├── service/          # 服务接口
│   │       │   ├── service/impl/     # 服务实现
│   │       │   ├── controller/       # 控制器
│   │       │   └── dto/              # 数据传输对象
│   │       └── resources/
│   │           └── application.yml   # 配置文件
│   ├── service-crawler/              # 爬虫服务 (待开发)
│   ├── service-ai-filter/            # AI 筛选服务 (待开发)
│   ├── service-ai-doc/               # AI 文档服务 (待开发)
│   └── service-alert/                # 预警提醒服务 (待开发)
├── frontend/                         # 前端工程 (待开发)
│   └── src/
└── docs/                             # 文档
    └── init.sql                      # 数据库初始化脚本
```

## 快速开始

### 1. 环境准备

**必需环境：**
- JDK 17+
- Maven 3.8+
- MySQL 8.0+
- Redis 6.0+
- Node.js 18+ (前端开发)

### 2. 数据库初始化

```bash
# 执行 SQL 脚本
mysql -u root -p < docs/init.sql
```

### 3. 修改配置

编辑 `backend/service-user/src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/bidding_system?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: your_username
    password: your_password
  data:
    redis:
      host: localhost
      port: 6379
      password: your_redis_password  # 如有密码
```

### 4. 启动服务

```bash
# 进入后端目录
cd backend

# 编译公共模块
mvn clean install -pl common -am

# 启动用户服务
mvn spring-boot:run -pl service-user
```

启动成功后访问：http://localhost:8081/swagger-ui.html

### 5. 默认账号

- 用户名：`admin`
- 密码：`admin123`

## 已完成功能

### ✅ 公共模块 (common)
- [x] 统一响应结果封装 (Result)
- [x] 全局异常处理器
- [x] 系统常量定义
- [x] 业务异常类

### ✅ 用户中心服务 (service-user)
- [x] 用户实体、角色实体、部门实体
- [x] 用户登录（JWT Token）
- [x] 用户注册（BCrypt 加密）
- [x] 修改密码
- [x] 登录失败次数限制（Redis）
- [x] Swagger API 文档
- [x] MyBatis Plus 集成
- [x] 数据库表结构设计（14 张核心表）

## 待开发功能

### 📋 爬虫服务 (service-crawler)
- [ ] Scrapy Redis 分布式爬虫
- [ ] 浙江省政府采购网等 400+ 网站适配
- [ ] 布隆过滤器去重
- [ ] 附件自动下载
- [ ] 增量更新机制

### 📋 AI 筛选服务 (service-ai-filter)
- [ ] 资质匹配算法
- [ ] 金额/区域/类型筛选
- [ ] 项目评分模型
- [ ] 不可投项目自动剔除

### 📋 AI 文档服务 (service-ai-doc)
- [ ] PDF/Word 文档解析
- [ ] OCR 证书识别
- [ ] 标书模板引擎
- [ ] 自动填标功能
- [ ] 完整性校验

### 📋 预警提醒服务 (service-alert)
- [ ] 定时任务调度
- [ ] 多渠道消息推送（短信/邮件/钉钉）
- [ ] 预警规则配置
- [ ] WebSocket 实时通知

### 📋 前端工程 (frontend)
- [ ] Vue3 + TypeScript + Vite
- [ ] Element Plus UI
- [ ] 用户登录/权限管理
- [ ] 企业信息管理
- [ ] 项目列表/详情
- [ ] 标书制作界面
- [ ] 预警中心

## API 接口清单

### 用户接口
| 方法 | 路径 | 描述 |
|------|------|------|
| POST | /api/user/login | 用户登录 |
| POST | /api/user/register | 用户注册 |
| GET | /api/user/info | 获取用户信息 |
| PUT | /api/user/password | 修改密码 |

## 下一步计划

1. **完善用户服务**
   - 角色管理 CRUD
   - 部门管理 CRUD
   - 菜单权限管理
   - 数据权限控制

2. **开发爬虫服务**
   - 搭建 Scrapy 框架
   - 实现 3-5 个核心网站爬虫
   - 测试去重和增量更新

3. **开发 AI 服务**
   - 集成 Python AI 引擎
   - 实现资质匹配算法
   - 开发文档解析功能

4. **前端开发**
   - 搭建 Vue3 项目
   - 实现登录页面
   - 开发核心业务页面

## 技术栈

- **后端**: Spring Boot 3.2 + Spring Cloud Alibaba + MyBatis Plus
- **数据库**: MySQL 8.0 + Redis 6.0
- **认证**: JWT + BCrypt
- **文档**: Knife4j (Swagger 3)
- **前端**: Vue3 + TypeScript + Element Plus (待开发)
- **AI**: Python + PyTorch (待开发)
- **爬虫**: Scrapy + Redis (待开发)

## 注意事项

1. 首次启动前务必执行 `docs/init.sql` 初始化数据库
2. 确保 MySQL 和 Redis 服务已启动
3. 默认管理员密码为 `admin123`，生产环境请修改
4. 模块 17（标书自动上传）因各平台差异较大，建议采用半自动模式

## 联系方式

如有问题，请查阅项目文档或联系开发团队。
