import request from '@/api/request'

export const anniversaryApi = {
  /** 获取全部纪念日 */
  list: () => request.get('/anniversaries'),

  /** 获取即将到来的纪念日 */
  listUpcoming: (days = 30) => request.get('/anniversaries/upcoming', { params: { days } }),

  /** 创建纪念日 */
  create: (data) => request.post('/anniversaries', data),

  /** 更新纪念日 */
  update: (id, data) => request.put(`/anniversaries/${id}`, data),

  /** 删除纪念日 */
  delete: (id) => request.delete(`/anniversaries/${id}`)
}
