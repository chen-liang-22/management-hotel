# 酒店管理系统整合设计

## 目标

以 酒店管理系统管理后台 `springboot3` 分支作为唯一单体运行底座，保留其用户、部门、岗位、角色、菜单、按钮权限、数据权限、日志、字典、代码生成和监控能力；将 `Hotel-Management` 的民宿业务完整迁入，形成一个名称为“酒店管理系统”的可运行项目。

## 范围

- 管理后台：仪表盘、房型、房间、房态、订单、入住、退房、POS、库存、清洁、宾客、经营统计、系统配置、操作日志。
- 系统权限：平台原生用户/部门/岗位/角色/菜单/按钮权限和数据权限；酒店业务接口必须使用 `@PreAuthorize` 权限码保护。
- 宾客端：保留第二项目的 guest-web 页面与 API，统一接入 平台登录和订单接口。
- 微信小程序：保留第二项目的 miniprogram 源码，统一 API 前缀和登录协议；本地验证以管理后台和宾客 Web 为主。
- 支付：迁移支付记录、保证金、额外消费、退款业务；不接真实微信/支付宝网关，避免把演示项目误认为生产支付系统。
- 部署：后端一个 `hotel-admin` 进程，前端一个 Vite dev/build 入口，数据库使用现有 Docker MySQL 8，缓存使用现有 Redis 7。

## 架构

### 后端

新增 `hotel-business` Maven 模块，包名为 `com.hotel.homestay`，由 `hotel-admin` 依赖并自动扫描。模块内部按 `domain / mapper / service / controller / validation` 分层，采用 平台原生 MyBatis、PageHelper、统一响应和异常体系，不继续引入第二项目的 MyBatis-Plus 基类，降低 ORM 冲突。

业务表统一使用 `yueju_` 前缀，避免和 系统的 `sys_` 表耦合。基础表包括 `room_type`、`room`、`booking_order`、`payment_record`、`inventory_item`、`inventory_record`、`pos_record`、`cleaning_task`、`guest_profile`。员工直接复用 平台 `sys_user`，员工角色复用 `sys_role`，宾客使用独立业务表并通过业务用户类型隔离。

### 权限

为每个业务模块定义菜单和按钮权限码，例如 `homestay:room:list`、`homestay:room:add`、`homestay:order:checkout`、`homestay:inventory:stockIn`。初始化脚本把权限挂到“经营者、前台、房务、财务”角色；接口、前端按钮和菜单同时受权限码控制。订单和支付等涉及金额的动作额外校验状态流转和操作人身份。

### 前端

以 酒店管理系统管理后台 的布局、动态路由、权限指令和请求封装为标准。新增 `src/views/homestay`、`src/api/homestay`、`src/router/modules` 对应业务页面，沿用 Element Plus 和 系统的分页、字典、权限指令。guest-web 单独保留为 `guest-web` 目录，通过同一个后端 `/api` 前缀访问。

## 数据流和错误处理

1. 登录由 Hotel 验证码、JWT/Redis 会话完成；后台用户从 `sys_user` 获取权限集合。
2. 业务接口先执行权限注解，再进入服务层状态校验和数据库事务。
3. 业务异常统一转换为 平台 `AjaxResult`，参数使用 Jakarta Validation，金额使用 `BigDecimal`。
4. 订单、支付、库存、入住/退房操作写入 平台操作日志和业务审计字段。
5. 数据库初始化脚本可重复执行，业务表使用唯一索引、逻辑删除和必要外键/索引。

## 验收标准

- `mvn clean package -DskipTests` 成功，`hotel-admin` 可启动。
- 前端 `npm run build:prod` 成功。
- `admin / admin123` 可登录，验证码正常，能访问系统管理和酒店管理菜单。
- 新建角色后只授予房务权限，调用订单结账接口返回 403，调用清洁任务接口成功。
- 房型、房间、订单创建/确认/入住/退房、库存入库/出库、POS 消费、清洁任务完成流程可通过 API 和后台页面完成。
- guest-web 可登录、查看房型、创建订单、查看订单。
- 关键接口和权限场景有自动化测试；无法自动化的微信小程序只做静态构建和 API 协议校验。
