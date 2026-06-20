import { ref, onMounted, onUnmounted } from 'vue'

/**
 * 响应式断点检测 composable
 * <p>
 * 断点: 手机 < 768px < 平板 < 1024px < 桌面
 */
export function useResponsive() {
  const width = ref(window.innerWidth)
  const isMobile = ref(false)
  const isTablet = ref(false)
  const isDesktop = ref(false)

  function update() {
    width.value = window.innerWidth
    isMobile.value = width.value < 768
    isTablet.value = width.value >= 768 && width.value < 1024
    isDesktop.value = width.value >= 1024
  }

  onMounted(() => {
    update()
    window.addEventListener('resize', update)
  })

  onUnmounted(() => {
    window.removeEventListener('resize', update)
  })

  return { width, isMobile, isTablet, isDesktop }
}
