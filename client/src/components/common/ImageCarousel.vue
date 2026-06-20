<script setup>
import { ref, computed, watch } from 'vue'
import ImagePreview from './ImagePreview.vue'

const props = defineProps({
  images: { type: Array, required: true },
  height: { type: String, default: '320px' }
})

const current = ref(0)
const total = computed(() => props.images.length)
const touchStartX = ref(0)

function prev() { if (current.value > 0) current.value-- }
function next() { if (current.value < total.value - 1) current.value++ }

function onTouchStart(e) { touchStartX.value = e.touches[0].clientX }
function onTouchEnd(e) {
  const dx = e.changedTouches[0].clientX - touchStartX.value
  if (dx < -40) next()
  else if (dx > 40) prev()
}

watch(() => props.images, () => { if (current.value >= total.value) current.value = 0 })
</script>

<template>
  <div class="carousel" :style="{ height }" @touchstart="onTouchStart" @touchend="onTouchEnd">
    <div class="carousel-track" :style="{ transform: `translateX(-${current * 100}%)` }">
      <div v-for="(url, i) in images" :key="i" class="carousel-slide">
        <ImagePreview :src="url" :show-hint="false" class="slide-img" />
      </div>
    </div>

    <!-- nav arrows (multi-image only) -->
    <template v-if="total > 1">
      <button class="carousel-arrow left" @click.stop="prev" :disabled="current === 0">
        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="15 18 9 12 15 6"/></svg>
      </button>
      <button class="carousel-arrow right" @click.stop="next" :disabled="current === total - 1">
        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="9 18 15 12 9 6"/></svg>
      </button>

      <!-- dots -->
      <div class="carousel-dots">
        <span v-for="(_, i) in images" :key="i" class="dot" :class="{ active: i === current }" @click="current = i" />
      </div>

      <!-- counter -->
      <span class="carousel-counter">{{ current + 1 }} / {{ total }}</span>
    </template>
  </div>
</template>

<style lang="scss" scoped>
.carousel {
  position: relative;
  overflow: hidden;
  border-radius: 12px;
  background: #111;
  user-select: none;

  .carousel-track {
    display: flex; height: 100%;
    transition: transform 0.35s cubic-bezier(0.25, 0.46, 0.45, 0.94);
  }
  .carousel-slide { flex: 0 0 100%; height: 100%; }
  .slide-img {
    width: 100%; height: 100%;
    :deep(img) { object-fit: contain; width: 100%; height: 100%; }
  }
}

.carousel-arrow {
  position: absolute; top: 50%; transform: translateY(-50%);
  width: 36px; height: 36px; border-radius: 50%;
  border: none;
  background: rgba(0,0,0,0.25); color: #fff;
  backdrop-filter: blur(8px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.2);
  display: flex; align-items: center; justify-content: center;
  cursor: pointer; transition: all 0.2s; opacity: 0;
  svg { filter: drop-shadow(0 1px 2px rgba(0,0,0,0.3)); }
  &:hover { background: rgba(0,0,0,0.5); transform: translateY(-50%) scale(1.1); }
  &:disabled { opacity: 0; pointer-events: none; }
  &.left { left: 8px; }
  &.right { right: 8px; }
}
.carousel:hover .carousel-arrow { opacity: 1; }

.carousel-dots {
  position: absolute; bottom: 12px; left: 50%; transform: translateX(-50%);
  display: flex; gap: 6px;
  .dot {
    width: 6px; height: 6px; border-radius: 50%;
    background: rgba(255,255,255,0.4); cursor: pointer; transition: all 0.2s;
    &.active { background: #fff; width: 18px; border-radius: 3px; }
  }
}

.carousel-counter {
  position: absolute; bottom: 12px; right: 14px;
  font-size: 12px; color: rgba(255,255,255,0.7);
  background: rgba(0,0,0,0.35); padding: 2px 8px; border-radius: 10px;
}
</style>
