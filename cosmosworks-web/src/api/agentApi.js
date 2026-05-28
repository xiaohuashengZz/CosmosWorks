import request from './request'

export const agentApi = {
  // 获取 Agent 列表
  list: (params) => request.get('/agent/list', { params }),

  // 获取 Agent 详情
  getById: (id) => request.get(`/agent/${id}`),

  // 创建 Agent
  create: (data) => request.post('/agent/create', data),

  // 更新 Agent
  update: (data) => request.post('/agent/update', data),

  // 修改状态
  changeStatus: (data) => request.post('/agent/changeStatus', data),

  // 删除 Agent
  delete: (id) => request.delete(`/agent/${id}`)
}

export const teamApi = {
  // 获取团队列表
  list: (params) => request.get('/team/list', { params }),

  // 获取团队详情
  getById: (id) => request.get(`/team/${id}`),

  // 获取团队成员
  getMembers: (id) => request.get(`/team/${id}/members`),

  // 创建团队
  create: (data) => request.post('/team/create', data),

  // 添加团队成员
  addMember: (data) => request.post('/team/addMember', data),

  // 移除团队成员
  removeMember: (teamId, agentId) => request.delete(`/team/${teamId}/member/${agentId}`),

  // 删除团队
  delete: (id) => request.delete(`/team/${id}`)
}

export const taskApi = {
  // 获取任务列表
  list: (params) => request.get('/task/list', { params }),

  // 获取任务详情
  getById: (id) => request.get(`/task/${id}`),

  // 获取任务对话
  getChat: (id) => request.get(`/task/${id}/chat`),

  // 创建任务
  create: (data) => request.post('/task/create', data),

  // 开始任务
  start: (id) => request.post(`/task/${id}/start`),

  // 停止任务
  stop: (id) => request.post(`/task/${id}/stop`),

  // 删除任务
  delete: (id) => request.delete(`/task/${id}`)
}

export const userApi = {
  // 登录
  login: (data) => request.post('/user/login', data),

  // 登出
  logout: () => request.post('/user/logout'),

  // 获取用户信息
  getUserInfo: () => request.get('/user/info')
}

export const knowledgeApi = {
  // 获取文档列表
  list: () => request.get('/knowledge/list'),

  // 上传文档
  upload: (formData) => request.post('/knowledge/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  }),

  // 删除文档
  delete: (id) => request.delete(`/knowledge/${id}`),

  // 检索测试
  search: (data) => request.post('/knowledge/search', data)
}
