import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { coupleApi } from '@/api/modules/couple'
import { useAuthStore } from '@/stores/auth'

/**
 * 情侣空间状态管理
 */
export const useCoupleStore = defineStore('couple', () => {
  const spaceInfo = ref(null)
  const isLoading = ref(false)

  const loveDays = computed(() => spaceInfo.value?.loveDays || 0)
  const spaceName = computed(() => spaceInfo.value?.name || '我们的空间')

  /** 获取情侣空间信息 */
  async function fetchSpaceInfo() {
    isLoading.value = true
    try {
      const res = await coupleApi.getMySpace()
      spaceInfo.value = res.data
    } catch (e) {
      // 网络异常或 API 错误时保留旧数据，抛出异常供调用方处理
      throw e
    } finally {
      isLoading.value = false
    }
  }

  /** 创建情侣空间 */
  async function createSpace(dto) {
    const res = await coupleApi.createSpace(dto)
    spaceInfo.value = res.data
    // 空间创建后用户已绑定，刷新 Token 以获取最新 bindStatus + coupleId
    const authStore = useAuthStore()
    await authStore.refreshAccessAndUserInfo()
    return res
  }

  /** 重新生成邀请码 */
  async function regenerateInviteCode() {
    const res = await coupleApi.regenerateInviteCode()
    if (spaceInfo.value) {
      spaceInfo.value.inviteCode = res.data.inviteCode
      spaceInfo.value.inviteCodeExpire = res.data.expireTime
    }
    return res
  }

  /** 更新空间设置 */
  async function updateSpace(vo) {
    await coupleApi.updateSpace(vo)
    await fetchSpaceInfo() // 重新获取最新数据
  }

  return {
    spaceInfo,
    isLoading,
    loveDays,
    spaceName,
    fetchSpaceInfo,
    createSpace,
    regenerateInviteCode,
    updateSpace
  }
}, {
  persist: {
    key: 'meet-couple',
    storage: localStorage,
    pick: ['spaceInfo']
  }
})
