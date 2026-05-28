import { defineStore } from 'pinia'
import { permissionApi } from '@/api/permissionApi'

export const usePermissionStore = defineStore('permission', {
  state: () => ({
    // 菜单权限树
    menuTree: [],
    // 所有权限列表
    permissions: [],
    // 用户按钮权限
    userPermissions: [],
    // 加载状态
    loading: false
  }),

  getters: {
    // 获取菜单树
    menus: (state) => state.menuTree,

    // 过滤出菜单类型的权限（type=1）
    menuPermissions: (state) => state.permissions.filter(p => p.type === 1),

    // 过滤出按钮类型的权限（type=2）
    buttonPermissions: (state) => state.permissions.filter(p => p.type === 2),

    // 检查是否有某个权限
    hasPermission: (state) => (code) => {
      return state.userPermissions.includes(code)
    }
  },

  actions: {
    // 获取用户菜单树
    async fetchUserMenus() {
      this.loading = true
      try {
        // 模拟数据
        await new Promise(resolve => setTimeout(resolve, 300))
        this.menuTree = [
          {
            id: 1,
            code: 'DASHBOARD',
            name: '控制台',
            type: 1,
            path: '/dashboard',
            icon: 'HomeFilled',
            sortOrder: 1,
            children: []
          },
          {
            id: 2,
            code: 'AGENT',
            name: 'Agent管理',
            type: 1,
            path: '/agents',
            icon: 'Robot',
            sortOrder: 10,
            children: [
              {
                id: 21,
                code: 'AGENT_LIST',
                name: 'Agent列表',
                type: 1,
                path: '/agents',
                sortOrder: 1
              },
              {
                id: 22,
                code: 'AGENT_CREATE',
                name: '创建Agent',
                type: 2,
                path: null,
                sortOrder: 2
              }
            ]
          },
          {
            id: 3,
            code: 'TEAM',
            name: '团队管理',
            type: 1,
            path: '/teams',
            icon: 'Users',
            sortOrder: 20,
            children: []
          },
          {
            id: 4,
            code: 'TASK',
            name: '任务大厅',
            type: 1,
            path: '/tasks',
            icon: 'Document',
            sortOrder: 30,
            children: []
          },
          {
            id: 5,
            code: 'KNOWLEDGE',
            name: '知识库',
            type: 1,
            path: '/knowledge',
            icon: 'Books',
            sortOrder: 40,
            children: []
          },
          {
            id: 6,
            code: 'SYSTEM',
            name: '系统管理',
            type: 1,
            path: '/system',
            icon: 'Setting',
            sortOrder: 100,
            children: [
              {
                id: 61,
                code: 'USER_MGMT',
                name: '用户管理',
                type: 1,
                path: '/system/user',
                sortOrder: 1
              },
              {
                id: 62,
                code: 'ROLE_MGMT',
                name: '角色管理',
                type: 1,
                path: '/system/role',
                sortOrder: 2
              },
              {
                id: 63,
                code: 'MENU_MGMT',
                name: '菜单管理',
                type: 1,
                path: '/system/menu',
                sortOrder: 3
              },
              {
                id: 64,
                code: 'LOG_MGMT',
                name: '日志管理',
                type: 1,
                path: '/system/log',
                sortOrder: 4
              }
            ]
          }
        ]

        // 提取所有按钮权限
        this.userPermissions = ['USER_ADD', 'USER_EDIT', 'USER_DELETE', 'USER_RESET_PWD',
          'ROLE_ADD', 'ROLE_EDIT', 'ROLE_DELETE', 'ROLE_ASSIGN',
          'AGENT_CREATE', 'AGENT_EDIT', 'AGENT_DELETE']
      } finally {
        this.loading = false
      }
    },

    // 获取所有权限树
    async fetchAllPermissions() {
      this.loading = true
      try {
        await new Promise(resolve => setTimeout(resolve, 300))
        this.permissions = [
          {
            id: 1,
            code: 'SYSTEM',
            name: '系统管理',
            type: 1,
            parentId: null,
            path: '/system',
            icon: 'Setting',
            sortOrder: 100
          },
          {
            id: 2,
            code: 'USER_MGMT',
            name: '用户管理',
            type: 1,
            parentId: 1,
            path: '/system/user',
            sortOrder: 1
          },
          {
            id: 3,
            code: 'USER_ADD',
            name: '新增用户',
            type: 2,
            parentId: 2,
            sortOrder: 1
          },
          {
            id: 4,
            code: 'USER_EDIT',
            name: '编辑用户',
            type: 2,
            parentId: 2,
            sortOrder: 2
          },
          {
            id: 5,
            code: 'USER_DELETE',
            name: '删除用户',
            type: 2,
            parentId: 2,
            sortOrder: 3
          },
          {
            id: 6,
            code: 'USER_RESET_PWD',
            name: '重置密码',
            type: 2,
            parentId: 2,
            sortOrder: 4
          },
          {
            id: 7,
            code: 'ROLE_MGMT',
            name: '角色管理',
            type: 1,
            parentId: 1,
            path: '/system/role',
            sortOrder: 2
          },
          {
            id: 8,
            code: 'ROLE_ADD',
            name: '新增角色',
            type: 2,
            parentId: 7,
            sortOrder: 1
          },
          {
            id: 9,
            code: 'ROLE_EDIT',
            name: '编辑角色',
            type: 2,
            parentId: 7,
            sortOrder: 2
          },
          {
            id: 10,
            code: 'ROLE_DELETE',
            name: '删除角色',
            type: 2,
            parentId: 7,
            sortOrder: 3
          },
          {
            id: 11,
            code: 'ROLE_ASSIGN',
            name: '分配权限',
            type: 2,
            parentId: 7,
            sortOrder: 4
          },
          {
            id: 12,
            code: 'MENU_MGMT',
            name: '菜单管理',
            type: 1,
            parentId: 1,
            path: '/system/menu',
            sortOrder: 3
          }
        ]
      } finally {
        this.loading = false
      }
    },

    // 权限检查
    checkPermission(code) {
      return this.userPermissions.includes(code)
    }
  }
})
