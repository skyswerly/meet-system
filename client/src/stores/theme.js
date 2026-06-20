import { defineStore } from 'pinia'
import { ref } from 'vue'

/**
 * 主题状态管理 — 浅色 / 夜间模式切换
 */
export const useThemeStore = defineStore('theme', () => {
  const mode = ref('light') // 'light' | 'dark'

  /** 切换主题 */
  function toggle() {
    mode.value = mode.value === 'light' ? 'dark' : 'light'
    applyTheme()
  }

  /** 应用主题到 <html> 标签 */
  function applyTheme() {
    const html = document.documentElement
    html.className = html.className
      .replace(/theme-(light|dark)/g, '')
      .trim()
    html.classList.add(`theme-${mode.value}`)
  }

  return { mode, toggle, applyTheme }
}, {
  persist: {
    key: 'meet-theme',
    storage: localStorage,
    pick: ['mode']
  }
})
