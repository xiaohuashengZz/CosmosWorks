import { defineStore } from 'pinia'

export const useAgentStore = defineStore('agent', {
  state: () => ({
    agents: [],
    currentAgent: null,
    loading: false
  }),

  getters: {
    activeAgents: (state) => state.agents.filter(a => a.status === 1),
    agentCount: (state) => state.agents.length,
    activeAgentCount: (state) => state.agents.filter(a => a.status === 1).length
  },

  actions: {
    // 模拟获取Agent列表
    async fetchAgents() {
      this.loading = true
      // 模拟API延迟
      await new Promise(resolve => setTimeout(resolve, 500))

      this.agents = [
        {
          id: 1,
          name: 'PM-Agent',
          role: '产品经理',
          avatar: '👩‍💼',
          systemPrompt: '你是一位经验丰富的产品经理，负责需求分析、产品设计和项目规划。',
          modelName: 'GPT-4',
          temperature: 0.7,
          tools: ['需求分析', '文档生成', '原型设计'],
          status: 1,
          memoryType: 1,
          createTime: '2024-01-15 10:30:00',
          stats: { tasksCompleted: 45, successRate: 96 }
        },
        {
          id: 2,
          name: 'Java-Dev',
          role: 'Java开发',
          avatar: '👨‍💻',
          systemPrompt: '你是一位资深的Java后端工程师，擅长SpringBoot、MyBatis-Plus等框架。',
          modelName: 'DeepSeek-V2',
          temperature: 0.5,
          tools: ['代码生成', '代码审查', '接口设计'],
          status: 1,
          memoryType: 1,
          createTime: '2024-01-16 14:20:00',
          stats: { tasksCompleted: 128, successRate: 98 }
        },
        {
          id: 3,
          name: 'Vue-Dev',
          role: 'Vue前端开发',
          avatar: '👨‍🎨',
          systemPrompt: '你是一位专业的Vue3前端工程师，精通组件化开发和响应式设计。',
          modelName: 'GPT-4',
          temperature: 0.6,
          tools: ['组件生成', '样式设计', 'API对接'],
          status: 1,
          memoryType: 2,
          createTime: '2024-01-17 09:15:00',
          stats: { tasksCompleted: 89, successRate: 95 }
        },
        {
          id: 4,
          name: 'Test-Agent',
          role: '测试工程师',
          avatar: '🔍',
          systemPrompt: '你是一位专业的QA工程师，负责测试用例编写和缺陷发现。',
          modelName: 'GPT-3.5',
          temperature: 0.4,
          tools: ['测试用例生成', '缺陷分析', '回归测试'],
          status: 1,
          memoryType: 1,
          createTime: '2024-01-18 11:45:00',
          stats: { tasksCompleted: 67, successRate: 92 }
        },
        {
          id: 5,
          name: 'DevOps-Agent',
          role: '运维工程师',
          avatar: '⚙️',
          systemPrompt: '你是一位经验丰富的DevOps工程师，负责CI/CD和容器化部署。',
          modelName: 'DeepSeek-V2',
          temperature: 0.5,
          tools: ['Docker部署', 'Jenkins配置', '日志分析'],
          status: 0,
          memoryType: 2,
          createTime: '2024-01-19 16:00:00',
          stats: { tasksCompleted: 23, successRate: 88 }
        },
        {
          id: 6,
          name: 'Architect',
          role: '架构师',
          avatar: '🏗️',
          systemPrompt: '你是一位资深的系统架构师，擅长微服务架构和分布式系统设计。',
          modelName: 'GPT-4',
          temperature: 0.6,
          tools: ['架构设计', '性能优化', '技术选型'],
          status: 1,
          memoryType: 2,
          createTime: '2024-01-20 08:30:00',
          stats: { tasksCompleted: 34, successRate: 99 }
        }
      ]
      this.loading = false
    },

    async createAgent(agentData) {
      await new Promise(resolve => setTimeout(resolve, 300))
      const newAgent = {
        id: Date.now(),
        ...agentData,
        avatar: '🤖',
        createTime: new Date().toLocaleString('zh-CN'),
        stats: { tasksCompleted: 0, successRate: 0 }
      }
      this.agents.push(newAgent)
      return newAgent
    },

    async updateAgent(id, data) {
      await new Promise(resolve => setTimeout(resolve, 300))
      const index = this.agents.findIndex(a => a.id === id)
      if (index !== -1) {
        this.agents[index] = { ...this.agents[index], ...data }
        return this.agents[index]
      }
      return null
    },

    async toggleStatus(id) {
      const agent = this.agents.find(a => a.id === id)
      if (agent) {
        agent.status = agent.status === 1 ? 0 : 1
      }
    },

    async deleteAgent(id) {
      this.agents = this.agents.filter(a => a.id !== id)
    }
  }
})

export const useTeamStore = defineStore('team', {
  state: () => ({
    teams: [],
    currentTeam: null,
    loading: false
  }),

  getters: {
    teamCount: (state) => state.teams.length
  },

  actions: {
    async fetchTeams() {
      this.loading = true
      await new Promise(resolve => setTimeout(resolve, 500))

      this.teams = [
        {
          id: 1,
          name: '全栈开发团队',
          description: '由产品经理、后端、前端、测试组成，覆盖完整开发流程',
          isTemplate: true,
          memberCount: 4,
          members: [
            { agentId: 1, name: 'PM-Agent', role: '产品经理' },
            { agentId: 2, name: 'Java-Dev', role: '后端开发' },
            { agentId: 3, name: 'Vue-Dev', role: '前端开发' },
            { agentId: 4, name: 'Test-Agent', role: '测试工程师' }
          ],
          collaborationMode: 1,
          stats: { tasksCompleted: 28, activeTasks: 3 },
          createTime: '2024-01-25 10:00:00'
        },
        {
          id: 2,
          name: '架构设计团队',
          description: '专注于系统架构设计和技术方案输出',
          isTemplate: false,
          memberCount: 2,
          members: [
            { agentId: 1, name: 'PM-Agent', role: '需求分析' },
            { agentId: 6, name: 'Architect', role: '架构设计' }
          ],
          collaborationMode: 2,
          stats: { tasksCompleted: 12, activeTasks: 1 },
          createTime: '2024-02-01 14:30:00'
        },
        {
          id: 3,
          name: '快速开发小队',
          description: '轻量级团队，适合小型项目的快速迭代',
          isTemplate: false,
          memberCount: 2,
          members: [
            { agentId: 2, name: 'Java-Dev', role: '后端开发' },
            { agentId: 3, name: 'Vue-Dev', role: '前端开发' }
          ],
          collaborationMode: 1,
          stats: { tasksCompleted: 45, activeTasks: 5 },
          createTime: '2024-02-10 09:00:00'
        }
      ]
      this.loading = false
    },

    async createTeam(teamData) {
      await new Promise(resolve => setTimeout(resolve, 300))
      const newTeam = {
        id: Date.now(),
        ...teamData,
        stats: { tasksCompleted: 0, activeTasks: 0 },
        createTime: new Date().toLocaleString('zh-CN')
      }
      this.teams.push(newTeam)
      return newTeam
    }
  }
})

export const useTaskStore = defineStore('task', {
  state: () => ({
    tasks: [],
    currentTask: null,
    taskChats: [],
    loading: false
  }),

  getters: {
    pendingTasks: (state) => state.tasks.filter(t => t.status === 0),
    runningTasks: (state) => state.tasks.filter(t => t.status === 1),
    completedTasks: (state) => state.tasks.filter(t => t.status === 2),
    taskStats: (state) => ({
      total: state.tasks.length,
      pending: state.tasks.filter(t => t.status === 0).length,
      running: state.tasks.filter(t => t.status === 1).length,
      completed: state.tasks.filter(t => t.status === 2).length
    })
  },

  actions: {
    async fetchTasks() {
      this.loading = true
      await new Promise(resolve => setTimeout(resolve, 500))

      this.tasks = [
        {
          id: 1,
          title: '电商系统后端接口开发',
          content: '基于SpringBoot实现用户模块、商品模块、订单模块的RESTful接口',
          teamId: 1,
          teamName: '全栈开发团队',
          userId: 1,
          status: 2,
          collaborationMode: 1,
          result: '已完成：用户接口15个、商品接口23个、订单接口18个',
          progress: 100,
          createTime: '2024-03-01 09:00:00',
          finishTime: '2024-03-01 14:30:00'
        },
        {
          id: 2,
          title: 'Vue3组件库设计与实现',
          content: '设计一套企业级Vue3组件库，包含Button、Input、Table等基础组件',
          teamId: 3,
          teamName: '快速开发小队',
          userId: 1,
          status: 1,
          collaborationMode: 2,
          progress: 65,
          createTime: '2024-03-05 10:00:00'
        },
        {
          id: 3,
          title: '微服务架构设计方案',
          content: '为公司新项目设计微服务架构，包含服务拆分、网关设计、容错方案',
          teamId: 2,
          teamName: '架构设计团队',
          userId: 1,
          status: 1,
          collaborationMode: 1,
          progress: 40,
          createTime: '2024-03-08 14:00:00'
        },
        {
          id: 4,
          title: '用户权限系统设计',
          content: '设计基于RBAC的用户权限管理系统',
          teamId: 1,
          teamName: '全栈开发团队',
          userId: 1,
          status: 0,
          collaborationMode: 1,
          progress: 0,
          createTime: '2024-03-10 08:00:00'
        },
        {
          id: 5,
          title: '数据库表结构设计',
          content: '设计营销活动相关的数据库表结构',
          teamId: 2,
          teamName: '架构设计团队',
          userId: 1,
          status: 0,
          collaborationMode: 1,
          progress: 0,
          createTime: '2024-03-12 11:00:00'
        }
      ]
      this.loading = false
    },

    async createTask(taskData) {
      await new Promise(resolve => setTimeout(resolve, 300))
      const newTask = {
        id: Date.now(),
        ...taskData,
        status: 0,
        progress: 0,
        createTime: new Date().toLocaleString('zh-CN')
      }
      this.tasks.push(newTask)
      return newTask
    },

    async fetchTaskDetail(id) {
      await new Promise(resolve => setTimeout(resolve, 300))
      this.currentTask = this.tasks.find(t => t.id === Number(id))

      // 模拟对话记录
      this.taskChats = [
        {
          id: 1,
          taskId: id,
          agentId: 1,
          agentName: 'PM-Agent',
          agentAvatar: '👩‍💼',
          content: '收到任务需求，开始进行需求分析...',
          role: 'agent',
          sendTime: '10:00:00',
          orderNum: 1
        },
        {
          id: 2,
          taskId: id,
          agentId: 6,
          agentName: 'Architect',
          agentAvatar: '🏗️',
          content: '基于需求分析结果，我开始设计系统架构...',
          role: 'agent',
          sendTime: '10:05:00',
          orderNum: 2
        },
        {
          id: 3,
          taskId: id,
          agentId: 2,
          agentName: 'Java-Dev',
          agentAvatar: '👨‍💻',
          content: '根据架构设计，开始进行数据库表结构设计和接口定义...',
          role: 'agent',
          sendTime: '10:15:00',
          orderNum: 3
        },
        {
          id: 4,
          taskId: id,
          agentId: 3,
          agentName: 'Vue-Dev',
          agentAvatar: '👨‍🎨',
          content: '前端架构已设计完成，开始设计组件结构...',
          role: 'agent',
          sendTime: '10:20:00',
          orderNum: 4
        },
        {
          id: 5,
          taskId: id,
          agentId: 4,
          agentName: 'Test-Agent',
          agentAvatar: '🔍',
          content: '测试计划已制定，开始编写测试用例...',
          role: 'agent',
          sendTime: '10:25:00',
          orderNum: 5
        }
      ]

      return this.currentTask
    },

    // 模拟开始执行任务
    async startTask(id) {
      const task = this.tasks.find(t => t.id === id)
      if (task) {
        task.status = 1
        task.progress = 0

        // 模拟进度更新
        const interval = setInterval(() => {
          task.progress += Math.random() * 15
          if (task.progress >= 100) {
            task.progress = 100
            task.status = 2
            task.finishTime = new Date().toLocaleString('zh-CN')
            clearInterval(interval)
          }
        }, 1000)
      }
    }
  }
})

export const useUserStore = defineStore('user', {
  state: () => ({
    userInfo: {
      id: 1,
      username: 'admin',
      nickname: '系统管理员',
      avatar: '👤',
      role: 'admin'
    },
    isLoggedIn: true,
    token: localStorage.getItem('token') || ''
  }),

  getters: {
    isAdmin: (state) => state.userInfo.role === 'SUPER_ADMIN',
    username: (state) => state.userInfo.username
  },

  actions: {
    async login(username, password) {
      await new Promise(resolve => setTimeout(resolve, 500))
      if (username === 'admin' && password === 'admin') {
        this.isLoggedIn = true
        this.token = 'mock-token-12345'
        this.userInfo = {
          id: 1,
          username: 'admin',
          nickname: '系统管理员',
          avatar: '👤',
          role: 'SUPER_ADMIN'
        }
        localStorage.setItem('token', this.token)
        return { success: true, token: this.token }
      }
      return { success: false, message: '用户名或密码错误' }
    },

    logout() {
      this.isLoggedIn = false
      this.token = ''
      this.userInfo = {}
      localStorage.removeItem('token')
    },

    setUserInfo(userInfo) {
      this.userInfo = userInfo
    }
  }
})

export { usePermissionStore } from './modules/permissionStore'
export { useSystemStore } from './modules/systemStore'
