# CosmosWorks

> AI Agent 团队协作平台 - 赛博朋克风格前端界面

基于 Vue3 + Element Plus 构建私有化 AI Agent 团队协作平台，支持多 Agent 自动分工、对话协作、任务管理。

## 功能特性

- **控制台首页** - 平台数据概览、统计卡片、快捷入口
- **Agent 管理** - 创建、编辑、启禁用 AI Agent
- **团队管理** - 创建 Agent 工作团队，配置协作模式（串行/并行/自由讨论）
- **任务大厅** - 任务下发、执行监控、实时协作面板
- **知识库** - RAG 文档管理、检索增强测试
- **系统设置** - 全局参数配置、模型配置

## 界面特效

- 粒子连线背景动画
- 霓虹发光文字效果
- 赛博朋克色彩系统（青色 + 品红）
- CRT 扫描线效果
- 玻璃拟态卡片
- 平滑过渡动画
- 状态脉冲指示灯

## 技术栈

- Vue 3 (Composition API)
- Vue Router 4
- Pinia 状态管理
- Element Plus UI
- Vite 构建工具
- SCSS 样式

## 安装运行

```bash
# 安装依赖
npm install

# 开发模式
npm run dev

# 构建生产版本
npm run build

# 预览生产版本
npm run preview
```

## 项目结构

```
frontend/
├── src/
│   ├── api/              # API 接口封装
│   ├── assets/styles/    # 全局样式（科幻主题）
│   ├── router/           # 路由配置
│   ├── store/            # Pinia 状态管理（模拟数据）
│   ├── views/            # 页面视图
│   │   ├── Agent/        # Agent 管理页面
│   │   ├── Team/         # 团队管理页面
│   │   ├── Task/         # 任务大厅页面
│   │   ├── Knowledge/    # 知识库页面
│   │   ├── Login.vue      # 登录页
│   │   ├── Home.vue       # 主布局
│   │   ├── Dashboard.vue  # 控制台首页
│   │   └── Settings.vue   # 系统设置
│   ├── App.vue           # 根组件
│   └── main.js           # 入口文件
├── index.html
├── package.json
├── vite.config.js
└── README.md
```

## 预设账号

| 用户名 | 密码 |
|--------|------|
| admin  | admin |

## 配色方案

| 颜色 | 色值 | 用途 |
|------|------|------|
| Primary | #00f0ff | 主色调、强调 |
| Secondary | #ff00ff | 次要强调 |
| Accent | #ffd700 | 高亮点缀 |
| Success | #00ff88 | 成功状态 |
| Warning | #ffaa00 | 警告状态 |
| Danger | #ff3366 | 危险/错误状态 |
| Background | #0a0e17 | 深色背景 |

## License

MIT
