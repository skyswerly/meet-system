import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'

/**
 * 统一网络请求封装
 * <p>
 * 功能: JWT Token 自动注入、401 拦截跳登录、统一错误提示、请求/响应日志
 */

// 创建 Axios 实例
const request = axios.create({
  baseURL: '/api/v1',
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// ── 请求拦截器 ──
request.interceptors.request.use(
  (config) => {
    const authStore = useAuthStore()
    if (authStore.accessToken) {
      config.headers.Authorization = `Bearer ${authStore.accessToken}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

// ── 响应拦截器 ──
request.interceptors.response.use(
  (response) => {
    const res = response.data
    // 业务状态码非 200 时视为失败
    if (res.code !== 200) {
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return res
  },
  (error) => {
    const { response } = error
    if (response) {
      switch (response.status) {
        case 401:
          // Token 过期或未登录 → 清除状态并跳转
          ElMessage.error('登录已过期，请重新登录')
          const authStore = useAuthStore()
          authStore.logout()
          break
        case 403:
          ElMessage.error('无权访问该内容')
          break
        case 404:
          ElMessage.error('请求的资源不存在')
          break
        case 410:
          ElMessage.error('资源已过期')
          break
        case 413:
          ElMessage.error('文件大小超出限制')
          break
        case 429:
          ElMessage.error('请求过于频繁，请稍后重试')
          break
        case 500:
          ElMessage.error('服务器异常，请稍后重试')
          break
        default:
          ElMessage.error(`请求异常 (${response.status})`)
      }
    } else if (error.code === 'ECONNABORTED') {
      ElMessage.error('请求超时，请检查网络')
    } else {
      ElMessage.error('网络异常，请检查连接')
    }
    return Promise.reject(error)
  }
)

export default request
