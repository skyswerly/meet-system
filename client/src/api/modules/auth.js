import request from '@/api/request'

export const authApi = {
  /** 登录 */
  login: (data) => request.post('/auth/login', data),

  /** 注册 */
  register: (data) => request.post('/auth/register', data),

  /** 刷新 Access Token */
  refresh: (data) => request.post('/auth/refresh', data),

  /** 退出登录 */
  logout: () => request.post('/auth/logout'),

  /** 绑定情侣空间 */
  bindCouple: (data) => request.post('/auth/bind', data),

  /** 获取当前用户信息（通过 profile 接口） */
  getUserInfo: () => request.get('/profile')
}
