import request from './request'

export const permissionApi = {
  // 获取菜单权限树
  list: () => request.get('/permission/list'),

  // 获取权限详情
  getById: (id) => request.get(`/permission/${id}`),

  // 创建权限
  create: (data) => request.post('/permission/create', data),

  // 更新权限
  update: (data) => request.post('/permission/update', data),

  // 删除权限
  delete: (id) => request.delete(`/permission/${id}`),

  // 获取按钮权限列表
  getButtons: (parentId) => request.get('/permission/buttons', { params: { parentId } }),

  // 获取用户菜单树
  getUserMenus: () => request.get('/permission/userMenus'),

  // 获取所有权限（树形结构）
  getAllTree: () => request.get('/permission/tree')
}

export default permissionApi
