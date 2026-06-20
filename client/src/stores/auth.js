import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi } from '@/api/modules/auth'

/**
 * 认证状态管理 — 登录信息 + 当前用户 + JWT 管理
 * <p>
 * 使用 pinia-plugin-persistedstate 持久化到 localStorage，
 * 刷新页面后自动恢复登录态。
 */
export const useAuthStore = defineStore('auth', () => {
  // ── 状态 ──
  const accessToken = ref('')
  const refreshToken = ref('')
  const userInfo = ref(null)

  // ── 计算属性 ──
  const isLoggedIn = computed(() => !!accessToken.value && !!userInfo.value)
  const isBound = computed(() => userInfo.value?.bindStatus === 1 && userInfo.value?.coupleId != null)
  const coupleId = computed(() => userInfo.value?.coupleId || null)
  const userId = computed(() => userInfo.value?.userId || null)

  // ── 操作 ──

  /** 登录 */
  async function login(credentials) {
    const res = await authApi.login(credentials)
    accessToken.value = res.data.accessToken
    refreshToken.value = res.data.refreshToken
    userInfo.value = res.data.userInfo
    return res
  }

  /** 注册 */
  async function register(form) {
    const res = await authApi.register(form)
    return res
  }

  /** 绑定情侣空间 */
  async function bindCouple(bindDTO) {
    await authApi.bindCouple(bindDTO)
    await refreshAccessAndUserInfo()
  }

  /** 刷新用户信息 */
  async function refreshUserInfo() {
    const res = await authApi.getUserInfo()
    userInfo.value = res.data
  }

  /** 刷新 Token 并更新用户信息（绑定空间后调用） */
  async function refreshAccessAndUserInfo() {
    try {
      const res = await authApi.refresh({ refreshToken: refreshToken.value })
      if (res.data?.accessToken) {
        accessToken.value = res.data.accessToken
      }
    } catch { /* refresh may fail if token expired, user will re-login */ }
    await refreshUserInfo()
  }

  /** 退出登录 */
  async function logout() {
    try {
      await authApi.logout()
    } catch {
      // 即使 API 调用失败也清除本地状态
    }
    accessToken.value = ''
    refreshToken.value = ''
    userInfo.value = null
    // 跳转到登录页
    window.location.href = '/login'
  }

  /** 更新 Token */
  function setTokens(access, refresh) {
    accessToken.value = access
    if (refresh) refreshToken.value = refresh
  }

  return {
    accessToken,
    refreshToken,
    userInfo,
    isLoggedIn,
    isBound,
    coupleId,
    userId,
    login,
    register,
    bindCouple,
    refreshUserInfo,
    refreshAccessAndUserInfo,
    logout,
    setTokens
  }
}, {
  // 持久化配置
  persist: {
    key: 'meet-auth',
    storage: localStorage,
    pick: ['accessToken', 'refreshToken', 'userInfo']
  }
})
