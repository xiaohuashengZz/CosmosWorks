import request from './request'

export const roleApi = {
  // 获取角色列表
  list: (params) => request.get('/role/list', { params }),

  // 获取角色详情
  getById: (id) => request.get(`/role/${id}`),

  // 创建角色
  create: (data) => request.post('/role/create', data),

  // 更新角色
  update: (data) => request.post('/role/update', data),

  // 删除角色
  delete: (id) => request.delete(`/role/${id}`),

  // 获取角色权限
  getPermissions: (id) => request.get(`/role/${id}/permissions`),

  // 分配权限
  assignPermissions: (data) => request.post('/role/assignPermissions', data)
}

export default roleApi
