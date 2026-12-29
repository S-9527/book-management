# 墨香图书管理系统

一个前后端分离的全栈图书管理系统：**Spring Boot 4 + MyBatis-Plus + PostgreSQL + RabbitMQ** 后端，**Vue 3 + TypeScript + Vite + Element Plus + ECharts** 前端，支持 JWT 登录鉴权、图书 / 分类 / 读者管理、借还书库存联动、RabbitMQ 异步事件通知与数据可视化工作台。

## 功能特性

- **登录鉴权**：JWT（HS256）+ Spring Security，支持 ADMIN / LIBRARIAN / READER 三种角色
- **工作台**：馆藏统计卡片、图书分类分布饼图、热门借阅排行柱状图、最近借阅动态
- **图书管理**：分页列表、按书名 / 作者 / ISBN 搜索、分类筛选、仅看可借、新增 / 编辑 / 删除
- **分类管理**：分类 CRUD，删除前校验分类下是否有图书
- **读者管理**：读者档案 CRUD、借书证号搜索、启用 / 禁用状态、在借数量展示
- **借阅管理**：办理借阅（默认 30 天，最多同时借 5 本，同一本书不可重复借阅）、归还、逾期高亮、条件更新防并发超借
- **消息通知（RabbitMQ）**：借出 / 归还 / 逾期事件发布到 RabbitMQ Topic Exchange，消费者异步落库通知记录；前端支持未读角标、仅看未读、单条与全部已读
- **逾期检查**：定时任务扫描逾期未还记录并发布逾期事件（每条借阅仅通知一次）
- **接口文档**：Swagger UI（`/swagger-ui.html`）

## 技术栈

| 层 | 技术 |
|---|---|
| 后端 | Java 25、Spring Boot 4.2.1、Gradle 9（Kotlin DSL）、MyBatis-Plus 3.5.19、Lombok、Flyway、Spring Security 7、springdoc-openapi 3 |
| 数据库 | PostgreSQL 18 |
| 消息队列 | RabbitMQ 4（Spring AMQP / spring-rabbit，Jackson JSON 消息转换） |
| 前端 | Vue 3.5、TypeScript 6、Vite 8、Pinia、Vue Router 4、Element Plus 2、ECharts 6、Axios |
| 测试 | JUnit 5 + Spring Boot Test + Testcontainers（PostgreSQL + RabbitMQ） |
| 部署 | Docker Compose（PostgreSQL + 后端 + Nginx 前端） |

## 目录结构

```
.
├── backend/                 # Spring Boot 后端（Gradle Kotlin DSL，整洁架构）
│   ├── src/main/java/com/example/library
│   │   ├── domain/          # 领域层：领域模型、领域异常、仓储接口（端口）、领域事件
│   │   ├── application/     # 应用层：命令 / 查询 / 视图 DTO、用例服务、出站端口
│   │   ├── infrastructure/  # 基础设施层：MyBatis-Plus 持久化适配器、RabbitMQ、JWT 与安全配置
│   │   └── interfaces/      # 接口层：REST 控制器、请求 DTO、统一异常处理与响应封装
│   ├── src/main/resources
│   │   ├── db/migration/    # Flyway 迁移脚本（表结构 + 种子数据）
│   │   ├── mapper/          # MyBatis XML（联表分页查询）
│   │   └── application.yml
│   └── src/test/            # Testcontainers 集成测试
├── frontend/                # Vue 3 前端
│   ├── src/api/             # Axios 封装与接口
│   ├── src/stores/          # Pinia 状态
│   ├── src/router/          # 路由与权限守卫
│   ├── src/layouts/         # 主布局
│   └── src/views/           # 登录、工作台、图书、分类、读者、借阅页面
└── docker-compose.yml
```

## 快速开始（本地开发）

### 1. 启动 PostgreSQL 与 RabbitMQ

```bash
docker compose up -d postgres rabbitmq
```

- PostgreSQL：数据库 `library`，账号 / 密码 `library / library`，端口 `5432`。Flyway 会在后端首次启动时自动建表并写入种子数据。
- RabbitMQ：AMQP 端口 `5672`，管理后台 <http://localhost:15672>（账号 / 密码 `library / library`）。

### 2. 启动后端

```bash
cd backend
./gradlew bootRun
```

- 服务地址：<http://localhost:8080>
- 健康检查：<http://localhost:8080/actuator/health>
- 接口文档：<http://localhost:8080/swagger-ui.html>

### 3. 启动前端

```bash
cd frontend
pnpm install
pnpm dev
```

访问 <http://localhost:5173>，开发服务器已将 `/api` 代理到 `http://localhost:8080`。

### 4. 演示账号

| 角色 | 用户名 | 密码 | 权限 |
|---|---|---|---|
| 系统管理员 | `admin` | `admin123` | 全部权限（含删除） |
| 图书管理员 | `librarian` | `librarian123` | 图书 / 分类 / 读者 / 借阅管理，不可删除 |
| 普通读者 | `reader` | `reader123` | 仅可浏览图书列表 |

## 配置项

后端通过环境变量覆盖默认配置（见 `backend/src/main/resources/application.yml`）：

| 环境变量 | 默认值 | 说明 |
|---|---|---|
| `SERVER_PORT` | `8080` | 后端端口 |
| `DB_URL` | `jdbc:postgresql://localhost:5432/library` | 数据库连接 |
| `DB_USERNAME` | `library` | 数据库用户 |
| `DB_PASSWORD` | `library` | 数据库密码 |
| `APP_JWT_SECRET` | 内置演示密钥（Base64，HS256 需 ≥ 32 字节） | **生产环境务必替换** |
| `RABBITMQ_HOST` | `localhost` | RabbitMQ 主机 |
| `RABBITMQ_PORT` | `5672` | RabbitMQ AMQP 端口 |
| `RABBITMQ_USERNAME` | `library` | RabbitMQ 用户名 |
| `RABBITMQ_PASSWORD` | `library` | RabbitMQ 密码 |
| `OVERDUE_CHECK_INTERVAL` | `3600000` | 逾期检查间隔（毫秒） |

## API 概览

所有接口统一返回 `{ "code": 200, "message": "success", "data": ... }`，除登录与文档外需携带 `Authorization: Bearer <token>`。

| 方法 | 路径 | 说明 | 权限 |
|---|---|---|---|
| POST | `/api/auth/login` | 登录获取 JWT | 公开 |
| GET | `/api/auth/me` | 当前登录用户 | 已登录 |
| GET | `/api/books` | 图书分页搜索（`keyword`、`categoryId`、`onlyAvailable`、`page`、`size`） | 已登录 |
| GET | `/api/books/available` | 可借图书列表 | 已登录 |
| POST / PUT | `/api/books`、`/api/books/{id}` | 新增 / 编辑图书 | ADMIN、LIBRARIAN |
| DELETE | `/api/books/{id}` | 删除图书 | ADMIN |
| GET | `/api/categories` | 分类列表（含图书数量） | 已登录 |
| POST / PUT / DELETE | `/api/categories` | 分类增改删 | 增改：ADMIN、LIBRARIAN；删除：ADMIN |
| GET | `/api/readers`、`/api/readers/all` | 读者分页 / 全量 | ADMIN、LIBRARIAN |
| POST / PUT / DELETE | `/api/readers` | 读者增改删 | 增改：ADMIN、LIBRARIAN；删除：ADMIN |
| GET | `/api/borrows` | 借阅记录分页（`keyword`、`status`、`readerId`） | ADMIN、LIBRARIAN |
| POST | `/api/borrows` | 办理借阅 | ADMIN、LIBRARIAN |
| POST | `/api/borrows/{id}/return` | 归还图书 | ADMIN、LIBRARIAN |
| GET | `/api/dashboard/stats` | 工作台统计 | ADMIN、LIBRARIAN |
| GET | `/api/notifications` | 通知分页（`onlyUnread`、`page`、`size`） | ADMIN、LIBRARIAN |
| GET | `/api/notifications/unread-count` | 未读通知数量 | ADMIN、LIBRARIAN |
| POST | `/api/notifications/{id}/read` | 标记单条通知已读 | ADMIN、LIBRARIAN |
| POST | `/api/notifications/read-all` | 全部标记已读 | ADMIN、LIBRARIAN |

## 测试

```bash
cd backend
./gradlew test
```

集成测试通过 Testcontainers 启动临时 PostgreSQL 18 与 RabbitMQ 容器，覆盖登录、鉴权、图书 / 分类 / 读者、借还书库存联动、统计接口、参数校验，以及借还书事件经 RabbitMQ 生成通知、已读操作的完整链路。

## 后端整洁架构

后端遵循整洁架构（Clean Architecture）与依赖倒置原则，依赖方向始终由外向内：

```
interfaces (REST 控制器 / 请求 DTO / 异常处理)
    ↓
application (用例服务 / 命令查询视图 DTO / 出站端口 / 读侧查询端口)
    ↓
domain (领域模型 / 领域异常 / 聚合仓储接口 / 领域事实事件)
    ↑
infrastructure (MyBatis-Plus 写侧仓储与读侧查询适配器 / RabbitMQ 适配器 / JWT 与安全配置)
```

- **domain**：封装良好的领域模型（私有 setter + 工厂方法 + 业务行为，如 `Book.create/borrowOne/returnOne`、`BorrowRecord.create/markReturned/overdueDays`）、领域异常、聚合仓储接口（仅 `findById` / `findByIsbn` / `findByIdForUpdate` / `save` / `deleteById` 等持久化语义）与纯事实领域事件（`BookBorrowed`、`BookReturned`、`BookOverdue`），不依赖任何框架或外层包。
- **application**：用例编排（`AuthApplicationService`、`BookApplicationService`、`BorrowApplicationService` 等）、命令 / 查询 / 视图 DTO、出站端口（`TokenIssuer`、`PasswordVerifier`、`EventPublisher`）、读侧查询端口（`BookQueryPort` 等）以及通知文案组装器 `NotificationMessageFactory`。并发借还通过 `findByIdForUpdate` 悲观锁 + `Book.borrowOne()` 保证库存不变量。
- **infrastructure**：写侧实现领域仓储（`*RepositoryAdapter`），读侧实现 CQRS 查询端口（`persistence/query/*QueryAdapter`），将分页搜索、统计聚合与视图组装隔离在基础设施层；实现 `EventPublisher`（RabbitMQ）与 `TokenIssuer` / `PasswordVerifier`（Spring Security JWT），以及持久化、安全、OpenAPI、定时任务配置。
- **interfaces**：REST 控制器、请求校验 DTO、`ApiResponse` 统一响应与 `GlobalExceptionHandler`。

## RabbitMQ 消息设计

- **Exchange**：`library.events`（Topic，持久化）
- **Queue**：`library.notifications`（持久化）
- **Binding**：`borrow.#`
- **Routing Key**：`borrow.created`（借出）、`borrow.returned`（归还）、`borrow.overdue`（逾期）
- **消息体**：`LibraryEvent { type, title, content, refId, occurredAt }`，使用 Jackson JSON 序列化
- **消费端**：`NotificationConsumer` 监听 `library.notifications`，将事件写入 `notifications` 表；逾期提醒通过 `overdue_notified` 标记去重，每条逾期借阅只通知一次

## Docker Compose 一键部署

```bash
docker compose up -d --build
```

- 前端：<http://localhost>
- 后端：<http://localhost:8080>
- 生产部署请通过环境变量 `APP_JWT_SECRET` 提供自定义密钥，并修改数据库密码。

## 许可证

MIT
