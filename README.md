
```markdown
NEW_FILE_CODE
# 天权多租户权限系统 - 使用手册

## 📖 项目概述

天权多租户权限系统是一个基于Spring Boot 3.x的企业级SaaS权限管理中台，支持多租户数据隔离、RBAC权限模型、三权分立安全架构，符合等保合规要求。

### 核心特性

- ✅ **多租户隔离**：基于tenant_id的逻辑隔离，自动注入租户上下文
- ✅ **RBAC权限模型**：用户-角色-权限三级关联，细粒度权限控制
- ✅ **三权分立**：系统管理员、安全保密员、安全审计员职责分离
- ✅ **数据权限**：5种数据范围（全部、本部门及下级、本部门、仅本人、自定义）
- ✅ **审计日志**：登录日志+操作日志全链路记录
- ✅ **JWT认证**：无状态认证，支持Token刷新
- ✅ **Redis缓存**：用户权限信息缓存，提升性能
- ✅ **Swagger文档**：在线API文档，支持JWT调试

---

## 🛠️ 技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Java | 21 | 编程语言 |
| Spring Boot | 3.5.15-SNAPSHOT | 基础框架 |
| MyBatis Plus | 3.5.9 | ORM框架 |
| PostgreSQL | 14+ | 数据库 |
| Redis | 6+ | 缓存 |
| JWT (jjwt) | 0.12.5 | Token认证 |
| Spring Security | 3.x | 安全框架 |
| SpringDoc OpenAPI | 2.6.0 | API文档 |
| Apache POI | 5.2.5 | Excel导出 |

---

## 🚀 快速开始

### 1. 环境要求

- JDK 21+
- Maven 3.8+
- PostgreSQL 14+
- Redis 6+

### 2. 数据库初始化

执行SQL脚本创建数据库和表结构：

```
bash
# 位置：src/main/resources/env_file/天权多租户权限系统 数据库设计+接口清单+架构图+功能接口对应文档.md
# 复制SQL脚本在PostgreSQL中执行
```
数据库名称：`Authority_Data_Core_20260514_SH`

### 3. 配置修改

编辑 `src/main/resources/application.properties`：

```
properties
# 数据库配置
spring.datasource.url=jdbc:postgresql://localhost:5432/Authority_Data_Core_20260514_SH
spring.datasource.username=postgres
spring.datasource.password=你的密码

# Redis配置
spring.data.redis.host=localhost
spring.data.redis.port=6379
spring.data.redis.password=你的Redis密码

# JWT密钥（生产环境请修改）
jwt.secret=TianQuanMultiTenantAuthSystemSecretKey2026Shanghai
```
### 4. 启动应用

```
bash
# 编译
mvn clean package

# 运行
java -jar target/auth_data_01-0.0.1-SNAPSHOT.jar

# 或直接运行
mvn spring-boot:run
```
访问地址：
- 应用服务：http://localhost:8080
- Swagger文档：http://localhost:8080/swagger-ui.html
- OpenAPI规范：http://localhost:8080/v3/api-docs

---

## 📐 系统架构

### 架构图

```

┌─────────────────────────────────────────────────┐
│                  前端层                           │
│         管理后台 / 租户端                         │
└────────────────┬────────────────────────────────┘
│ JWT Token
┌────────────────▼────────────────────────────────┐
│              网关/接入层                          │
│      JwtAuthenticationFilter                    │
│      - Token解析                                 │
│      - 租户上下文设置                             │
│      - 用户上下文设置                             │
└────────────────┬────────────────────────────────┘
│
┌────────────────▼────────────────────────────────┐
│              应用服务层                           │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐        │
│  │Controller│ │ Service  │ │ Mapper   │        │
│  └──────────┘ └──────────┘ └──────────┘        │
│                                                   │
│  ┌──────────────────────────────────────┐       │
│  │         AOP切面层                      │       │
│  │  - PermissionAspect (权限校验)        │       │
│  │  - AdminTypeAspect (三权校验)         │       │
│  │  - OperLogAspect (操作日志)           │       │
│  └──────────────────────────────────────┘       │
└────────────────┬────────────────────────────────┘
│
┌────────────────▼────────────────────────────────┐
│              数据访问层                           │
│  ┌──────────────────────────────────────┐       │
│  │    MyBatis Plus拦截器                 │       │
│  │  - TenantLineInnerInterceptor        │       │
│  │    (自动注入tenant_id)                │       │
│  │  - DataPermissionInterceptor         │       │
│  │    (数据权限过滤)                     │       │
│  └──────────────────────────────────────┘       │
└────────────────┬────────────────────────────────┘
│
┌────────────────▼────────────────────────────────┐
│              数据存储层                           │
│  ┌──────────────┐    ┌──────────────┐          │
│  │  PostgreSQL  │    │    Redis     │          │
│  │  (业务数据)   │    │  (权限缓存)   │          │
│  └──────────────┘    └──────────────┘          │
└─────────────────────────────────────────────────┘
```
### 核心流程

#### 1. 用户登录流程

```

用户输入账号密码
↓
验证用户名密码（BCrypt）
↓
查询用户角色和权限
↓
生成JWT Token
↓
缓存权限信息到Redis（24小时）
↓
记录登录日志
↓
返回Token和用户信息
```
#### 2. 请求鉴权流程

```

请求携带Token
↓
JwtAuthenticationFilter拦截
↓
解析Token获取userId、tenantId
↓
设置TenantContext（租户上下文）
↓
设置DataPermissionContext（数据权限上下文）
↓
Spring Security认证
↓
Controller处理请求
↓
PermissionAspect校验权限码
↓
AdminTypeAspect校验管理员类型
↓
MyBatis Plus自动注入tenant_id
↓
DataPermissionInterceptor过滤数据
↓
返回结果
```
#### 3. 数据权限过滤流程

```

查询数据
↓
获取当前用户data_scope
↓
根据data_scope添加SQL条件
├─ 1(全部): 不添加条件
├─ 2(本部门及下级): org_id IN (SELECT org_id FROM sys_org WHERE ancestors LIKE '%orgId%')
├─ 3(本部门): org_id = orgId
├─ 4(仅本人): user_id = userId
└─ 5(自定义): org_id IN (SELECT org_id FROM sys_role_org WHERE role_id IN ...)
↓
执行查询
```
---

## 🔐 权限体系

### 1. RBAC模型

```

用户 (sys_user)
↓ 多对多
角色 (sys_role)
↓ 多对多
权限 (sys_permission)
```
**关联表：**
- `sys_user_role`：用户-角色关联
- `sys_role_permission`：角色-权限关联

### 2. 三权分立

| 管理员类型 | admin_type | 职责 | 可操作模块 |
|-----------|------------|------|-----------|
| 系统管理员 | 1 | 系统运维、用户管理 | 租户、用户、组织 |
| 安全保密员 | 2 | 权限配置、角色管理 | 角色、权限 |
| 安全审计员 | 3 | 审计监督、日志查看 | 登录日志、操作日志 |
| 普通用户 | 0 | 业务操作 | 无管理权限 |

**互斥规则：**
- 一个角色只能有一种admin_type
- 不同admin_type的角色不能互相操作对方的管理模块

### 3. 数据权限范围

| data_scope | 说明 | SQL过滤条件 |
|------------|------|-------------|
| 1 | 全部数据 | 无过滤 |
| 2 | 本部门及下级 | `org_id IN (SELECT org_id FROM sys_org WHERE ancestors LIKE '%orgId%')` |
| 3 | 本部门 | `org_id = orgId` |
| 4 | 仅本人 | `user_id = userId` |
| 5 | 自定义 | `org_id IN (SELECT org_id FROM sys_role_org WHERE role_id IN ...)` |

### 4. 权限码规范

格式：`system:module:action`

| 模块 | 权限码示例 | 说明 |
|------|-----------|------|
| 租户管理 | system:tenant:list<br>system:tenant:add<br>system:tenant:edit<br>system:tenant:remove | 租户CRUD |
| 用户管理 | system:user:list<br>system:user:add<br>system:user:edit<br>system:user:remove | 用户CRUD |
| 角色管理 | system:role:list<br>system:role:add<br>system:role:edit<br>system:role:remove | 角色CRUD |
| 权限管理 | system:permission:list<br>system:permission:add<br>system:permission:edit<br>system:permission:remove | 权限CRUD |
| 组织管理 | system:org:list<br>system:org:add<br>system:org:edit<br>system:org:remove | 组织CRUD |

---

## 📡 API接口文档

### 基础信息

- **Base URL**: `http://localhost:8080/api`
- **认证方式**: Header中携带 `Authorization: Bearer {token}`
- **返回格式**: 
```
json
{
"code": 200,
"msg": "操作成功",
"data": {}
}
```
### 状态码

| code | 说明 |
|------|------|
| 200 | 成功 |
| 400 | 参数错误 |
| 401 | 未登录或Token过期 |
| 403 | 无权访问 |
| 404 | 资源不存在 |
| 500 | 服务器错误 |

---

### 1. 认证授权模块

#### 1.1 用户登录

**接口**: `POST /api/auth/login`

**请求体**:
```
json
{
"username": "admin",
"password": "123456",
"tenantId": 1
}
```
**响应**:
```
json
{
"code": 200,
"msg": "操作成功",
"data": {
"token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
"refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
"expireTime": "2026-05-15 12:00:00",
"userInfo": {
"userId": 1,
"username": "admin",
"orgId": 100,
"status": 0
},
"roles": ["system_admin"],
"permissions": ["system:user:list", "system:user:add"]
}
}
```
#### 1.2 获取当前用户信息

**接口**: `GET /api/auth/getInfo`

**Header**: `Authorization: Bearer {token}`

**响应**:
```
json
{
"code": 200,
"msg": "操作成功",
"data": {
"user": {...},
"roles": [...],
"permissions": [...],
"dataScope": 2,
"adminType": 1
}
}
```
#### 1.3 刷新Token

**接口**: `POST /api/auth/refreshToken`

**Header**: `Authorization: Bearer {refreshToken}`

**响应**:
```
json
{
"code": 200,
"msg": "操作成功",
"data": {
"token": "新token",
"refreshToken": "新refreshToken"
}
}
```
#### 1.4 退出登录

**接口**: `POST /api/auth/logout`

**Header**: `Authorization: Bearer {token}`

---

### 2. 租户管理模块

**权限要求**: 系统管理员 (admin_type=1)

#### 2.1 租户列表

**接口**: `GET /api/tenant/list`

**参数**:
- tenantName: 租户名称（可选，模糊查询）
- status: 状态（可选）
- pageNum: 页码，默认1
- pageSize: 每页条数，默认10

**响应**:
```
json
{
"code": 200,
"msg": "操作成功",
"data": {
"total": 100,
"rows": [...]
}
}
```
#### 2.2 新增租户

**接口**: `POST /api/tenant/add`

**请求体**:
```
json
{
"tenantName": "企业A",
"expireTime": "2026-12-31T00:00:00",
"accountCount": 50,
"quotaCpu": 80,
"quotaMemory": 8192,
"quotaStorage": 1000
}
```
#### 2.3 编辑租户

**接口**: `POST /api/tenant/edit`

#### 2.4 修改租户状态

**接口**: `POST /api/tenant/changeStatus`

**请求体**:
```
json
{
"tenantId": 1,
"status": 1
}
```
#### 2.5 删除租户

**接口**: `POST /api/tenant/remove`

**参数**: tenantId

---

### 3. 用户管理模块

**权限要求**: 系统管理员 (admin_type=1)

#### 3.1 用户列表

**接口**: `GET /api/user/list`

**参数**:
- username: 用户名（可选，模糊查询）
- orgId: 组织ID（可选）
- status: 状态（可选）
- pageNum: 页码
- pageSize: 每页条数

#### 3.2 新增用户

**接口**: `POST /api/user/add`

**请求体**:
```
json
{
"username": "lisi",
"password": "123456",
"orgId": 100,
"roleIds": [1, 2],
"status": 0
}
```
**说明**: 
- 会自动校验租户用户配额（account_count）
- 密码会自动BCrypt加密
- 自动创建用户-角色关联

#### 3.3 编辑用户

**接口**: `POST /api/user/edit`

#### 3.4 重置密码

**接口**: `POST /api/user/resetPwd`

**参数**:
- userId: 用户ID
- password: 新密码

#### 3.5 删除用户

**接口**: `POST /api/user/remove`

**参数**: userId

**说明**: 会自动清理sys_user_role关联数据

---

### 4. 角色管理模块

**权限要求**: 安全保密员 (admin_type=2)

#### 4.1 角色列表

**接口**: `GET /api/role/list`

#### 4.2 新增角色

**接口**: `POST /api/role/add`

**请求体**:
```
json
{
"roleName": "普通用户",
"roleKey": "normal_user",
"dataScope": 4,
"adminType": 0,
"roleSort": 1
}
```
#### 4.3 编辑角色

**接口**: `POST /api/role/edit`

#### 4.4 分配权限

**接口**: `POST /api/role/assignPerm`

**参数**:
- roleId: 角色ID
- permissionIds: 权限ID列表 [1, 2, 3]

**说明**: 
- 会先删除旧的角色-权限关联
- 自动清除拥有该角色的所有用户的Redis缓存

#### 4.5 删除角色

**接口**: `POST /api/role/remove`

**参数**: roleId

---

### 5. 权限管理模块

**权限要求**: 安全保密员 (admin_type=2)

#### 5.1 权限树

**接口**: `GET /api/permission/tree`

**响应**: 树形结构
```
json
[
{
"permissionId": 1,
"permissionName": "系统管理",
"permissionCode": "system",
"type": "M",
"children": [
{
"permissionId": 2,
"permissionName": "用户管理",
"permissionCode": "system:user",
"type": "M",
"children": [...]
}
]
}
]
```
#### 5.2 新增权限

**接口**: `POST /api/permission/add`

**请求体**:
```
json
{
"permissionName": "用户列表",
"permissionCode": "system:user:list",
"type": "A",
"component": "/system/user/list",
"parentId": 2
}
```
#### 5.3 编辑权限

**接口**: `POST /api/permission/edit`

#### 5.4 删除权限

**接口**: `POST /api/permission/remove`

**参数**: permissionId

---

### 6. 组织管理模块

**权限要求**: 系统管理员 (admin_type=1)

#### 6.1 组织树

**接口**: `GET /api/org/tree`

**响应**: 树形结构
```
json
[
{
"orgId": 100,
"orgName": "总公司",
"parentId": 0,
"ancestors": "0",
"children": [
{
"orgId": 101,
"orgName": "技术部",
"parentId": 100,
"ancestors": "0,100",
"children": [...]
}
]
}
]
```
#### 6.2 新增组织

**接口**: `POST /api/org/add`

#### 6.3 编辑组织

**接口**: `POST /api/org/edit`

#### 6.4 删除组织

**接口**: `POST /api/org/remove`

**参数**: orgId

---

### 7. 审计日志模块

**权限要求**: 安全审计员 (admin_type=3)

#### 7.1 登录日志列表

**接口**: `GET /api/log/login/list`

**参数**:
- pageNum: 页码
- pageSize: 每页条数

**响应**:
```
json
{
"code": 200,
"msg": "操作成功",
"data": {
"total": 1000,
"rows": [
{
"id": 1,
"tenantId": 1,
"userId": 1,
"username": "admin",
"ipaddr": "192.168.1.100",
"status": 0,
"msg": "登录成功",
"loginTime": "2026-05-14T10:30:00"
}
]
}
}
```
#### 7.2 导出登录日志

**接口**: `GET /api/log/login/export`

**响应**: Excel文件下载

#### 7.3 操作日志列表

**接口**: `GET /api/log/oper/list`

**参数**:
- pageNum: 页码
- pageSize: 每页条数

#### 7.4 操作日志详情

**接口**: `GET /api/log/oper/detail`

**参数**: id

#### 7.5 导出操作日志

**接口**: `GET /api/log/oper/export`

**响应**: Excel文件下载

---

## 🔧 核心组件说明

### 1. 注解

#### @PreAuthorize
- **作用**: 接口权限校验
- **参数**: 权限码字符串
- **示例**: `@PreAuthorize("system:user:list")`

#### @RequireAdminType
- **作用**: 三权分立校验
- **参数**: 管理员类型（1-系统管理员，2-安全保密员，3-安全审计员）
- **示例**: `@RequireAdminType(1)`

#### @OperLog
- **作用**: 操作日志记录
- **参数**: 
  - value: 操作描述
  - operType: 操作类型（新增、修改、删除、导出）
- **示例**: `@OperLog(value = "新增用户", operType = "新增")`

### 2. AOP切面

#### PermissionAspect
- **功能**: 校验用户是否拥有指定权限码
- **触发**: @PreAuthorize注解
- **逻辑**: 
  1. 从Redis或数据库查询用户权限
  2. 判断是否包含所需权限码
  3. 无权限返回403

#### AdminTypeAspect
- **功能**: 校验用户角色是否为指定管理员类型
- **触发**: @RequireAdminType注解
- **逻辑**:
  1. 查询用户所有角色
  2. 判断是否有角色的admin_type匹配
  3. 不匹配返回403

#### OperLogAspect
- **功能**: 自动记录操作日志
- **触发**: @OperLog注解
- **记录内容**:
  - 操作人ID、用户名
  - IP地址
  - 操作类型、操作内容
  - trace_id（链路追踪）
  - 租户ID
  - 操作时间

### 3. 拦截器

#### JwtAuthenticationFilter
- **功能**: JWT Token解析和上下文设置
- **执行时机**: 请求进入Controller之前
- **处理流程**:
  1. 从Header提取Token
  2. 解析Token获取userId、tenantId、username
  3. 设置TenantContext（租户上下文）
  4. 设置DataPermissionContext（数据权限上下文）
  5. 设置Spring Security认证信息

#### TenantLineInnerInterceptor
- **功能**: 自动注入tenant_id到SQL
- **生效范围**: 所有MyBatis Plus查询
- **示例**:
  ```
sql
-- 原始SQL
SELECT * FROM sys_user

-- 自动注入后
SELECT * FROM sys_user WHERE tenant_id = 1
  ```
#### DataPermissionInterceptor
- **功能**: 根据data_scope过滤数据
- **生效范围**: 需要数据权限控制的查询
- **过滤规则**: 见"数据权限范围"章节

### 4. 工具类

#### JwtUtil
- **功能**: JWT Token生成和解析
- **方法**:
  - `generateToken(userId, tenantId, username)`: 生成访问Token（24小时有效）
  - `generateRefreshToken(userId, tenantId, username)`: 生成刷新Token（7天有效）
  - `parseToken(token)`: 解析Token获取Claims

#### RedisCache
- **功能**: Redis缓存操作
- **方法**:
  - `set(key, value, timeout, unit)`: 设置缓存
  - `get(key)`: 获取缓存
  - `delete(key)`: 删除缓存

#### TreeUtil
- **功能**: 树形结构转换
- **方法**: `buildTree(nodes)`: 将扁平列表转换为树形结构
- **要求**: 节点需实现TreeNode接口

#### ExcelExportUtil
- **功能**: Excel导出
- **方法**: `exportToExcel(data, headers, fields)`: 导出数据为Excel字节数组

---

## 📊 数据库设计

### 核心表关系

```

sys_tenant (租户)
↓ 1:N
sys_user (用户) ──N:M── sys_role (角色) ──N:M── sys_permission (权限)
↓ N:1
sys_org (组织)

sys_role ──N:M── sys_org (数据权限)

sys_login_log (登录日志)
sys_oper_log (操作日志)
```
### 表结构概览

| 表名 | 说明 | 关键字段 |
|------|------|---------|
| sys_tenant | 租户表 | tenant_id, tenant_name, status, account_count, quota_* |
| sys_user | 用户表 | user_id, tenant_id, username, password, org_id, status |
| sys_role | 角色表 | role_id, tenant_id, role_name, data_scope, admin_type |
| sys_permission | 权限表 | permission_id, tenant_id, permission_code, type |
| sys_org | 组织表 | org_id, tenant_id, parent_id, ancestors, org_name |
| sys_user_role | 用户角色关联 | id, tenant_id, user_id, role_id |
| sys_role_permission | 角色权限关联 | id, tenant_id, role_id, permission_id |
| sys_role_org | 角色组织关联 | id, tenant_id, role_id, org_id |
| sys_login_log | 登录日志 | id, tenant_id, user_id, username, ipaddr, status, login_time |
| sys_oper_log | 操作日志 | id, tenant_id, user_id, username, oper_type, oper_content, oper_time |

---

## 🔍 常见问题

### 1. 如何初始化测试数据？

建议按以下顺序插入数据：

```
sql
-- 1. 创建租户
INSERT INTO sys_tenant (tenant_id, tenant_name, status, account_count)
VALUES (1, '测试租户', 0, 100);

-- 2. 创建组织
INSERT INTO sys_org (org_id, tenant_id, parent_id, ancestors, org_name)
VALUES (100, 1, 0, '0', '总公司');

-- 3. 创建角色
INSERT INTO sys_role (role_id, tenant_id, role_name, role_key, data_scope, admin_type)
VALUES (1, 1, '系统管理员', 'system_admin', 1, 1);

-- 4. 创建用户（密码：123456，BCrypt加密）
INSERT INTO sys_user (user_id, tenant_id, username, password, org_id, status)
VALUES (1, 1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 100, 0);

-- 5. 关联用户角色
INSERT INTO sys_user_role (id, tenant_id, user_id, role_id)
VALUES (1, 1, 1, 1);
```
### 2. 如何调试权限问题？

1. **检查Token是否有效**: 访问 `/api/auth/getInfo` 查看当前用户信息
2. **检查权限码**: 确认用户拥有的权限码与接口要求的权限码一致
3. **检查admin_type**: 确认用户角色的admin_type是否符合接口要求
4. **查看日志**: 检查控制台输出的SQL和AOP日志

### 3. 如何关闭数据权限过滤？

在Service方法上添加注解（需自行实现）：
```
java
@DataPermission(enable = false)
public List<SysUser> listAll() {
return userService.list();
}
```
### 4. Redis缓存何时更新？

- **登录时**: 写入缓存（24小时有效期）
- **登出时**: 删除缓存
- **角色分配权限时**: 自动清除相关用户缓存
- **手动清除**: 调用 `redisCache.delete("user:permissions:" + userId)`

### 5. 如何实现跨租户查询？

默认情况下所有查询都会自动注入tenant_id。如需跨租户查询（如平台超级管理员），需要：

1. 临时切换租户上下文：
```
java
TenantContext.setTenantId(0L); // 设置为平台租户
// 执行查询
TenantContext.clear();
```
2. 或在Mapper方法上使用自定义SQL，绕过MyBatis Plus插件

---

## 📝 开发规范

### 1. Controller层

```
java
@RestController
@RequestMapping("/api/module")
@RequiredArgsConstructor
public class ModuleController {

    private final ModuleService moduleService;
    
    @GetMapping("/list")
    @PreAuthorize(PermissionConstant.Module.LIST)
    public Result<PageResult<Module>> list(...) {
        // 业务逻辑
        return Result.success(data);
    }
    
    @PostMapping("/add")
    @OperLog(value = "新增模块", operType = "新增")
    @PreAuthorize(PermissionConstant.Module.ADD)
    @RequireAdminType(AdminTypeEnum.SYSTEM_ADMIN.getCode())
    public Result<Void> add(@RequestBody Module module) {
        moduleService.save(module);
        return Result.success();
    }
}
```
### 2. Service层

```
java
@Service
@RequiredArgsConstructor
public class ModuleServiceImpl extends ServiceImpl<ModuleMapper, Module>
implements ModuleService {

    // 复杂业务逻辑在此实现
}
```
### 3. 权限码定义

在 `PermissionConstant.java` 中添加：

```
java
public static class Module {
public static final String LIST = "system:module:list";
public static final String ADD = "system:module:add";
public static final String EDIT = "system:module:edit";
public static final String REMOVE = "system:module:remove";
}
```
---

## 🚦 部署指南

### 1. 生产环境配置

修改 `application.properties`：

```
properties
# 修改JWT密钥
jwt.secret=YourStrongSecretKeyHere

# 配置Redis集群（如果使用）
spring.data.redis.cluster.nodes=host1:6379,host2:6379

# 关闭SQL日志
mybatis-plus.configuration.log-impl=org.apache.ibatis.logging.nologging.NoLoggingImpl

# 配置连接池
spring.datasource.hikari.maximum-pool-size=20
spring.datasource.hikari.minimum-idle=5
```
### 2. Docker部署

```
dockerfile
FROM openjdk:21-jdk-slim
WORKDIR /app
COPY target/auth_data_01-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```
### 3. 健康检查

访问接口：`GET /actuator/health`（需添加spring-boot-starter-actuator依赖）

---

## 📞 技术支持

- **项目路径**: `D:\Project\Backend_project\auth_data_01`
- **数据库**: PostgreSQL - `Authority_Data_Core_20260514_SH`
- **端口**: 8080
- **Swagger**: http://localhost:8080/swagger-ui.html

---

## 📄 许可证

Apache License 2.0

---

**最后更新时间**: 2026-05-14  
**版本**: V1.0
```


已将完整的使用说明手册保存为 `README.md` 文件，包含：

✅ 项目概述和核心特性  
✅ 技术栈说明  
✅ 快速开始指南  
✅ 系统架构图和流程说明  
✅ 权限体系详解（RBAC、三权分立、数据权限）  
✅ 完整的API接口文档（32个接口）  
✅ 核心组件说明（注解、AOP、拦截器、工具类）  
✅ 数据库设计  
✅ 常见问题解答  
✅ 开发规范  
✅ 部署指南