<script setup>
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { uploadFileToOss } from '@/utils/upload'
import { isAllowedImage, isAllowedVideo, isFileSizeValid } from '@/utils/validate'

const props = defineProps({
  modelValue: { type: Array, default: () => [] },
  accept: { type: String, default: 'image/*' },
  maxSizeMB: { type: Number, default: 10 },
  multiple: { type: Boolean, default: true },
  fileType: { type: String, default: 'ALBUM' }
})

const emit = defineEmits(['update:modelValue'])
const uploadInput = ref(null)
const isDragOver = ref(false)
const uploading = ref(false)
const uploadProgress = ref(0)
const hasError = ref(false)

const items = computed(() => props.modelValue)
const hasItems = computed(() => items.value.length > 0)

function imgUrl(item) {
  return typeof item === 'object' ? item.url : item
}

function triggerPick() { uploadInput.value?.click() }

function validateAndUpload(file) {
  hasError.value = false
  const isImg = file.type.startsWith('image/')
  const isVid = file.type.startsWith('video/')
  if (isImg && !isAllowedImage(file)) {
    flashError(); return ElMessage.error('仅支持 JPG / PNG / GIF / WebP')
  }
  if (isVid && !isAllowedVideo(file)) {
    flashError(); return ElMessage.error('仅支持 MP4 / WebM')
  }
  if (!isFileSizeValid(file, props.maxSizeMB)) {
    flashError(); return ElMessage.error(`文件不能超过 ${props.maxSizeMB}MB`)
  }
  startUpload(file)
}

function flashError() {
  hasError.value = true
  setTimeout(() => hasError.value = false, 600)
}

async function startUpload(file) {
  uploading.value = true
  uploadProgress.value = 0
  try {
    const result = await uploadFileToOss(file, props.fileType, pct => uploadProgress.value = pct)
    const entry = { ossKey: result.ossKey, url: result.url }
    const newList = props.multiple ? [...props.modelValue, entry] : [entry]
    emit('update:modelValue', newList)
  } catch (e) {
    flashError()
    ElMessage.error(e.message || '上传失败')
  } finally { uploading.value = false }
}

function onFileChange(e) {
  const f = e.target.files?.[0]
  if (f) validateAndUpload(f)
  uploadInput.value.value = ''
}

function replaceFile(idx) {
  uploadInput.value._replaceIdx = idx
  uploadInput.value?.click()
}

function onReplaceFileChange(e) {
  const f = e.target.files?.[0]
  if (!f) return
  validateAndUpload(f)
  uploadInput.value.value = ''
}

function removeItem(idx) {
  const newList = [...props.modelValue]
  newList.splice(idx, 1)
  emit('update:modelValue', newList)
}

// Drag and drop handlers
function onDragOver(e) { e.preventDefault(); isDragOver.value = true }
function onDragLeave() { isDragOver.value = false }
function onDrop(e) {
  e.preventDefault(); isDragOver.value = false
  const f = e.dataTransfer?.files?.[0]
  if (f && props.accept.startsWith('image') && f.type.startsWith('image')) validateAndUpload(f)
  else if (f) validateAndUpload(f)
}
</script>

<template>
  <div class="oss-upload-wrap">
    <!-- hidden file input -->
    <input ref="uploadInput" type="file" :accept="accept" style="display:none"
           @change="onFileChange" />

    <!-- upload zone / preview grid -->
    <div class="upload-grid" :class="{ single: !multiple }">
      <!-- existing items -->
      <div v-for="(item, idx) in items" :key="idx" class="upload-item" @click.stop>
        <img :src="imgUrl(item)" alt="" class="item-img" />
        <div class="item-overlay">
          <div class="overlay-actions">
            <span class="icon-btn" title="更换" @click.stop="replaceFile(idx)">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M21.174 6.812a1 1 0 0 0-3.986-3.987L3.842 16.174a2 2 0 0 0-.5.83l-1.321 4.352a.5.5 0 0 0 .623.622l4.353-1.32a2 2 0 0 0 .83-.497z"/><path d="m15 5 4 4"/></svg>
            </span>
            <span class="icon-btn danger" title="删除" @click.stop="removeItem(idx)">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M3 6h18"/><path d="M19 6v14c0 1-1 2-2 2H7c-1 0-2-1-2-2V6"/><path d="M8 6V4c0-1 1-2 2-2h4c1 0 2 1 2 2v2"/><line x1="10" x2="10" y1="11" y2="17"/><line x1="14" x2="14" y1="11" y2="17"/></svg>
            </span>
          </div>
        </div>
      </div>

      <!-- add button (when multiple or empty) -->
      <div
        v-if="multiple || items.length === 0"
        class="upload-item add-zone"
        :class="{ 'drag-over': isDragOver, 'has-error': hasError, uploading }"
        @click="triggerPick"
        @dragover="onDragOver"
        @dragleave="onDragLeave"
        @drop="onDrop"
      >
        <!-- uploading mask -->
        <div v-if="uploading" class="uploading-mask">
          <svg class="progress-ring" viewBox="0 0 36 36">
            <path class="ring-bg" d="M18 2.0845 a 15.9155 15.9155 0 0 1 0 31.831 a 15.9155 15.9155 0 0 1 0 -31.831" />
            <path class="ring-fill" :stroke-dasharray="`${uploadProgress}, 100`" d="M18 2.0845 a 15.9155 15.9155 0 0 1 0 31.831 a 15.9155 15.9155 0 0 1 0 -31.831" />
          </svg>
          <span class="progress-text">{{ uploadProgress }}%</span>
        </div>
        <!-- empty state -->
        <template v-else>
          <div class="add-icon">
            <svg width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round">
              <rect x="3" y="3" width="18" height="18" rx="3" />
              <circle cx="8.5" cy="8.5" r="1.5" />
              <path d="M21 15l-5-5L5 21" />
            </svg>
          </div>
          <span class="add-label">{{ items.length === 0 ? '添加配图' : '继续添加' }}</span>
        </template>
      </div>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.oss-upload-wrap {
  --_radius: 12px;
  --_border: 2px dashed var(--border-light);
  --_border-hover: 2px dashed var(--color-primary);
  --_border-error: 2px dashed var(--color-danger);
}

.upload-grid {
  display: grid;
  gap: 10px;
  &.single { grid-template-columns: 1fr; }
  &:not(.single) { grid-template-columns: repeat(auto-fill, minmax(120px, 1fr)); }
}

.upload-item {
  position: relative;
  aspect-ratio: 1;
  border-radius: var(--_radius);
  overflow: hidden;
  background: var(--bg-hover);

  .item-img {
    width: 100%; height: 100%;
    object-fit: cover;
    display: block;
    transition: transform 0.4s ease;
  }
  &:hover .item-img { transform: scale(1.03); }

  .item-overlay {
    position: absolute; inset: 0;
    background: rgba(0,0,0,0.45);
    display: flex; align-items: center; justify-content: center;
    opacity: 0; transition: opacity 0.2s ease;
  }
  &:hover .item-overlay { opacity: 1; }

  .overlay-actions {
    display: flex; gap: 20px;
    .icon-btn {
      color: rgba(255,255,255,0.85);
      cursor: pointer; transition: all 0.2s ease;
      display: flex; align-items: center; justify-content: center;
      width: 36px; height: 36px;
      &:hover { color: #fff; transform: scale(1.2); }
      &.danger:hover { color: #ff6b6b; }
    }
  }
}

// add zone
.add-zone {
  border: var(--_border);
  background: transparent;
  cursor: pointer;
  display: flex; flex-direction: column; align-items: center; justify-content: center;
  gap: 10px;
  transition: all 0.3s ease;
  &:hover { border-color: var(--color-primary); background: var(--bg-hover); }
  &.drag-over { border-color: var(--color-primary); background: var(--color-primary-light); transform: scale(1.01); }
  &.has-error { border-color: var(--color-danger); animation: shake 0.4s ease; }
  &.uploading { border-style: solid; border-color: var(--color-primary-light); }

  .add-icon { color: var(--text-placeholder); transition: color 0.3s; }
  &:hover .add-icon { color: var(--color-primary); }
  .add-label { font-size: 13px; color: var(--text-placeholder); transition: color 0.3s; }
  &:hover .add-label { color: var(--text-secondary); }

  .uploading-mask {
    position: absolute; inset: 0;
    background: rgba(255,255,255,0.75); backdrop-filter: blur(6px);
    display: flex; flex-direction: column; align-items: center; justify-content: center;
    gap: 8px; z-index: 2; border-radius: var(--_radius);
    .progress-text { font-size: 13px; font-weight: 600; color: var(--color-primary); }
  }

  .progress-ring {
    width: 44px; height: 44px; transform: rotate(-90deg);
    .ring-bg { fill: none; stroke: var(--border-light); stroke-width: 2.5; }
    .ring-fill { fill: none; stroke: var(--color-primary); stroke-width: 2.5; stroke-linecap: round; transition: stroke-dasharray 0.3s; }
  }
}

@keyframes shake {
  0%,100% { transform: translateX(0); }
  20% { transform: translateX(-4px); }
  40% { transform: translateX(4px); }
  60% { transform: translateX(-4px); }
  80% { transform: translateX(4px); }
}
</style>
