# PetMall 宠物商城管理系统

基于 **Spring Boot 3 + Vue 3** 的前后端分离宠物商城系统，包含 **用户商城端** 和 **后台管理端** 两个独立前端工程。

## 技术栈

| 端 | 技术 |
|---|---|
| 后端 | Spring Boot 3.3、MyBatis-Plus 3.5、MySQL 8、JWT 鉴权、BCrypt 密码加密、内嵌 Tomcat（JDK 17） |
| 用户端 | Vue 3 + Vite + Element Plus + Pinia + Vue Router + Axios（端口 5173） |
| 管理端 | Vue 3 + Vite + Element Plus + Pinia + ECharts（端口 5174） |
| 数据库 | MySQL 8（库名 `pet_mall`，13 张表） |

## 目录结构

```
├── pet-mall-server/     # Spring Boot 后端（端口 8081，内嵌 Tomcat）
│   ├── src/main/java/com/petmall/
│   │   ├── common/      # 统一响应、异常、JWT、上下文
│   │   ├── config/      # 拦截器、CORS、静态资源、分页配置
│   │   ├── controller/  # user/ 用户端接口、admin/ 管理端接口
│   │   ├── entity/      # 13 个实体（对应 13 张表）
│   │   ├── mapper/      # MyBatis-Plus Mapper
│   │   └── service/     # 业务逻辑（订单/购物车/优惠券/统计等）
│   ├── src/main/resources/application.yml   # 数据源与端口配置
│   └── uploads/         # 图片上传目录（seed/ 为种子图）
├── pet-mall-web/        # 用户商城前端
├── pet-mall-admin/      # 后台管理前端
├── sql/pet_mall.sql     # 建库建表 + 初始化数据脚本
├── 启动后端.bat          # 一键启动后端
├── 启动用户端.bat        # 一键启动用户端
└── 启动管理端.bat        # 一键启动管理端
```

## 快速开始

### 1. 初始化数据库（仅需一次）

确保 MySQL 已启动（root / 123456，可在 `application.yml` 中修改账号密码）。

**方式 A：Navicat（推荐）**

1. 新建连接：连接 → MySQL，主机 `localhost`、端口 `3306`、用户名 `root`、密码 `123456`，测试连接成功后确定
2. 双击打开连接 → 右键连接名 → 运行SQL文件 → 选择 `sql/pet_mall.sql` → 开始
3. 执行完毕右键连接 → 刷新，出现 `pet_mall` 库（内含 13 张表）即成功

**方式 B：命令行**

```bash
mysql -uroot -p123456 < sql/pet_mall.sql
```

### 2. 启动三个服务

双击运行三个 bat 脚本（或按下方命令手动启动）：

| 服务 | 地址 | 说明 |
|---|---|---|
| 启动后端.bat | http://localhost:8081 | Spring Boot API 服务 |
| 启动用户端.bat | http://localhost:5173 | 用户商城 |
| 启动管理端.bat | http://localhost:5174 | 后台管理 |

> 说明：本机 8080 端口被 NI WebServer 占用，故后端使用 **8081** 端口。
> 后端使用内嵌 Tomcat，无需单独安装 Tomcat；JDK 17 位于 `C:\Program Files\Java\jdk-17`。

### 3. 访问系统

- 用户商城：http://localhost:5173
- 后台管理：http://localhost:5174

**默认账号**（密码 BCrypt 加密存储）：

| 角色 | 账号 | 密码 |
|---|---|---|
| 管理员 | admin | 123456 |
| 测试用户 | test | 123456 |

## 功能清单

### 用户端（5173）

- 注册 / 登录（JWT）、个人资料、头像上传、修改密码
- 首页：轮播图、分类导航、公告、热销推荐、分类楼层
- 商品：分类筛选、关键词搜索、综合/销量/价格排序、详情页
- 购物车：增删改查、单选/全选、库存与下架校验
- 下单：地址快照、优惠券抵扣、备注 → 模拟支付 → 订单状态流转
- 我的订单：状态筛选、支付/取消/确认收货、订单详情
- 收货地址簿：CRUD、默认地址
- 商品收藏、已完成订单商品评价（1-5 星）
- 优惠券：领券中心领取、我的优惠券、下单自动筛选可用券

### 管理端（5174）

- 数据看板：总销售额/今日销售额/订单数/用户数/待发货、近 7/30 天销售趋势折线图、分类销量占比饼图、热销 TOP5
- 商品管理：分页查询、新增/编辑（图片上传）、上架/下架、删除
- 分类管理：CRUD（有商品的分类禁止删除）
- 订单管理：按状态/订单号查询、详情、发货
- 用户管理：查询、禁用/启用（禁用后无法登录）
- 评价管理：查看、删除
- 优惠券管理：CRUD、有效期/库存控制
- 轮播图管理：CRUD、可绑定跳转商品
- 公告管理：CRUD

## 订单状态流转

```
待付款(0) --支付--> 待发货(1) --管理员发货--> 待收货(2) --用户确认--> 已完成(3) --可评价-->
   |
   +--取消--> 已取消(4)（自动回补库存、销量与优惠券）
```

## 手动启动命令（备选）

```bash
# 后端（JDK 17）
cd pet-mall-server
mvn package -DskipTests
java -jar target/pet-mall-server-1.0.0.jar

# 用户端 / 管理端
cd pet-mall-web   && npm install && npm run dev
cd pet-mall-admin && npm install && npm run dev
```

## 常见问题

1. **接口报 401/403**：登录态过期或角色不符，重新登录即可。管理端接口要求管理员角色。
2. **图片 404**：确认后端已启动，图片存放于 `pet-mall-server/uploads/`。
3. **改数据库密码**：编辑 `pet-mall-server/src/main/resources/application.yml` 中 `spring.datasource` 后重新打包。
4. **重置数据**：重新执行 `sql/pet_mall.sql` 即可（会 DROP 重建所有表）。
