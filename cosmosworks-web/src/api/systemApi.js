import request from './request'

export const systemApi = {
  // 获取系统配置
  getConfig: () => request.get('/system/config'),

  // 更新系统配置
  updateConfig: (data) => request.post('/system/config', data),

  // 获取登录日志
  getLoginLogs: (params) => request.get('/system/loginLogs', { params }),

  // 获取操作日志
  getOperationLogs: (params) => request.get('/system/operationLogs', { params }),

  // 获取系统信息
  getSystemInfo: () => request.get('/system/info'),

  // 获取在线用户
  getOnlineUsers: () => request.get('/system/onlineUsers'),

  // 踢出用户
  kickUser: (userId) => request.post('/system/kickUser', { userId }),

  // 清除缓存
  clearCache: () => request.post('/system/clearCache')
}

export default systemApi
