import request from '@/api/request'

export const diaryApi = {
  /** 新增日记 */
  create: (data) => request.post('/diaries', data),

  /** 编辑日记 */
  update: (id, data) => request.patch(`/diaries/${id}`, data),

  /** 分页查询日记 */
  page: (params) => request.get('/diaries', { params }),

  /** 日记详情 */
  getById: (id) => request.get(`/diaries/${id}`),

  /** 删除日记 */
  delete: (id) => request.delete(`/diaries/${id}`)
}
