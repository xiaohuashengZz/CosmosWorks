-- CosmosWorks 数据库建表脚本
-- 个人AI Agent团队协作平台

CREATE DATABASE IF NOT EXISTS cosmosworks DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE cosmosworks;

-- 1. 用户表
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

-- 2. 角色表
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

-- 3. 权限表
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

-- 4. 用户角色关联表
CREATE TABLE `user_role` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_role` (`user_id`,`role_id`),
  KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- 5. 角色权限关联表
CREATE TABLE `role_permission` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `permission_id` bigint NOT NULL COMMENT '权限ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_permission` (`role_id`,`permission_id`),
  KEY `idx_permission_id` (`permission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

-- 6. 登录日志表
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

-- 7. 大模型配置表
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

-- 8. Agent配置表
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

-- 9. 团队表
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

-- 10. 团队成员表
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

-- 11. 任务表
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

-- 12. 任务协作对话记录表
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

-- 13. 插件/工具表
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

-- 14. 知识库表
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

-- ==================== 初始化数据 ====================

-- 初始化角色数据
INSERT INTO `role` (`code`, `name`, `description`) VALUES
('SUPER_ADMIN', '超级管理员', '拥有系统所有权限'),
('USER', '普通用户', '拥有基础功能权限');

-- 初始化权限数据
INSERT INTO `permission` (`code`, `name`, `type`, `parent_id`, `path`, `sort_order`) VALUES
-- 一级菜单
('SYSTEM', '系统管理', 1, NULL, '/system', 100),
('USER_MGMT', '用户管理', 1, NULL, '/system/user', 10),
('ROLE_MGMT', '角色管理', 1, NULL, '/system/role', 20),
('MENU_MGMT', '菜单管理', 1, NULL, '/system/menu', 30),
('AGENT_MGMT', 'Agent管理', 1, NULL, '/agent', 50),
('TEAM_MGMT', '团队管理', 1, NULL, '/team', 60),
('TASK_MGMT', '任务协作', 1, NULL, '/task', 70),
('KNOWLEDGE_MGMT', '知识库管理', 1, NULL, '/knowledge', 80),
('MODEL_MGMT', '模型配置', 1, NULL, '/model', 90),
('PLUGIN_MGMT', '插件管理', 1, NULL, '/plugin', 95);

-- 初始化默认模型配置
INSERT INTO `model_config` (`name`, `provider`, `model_name`, `api_key`, `base_url`, `is_default`) VALUES
('DeepSeek Chat', 'deepseek', 'deepseek-chat', 'your-api-key-here', 'https://api.deepseek.com', 1);

-- 初始化超级管理员用户 (密码: admin123)
INSERT INTO `user` (`username`, `password`, `nickname`, `email`, `status`) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE3lHOHqRUJ6GmLPS', '系统管理员', 'admin@cosmosworks.com', 1);

-- 给超级管理员分配角色
INSERT INTO `user_role` (`user_id`, `role_id`) VALUES (1, 1);

-- 给超级管理员分配所有权限
INSERT INTO `role_permission` (`role_id`, `permission_id`)
SELECT 1, `id` FROM `permission` WHERE `status` = 1;