<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { albumApi } from '@/api/modules/album'
import { uploadFileToOss } from '@/utils/upload'
import { isAllowedImage, isAllowedVideo, isFileSizeValid } from '@/utils/validate'
import ImagePreview from '@/components/common/ImagePreview.vue'

const route = useRoute()
const router = useRouter()
const albumId = route.params.id

const items = ref([])
const loading = ref(false)
const uploading = ref(false)
const uploadInput = ref(null)
const selectMode = ref(false)
const selectedIds = ref(new Set())
const deleting = ref(false)

const allSelected = computed(() => items.value.length > 0 && selectedIds.value.size === items.value.length)

async function fetchItems() {
  loading.value = true
  try {
    const res = await albumApi.listItems(albumId)
    items.value = res.data || []
  } catch { /* */ } finally { loading.value = false }
}

function triggerUpload() { uploadInput.value?.click() }

async function handleFileChange(e) {
  const file = e.target.files?.[0]
  if (!file) return
  const isImage = file.type.startsWith('image/')
  const isVideo = file.type.startsWith('video/')
  if (isImage && !isAllowedImage(file)) return ElMessage.error('仅支持 JPG/PNG/GIF/WebP')
  if (isVideo && !isAllowedVideo(file)) return ElMessage.error('仅支持 MP4/WebM')
  if (!isFileSizeValid(file, isVideo ? 100 : 10)) return ElMessage.error('文件大小超出限制')
  uploading.value = true
  try {
    const result = await uploadFileToOss(file, 'ALBUM')
    await albumApi.addItem(albumId, { ossKey: result.ossKey, fileType: 'ALBUM', fileSize: file.size })
    ElMessage.success('上传成功')
    await fetchItems()
  } catch { /* */ } finally {
    uploading.value = false
    uploadInput.value.value = ''
  }
}

function toggleSelectMode() {
  selectMode.value = !selectMode.value
  selectedIds.value = new Set()
}

function toggleSelect(id) {
  const next = new Set(selectedIds.value)
  if (next.has(id)) next.delete(id); else next.add(id)
  selectedIds.value = next
}

function toggleAll() {
  if (allSelected.value) { selectedIds.value = new Set() }
  else { selectedIds.value = new Set(items.value.map(i => i.id)) }
}

async function batchDelete() {
  if (selectedIds.value.size === 0) return
  try {
    await ElMessageBox.confirm(
      `确定删除选中的 ${selectedIds.value.size} 张照片？删除后不可恢复。`,
      '批量删除确认', { confirmButtonText: '确认删除', cancelButtonText: '取消', type: 'warning' }
    )
    deleting.value = true
    for (const id of selectedIds.value) {
      try { await albumApi.deleteItem(id) } catch { /* skip failed */ }
    }
    ElMessage.success(`已删除 ${selectedIds.value.size} 张照片`)
    selectMode.value = false
    selectedIds.value = new Set()
    await fetchItems()
  } catch { /* */ } finally {
    deleting.value = false
  }
}

onMounted(fetchItems)
</script>

<template>
  <div class="detail-page">
    <div class="detail-header">
      <button class="back-btn" @click="router.back()">
        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><polyline points="15 18 9 12 15 6"/></svg>
        <span>返回相册</span>
      </button>
      <div class="header-actions">
        <button v-if="selectMode" class="action-btn danger" :disabled="selectedIds.size === 0" @click="batchDelete">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M3 6h18"/><path d="M19 6v14c0 1-1 2-2 2H7c-1 0-2-1-2-2V6"/></svg>
          <span>删除已选 ({{ selectedIds.size }})</span>
        </button>
        <button class="action-btn primary" @click="selectMode ? toggleSelectMode() : triggerUpload()">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>
          <span>{{ selectMode ? '取消选择' : uploading ? '上传中...' : '上传照片' }}</span>
        </button>
        <button v-if="!selectMode" class="action-btn" @click="toggleSelectMode">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M9 11l3 3L22 4"/><path d="M21 12v7a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h11"/></svg>
          <span>选择照片</span>
        </button>
      </div>
      <input ref="uploadInput" type="file" accept="image/*,video/mp4,video/webm"
             style="display:none" @change="handleFileChange" />
    </div>

    <div v-if="selectMode && items.length" class="select-bar">
      <el-checkbox :model-value="allSelected" @change="toggleAll">全选</el-checkbox>
    </div>

    <div v-if="loading" class="empty-hint"><p>加载中...</p></div>
    <div v-else-if="items.length === 0" class="empty-hint">
      <span class="empty-icon">📸</span>
      <p>还没有照片</p>
      <p class="empty-sub">上传你们的照片和视频，收藏每一刻</p>
      <button class="action-btn primary" @click="triggerUpload" style="margin-top:16px">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>
        <span>上传第一张照片</span>
      </button>
    </div>

    <div v-else class="photo-grid">
      <div v-for="item in items" :key="item.id"
           class="photo-card"
           :class="{ selected: selectedIds.has(item.id) }"
           @click="selectMode ? toggleSelect(item.id) : null">
        <div v-if="item.type === 1" class="photo-img-wrap" @click.stop="selectMode ? toggleSelect(item.id) : undefined">
          <ImagePreview v-if="!selectMode" :src="item.thumbnailUrl" :show-hint="false" class="photo-img" />
          <img v-else :src="item.thumbnailUrl" class="photo-img" alt="" />
        </div>
        <video v-else :src="item.ossUrl" controls preload="metadata" class="photo-video" />
        <div class="photo-overlay">
          <p v-if="item.description" class="photo-desc">{{ item.description }}</p>
        </div>
        <div v-if="selectMode" class="select-check" :class="{ checked: selectedIds.has(item.id) }">
          <svg v-if="selectedIds.has(item.id)" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="#fff" stroke-width="3"><polyline points="20 6 9 17 4 12"/></svg>
        </div>
      </div>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.detail-page { max-width: 1100px; margin: 0 auto; }

// ── Header ──
.detail-header {
  display: flex; justify-content: space-between; align-items: center;
  margin-bottom: 20px; position: sticky; top: 0; z-index: 10;
  background: var(--bg-page); padding: 10px 0;
}

.header-actions { display: flex; gap: 10px; }

.action-btn {
  display: inline-flex; align-items: center; gap: 6px;
  padding: 8px 18px; border-radius: 24px; border: none;
  font-size: 14px; font-weight: 500; cursor: pointer;
  background: rgba(128,128,128,0.08); color: var(--text-secondary);
  backdrop-filter: blur(8px);
  transition: all 0.25s ease;
  &:hover { background: rgba(128,128,128,0.16); transform: translateY(-1px); }
  &.primary {
    background: linear-gradient(135deg, var(--color-primary), var(--color-primary-dark));
    color: #fff; box-shadow: 0 2px 12px rgba(232,160,180,0.3);
    &:hover { box-shadow: 0 4px 18px rgba(232,160,180,0.45); transform: translateY(-1px); }
  }
  &.danger {
    background: linear-gradient(135deg, #e88a8a, #d46868); color: #fff;
    &:hover { box-shadow: 0 4px 16px rgba(232,138,138,0.4); }
  }
  &:disabled { opacity: 0.5; cursor: not-allowed; transform: none; }
}

.back-btn {
  display: inline-flex; align-items: center; gap: 6px;
  background: none; border: none; cursor: pointer;
  font-size: 14px; color: var(--text-secondary);
  padding: 8px 4px; transition: all 0.25s ease;
  &:hover { color: var(--color-primary); transform: translateX(-3px); }
}

// ── Select bar ──
.select-bar {
  margin-bottom: 16px; padding: 8px 16px;
  background: var(--bg-card); border-radius: 10px;
}

// ── Empty ──
.empty-hint { text-align: center; padding: 80px 20px; color: var(--text-placeholder);
  .empty-icon { font-size: 48px; display: block; margin-bottom: 12px; }
  p { font-size: 15px; }
  .empty-sub { font-size: 13px; color: var(--text-placeholder); margin-top: 4px; }
}

// ── Photo Grid ──
.photo-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 16px;

  @media (max-width: 768px) { grid-template-columns: repeat(3, 1fr); gap: 8px; }
  @media (max-width: 480px) { grid-template-columns: repeat(2, 1fr); gap: 6px; }
}

.photo-card {
  aspect-ratio: 1;
  border-radius: 12px;
  overflow: hidden;
  position: relative;
  cursor: pointer;
  background: var(--bg-hover);
  transition: transform 0.3s cubic-bezier(0.25, 0.8, 0.25, 1),
              box-shadow 0.3s ease;

  &:hover {
    transform: scale(1.03);
    box-shadow: 0 8px 28px rgba(0,0,0,0.15);
    .photo-overlay { opacity: 1; }
  }

  &.selected {
    outline: 2px solid var(--color-primary); outline-offset: -2px;
    box-shadow: 0 0 16px rgba(232,160,180,0.35);
    .select-check { opacity: 1; }
  }

  .photo-img-wrap, .photo-img, .photo-video {
    width: 100%; height: 100%;
  }
  .photo-img-wrap :deep(img), .photo-img :deep(img), .photo-video, img, video {
    width: 100%; height: 100%;
    object-fit: cover;
    display: block;
    transition: transform 0.5s ease;
  }
  &:hover :deep(img) { transform: scale(1.08); }
  &:hover video { transform: scale(1.08); }

  .photo-overlay {
    position: absolute; inset: 0;
    background: linear-gradient(transparent 50%, rgba(0,0,0,0.5));
    display: flex; align-items: flex-end;
    padding: 12px;
    opacity: 0; transition: opacity 0.3s ease;
    pointer-events: none;
  }

  .photo-desc {
    color: #fff; font-size: 13px; font-weight: 500;
    overflow: hidden; text-overflow: ellipsis; white-space: nowrap;
  }

  .select-check {
    position: absolute; top: 12px; right: 12px; z-index: 10;
    width: 24px; height: 24px; border-radius: 50%;
    border: 2px solid rgba(255,255,255,0.5);
    background: rgba(0,0,0,0.2);
    display: flex; align-items: center; justify-content: center;
    opacity: 0; transition: opacity 0.2s;
    &.checked {
      opacity: 1; border-color: var(--color-primary);
      background: var(--color-primary);
    }
  }
  &:hover .select-check { opacity: 1; }
}
</style>
