# 个人AI Agent团队协作平台 \- 完整架构文档（Java \+ LangChain4j \+ Vue3）

文档版本：V2\.0（正式生产版）

技术栈锁定：后端（Java SpringBoot 3 \+ LangChain4j）、前端（Vue3 \+ Element Plus）

部署形态：Web端先行开发，后期无缝扩展Electron桌面端

核心定位：私有化AI Agent团队协作平台，支持无限新增、配置Agent，自由组建虚拟工作团队，实现多Agent自动分工、对话协作，完成各类工作任务，适配程序员日常开发、办公场景，可落地、可扩展、可写入简历。

# 一、项目核心定位与目标

## 1\.1 核心能力

- Agent全生命周期管理：支持无限新增、编辑、删除、启用/禁用AI Agent，可自定义Agent人设、职责、技能。

- 团队自由组建：可从Agent仓库中挑选多个Agent，创建专属工作团队，配置团队成员分工。

- 多Agent协作：支持多Agent自动对话、任务流转、分工协作，实现从需求输入到结果输出的全流程自动化。

- 扩展能力：支持LangChain4j的函数调用、插件扩展、RAG知识库集成，可对接本地工具、接口。

- 多形态适配：优先实现Web端可视化管理，后期可通过Electron打包，无缝扩展为桌面客户端，复用现有代码。

## 1\.2 技术栈选型原因（Java \+ LangChain4j）

- LangChain4j 是 LangChain 官方唯一推荐的Java生态实现，成熟稳定，完美适配Java技术栈，避免社区封装版本的兼容性问题。

- LangChain4j 原生支持Agent、ChatMemory、Tool、RAG、Multi\-Agent协作等核心能力，完全满足平台“Agent团队协作”的核心需求。

- 与SpringBoot 3深度整合，配置简单、开发高效，可快速集成MyBatis\-Plus、Redis等常用组件，符合企业级开发规范。

- 适配你已掌握的Java、Vue技术栈，无需学习新语言，降低开发成本，同时架构具备可扩展性，便于后期迭代和简历展示。

# 二、整体技术架构（五层生产级架构）

架构分层（从上到下，解耦清晰，可扩展性强）：

```plain text
前端层（Vue3 + Element Plus）
    ↓ （HTTP/WebSocket通信）
API网关层（Spring MVC + 拦截器）
    ↓ （接口路由、权限校验）
核心业务服务层（SpringBoot 3 + LangChain4j）
    ↓ （调用中间件能力，实现核心业务）
中间件层（大模型、消息队列、缓存、插件工具）
    ↓ （数据支撑、能力扩展）
存储层（MySQL + Redis + 向量库）
```

## 2\.1 完整技术清单（最终锁定版）

### 后端技术栈

- 核心框架：SpringBoot 3\.2\+

- Agent框架：LangChain4j（最新稳定版）

- ORM框架：MyBatis\-Plus（简化数据库操作）

- 数据库：MySQL 8\.0（核心业务数据存储）

- 缓存：Redis（缓存Agent配置、会话、热点数据）

- 实时通信：WebSocket（Agent协作过程流式输出）

- 构建工具：Maven（项目构建、依赖管理）

- API文档：Knife4j（接口文档自动生成，方便前端对接）

### 前端技术栈

- 核心框架：Vue3（Composition API）

- UI组件库：Element Plus（快速搭建可视化界面）

- 状态管理：Pinia（管理全局状态，如用户信息、任务状态）

- 请求工具：Axios（后端API接口调用，统一拦截处理）

- 实时通信：WebSocket（接收Agent协作流式输出）

- 路由管理：Vue Router（Web端页面路由控制）

- 工具函数：Lodash、Day\.js（数据格式化、日期处理）

### 大模型支持

兼容主流大模型，可通过配置动态切换，支持：

- 在线模型：OpenAI（GPT\-3\.5/4）、DeepSeek、通义千问、讯飞星火

- 本地模型：可对接本地化部署的大模型（如Llama 3、Qwen），实现私有化部署

### 存储补充

- 向量库（可选，用于RAG知识库）：Redis Vector、Milvus（轻量场景优先选Redis Vector）

- 文件存储（可选，用于文档导入）：本地文件存储、MinIO（分布式文件存储，后期扩展）

# 三、核心模块架构设计

平台分为后端11大核心模块、前端9大模块，模块之间解耦，支持独立迭代和扩展。

## 3\.1 后端核心模块（11个，按重要性排序）

|模块名称|核心职责|依赖组件|
|---|---|---|
|Agent管理模块（核心）|Agent增删改查、人设配置、模型绑定、技能（工具）绑定、状态管理|LangChain4j AiAgent、MySQL、Redis|
|任务协作模块（核心）|任务下发、多Agent调度、协作流程控制、对话记录、结果生成|LangChain4j Multi\-Agent、WebSocket、RabbitMQ|
|团队编排模块|团队增删改查、Agent成员添加/移除、协作模式配置、团队模板管理|MySQL、Redis|
|LLM模型模块|统一对接各类大模型、模型配置管理、模型调用封装、异常处理|LangChain4j LLM、MySQL|
|记忆管理模块|Agent对话上下文记忆、长期记忆存储、记忆清理与更新|LangChain4j ChatMemory、Redis、MySQL|
|插件工具模块|工具（函数）注册、管理、调用，支持自定义工具扩展|LangChain4j ToolProvider、Spring Bean|
|RAG知识库模块|文档导入、切片、向量存储、检索增强，为Agent提供知识库支持|LangChain4j RetrievalAugmentor、向量库|
|用户模块|用户登录、注册、个人信息管理、个人偏好设置|Spring Security、JWT、MySQL|
|权限管理模块|角色管理、权限配置、菜单管理、用户角色分配、数据权限控制|Spring Security、JWT、MySQL|
|消息推送模块|WebSocket流式输出、任务状态通知、协作过程实时推送|Spring WebSocket|
|系统配置模块|全局参数配置、模型Key管理、日志管理、异常监控|MySQL、Logback|

## 3\.2 前端核心模块（Vue3，9个模块）

- 登录页：用户登录、密码重置、记住密码功能

- 控制台首页：平台概览（Agent数量、团队数量、任务统计）、快速入口

- Agent管理模块：Agent列表、创建Agent、编辑Agent配置（人设、模型、工具）、Agent状态切换

- 团队管理模块：团队列表、创建团队、添加Agent成员、配置协作模式、团队模板保存/复用

- 任务大厅模块（核心）：任务下发、任务列表、任务详情、协作面板（实时展示Agent对话）、任务结果导出

- 知识库管理模块：文档导入、知识库列表、知识库检索测试

- 系统设置模块：全局配置、模型配置、个人偏好设置

- 后台管理模块（管理员）：用户管理、角色管理、菜单管理、权限分配、系统监控

- 桌面端适配模块（预留）：桌面端专属功能入口、数据同步配置

# 四、核心数据模型设计（可直接用于建库）

采用MySQL 8\.0，设计11张核心表，覆盖所有业务场景，表结构简洁、关联清晰，可直接生成SQL建表语句。

## 4\.1 核心表清单

```plain text
1. user                （用户表）
2. role                （角色表）
3. permission          （权限表，含菜单/按钮/接口）
4. user_role           （用户角色关联表）
5. role_permission     （角色权限关联表）
6. login_log           （登录日志表）
7. agent               （Agent配置表，核心）
8. team                （团队表）
9. team_member         （团队成员表，关联team和agent）
10. task               （任务表，核心）
11. task_chat          （任务协作对话记录表，核心）
```

## 4\.2 核心表详细结构（SQL可直接复制）

### （1）agent 表（Agent配置表，核心）

```sql
CREATE TABLE `agent` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(100) NOT NULL COMMENT 'Agent名称',
  `role` varchar(50) NOT NULL COMMENT 'Agent角色（产品经理/Java开发/Vue开发/测试等）',
  `system_prompt` text NOT NULL COMMENT 'Agent系统人设Prompt（定义身份、职责、说话风格）',
  `model_id` bigint NOT NULL COMMENT '绑定的大模型ID（关联model_config表）',
  `temperature` decimal(3,2) DEFAULT 0.7 COMMENT '大模型温度参数（0-1）',
  `tools` varchar(500) DEFAULT NULL COMMENT '绑定的工具列表（JSON格式，存储工具ID）',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态（0-禁用，1-启用）',
  `memory_type` tinyint DEFAULT 1 COMMENT '记忆类型（1-短期记忆，2-长期记忆）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_model_id` (`model_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Agent配置表';
```

### （2）task 表（任务表，核心）

```sql
CREATE TABLE `task` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `title` varchar(200) NOT NULL COMMENT '任务名称',
  `content` text NOT NULL COMMENT '任务需求描述',
  `team_id` bigint NOT NULL COMMENT '执行任务的团队ID（关联team表）',
  `user_id` bigint NOT NULL COMMENT '创建任务的用户ID（关联user表）',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '任务状态（0-待执行，1-执行中，2-已完成，3-失败）',
  `collaboration_mode` tinyint DEFAULT 1 COMMENT '协作模式（1-串行，2-并行，3-自由讨论）',
  `result` text DEFAULT NULL COMMENT '任务最终输出结果',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `finish_time` datetime DEFAULT NULL COMMENT '完成时间',
  PRIMARY KEY (`id`),
  KEY `idx_team_id` (`team_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='任务表';
```

### （3）task\_chat 表（任务协作对话记录表，核心）

```sql
CREATE TABLE `task_chat` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `task_id` bigint NOT NULL COMMENT '任务ID（关联task表）',
  `agent_id` bigint NOT NULL COMMENT '发言的Agent ID（关联agent表）',
  `content` text NOT NULL COMMENT '发言内容',
  `role` varchar(20) NOT NULL COMMENT '角色（agent-智能体，user-用户）',
  `send_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
  `order_num` int NOT NULL COMMENT '发言顺序（用于排序展示）',
  PRIMARY KEY (`id`),
  KEY `idx_task_id` (`task_id`),
  KEY `idx_agent_id` (`agent_id`),
  KEY `idx_send_time` (`send_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='任务协作对话记录表';
```

### （4）team 表（团队表）

```sql
CREATE TABLE `team` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(100) NOT NULL COMMENT '团队名称',
  `description` varchar(500) DEFAULT NULL COMMENT '团队描述',
  `user_id` bigint NOT NULL COMMENT '创建团队的用户ID（关联user表）',
  `is_template` tinyint DEFAULT 0 COMMENT '是否为模板（0-否，1-是）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_is_template` (`is_template`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='团队表';
```

### （5）team\_member 表（团队成员表）

```sql
CREATE TABLE `team_member` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `team_id` bigint NOT NULL COMMENT '团队ID（关联team表）',
  `agent_id` bigint NOT NULL COMMENT 'Agent ID（关联agent表）',
  `role` varchar(50) DEFAULT NULL COMMENT '在团队中的具体职责',
  `order_num` int DEFAULT NULL COMMENT '协作顺序（串行模式下生效）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '添加时间',
  PRIMARY KEY (`id`),
  KEY `idx_team_id` (`team_id`),
  KEY `idx_agent_id` (`agent_id`),
  UNIQUE KEY `uk_team_agent` (`team_id`,`agent_id`) COMMENT '同一团队不能重复添加同一Agent'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='团队成员表';
```

### （6）user 表（用户表）

```sql
CREATE TABLE `user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` varchar(50) NOT NULL COMMENT '用户名（登录账号）',
  `password` varchar(255) NOT NULL COMMENT '密码（加密存储）',
  `nickname` varchar(100) DEFAULT NULL COMMENT '昵称/姓名',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `avatar` varchar(500) DEFAULT NULL COMMENT '头像URL',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态（0-禁用，1-启用）',
  `last_login_time` datetime DEFAULT NULL COMMENT '最后登录时间',
  `last_login_ip` varchar(50) DEFAULT NULL COMMENT '最后登录IP',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `uk_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';
```

### （7）role 表（角色表）

```sql
CREATE TABLE `role` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `code` varchar(50) NOT NULL COMMENT '角色代码（唯一标识）',
  `name` varchar(100) NOT NULL COMMENT '角色名称',
  `description` varchar(500) DEFAULT NULL COMMENT '角色描述',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态（0-禁用，1-启用）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 初始化数据：超级管理员、普通用户
INSERT INTO `role` (`code`, `name`, `description`) VALUES
('SUPER_ADMIN', '超级管理员', '拥有系统所有权限'),
('USER', '普通用户', '拥有基础功能权限');
```

### （8）permission 表（权限表）

```sql
CREATE TABLE `permission` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `code` varchar(100) NOT NULL COMMENT '权限代码（唯一标识）',
  `name` varchar(100) NOT NULL COMMENT '权限名称',
  `type` tinyint NOT NULL COMMENT '权限类型（1-菜单，2-按钮，3-接口）',
  `parent_id` bigint DEFAULT NULL COMMENT '父权限ID（菜单树形结构）',
  `path` varchar(200) DEFAULT NULL COMMENT '路由路径/接口路径',
  `icon` varchar(100) DEFAULT NULL COMMENT '菜单图标',
  `sort_order` int DEFAULT 0 COMMENT '排序号',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态（0-禁用，1-启用）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_code` (`code`),
  KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表（菜单+按钮+接口）';

-- 初始化数据
INSERT INTO `permission` (`code`, `name`, `type`, `parent_id`, `path`, `sort_order`) VALUES
-- 一级菜单
('SYSTEM', '系统管理', 1, NULL, '/system', 100),
('USER_MGMT', '用户管理', 1, NULL, '/system/user', 10),
('ROLE_MGMT', '角色管理', 1, NULL, '/system/role', 20),
('MENU_MGMT', '菜单管理', 1, NULL, '/system/menu', 30),
-- 系统管理下的按钮权限
('USER_ADD', '新增用户', 2, 2, NULL, 1),
('USER_EDIT', '编辑用户', 2, 2, NULL, 2),
('USER_DELETE', '删除用户', 2, 2, NULL, 3),
('USER_RESET_PWD', '重置密码', 2, 2, NULL, 4),
('ROLE_ADD', '新增角色', 2, 3, NULL, 1),
('ROLE_EDIT', '编辑角色', 2, 3, NULL, 2),
('ROLE_DELETE', '删除角色', 2, 3, NULL, 3),
('ROLE_ASSIGN', '分配权限', 2, 3, NULL, 4);
```

### （9）user_role 表（用户角色关联表）

```sql
CREATE TABLE `user_role` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_role` (`user_id`,`role_id`),
  KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';
```

### （10）role_permission 表（角色权限关联表）

```sql
CREATE TABLE `role_permission` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `permission_id` bigint NOT NULL COMMENT '权限ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_permission` (`role_id`,`permission_id`),
  KEY `idx_permission_id` (`permission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

-- 初始化：给超级管理员分配所有权限
INSERT INTO `role_permission` (`role_id`, `permission_id`)
SELECT 1, `id` FROM `permission` WHERE `status` = 1;
```

### （11）login_log 表（登录日志表）

```sql
CREATE TABLE `login_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint DEFAULT NULL COMMENT '用户ID',
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `ip` varchar(50) DEFAULT NULL COMMENT '登录IP',
  `location` varchar(200) DEFAULT NULL COMMENT '登录地点',
  `browser` varchar(100) DEFAULT NULL COMMENT '浏览器',
  `os` varchar(100) DEFAULT NULL COMMENT '操作系统',
  `status` tinyint NOT NULL COMMENT '登录状态（1-成功，0-失败）',
  `message` varchar(500) DEFAULT NULL COMMENT '提示消息',
  `login_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '登录时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_login_time` (`login_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='登录日志表';
```

### （12）plugin 表（插件/工具表）

```sql
CREATE TABLE `plugin` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(100) NOT NULL COMMENT '插件名称',
  `code` varchar(100) NOT NULL COMMENT '插件代码（唯一标识）',
  `description` varchar(500) DEFAULT NULL COMMENT '插件描述',
  `class_name` varchar(255) NOT NULL COMMENT '插件类名（完整包路径）',
  `params` text DEFAULT NULL COMMENT '插件参数（JSON格式）',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态（0-禁用，1-启用）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='插件/工具表';
```

### （13）knowledge_base 表（知识库表）

```sql
CREATE TABLE `knowledge_base` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(200) NOT NULL COMMENT '知识库名称',
  `description` varchar(500) DEFAULT NULL COMMENT '知识库描述',
  `vector_type` varchar(50) DEFAULT 'REDIS' COMMENT '向量库类型（REDIS/MILVUS）',
  `file_count` int DEFAULT 0 COMMENT '文档数量',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态（0-禁用，1-启用）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识库表';
```

### （14）model_config 表（大模型配置表）

```sql
CREATE TABLE `model_config` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(100) NOT NULL COMMENT '模型名称（如：GPT-4、DeepSeek）',
  `provider` varchar(50) NOT NULL COMMENT '模型提供商（openai/deepseek/qwen/xunfei）',
  `model_name` varchar(100) NOT NULL COMMENT '模型标识名',
  `api_key` varchar(500) NOT NULL COMMENT 'API密钥（加密存储）',
  `base_url` varchar(255) DEFAULT NULL COMMENT '接口地址（代理地址）',
  `max_tokens` int DEFAULT 4096 COMMENT '最大Token数',
  `temperature` decimal(3,2) DEFAULT 0.7 COMMENT '默认温度参数',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态（0-禁用，1-启用）',
  `is_default` tinyint DEFAULT 0 COMMENT '是否为默认模型（0-否，1-是）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='大模型配置表';

-- 初始化默认配置
INSERT INTO `model_config` (`name`, `provider`, `model_name`, `api_key`, `is_default`) VALUES
('DeepSeek Chat', 'deepseek', 'deepseek-chat', 'your-api-key-here', 1);
```

# 五、LangChain4j 核心架构设计（Multi\-Agent协作核心）

平台的核心竞争力是多Agent协作，基于LangChain4j封装核心逻辑，实现灵活的协作模式和Agent管理，以下是LangChain4j相关的核心设计。

## 5\.1 平台使用的LangChain4j核心组件

- AiAgent：单个Agent的核心封装，用于创建具备人设、记忆、工具能力的智能体实例。

- ChatMemory：对话记忆组件，支持短期记忆（当前任务上下文）和长期记忆（跨任务记忆），基于Redis/MySQL存储。

- ToolProvider：工具（函数）注册与调用组件，支持自定义工具，实现Agent与外部系统、本地工具的交互。

- RetrievalAugmentor：RAG检索增强组件，用于对接向量库，实现文档检索与问答增强。

- PromptTemplate：Prompt模板组件，用于动态生成Agent的系统Prompt和用户Prompt，适配不同角色的Agent。

- MultiAgentOrchestrator（自研封装）：多Agent编排器，实现多Agent的调度、分工、对话流转，支持三种协作模式。

## 5\.2 多Agent协作流程（平台核心逻辑）

流程可视化：

```plain text
用户下发任务（输入需求）
    ↓
MultiAgentOrchestrator（调度器）分析需求、解析团队成员
    ↓
根据协作模式，调度团队内Agent分工
    ↓
Agent之间基于上下文记忆互相对话、承接任务
    ↓
各Agent完成自身职责，输出中间结果
    ↓
汇总Agent整理所有中间结果，生成最终交付物
    ↓
WebSocket实时推送所有对话过程到前端
    ↓
任务完成，保存对话记录和最终结果
```

示例（项目开发团队协作流程）：

1. 用户输入需求：“帮我设计一个简易库存管理系统，输出架构、数据库表、后端接口、Vue前端页面思路”。

2. 调度器分析需求，确定协作顺序：产品Agent → 架构Agent → Java后端Agent → Vue前端Agent → 测试Agent → 汇总Agent。

3. 产品Agent输出需求文档（功能清单、原型描述）。

4. 架构Agent基于需求文档，输出技术架构设计、技术选型。

5. Java后端Agent基于架构设计，输出数据库表结构、后端接口定义、核心代码。

6. Vue前端Agent基于接口和需求，输出页面结构、组件设计思路。

7. 测试Agent基于所有输出，生成测试用例（单元测试、接口测试）。

8. 汇总Agent整理所有输出，生成完整的交付文档。

9. 前端实时展示所有Agent的对话过程，用户可实时查看进度。

## 5\.3 三种协作模式（平台支持，可配置）

- 串行模式：按预设顺序，每个Agent依次完成自身任务，前一个Agent的输出作为后一个Agent的输入，适用于流程固定的任务（如项目开发）。

- 并行模式：多个Agent同时处理不同的子任务，各自输出结果，最后由汇总Agent整合，适用于多任务并行的场景（如文案撰写\+图片生成）。

- 自由讨论模式：Agent之间可自由对话、辩论、补充，调度器不强制顺序，适用于需要多角色头脑风暴的场景（如需求分析、方案优化）。

## 5\.4 LangChain4j 核心封装（Java代码示例）

Agent创建核心代码（简化版，可直接复用）：

```java
// 1. 加载大模型配置（从数据库获取）
ModelConfig modelConfig = modelConfigService.getById(agent.getModelId());
// 2. 初始化大模型（LangChain4j）
ChatModel chatModel = OpenAiChatModel.builder()
        .apiKey(modelConfig.getApiKey())
        .modelName(modelConfig.getModelName())
        .temperature(agent.getTemperature())
        .build();
// 3. 初始化记忆（短期记忆）
ChatMemory chatMemory = TokenWindowChatMemory.withMaxTokens(2048);
// 4. 加载Agent绑定的工具
List<Tool> tools = toolService.getAgentTools(agent.getId());
// 5. 创建Agent实例
AiAgent aiAgent = AiAgent.builder()
        .chatModel(chatModel)
        .chatMemory(chatMemory)
        .systemPrompt(agent.getSystemPrompt())
        .tools(tools)
        .build();
// 6. 注册到Agent工厂，用于后续调用
AgentFactory.registerAgent(agent.getId(), aiAgent);
```

# 六、后端项目结构（标准SpringBoot \+ LangChain4j）

项目结构遵循SpringBoot最佳实践，分层清晰、包名规范，可直接用于初始化项目，后续扩展方便。

```plain text
com.agent.platform
├── common/                  # 公共包（全局通用）
│   ├── constant/            # 常量定义（如状态码、角色常量）
│   ├── exception/           # 自定义异常（如业务异常、系统异常）
│   ├── util/                # 工具类（加密、格式化、JSON处理等）
│   └── vo/                  # 公共请求/响应对象（如分页VO、结果VO）
├── config/                  # 全局配置类
│   ├── MyBatisPlusConfig.java    # MyBatis-Plus配置
│   ├── RedisConfig.java          # Redis配置
│   ├── WebSocketConfig.java      # WebSocket配置
│   ├── LangChain4jConfig.java    # LangChain4j核心配置
│   ├── SecurityConfig.java       # Spring Security权限配置
│   ├── JwtConfig.java            # JWT配置
│   └── CorsConfig.java           # 跨域配置
├── security/                 # 安全认证模块
│   ├── JwtTokenProvider.java     # JWT令牌生成与验证
│   ├── JwtAuthenticationFilter.java  # JWT认证过滤器
│   ├── JwtAuthenticationEntryPoint.java  # 认证失败处理
│   ├── CustomUserDetailsService.java   # 用户认证服务
│   └── PermissionService.java    # 权限校验服务
├── dto/                     # 接口请求/响应DTO（数据传输对象）
│   ├── user/
│   │   ├── UserLoginDTO.java
│   │   ├── UserRegisterDTO.java
│   │   ├── UserCreateDTO.java
│   │   ├── UserUpdateDTO.java
│   │   └── UserVO.java
│   ├── role/
│   │   ├── RoleCreateDTO.java
│   │   ├── RoleUpdateDTO.java
│   │   └── RoleVO.java
│   ├── permission/
│   │   ├── PermissionCreateDTO.java
│   │   ├── PermissionUpdateDTO.java
│   │   ├── PermissionAssignDTO.java
│   │   └── PermissionVO.java
│   ├── agent/
│   │   ├── AgentCreateDTO.java
│   │   └── AgentUpdateDTO.java
│   ├── team/
│   │   └── ...
│   └── task/
│       └── ...
├── controller/              # API接口控制器（前端对接）
│   ├── UserController.java          # 用户管理
│   ├── RoleController.java           # 角色管理
│   ├── PermissionController.java     # 权限/菜单管理
│   ├── AgentController.java          # Agent管理
│   ├── TeamController.java           # 团队管理
│   ├── TaskController.java          # 任务协作
│   ├── KnowledgeBaseController.java  # 知识库管理
│   ├── ModelConfigController.java    # 模型配置
│   ├── PluginController.java         # 插件管理
│   ├── LoginController.java          # 登录认证
│   └── SystemConfigController.java   # 系统配置
├── entity/                  # 数据库实体（与数据库表一一对应）
│   ├── User.java
│   ├── Role.java
│   ├── Permission.java
│   ├── UserRole.java
│   ├── RolePermission.java
│   ├── LoginLog.java
│   ├── Agent.java
│   ├── Team.java
│   ├── TeamMember.java
│   ├── Task.java
│   ├── TaskChat.java
│   ├── Plugin.java
│   ├── KnowledgeBase.java
│   └── ModelConfig.java
├── mapper/                  # 数据访问层（MyBatis-Plus Mapper）
│   ├── UserMapper.java
│   ├── RoleMapper.java
│   ├── PermissionMapper.java
│   ├── UserRoleMapper.java
│   ├── RolePermissionMapper.java
│   ├── LoginLogMapper.java
│   ├── AgentMapper.java
│   ├── TeamMapper.java
│   ├── TeamMemberMapper.java
│   ├── TaskMapper.java
│   ├── TaskChatMapper.java
│   ├── PluginMapper.java
│   ├── KnowledgeBaseMapper.java
│   └── ModelConfigMapper.java
├── service/                 # 业务服务层
│   ├── interface/           # 服务接口
│   │   ├── UserService.java
│   │   ├── RoleService.java
│   │   ├── PermissionService.java
│   │   ├── AgentService.java
│   │   ├── TeamService.java
│   │   ├── TaskService.java
│   │   └── ...
│   └── impl/                # 服务实现（核心业务逻辑）
│       ├── UserServiceImpl.java
│       ├── RoleServiceImpl.java
│       ├── PermissionServiceImpl.java
│       ├── AgentServiceImpl.java
│       ├── TeamServiceImpl.java
│       ├── TaskServiceImpl.java
│       └── ...
├── langchain/               # LangChain4j 封装模块（核心）
│   ├── agent/               # Agent相关封装
│   │   ├── AgentFactory.java      # Agent工厂（创建、注册、获取）
│   │   ├── AiAgentWrapper.java    # Agent包装类（扩展自定义功能）
│   │   └── MultiAgentOrchestrator.java # 多Agent编排器
│   ├── memory/              # 记忆管理封装
│   │   ├── ShortTermMemory.java
│   │   └── LongTermMemory.java
│   ├── tool/                # 工具（函数）封装
│   │   ├── ToolFactory.java       # 工具工厂
│   │   ├── CodeGenerateTool.java  # 代码生成工具（示例）
│   │   └── DocumentTool.java      # 文档处理工具（示例）
│   └── rag/                 # RAG知识库封装
│       ├── KnowledgeBaseManager.java
│       └── VectorStoreConfig.java
├── websocket/               # WebSocket模块
│   ├── TaskWebSocketServer.java    # 任务流式输出服务
│   └── WebSocketHandler.java       # WebSocket处理器
├── dto/                     # 接口请求/响应DTO（数据传输对象）
│   ├── agent/
│   │   ├── AgentCreateDTO.java
│   │   └── AgentUpdateDTO.java
│   ├── team/
│   └── task/
└── AgentTeamPlatformApplication.java  # 项目入口类
```

# 七、前端Vue3 项目结构

项目结构遵循Vue3最佳实践，组件化、模块化设计，复用性强，后期可直接复用代码打包为Electron桌面端。

```plain text
src/
├── api/           # 后端API接口封装（按模块分类）
│   ├── authApi.js        # 登录认证接口
│   ├── userApi.js        # 用户管理接口
│   ├── roleApi.js        # 角色管理接口
│   ├── permissionApi.js  # 权限管理接口
│   ├── agentApi.js       # Agent管理接口
│   ├── teamApi.js       # 团队管理接口
│   ├── taskApi.js       # 任务协作接口
│   ├── knowledgeApi.js  # 知识库接口
│   ├── modelApi.js      # 模型配置接口
│   ├── pluginApi.js     # 插件管理接口
│   ├── systemApi.js     # 系统配置接口
│   └── request.js  # Axios全局配置（请求拦截、响应拦截）
├── assets/        # 静态资源
│   ├── img/       # 图片资源
│   ├── css/       # 全局样式
│   └── icon/      # 图标资源
├── components/    # 公共组件（可复用）
│   ├── common/    # 全局通用组件
│   │   ├── Navbar.vue       # 导航栏
│   │   ├── Sidebar.vue      # 侧边栏
│   │   ├── Pagination.vue   # 分页组件
│   │   ├── Loading.vue      # 加载组件
│   │   └── Modal.vue        # 弹窗组件
│   ├── agent/     # Agent相关组件
│   │   ├── AgentCard.vue    # Agent卡片
│   │   ├── AgentForm.vue    # Agent配置表单
│   │   └── AgentList.vue    # Agent列表组件
│   ├── team/      # 团队相关组件
│   │   ├── TeamForm.vue     # 团队创建/编辑表单
│   │   ├── TeamMember.vue   # 团队成员管理组件
│   │   └── TeamList.vue     # 团队列表组件
│   └── task/      # 任务相关组件（核心）
│       ├── TaskForm.vue     # 任务下发表单
│       ├── CollaborationPanel.vue  # 协作面板（实时对话）
│       ├── TaskList.vue     # 任务列表组件
│       └── TaskResult.vue   # 任务结果展示组件
│   └── system/   # 后台管理通用组件
│       ├── UserTable.vue    # 用户表格组件
│       ├── RoleTable.vue    # 角色表格组件
│       ├── MenuTree.vue     # 菜单树形组件
│       ├── PermissionDialog.vue  # 权限分配弹窗
│       └── LogTable.vue     # 日志表格组件
├── views/         # 页面视图（按模块分类）
│   ├── Login.vue  # 登录页
│   ├── Home.vue   # 控制台首页
│   ├── Agent/     # Agent管理页面
│   │   ├── AgentList.vue    # Agent列表页
│   │   ├── AgentCreate.vue  # Agent创建页
│   │   └── AgentEdit.vue    # Agent编辑页
│   ├── Team/      # 团队管理页面
│   │   ├── TeamList.vue     # 团队列表页
│   │   ├── TeamCreate.vue   # 团队创建页
│   │   └── TeamEdit.vue     # 团队编辑页
│   ├── Task/      # 任务管理页面（核心）
│   │   ├── TaskList.vue     # 任务列表页
│   │   ├── TaskCreate.vue   # 任务下发页
│   │   └── TaskDetail.vue   # 任务详情+协作面板页
│   ├── Knowledge/ # 知识库管理页面
│   │   ├── KnowledgeList.vue
│   │   └── KnowledgeImport.vue
│   ├── Setting/   # 系统设置页面
│   │   ├── Profile.vue      # 个人中心
│   │   └── SystemConfig.vue # 系统配置
│   └── System/    # 后台管理页面（管理员专属）
│       ├── UserMgmt.vue      # 用户管理
│       ├── RoleMgmt.vue      # 角色管理
│       ├── MenuMgmt.vue      # 菜单管理
│       ├── LoginLog.vue      # 登录日志
│       └── OperationLog.vue  # 操作日志
├── store/         # Pinia状态管理
│   ├── index.js   # Pinia入口
│   ├── modules/   # 模块状态
│   │   ├── userStore.js     # 用户状态
│   │   ├── agentStore.js    # Agent状态
│   │   ├── teamStore.js     # 团队状态
│   │   ├── taskStore.js     # 任务状态
│   │   ├── permissionStore.js  # 权限/菜单状态
│   │   └── systemStore.js     # 系统配置状态
├── router/        # 路由配置
│   └── index.js   # 路由定义、动态路由、路由守卫
├── utils/         # 工具函数
│   ├── format.js  # 数据格式化
│   ├── websocket.js # WebSocket封装
│   ├── auth.js    # 权限相关工具
│   └── permission.js  # 权限指令/工具
├── hooks/         # 自定义钩子（复用逻辑）
│   ├── useAgent.js
│   ├── useTeam.js
│   ├── useTask.js
│   └── usePermission.js  # 权限相关钩子
├── permission.js  # 权限控制（路由守卫、动态路由生成）
├── directives/    # 自定义指令
│   └── permission.js  # v-permission 指令
└── main.js        # 项目入口（初始化Vue、Pinia、路由等）
```

# 八、核心API接口设计（前端可直接对接）

接口采用RESTful风格，统一请求/响应格式，支持WebSocket实时通信，以下是核心接口清单（简化版，可直接用于开发）。

## 8\.1 公共接口（登录认证）

|请求方式|接口路径|接口描述|请求参数|
|---|---|---|---|
|POST|/api/auth/login|用户登录|username、password|
|POST|/api/auth/logout|用户退出|token|
|POST|/api/auth/register|用户注册|username、password、nickname、email|
|GET|/api/auth/currentUser|获取当前用户信息|token|
|POST|/api/auth/refreshToken|刷新Token|token|

## 8\.2 用户管理接口

|请求方式|接口路径|接口描述|请求参数|
|---|---|---|---|
|GET|/api/user/list|获取用户列表（分页）|pageNum、pageSize、username、status|
|GET|/api/user/{id}|获取用户详情|id（路径参数）|
|POST|/api/user/create|创建用户|username、password、nickname、email、phone、roleIds|
|POST|/api/user/update|更新用户|id、nickname、email、phone、status|
|POST|/api/user/delete|删除用户|id|
|POST|/api/user/resetPassword|重置密码|id|
|POST|/api/user/updatePassword|修改密码|oldPassword、newPassword|
|POST|/api/user/updateAvatar|更新头像|avatar|
|POST|/api/user/assignRoles|分配角色|userId、roleIds|

## 8\.3 角色管理接口

|请求方式|接口路径|接口描述|请求参数|
|---|---|---|---|
|GET|/api/role/list|获取角色列表（分页）|pageNum、pageSize、code、status|
|GET|/api/role/{id}|获取角色详情|id（路径参数）|
|POST|/api/role/create|创建角色|code、name、description|
|POST|/api/role/update|更新角色|id、name、description、status|
|POST|/api/role/delete|删除角色|id|
|GET|/api/role/{id}/permissions|获取角色权限|id（路径参数）|
|POST|/api/role/assignPermissions|分配权限|roleId、permissionIds|

## 8\.4 菜单/权限管理接口

|请求方式|接口路径|接口描述|请求参数|
|---|---|---|---|
|GET|/api/permission/list|获取菜单权限树|——|
|GET|/api/permission/{id}|获取权限详情|id（路径参数）|
|POST|/api/permission/create|创建权限|code、name、type、parentId、path、icon、sortOrder|
|POST|/api/permission/update|更新权限|id、name、path、icon、sortOrder、status|
|POST|/api/permission/delete|删除权限|id|
|GET|/api/permission/buttons|获取按钮权限列表|parentId|
|GET|/api/permission/userMenus|获取用户菜单树|token|

## 8\.5 Agent管理接口

|请求方式|接口路径|接口描述|请求参数|
|---|---|---|---|
|POST|/api/agent/create|创建Agent|name、role、systemPrompt、modelId、temperature、tools|
|POST|/api/agent/update|编辑Agent|id、name、role、systemPrompt、modelId、temperature、tools、status|
|GET|/api/agent/list|获取Agent列表（分页）|pageNum、pageSize、status、role|
|GET|/api/agent/\{id\}|获取Agent详情|id（路径参数）|
|POST|/api/agent/changeStatus|切换Agent状态（启用/禁用）|id、status|

## 8\.3 团队管理接口

|请求方式|接口路径|接口描述|请求参数|
|---|---|---|---|
|POST|/api/team/create|创建团队|name、description、isTemplate、memberList（Agent ID列表）|
|POST|/api/team/addMember|添加团队成员（Agent）|teamId、agentId、role、orderNum|
|GET|/api/team/list|获取团队列表|pageNum、pageSize、isTemplate|
|GET|/api/team/\{id\}/members|获取团队成员列表|id（路径参数）|

## 8\.4 任务协作接口（核心）

|请求方式|接口路径|接口描述|请求参数|
|---|---|---|---|
|POST|/api/task/create|下发任务|title、content、teamId、collaborationMode|
|GET|/api/task/list|获取任务列表（分页）|pageNum、pageSize、status|
|GET|/api/task/\{id\}|获取任务详情|id（路径参数）|
|GET|/api/task/\{id\}/chat|获取任务协作对话记录|id（路径参数）|
|WebSocket|/api/task/stream/\{id\}|实时流式输出任务协作对话|id（路径参数）|
|POST|/api/task/\{id\}/stop|停止任务执行|id（路径参数）|

## 8.5 知识库管理接口

|请求方式|接口路径|接口描述|请求参数|
|POST|/api/knowledge/create|创建知识库|name、description、vectorType|
|GET|/api/knowledge/list|获取知识库列表|pageNum、pageSize|
|POST|/api/knowledge/{id}/upload|上传文档|id、file|
|POST|/api/knowledge/{id}/deleteDoc|删除文档|docId|
|POST|/api/knowledge/{id}/search|知识库检索|query|

## 8.6 模型配置接口

|请求方式|接口路径|接口描述|请求参数|
|GET|/api/model/list|获取模型列表|——|
|GET|/api/model/{id}|获取模型详情|id|
|POST|/api/model/create|创建模型配置|name、provider、modelName、apiKey、baseUrl|
|POST|/api/model/update|更新模型配置|id、name、apiKey、baseUrl|
|POST|/api/model/delete|删除模型配置|id|
|POST|/api/model/setDefault|设为默认模型|id|

## 8.7 插件管理接口

|请求方式|接口路径|接口描述|请求参数|
|GET|/api/plugin/list|获取插件列表|pageNum、pageSize、status|
|POST|/api/plugin/create|创建插件|name、code、className、params|
|POST|/api/plugin/update|更新插件|id、name、params、status|
|POST|/api/plugin/delete|删除插件|id|
|POST|/api/plugin/{id}/enable|启用插件|id|
|POST|/api/plugin/{id}/disable|禁用插件|id|

## 8.8 系统配置接口

|请求方式|接口路径|接口描述|请求参数|
|GET|/api/system/config|获取系统配置|——|
|POST|/api/system/config|更新系统配置|key、value|
|GET|/api/system/loginLogs|获取登录日志|pageNum、pageSize|

# 九、开发Roadmap（按步骤开发，100%可落地）

按阶段划分开发任务，合理分配时间，从基础到核心，逐步落地，避免混乱，适合单人开发。

## 阶段1：基础环境搭建（1\-2天）

1. 后端环境：初始化SpringBoot 3项目，集成Maven依赖（LangChain4j、MyBatis\-Plus、Redis、WebSocket等）。

2. 数据库：创建MySQL数据库，执行SQL建表语句，初始化基础数据（如默认模型配置）。

3. 前端环境：初始化Vue3项目，安装Element Plus、Pinia、Axios等依赖，配置路由和全局样式。

4. 基础配置：完成后端LangChain4j、Redis、WebSocket的核心配置，前端Axios请求拦截配置。

## 阶段2：用户权限模块开发（2\-3天）

1. 后端：开发用户、角色、权限相关实体、Mapper、Service、Controller。

2. 后端：集成Spring Security + JWT，实现登录认证、Token刷新、权限校验。

3. 后端：开发权限分配、菜单动态加载、登录日志记录功能。

4. 前端：开发登录页、用户管理、角色管理、菜单管理页面。

5. 前端：实现动态路由生成、权限指令（v\-permission）、按钮级别权限控制。

6. 联调：前后端联调，确保用户管理、权限分配、路由守卫功能正常。

## 阶段3：Agent管理模块开发（3天）

1. 后端：开发Agent相关实体、Mapper、Service、Controller，实现Agent增删改查、状态切换、模型绑定。

2. 后端：封装LangChain4j Agent创建逻辑，实现Agent实例的创建、注册、调用。

3. 前端：开发Agent列表、创建、编辑页面，实现Agent配置表单（人设、模型、工具选择）。

4. 联调：前后端联调，确保Agent的创建、编辑、查询功能正常。

## 阶段4：团队管理模块开发（2天）

1. 后端：开发Team、TeamMember相关实体、Mapper、Service、Controller，实现团队增删改查、成员添加/移除。

2. 前端：开发团队列表、创建、编辑页面，实现团队成员选择、协作模式配置。

3. 联调：前后端联调，确保团队创建、成员管理功能正常。

## 阶段5：任务协作模块开发（核心，5\-7天）

1. 后端：开发Task、TaskChat相关实体、Mapper、Service、Controller，实现任务下发、状态管理。

2. 后端：封装LangChain4j Multi\-Agent编排器，实现三种协作模式的调度逻辑。

3. 后端：开发WebSocket服务，实现任务协作对话的实时流式输出。

4. 前端：开发任务下发、任务列表、任务详情页面，实现协作面板（实时展示Agent对话）。

5. 联调：前后端联调，测试多Agent协作流程、实时流式输出功能，修复bug。

## 阶段6：扩展功能开发（可选，按需迭代）

1. RAG知识库模块：开发文档导入、切片、向量存储、检索功能，对接Agent。

2. 插件工具模块：开发自定义工具（如代码生成、文档处理），实现Agent工具调用。

3. 系统优化：完善日志、异常监控、权限控制，优化性能（如缓存优化、流式输出优化）。

## 阶段7：桌面端扩展（后期）

1. 前端：新增桌面端专属功能（常驻后台、系统通知、本地文件导入）。

2. 打包：使用Electron打包Vue前端，生成桌面客户端。

3. 适配：后端开发桌面端专属接口，实现Web端与桌面端数据同步。

# 十、项目优势与注意事项

## 10\.1 项目优势

- 技术栈贴合：完全基于你掌握的Java、Vue技术栈，无需学习新语言，开发成本低。

- 架构成熟：采用企业级SpringBoot \+ LangChain4j架构，解耦清晰，可扩展性强，适合长期迭代。

- 核心突出：聚焦Multi\-Agent协作，实现真正的“AI团队”，功能实用、有亮点，可写入简历。

- 多形态适配：Web端先行，后期可无缝扩展桌面端，复用现有代码，提升项目价值。

- 可落地性强：提供完整的架构、数据模型、代码结构、开发步骤，单人可完成开发。

## 10\.2 注意事项

- LangChain4j版本选择：使用最新稳定版，避免版本兼容问题，参考官方文档配置。

- 大模型API密钥管理：将模型API密钥存储在数据库或配置文件中，加密处理，避免泄露。

- 性能优化：多Agent协作时，合理使用Redis缓存Agent实例和上下文，避免频繁创建Agent；WebSocket使用长连接，合理处理连接断开重连。

- 异常处理：完善后端异常捕获（如模型调用失败、网络异常），前端给出友好提示，避免系统崩溃。

- 数据同步：Web端与桌面端共用一套后端和存储，确保数据同步，避免数据不一致。

# 十一、可直接获取的落地资源

以下资源可直接提供，帮助你快速开工，无需从零搭建：

1. 完整Maven pom\.xml（包含所有依赖，LangChain4j、MyBatis\-Plus等）。

2. 数据库SQL建表语句（所有核心表，可直接执行）。

3. LangChain4j核心配置类（模型配置、Agent创建、多Agent编排）。

4. Vue3前端路由\+页面清单（可直接初始化页面结构）。

5. 多Agent协作核心Java代码（调度器、Agent创建、WebSocket流式输出）。

> （注：文档部分内容可能由 AI 生成）
