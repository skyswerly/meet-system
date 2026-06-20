import request from '@/api/request'

export const profileApi = {
  /** 修改个人资料（昵称、头像、邮箱） */
  updateProfile: (data) => request.patch('/profile', data),

  /** 修改密码 */
  changePassword: (data) => request.put('/profile/password', data)
}
