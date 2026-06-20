import request from '@/api/request'

export const coupleApi = {
  /** 创建情侣空间 */
  createSpace: (data) => request.post('/couples', data),

  /** 获取我的情侣空间 */
  getMySpace: () => request.get('/couples/me'),

  /** 更新情侣空间设置（部分更新） */
  updateSpace: (data) => request.patch('/couples/me', data),

  /** 重新生成邀请码 */
  regenerateInviteCode: () => request.post('/couples/me/invite-code')
}
