import { defineStore } from 'pinia'

export const useSystemStore = defineStore('system', {
  state: () => ({
    // 登录日志
    loginLogs: [],
    // 操作日志
    operationLogs: [],
    // 系统配置
    systemConfig: {},
    // 在线用户
    onlineUsers: [],
    // 系统信息
    systemInfo: {
      totalUsers: 128,
      totalAgents: 15,
      totalTeams: 8,
      totalTasks: 256,
      onlineCount: 24
    },
    // 加载状态
    loading: false
  }),

  getters: {
    // 今日登录次数
    todayLoginCount: (state) => {
      const today = new Date().toDateString()
      return state.loginLogs.filter(log =>
        new Date(log.loginTime).toDateString() === today
      ).length
    }
  },

  actions: {
    // 获取登录日志
    async fetchLoginLogs(params = {}) {
      this.loading = true
      try {
        await new Promise(resolve => setTimeout(resolve, 300))
        this.loginLogs = [
          {
            id: 1,
            userId: 1,
            username: 'admin',
            ip: '192.168.1.100',
            location: '广东省深圳市',
            browser: 'Chrome 120',
            os: 'Windows 11',
            status: 1,
            message: '登录成功',
            loginTime: '2024-03-15 10:30:25'
          },
          {
            id: 2,
            userId: 2,
            username: 'user01',
            ip: '192.168.1.101',
            location: '北京市海淀区',
            browser: 'Firefox 121',
            os: 'macOS 14',
            status: 1,
            message: '登录成功',
            loginTime: '2024-03-15 09:15:10'
          },
          {
            id: 3,
            userId: 3,
            username: 'test_user',
            ip: '192.168.1.102',
            location: '上海市浦东新区',
            browser: 'Safari 17',
            os: 'iOS 17',
            status: 0,
            message: '密码错误',
            loginTime: '2024-03-15 08:45:30'
          },
          {
            id: 4,
            userId: 1,
            username: 'admin',
            ip: '192.168.1.100',
            location: '广东省深圳市',
            browser: 'Chrome 120',
            os: 'Windows 11',
            status: 1,
            message: '登录成功',
            loginTime: '2024-03-14 18:20:15'
          },
          {
            id: 5,
            userId: 4,
            username: 'developer',
            ip: '192.168.1.105',
            location: '浙江省杭州市',
            browser: 'Edge 120',
            os: 'Windows 10',
            status: 1,
            message: '登录成功',
            loginTime: '2024-03-14 15:30:00'
          }
        ]
      } finally {
        this.loading = false
      }
    },

    // 获取操作日志
    async fetchOperationLogs(params = {}) {
      this.loading = true
      try {
        await new Promise(resolve => setTimeout(resolve, 300))
        this.operationLogs = [
          {
            id: 1,
            userId: 1,
            username: 'admin',
            module: '用户管理',
            action: '创建用户',
            method: 'POST /api/user/create',
            ip: '192.168.1.100',
            params: '{"username":"newuser","nickname":"新用户"}',
            status: 1,
            message: '操作成功',
            createTime: '2024-03-15 11:00:00'
          },
          {
            id: 2,
            userId: 1,
            username: 'admin',
            module: '角色管理',
            action: '分配权限',
            method: 'POST /api/role/assignPermissions',
            ip: '192.168.1.100',
            params: '{"roleId":2,"permissionIds":[3,4,5]}',
            status: 1,
            message: '操作成功',
            createTime: '2024-03-15 10:45:00'
          },
          {
            id: 3,
            userId: 1,
            username: 'admin',
            module: 'Agent管理',
            action: '启用Agent',
            method: 'POST /api/agent/changeStatus',
            ip: '192.168.1.100',
            params: '{"id":5,"status":1}',
            status: 1,
            message: '操作成功',
            createTime: '2024-03-15 10:30:00'
          },
          {
            id: 4,
            userId: 2,
            username: 'user01',
            module: '团队管理',
            action: '创建团队',
            method: 'POST /api/team/create',
            ip: '192.168.1.101',
            params: '{"name":"新团队","description":"测试团队"}',
            status: 1,
            message: '操作成功',
            createTime: '2024-03-15 09:20:00'
          },
          {
            id: 5,
            userId: 1,
            username: 'admin',
            module: '系统配置',
            action: '更新配置',
            method: 'POST /api/system/config',
            ip: '192.168.1.100',
            params: '{"key":"max_tokens","value":"4096"}',
            status: 1,
            message: '操作成功',
            createTime: '2024-03-14 17:30:00'
          }
        ]
      } finally {
        this.loading = false
      }
    },

    // 获取系统配置
    async fetchSystemConfig() {
      this.loading = true
      try {
        await new Promise(resolve => setTimeout(resolve, 200))
        this.systemConfig = {
          siteName: 'CosmosWorks',
          siteDescription: 'AI Agent团队协作平台',
          maxTokens: 4096,
          defaultTemperature: 0.7,
          sessionTimeout: 7200,
          maxUploadSize: 10,
          allowRegister: false,
          defaultRole: 'USER'
        }
      } finally {
        this.loading = false
      }
    },

    // 获取在线用户
    async fetchOnlineUsers() {
      this.loading = true
      try {
        await new Promise(resolve => setTimeout(resolve, 200))
        this.onlineUsers = [
          {
            id: 1,
            username: 'admin',
            nickname: '系统管理员',
            ip: '192.168.1.100',
            loginTime: '2024-03-15 10:30:25',
            lastActiveTime: '2024-03-15 11:05:30'
          },
          {
            id: 2,
            username: 'user01',
            nickname: '测试用户',
            ip: '192.168.1.101',
            loginTime: '2024-03-15 09:15:10',
            lastActiveTime: '2024-03-15 11:02:15'
          }
        ]
      } finally {
        this.loading = false
      }
    }
  }
})
