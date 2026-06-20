<script setup>
import { ref, onUnmounted } from 'vue'
import 'viewerjs/dist/viewer.css'
import Viewer from 'viewerjs'

/**
 * 图片放大预览组件
 * <p>
 * 基于 Viewer.js，点击图片后进入全屏预览模式。
 *
 * @prop {String} src - 图片 URL
 * @prop {String} alt - 替代文本
 * @prop {String} fit - 填充方式 'cover' | 'contain'
 */
const props = defineProps({
  src: { type: String, required: true },
  alt: { type: String, default: '' },
  fit: { type: String, default: 'cover' },
  showHint: { type: Boolean, default: true }
})

const imgRef = ref(null)
let currentViewer = null

onUnmounted(() => {
  // 销毁 Viewer 实例，释放 DOM 引用和事件监听
  if (currentViewer) {
    currentViewer.destroy()
    currentViewer = null
  }
})

function openPreview() {
  if (!imgRef.value) return
  // 先销毁旧实例，防止内存泄漏
  if (currentViewer) {
    currentViewer.destroy()
  }
  currentViewer = new Viewer(imgRef.value, {
    navbar: false,
    toolbar: {
      zoomIn: true,
      zoomOut: true,
      oneToOne: true,
      reset: true,
      prev: false,
      play: false,
      next: false,
      rotateLeft: true,
      rotateRight: true,
      flipHorizontal: false,
      flipVertical: false
    },
    hidden() {
      // Viewer 关闭后销毁实例
      if (currentViewer) {
        currentViewer.destroy()
        currentViewer = null
      }
    }
  })
  currentViewer.show()
}
</script>

<template>
  <div class="image-preview" @click.stop="openPreview">
    <img
      ref="imgRef"
      :src="src"
      :alt="alt"
      :style="{ objectFit: fit }"
      loading="lazy"
    />
    <div v-if="showHint" class="preview-hint">
      <el-icon :size="14"><ZoomIn /></el-icon>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.image-preview {
  position: relative;
  cursor: pointer;
  border-radius: var(--radius-sm);
  overflow: hidden;

  img {
    width: 100%;
    height: 100%;
    transition: transform 0.3s ease;
  }

  &:hover img {
    transform: scale(1.05);
  }

  .preview-hint {
    position: absolute;
    top: 8px;
    right: 8px;
    width: 28px;
    height: 28px;
    background: rgba(0,0,0,0.35);
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
    opacity: 0;
    transition: opacity 0.3s;
  }

  &:hover .preview-hint {
    opacity: 1;
  }
}
</style>
