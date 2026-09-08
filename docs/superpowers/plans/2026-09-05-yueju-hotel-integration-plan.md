# 酒店管理系统整合实施计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 在 酒店管理系统管理后台 Spring Boot 3 + Vue3 单体项目中完整接入 Hotel-Management 的民宿业务，并验证权限和核心业务流程。

**Architecture:** 新增独立 `hotel-business` 后端模块，使用 系统的 MyBatis、统一响应、权限注解和日志体系；前端以 酒店管理系统管理后台 为唯一后台入口，迁入民宿页面并保留 guest-web/miniprogram 客户端目录。

**Tech Stack:** Java 17, Spring Boot 3.5, MyBatis, PageHelper, Spring Security/JWT/Redis, MySQL 8, Vue 3, Vite, Pinia, Element Plus, ECharts。

## Global Constraints

- 项目名称：酒店管理系统。
- 项目目录：`D:\IdeaProjects\Yueju-Homestay-Management`。
- 后端保持单体 `hotel-admin` 进程；不引入微服务注册中心。
- 不把明文密码、JWT 密钥、数据库密码或支付私钥提交到仓库。
- 业务接口必须有 `@PreAuthorize` 权限码；前端按钮必须有权限指令或权限判断。
- 金额字段统一 `BigDecimal`，订单/支付/库存更新必须事务化。
- 每个新增服务方法先写测试，再实现。

---

### Task 1: 建立整合模块和数据库基线

**Files:**
- Modify: `pom.xml`
- Modify: `hotel-admin/pom.xml`
- Create: `hotel-business/pom.xml`
- Create: `hotel-business/src/main/resources/mapper/homestay/*.xml`
- Create: `sql/yueju_homestay.sql`
- Create: `hotel-admin/src/main/resources/application-yueju.yml`

- [ ] **Step 1: 添加 Maven 模块并让空模块可编译**
- [ ] **Step 2: 从第二项目 SQL 提取业务表，改名为 `yueju_` 前缀并补唯一索引、逻辑删除字段和审计字段**
- [ ] **Step 3: 添加菜单、权限码、经营者/前台/房务/财务角色初始化数据**
- [ ] **Step 4: 配置 `application-yueju.yml`，所有密钥通过环境变量读取**
- [ ] **Step 5: 运行 `mvn -pl hotel-admin -am -DskipTests package`，确认模块可打包**

### Task 2: 迁移房间和房态业务

**Files:**
- Create: `hotel-business/src/main/java/com/hotel/homestay/room/domain/*.java`
- Create: `hotel-business/src/main/java/com/hotel/homestay/room/mapper/*.java`
- Create: `hotel-business/src/main/java/com/hotel/homestay/room/service/*.java`
- Create: `hotel-business/src/main/java/com/hotel/homestay/room/controller/*.java`
- Create: `hotel-ui/src/views/homestay/room/*.vue`
- Create: `hotel-ui/src/api/homestay/room.js`

- [ ] **Step 1: 为房型查询、创建、修改、删除写服务测试**
- [ ] **Step 2: 实现房型和房间 Mapper、Service、Controller**
- [ ] **Step 3: 为房型和房间接口加入 `homestay:room:*` 权限注解**
- [ ] **Step 4: 实现房态统计、状态变更和清洁状态变更**
- [ ] **Step 5: 迁入后台页面并绑定 Hotel 分页、字典和按钮权限**
- [ ] **Step 6: 运行房间模块测试和前端构建**

### Task 3: 迁移订单、入住和退房

**Files:**
- Create: `hotel-business/src/main/java/com/hotel/homestay/order/domain/*.java`
- Create: `hotel-business/src/main/java/com/hotel/homestay/order/mapper/*.java`
- Create: `hotel-business/src/main/java/com/hotel/homestay/order/service/*.java`
- Create: `hotel-business/src/main/java/com/hotel/homestay/order/controller/*.java`
- Create: `hotel-ui/src/views/homestay/order/*.vue`
- Create: `hotel-ui/src/api/homestay/order.js`

- [ ] **Step 1: 写订单状态流转测试：pending -> confirmed -> checked_in -> checked_out，非法状态返回业务异常**
- [ ] **Step 2: 实现可用房间查询、价格/押金计算和订单创建事务**
- [ ] **Step 3: 实现确认、取消、入住、退房接口，并校验权限和状态**
- [ ] **Step 4: 为金额动作增加操作日志和重复提交防护**
- [ ] **Step 5: 迁入订单、入住、退房页面**
- [ ] **Step 6: 运行订单集成测试并验证 403 权限响应**

### Task 4: 迁移库存和 POS

**Files:**
- Create: `hotel-business/src/main/java/com/hotel/homestay/inventory/**`
- Create: `hotel-business/src/main/java/com/hotel/homestay/pos/**`
- Create: `hotel-ui/src/views/homestay/inventory/*.vue`
- Create: `hotel-ui/src/views/homestay/pos/*.vue`
- Create: `hotel-ui/src/api/homestay/inventory.js`
- Create: `hotel-ui/src/api/homestay/pos.js`

- [ ] **Step 1: 写入库、出库、低库存和 POS 扣减测试**
- [ ] **Step 2: 实现库存变动事务、库存不足校验和变动记录**
- [ ] **Step 3: 实现 POS 消费与订单额外费用联动**
- [ ] **Step 4: 加入 `homestay:inventory:*` 和 `homestay:pos:*` 权限注解**
- [ ] **Step 5: 迁入库存和 POS 页面并验证金额展示**

### Task 5: 迁移清洁、宾客、支付记录和统计

**Files:**
- Create: `hotel-business/src/main/java/com/hotel/homestay/cleaning/**`
- Create: `hotel-business/src/main/java/com/hotel/homestay/guest/**`
- Create: `hotel-business/src/main/java/com/hotel/homestay/payment/**`
- Create: `hotel-business/src/main/java/com/hotel/homestay/statistics/**`
- Create: `hotel-ui/src/views/homestay/{cleaning,guest,payment,statistics}/*.vue`

- [ ] **Step 1: 写清洁任务状态和宾客订单隔离测试**
- [ ] **Step 2: 实现清洁任务分配、开始、完成和物资消耗**
- [ ] **Step 3: 实现宾客查询、个人信息、订单列表和支付记录**
- [ ] **Step 4: 实现经营统计接口和 ECharts 页面**
- [ ] **Step 5: 加入全部权限码和操作日志**

### Task 6: 迁入 guest-web 和 miniprogram

**Files:**
- Create: `guest-web/`
- Create: `miniprogram/`
- Modify: `hotel-business/src/main/java/com/hotel/homestay/guest/**`

- [ ] **Step 1: 将第二项目 guest-web 复制到独立目录并统一 `/api` 前缀**
- [ ] **Step 2: 迁入房型查询、房间详情、下单、订单详情、个人中心页面**
- [ ] **Step 3: 迁入 miniprogram 并替换 baseUrl、登录和订单接口**
- [ ] **Step 4: 执行 guest-web `npm run build`，对 miniprogram 做静态 API 协议检查**

### Task 7: 联调、测试和本机部署

**Files:**
- Modify: `hotel-admin/src/main/resources/application.yml`
- Modify: `hotel-ui/.env.development`
- Create: `docker-compose.yueju.yml`
- Create: `docs/yueju-runbook.md`

- [ ] **Step 1: 用现有 Docker MySQL/Redis 初始化 `yueju_homestay` 数据库**
- [ ] **Step 2: 启动后端并执行登录、菜单、角色权限 API 验证**
- [ ] **Step 3: 启动前端并执行后台核心流程验证**
- [ ] **Step 4: 执行 `mvn clean package`、后端测试、`npm run build:prod`**
- [ ] **Step 5: 输出访问地址、测试账号、已知限制和启动命令**
