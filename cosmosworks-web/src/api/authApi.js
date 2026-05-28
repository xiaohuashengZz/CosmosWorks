import request from './request'

export const authApi = {
  // 用户登录
  login: (data) => request.post('/auth/login', data),

  // 用户注册
  register: (data) => request.post('/auth/register', data),

  // 登出
  logout: () => request.post('/auth/logout'),

  // 获取当前用户信息
  getCurrentUser: () => request.get('/auth/currentUser'),

  // 刷新Token
  refreshToken: (data) => request.post('/auth/refreshToken', data),

  // 修改密码
  updatePassword: (data) => request.post('/auth/updatePassword', data)
}

export default authApi
