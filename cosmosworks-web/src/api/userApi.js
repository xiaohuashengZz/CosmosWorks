import request from './request'

export const userApi = {
  // 获取用户列表
  list: (params) => request.get('/user/list', { params }),

  // 获取用户详情
  getById: (id) => request.get(`/user/${id}`),

  // 创建用户
  create: (data) => request.post('/user/create', data),

  // 更新用户
  update: (data) => request.post('/user/update', data),

  // 删除用户
  delete: (id) => request.delete(`/user/${id}`),

  // 重置密码
  resetPassword: (id) => request.post('/user/resetPassword', { id }),

  // 修改密码
  updatePassword: (data) => request.post('/user/updatePassword', data),

  // 更新头像
  updateAvatar: (data) => request.post('/user/updateAvatar', data),

  // 分配角色
  assignRoles: (data) => request.post('/user/assignRoles', data),

  // 获取所有角色（用于下拉选择）
  getAllRoles: () => request.get('/role/list')
}

export default userApi
