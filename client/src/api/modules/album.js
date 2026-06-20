import request from '@/api/request'

export const albumApi = {
  /** 分页查询相册 */
  page: (params) => request.get('/albums', { params }),

  /** 新增相册 */
  create: (data) => request.post('/albums', data),

  /** 编辑相册 */
  update: (id, data) => request.patch(`/albums/${id}`, data),

  /** 删除相册 */
  delete: (id) => request.delete(`/albums/${id}`),

  /** 获取相册内素材 */
  listItems: (albumId) => request.get(`/albums/${albumId}/items`),

  /** 添加素材到相册 */
  addItem: (albumId, data) => request.post(`/albums/${albumId}/items`, data),

  /** 删除素材 */
  deleteItem: (itemId) => request.delete(`/albums/items/${itemId}`)
}
