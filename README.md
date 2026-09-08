# 酒店管理系统

基于 Spring Boot 3、Spring Security、MyBatis、Redis 和 Vue 3 的单体酒店业务管理平台。

## 功能范围

- 房型、房间和房态管理
- 订单创建、确认、取消、入住和退房
- 入住登记、房间分配和住客档案
- 库存台账、入库、出库和低库存预警
- POS 消费及订单额外费用
- 清洁任务分配、执行和房态联动
- 营收趋势、房态统计和经营分析
- 用户、角色、部门、岗位、菜单和按钮权限
- 字典、参数、通知、操作日志和登录日志

## 项目结构

```text
hotel-admin       Web 服务入口
hotel-common      通用注解、工具和基础对象
hotel-framework   Web、安全、数据源和基础设施配置
hotel-system      用户、角色、菜单和系统管理
hotel-quartz      定时任务支持
hotel-generator   代码生成支持
hotel-business    酒店业务模块
hotel-ui          Vue 3 管理后台
```

## 本地运行

### 后端

使用 Java 17，在 IntelliJ IDEA 中加载根目录 `pom.xml`，启动 `hotel-admin` 模块中的 `com.hotel.HotelManagementApplication`。

环境变量示例：

```text
MYSQL_DATABASE=hotel_management
MYSQL_USERNAME=root
MYSQL_PASSWORD=1234qwer
REDIS_HOST=localhost
REDIS_PORT=6379
REDIS_PASSWORD=1234qwer
```

后端默认地址：`http://localhost:8080`

### 前端

进入 `hotel-ui` 目录执行：

```bash
npm install
npm run dev -- --host 127.0.0.1 --port 5173
```

前端地址：`http://127.0.0.1:5173`

默认账号：`admin`  
默认密码：`admin123`

## 数据库

初始化脚本位于 `sql` 目录。运行前请确认 MySQL 8 和 Redis 7 已启动，并根据本机环境设置连接参数。

## 许可证

项目中的第三方组件保留其原始许可证和版权声明。
