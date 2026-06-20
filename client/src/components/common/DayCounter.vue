<script setup>
import { ref, onMounted } from 'vue'

/**
 * 恋爱天数滚动数字动画组件
 *
 * @prop {Number} days - 当前天数
 */
const props = defineProps({
  days: { type: Number, required: true }
})

const displayDays = ref(0)
const animating = ref(false)

onMounted(() => {
  animateCount(0, props.days, 1500)
})

/** 数字滚动动画 */
function animateCount(from, to, duration) {
  animating.value = true
  const start = performance.now()
  function tick(now) {
    const elapsed = now - start
    const progress = Math.min(elapsed / duration, 1)
    // easeOutCubic
    const eased = 1 - Math.pow(1 - progress, 3)
    displayDays.value = Math.round(from + (to - from) * eased)
    if (progress < 1) {
      requestAnimationFrame(tick)
    } else {
      animating.value = false
    }
  }
  requestAnimationFrame(tick)
}
</script>

<template>
  <span class="day-counter" :class="{ animating }">
    {{ displayDays.toLocaleString() }}
  </span>
</template>

<style lang="scss" scoped>
.day-counter {
  font-size: 48px;
  font-weight: 700;
  color: var(--color-primary);
  font-variant-numeric: tabular-nums;
  letter-spacing: -1px;

  @media (max-width: 768px) {
    font-size: 36px;
  }

  &.animating {
    animation: pulse 0.3s ease;
  }
}

@keyframes pulse {
  0% { transform: scale(1); }
  50% { transform: scale(1.05); }
  100% { transform: scale(1); }
}
</style>
