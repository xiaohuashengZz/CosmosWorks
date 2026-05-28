import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录', hideNav: true }
  },
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/Home.vue'),
    meta: { title: '控制台', requiresAuth: true },
    children: [
      {
        path: '',
        redirect: '/dashboard'
      },
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '控制台首页' }
      },
      {
        path: 'agents',
        name: 'Agents',
        component: () => import('@/views/Agent/AgentList.vue'),
        meta: { title: 'Agent管理' }
      },
      {
        path: 'agents/create',
        name: 'AgentCreate',
        component: () => import('@/views/Agent/AgentCreate.vue'),
        meta: { title: '创建Agent' }
      },
      {
        path: 'agents/:id',
        name: 'AgentEdit',
        component: () => import('@/views/Agent/AgentEdit.vue'),
        meta: { title: '编辑Agent' }
      },
      {
        path: 'teams',
        name: 'Teams',
        component: () => import('@/views/Team/TeamList.vue'),
        meta: { title: '团队管理' }
      },
      {
        path: 'teams/create',
        name: 'TeamCreate',
        component: () => import('@/views/Team/TeamCreate.vue'),
        meta: { title: '创建团队' }
      },
      {
        path: 'teams/:id',
        name: 'TeamEdit',
        component: () => import('@/views/Team/TeamEdit.vue'),
        meta: { title: '编辑团队' }
      },
      {
        path: 'tasks',
        name: 'Tasks',
        component: () => import('@/views/Task/TaskList.vue'),
        meta: { title: '任务大厅' }
      },
      {
        path: 'tasks/create',
        name: 'TaskCreate',
        component: () => import('@/views/Task/TaskCreate.vue'),
        meta: { title: '创建任务' }
      },
      {
        path: 'tasks/:id',
        name: 'TaskDetail',
        component: () => import('@/views/Task/TaskDetail.vue'),
        meta: { title: '任务详情' }
      },
      {
        path: 'knowledge',
        name: 'Knowledge',
        component: () => import('@/views/Knowledge/KnowledgeList.vue'),
        meta: { title: '知识库' }
      },
      {
        path: 'settings',
        name: 'Settings',
        component: () => import('@/views/Settings.vue'),
        meta: { title: '系统设置' }
      },
      // 系统管理子路由
      {
        path: 'system',
        name: 'System',
        redirect: '/system/user',
        meta: { title: '系统管理' },
        children: [
          {
            path: 'user',
            name: 'UserMgmt',
            component: () => import('@/views/System/UserMgmt.vue'),
            meta: { title: '用户管理', permission: 'USER_MGMT' }
          },
          {
            path: 'role',
            name: 'RoleMgmt',
            component: () => import('@/views/System/RoleMgmt.vue'),
            meta: { title: '角色管理', permission: 'ROLE_MGMT' }
          },
          {
            path: 'menu',
            name: 'MenuMgmt',
            component: () => import('@/views/System/MenuMgmt.vue'),
            meta: { title: '菜单管理', permission: 'MENU_MGMT' }
          },
          {
            path: 'log',
            name: 'LogMgmt',
            redirect: '/system/log/login',
            meta: { title: '日志管理' },
            children: [
              {
                path: 'login',
                name: 'LoginLog',
                component: () => import('@/views/System/LoginLog.vue'),
                meta: { title: '登录日志', permission: 'LOG_MGMT' }
              }
            ]
          }
        ]
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  if (to.meta.title) {
    document.title = `${to.meta.title} - CosmosWorks`
  }
  next()
})

export default router
