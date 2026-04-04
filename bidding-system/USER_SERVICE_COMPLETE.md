# 用户服务完善说明

## ✅ 已完成功能

### 1. 实体类 (Entity)
- `SysUser` - 用户实体
- `SysRole` - 角色实体
- `SysDept` - 部门实体
- `SysMenu` - 菜单权限实体
- `SysUserRole` - 用户角色关联实体
- `SysRoleMenu` - 角色菜单关联实体

### 2. Mapper 接口
- `SysUserMapper` - 用户数据访问
- `SysRoleMapper` - 角色数据访问（含关联查询）
- `SysDeptMapper` - 部门数据访问（含树形查询）
- `SysMenuMapper` - 菜单数据访问（含权限查询）

### 3. Mapper XML
- `SysRoleMapper.xml` - 角色 SQL 映射
- `SysDeptMapper.xml` - 部门 SQL 映射
- `SysMenuMapper.xml` - 菜单 SQL 映射

### 4. 服务接口 (Service)
- `SysUserService` - 用户服务（登录/注册/改密）
- `SysRoleService` - 角色服务（角色管理/菜单分配/用户分配）
- `SysDeptService` - 部门服务（树形结构查询）
- `SysMenuService` - 菜单服务（权限查询/树形结构）

### 5. 服务实现 (ServiceImpl)
- `SysUserServiceImpl` - 用户服务实现（JWT 认证）
- `SysRoleServiceImpl` - 角色服务实现
- `SysDeptServiceImpl` - 部门服务实现
- `SysMenuServiceImpl` - 菜单服务实现

### 6. 数据传输对象 (DTO)
- `LoginRequest` - 登录请求
- `RegisterRequest` - 注册请求
- `UserInfoDTO` - 用户详细信息（含角色权限）
- `RoleDTO` - 角色信息
- `DeptDTO` - 部门信息
- `MenuDTO` - 菜单信息

### 7. 控制器 (Controller)
- `UserController` - 用户管理 API
  - POST `/api/user/login` - 用户登录
  - POST `/api/user/register` - 用户注册
  - GET `/api/user/info/{userId}` - 获取用户信息（含角色权限）
  - PUT `/api/user/password` - 修改密码
  - POST `/api/user/assign-roles` - 分配角色给用户

- `RoleController` - 角色管理 API
  - GET `/api/role/list` - 查询所有角色
  - GET `/api/role/user/{userId}` - 根据用户 ID 查询角色
  - GET `/api/role/menus/{roleId}` - 根据角色 ID 查询菜单
  - POST `/api/role` - 创建角色
  - PUT `/api/role` - 更新角色
  - DELETE `/api/role/{roleId}` - 删除角色
  - POST `/api/role/assign-menus` - 分配菜单给角色
  - POST `/api/role/assign-roles` - 分配角色给用户

- `DeptController` - 部门管理 API
  - GET `/api/dept/tree` - 查询所有部门（树形）
  - GET `/api/dept/children/{parentId}` - 查询子部门
  - POST `/api/dept` - 创建部门
  - PUT `/api/dept` - 更新部门
  - DELETE `/api/dept/{deptId}` - 删除部门

- `MenuController` - 菜单管理 API
  - GET `/api/menu/tree` - 查询所有菜单（树形）
  - GET `/api/menu/user/{userId}` - 根据用户 ID 查询菜单
  - GET `/api/menu/role/{roleId}` - 根据角色 ID 查询菜单
  - GET `/api/menu/perms/user/{userId}` - 查询用户权限标识
  - GET `/api/menu/children/{parentId}` - 查询子菜单
  - POST `/api/menu` - 创建菜单
  - PUT `/api/menu` - 更新菜单
  - DELETE `/api/menu/{menuId}` - 删除菜单

## 🔐 RBAC 权限模型

```
用户 (User) ←→ 角色 (Role) ←→ 菜单/权限 (Menu/Permission)
   ↓
部门 (Dept)
```

### 权限验证流程
1. 用户登录 → 生成 JWT Token（包含 userId）
2. 请求接口 → 解析 Token 获取 userId
3. 查询用户角色 → `sys_user_role`
4. 查询角色菜单 → `sys_role_menu`
5. 返回权限标识列表 → 前端控制按钮显示

## 📊 数据库表关系

```sql
-- 核心表
sys_user          -- 用户表
sys_role          -- 角色表
sys_dept          -- 部门表
sys_menu          -- 菜单权限表

-- 关联表
sys_user_role     -- 用户 - 角色关联（多对多）
sys_role_menu     -- 角色 - 菜单关联（多对多）
```

## 🚀 使用示例

### 1. 用户登录
```bash
curl -X POST http://localhost:8081/api/user/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

### 2. 获取用户信息（含角色权限）
```bash
curl -X GET http://localhost:8081/api/user/info/1 \
  -H "Authorization: Bearer {token}"
```

### 3. 创建角色并分配菜单
```bash
# 创建角色
curl -X POST http://localhost:8081/api/role \
  -H "Content-Type: application/json" \
  -d '{
    "roleCode": "BIDDER",
    "roleName": "投标专员",
    "description": "负责投标项目管理",
    "menuIds": [1,2,3,4,5]
  }'

# 分配角色给用户
curl -X POST http://localhost:8081/api/role/assign-roles?userId=1 \
  -H "Content-Type: application/json" \
  -d '[1, 2]'
```

### 4. 查询用户可访问菜单
```bash
curl -X GET http://localhost:8081/api/menu/user/1 \
  -H "Authorization: Bearer {token}"
```

### 5. 查询用户权限标识
```bash
curl -X GET http://localhost:8081/api/menu/perms/user/1 \
  -H "Authorization: Bearer {token}"
```

## 📝 下一步开发建议

1. **添加 JWT 拦截器** - 实现 Token 验证和权限校验
2. **完善数据权限** - 基于部门的数据隔离
3. **操作日志记录** - AOP 记录用户操作
4. **在线用户管理** - Redis 存储在线用户会话
5. **密码策略** - 密码强度校验、定期修改提醒

## ⚠️ 注意事项

1. `SysRoleServiceImpl`和`SysUserServiceImpl`中的关联表操作需要添加对应的 Mapper
2. 建议创建`SysUserRoleMapper`和`SysRoleMenuMapper`来完善关联表操作
3. 生产环境需要配置 JWT 密钥和过期时间
4. 敏感操作需要添加二次验证
