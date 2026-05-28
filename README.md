# CosmosWorks

> AI Agent 团队协作平台 - 让多个 AI Agent 组成团队，协作完成复杂任务

CosmosWorks 是一个全栈 AI Agent 团队协作平台，支持创建自定义 AI Agent、组建团队、下发任务，并通过串行/并行/自由讨论等模式实现多 Agent 自动协作。前端采用赛博朋克风格设计，后端基于 Spring Boot + LangChain4j 构建。

## 功能特性

- **Agent 管理** - 创建、编辑自定义 AI Agent，配置系统提示词、绑定模型与工具
- **团队管理** - 组建 Agent 工作团队，配置协作顺序与角色分工
- **任务执行** - 下发任务并实时监控多 Agent 协作过程，支持 WebSocket 实时推送
- **知识库 (RAG)** - 上传文档构建知识库，支持向量检索增强生成
- **模型配置** - 灵活接入多种 LLM（DeepSeek、OpenAI 等），按需切换
- **权限管理** - 基于 RBAC 的细粒度权限控制（菜单、按钮、API 级别）
- **插件系统** - 可扩展的 Agent 工具/插件注册机制

## 技术栈

### 后端

| 技术 | 版本 | 用途 |
|------|------|------|
| Spring Boot | 3.2.0 | 应用框架 |
| Spring Security | - | 认证授权（JWT + RBAC） |
| MyBatis-Plus | 3.5.5 | ORM 数据访问 |
| LangChain4j | 1.0.0 | AI/LLM 集成框架 |
| MySQL | 8.x | 关系型数据库 |
| Redis | - | 缓存与向量存储 |
| Knife4j | 4.4.0 | API 文档 (OpenAPI 3) |
| Java | 17 | 运行时 |

### 前端

| 技术 | 版本 | 用途 |
|------|------|------|
| Vue 3 | ^3.4.21 | UI 框架 (Composition API) |
| Vue Router 4 | ^4.3.0 | 路由管理 |
| Pinia | ^2.1.7 | 状态管理 |
| Element Plus | ^2.6.1 | UI 组件库 |
| Vite | ^5.1.6 | 构建工具 |
| ECharts | ^5.5.0 | 数据可视化 |
| GSAP | ^3.12.5 | 动画引擎 |
| Axios | ^1.6.7 | HTTP 客户端 |

## 项目结构

```
CosmosWorks/
├── cosmosworks-java/                # Java 后端
│   ├── pom.xml                      # Maven 构建配置
│   └── src/main/
│       ├── java/com/cosmosworks/
│       │   ├── controller/          # REST API 控制器（10 个）
│       │   ├── service/             # 业务逻辑层
│       │   ├── mapper/              # 数据访问层（MyBatis-Plus）
│       │   ├── entity/              # 数据库实体（14 张表）
│       │   ├── dto/                 # 请求/响应对象
│       │   ├── config/              # 配置类（安全、CORS、Redis 等）
│       │   ├── security/            # JWT 认证与权限
│       │   ├── langchain/           # AI Agent 核心（编排、记忆、RAG、工具）
│       │   ├── common/              # 通用工具与常量
│       │   └── websocket/           # WebSocket 实时通信
│       └── resources/
│           ├── application.yml      # 应用配置
│           └── db/schema.sql        # 数据库初始化脚本
│
├── cosmosworks-web/                 # Vue 3 前端
│   ├── src/
│   │   ├── api/                     # API 接口封装
│   │   ├── views/                   # 页面视图
│   │   │   ├── Agent/               # Agent 管理
│   │   │   ├── Team/                # 团队管理
│   │   │   ├── Task/                # 任务大厅
│   │   │   ├── Knowledge/           # 知识库
│   │   │   ├── System/              # 系统管理
│   │   │   ├── Login.vue            # 登录页
│   │   │   ├── Home.vue             # 主布局
│   │   │   └── Dashboard.vue        # 控制台
│   │   ├── store/                   # Pinia 状态管理
│   │   ├── router/                  # 路由配置
│   │   ├── components/              # 公共组件
│   │   ├── directives/              # 自定义指令（v-permission）
│   │   └── assets/styles/           # 全局样式（赛博朋克主题）
│   ├── package.json
│   ├── vite.config.js
│   └── Dockerfile                   # Docker 部署配置
│
├── doc/                             # 架构文档
├── LICENSE                          # Apache License 2.0
└── README.md
```

## 快速开始

### 环境要求

- **Java** 17+
- **Maven** 3.8+
- **Node.js** 18+
- **MySQL** 8.0+
- **Redis** 6.0+

### 1. 数据库初始化

```bash
# 创建数据库
mysql -u root -p -e "CREATE DATABASE cosmosworks DEFAULT CHARACTER SET utf8mb4;"

# 导入初始化脚本（含建表和种子数据）
mysql -u root -p cosmosworks < cosmosworks-java/src/main/resources/db/schema.sql
```

种子数据包含：
- 超级管理员账号：`admin` / `admin123`
- 默认角色与权限配置
- 默认 DeepSeek 模型配置

### 2. 启动后端

```bash
cd cosmosworks-java

# 修改数据库和 Redis 连接信息（如需）
# vim src/main/resources/application.yml

# 编译并启动
mvn spring-boot:run
```

后端启动后运行在 `http://localhost:8080`，API 文档地址：`http://localhost:8080/doc.html`

### 3. 启动前端

```bash
cd cosmosworks-web

# 安装依赖
npm install

# 开发模式启动
npm run dev
```

前端开发服务器运行在 `http://localhost:3000`

### 4. Docker 部署（前端）

```bash
cd cosmosworks-web
docker build -t cosmosworks-web .
docker run -p 80:80 cosmosworks-web
```

## 协作模式

| 模式 | 说明 |
|------|------|
| 串行协作 | Agent 按顺序依次执行，上一个的输出作为下一个的输入 |
| 并行协作 | 多个 Agent 同时执行，最终汇总结果 |
| 自由讨论 | Agent 之间自由交流，达成共识后输出结论 |

## 默认账号

| 用户名 | 密码 | 角色 |
|--------|------|------|
| admin  | admin123 | 超级管理员 |

## 许可证

[Apache License 2.0](LICENSE)
