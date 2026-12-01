# Dreamer 2.0

> 基于 Spring Cloud 微服务架构构建的社区互动平台，围绕内容创作、用户关系与时间信件等场景，提供完整的前后端分离应用实践。

Dreamer 2.0 是 Dreamer 1.0 的架构升级版本。项目采用前后端分离与微服务拆分方式，将用户、认证、内容、消息、信件及后台管理等业务能力拆分为独立服务，并引入 Redis、RabbitMQ、Nacos 和 Sentinel 等基础设施，提升系统的可维护性、服务治理能力与扩展空间。

## 项目特性

- **内容社区**：支持内容发布、热门内容浏览、关注动态、个人内容管理，以及点赞和评论等互动能力。
- **用户体系**：提供用户注册登录、个人资料、关注与粉丝关系、用户主页等功能。
- **未来信件**：支持创建未来信件及信件开启页面，结合文件上传能力完成相关内容管理。
- **消息与通知**：通过独立消息服务承载站内消息相关业务。
- **管理后台**：提供用户管理、内容管理、公告管理、反馈处理和数据统计等管理功能。
- **服务治理**：通过 Nacos 实现服务注册发现与配置管理，结合 Spring Cloud Gateway 统一路由入口，并集成 Sentinel 流量治理能力。
- **缓存与异步处理**：引入 Redis 支撑缓存及相关状态管理，使用 RabbitMQ 支持服务间异步消息处理。

## 技术架构

### 技术栈

| 层级 | 技术 |
| --- | --- |
| 前端 | Vue 3、TypeScript、Vite、Vue Router、Element Plus、Axios |
| 后端 | Java 17、Spring Boot 3.2.5、Spring Cloud 2023.0.1 |
| 微服务治理 | Spring Cloud Alibaba、Nacos、Sentinel、Spring Cloud Gateway |
| 数据访问 | MyBatis-Plus、MySQL |
| 缓存与消息 | Redis、Redisson、RabbitMQ |
| 身份认证 | Sa-Token |
| 对象存储 | 阿里云 OSS |
| 构建工具 | Maven、npm |

### 后端服务划分

后端聚合工程位于 `dreamer-backend/`，由以下模块组成：

| 模块 | 职责 |
| --- | --- |
| `gateway` | 统一 API 网关、请求路由与入口流量治理 |
| `auth-service` | 用户认证相关能力 |
| `user-service` | 用户资料、关注关系及用户相关业务 |
| `post-service` | 内容发布、浏览、点赞与评论 |
| `letter-service` | 未来信件相关业务 |
| `message-service` | 站内消息处理 |
| `admin-service` | 管理后台、公告、反馈及统计能力 |
| `common` | 公共组件、通用实体与跨服务基础能力 |

### 架构示意

```mermaid
flowchart TB
    Client[Web Client<br/>Vue 3] --> Gateway[Spring Cloud Gateway]
    Gateway --> Auth[认证服务]
    Gateway --> User[用户服务]
    Gateway --> Post[内容服务]
    Gateway --> Letter[未来信件服务]
    Gateway --> Message[消息服务]
    Gateway --> Admin[管理服务]

    Auth -.-> Nacos[Nacos 注册与配置中心]
    User -.-> Nacos
    Post -.-> Nacos
    Letter -.-> Nacos
    Message -.-> Nacos
    Admin -.-> Nacos
    Gateway -.-> Sentinel[Sentinel 流量治理]

    User --> Redis[(Redis)]
    Post --> DB[(MySQL)]
    Letter --> MQ[(RabbitMQ)]
    Message --> MQ
    User --> OSS[阿里云 OSS]
```

> 示意图用于展示主要模块及基础设施关系，具体调用链和数据依赖以各服务实现及运行配置为准。

## 项目结构

```text
dreamer2.0/
├── dreamer-backend/
│   ├── common/
│   ├── gateway/
│   ├── auth-service/
│   ├── user-service/
│   ├── post-service/
│   ├── letter-service/
│   ├── message-service/
│   ├── admin-service/
│   └── pom.xml
├── dreamer-frontend/
│   ├── src/
│   │   ├── api/          # 前端 API 封装
│   │   ├── components/   # 通用组件
│   │   ├── page/         # 页面视图
│   │   ├── router/       # 路由配置
│   │   └── utils/        # 通用工具
│   ├── package.json
│   └── vite.config.ts
└── README.md
```

## 环境要求

开始部署前，请准备以下环境：

- JDK 17
- Maven 3.8+
- Node.js 20.19+ 或 22.12+
- npm
- MySQL、Redis、RabbitMQ
- Nacos
- Sentinel（如需使用对应控制台进行流量规则管理）

项目后端通过 Nacos 获取共享配置（包括 `common.yaml`），并使用 Nacos 进行服务注册发现。请先准备基础设施及对应配置，再启动各业务服务。

## 本地开发

### 1. 获取代码

```bash
git clone https://github.com/Ghostarsss/dreamer2.0.git
cd dreamer2.0
```

### 2. 配置后端依赖

启动 MySQL、Redis、RabbitMQ、Nacos 等依赖服务，并在 Nacos 配置中心准备项目所需的共享配置（例如 `common.yaml`）。

请根据实际运行环境检查并配置各服务中的：

- Nacos 地址、认证信息及配置中心参数
- MySQL 数据源、数据库名称及账号
- Redis 与 RabbitMQ 连接信息
- 邮件服务 SMTP 参数
- 阿里云 OSS 访问凭证与存储配置

仓库中的配置文件包含环境相关参数。部署前应将账号、密码、密钥等敏感信息迁移至环境变量或安全配置中心，不要将真实凭证提交到 Git。

### 3. 构建后端

```bash
cd dreamer-backend
mvn clean package -DskipTests
```

构建完成后，根据各模块生成的可执行 JAR 包及其配置启动对应服务。建议按基础设施、注册配置中心、业务服务、网关的顺序启动，并确认服务已成功注册到 Nacos。

### 4. 启动前端

```bash
cd dreamer-frontend
npm install
npm run dev
```

前端开发服务器由 Vite 提供。开发环境下请确认 API 请求能够正确访问后端网关（默认网关端口为 `8081`），并根据实际部署环境调整前端 API 地址。

### 5. 前端构建

```bash
npm run build
```

构建产物默认输出至 `dreamer-frontend/dist/`。项目 Vite 配置中的部署基础路径为 `/new/`，部署静态资源时需与该路径保持一致。

## 网关路由

当前网关配置的主要路由如下：

| 路由前缀 | 目标服务 |
| --- | --- |
| `/register/**`、`/login/**` | auth-service |
| `/users/**`、`/follows/**`、`/vp/**` | user-service |
| `/posts/**`、`/likes/**`、`/comments/**` | post-service |
| `/letters/**` | letter-service |
| `/messages/**` | message-service |
| `/feedbacks/**`、`/admin/**`、`/system/**` | admin-service |

网关默认监听端口：`8081`。

## 说明

- 本项目是用于学习与实践前后端分离、Spring Cloud 微服务拆分及分布式基础设施集成的应用项目。
- README 中的功能与架构说明以当前仓库代码为依据；具体部署参数、数据库初始化方式及第三方服务配置，请以项目实际配置文件为准。
- 生产环境部署前，请务必检查服务间网络连通性、Nacos 配置、数据库初始化、消息队列及对象存储权限，并移除仓库中的敏感凭证。

## License

当前仓库未声明明确的开源许可证。未经作者许可，请勿将项目用于超出合理使用范围的再分发或商业用途。
