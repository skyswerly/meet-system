<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { diaryApi } from '@/api/modules/diary'
import { ElMessage } from 'element-plus'
import OssUpload from '@/components/common/OssUpload.vue'

/**
 * 日记编辑页 — 新增 / 编辑
 */
const router = useRouter()
const route = useRoute()

const isEdit = ref(!!route.params.id)
const saving = ref(false)
const loadingData = ref(false)

const form = reactive({
  id: null,
  title: '',
  content: '',
  visibility: 1,    // 0-私密 1-公开
  mood: '',
  diaryDate: new Date().toISOString().slice(0, 10),
  imageKeys: []
})

const moods = [
  { label: '😊 开心', value: '开心' },
  { label: '🥹 感动', value: '感动' },
  { label: '💭 思念', value: '思念' },
  { label: '📝 日常', value: '日常' },
  { label: '💗 甜蜜', value: '甜蜜' }
]

// 编辑模式下加载已有日记数据
onMounted(async () => {
  if (!isEdit.value) return
  const diaryId = route.params.id
  if (!diaryId) return
  loadingData.value = true
  try {
    const res = await diaryApi.getById(diaryId)
    const diary = res.data
    Object.assign(form, {
      id: diary.id,
      title: diary.title || '',
      content: diary.content || '',
      visibility: diary.visibility ?? 1,
      mood: diary.mood || '',
      diaryDate: diary.diaryDate || form.diaryDate,
      imageKeys: diary.images || []
    })
  } catch {
    ElMessage.error('日记数据加载失败')
    router.push({ name: 'Diary' })
  } finally {
    loadingData.value = false
  }
})

async function handleSave() {
  if (!form.title.trim()) {
    ElMessage.warning('请输入标题')
    return
  }
  saving.value = true
  try {
    const payload = {
      title: form.title.trim(),
      content: form.content,
      visibility: form.visibility,
      mood: form.mood || null,
      diaryDate: form.diaryDate,
      imageKeys: (form.imageKeys || []).map(k => typeof k === 'object' ? k.ossKey : k)
    }
    if (isEdit.value && form.id) {
      await diaryApi.update(form.id, payload)
    } else {
      await diaryApi.create(payload)
    }
    ElMessage.success(isEdit.value ? '已更新' : '日记已保存 💕')
    router.push({ name: 'Diary' })
  } catch {
    // handled by interceptor
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <div class="diary-write-page">
    <div class="write-header">
      <button class="back-link" @click="$router.back()">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="15 18 9 12 15 6"/></svg>
        返回
      </button>
      <button class="save-btn" :disabled="saving" @click="handleSave">
        {{ saving ? '保存中...' : '保存' }}
      </button>
    </div>

    <div class="editor-area">
      <input
        v-model="form.title"
        type="text"
        class="title-field"
        placeholder="给这篇日记取个标题..."
        maxlength="200"
      />

      <div class="meta-row">
        <div class="meta-item">
          <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="4" width="18" height="18" rx="2" ry="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/></svg>
          <input type="date" v-model="form.diaryDate" class="date-pick" />
        </div>
        <div class="meta-item">
          <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="10"/><path d="M8 14s1.5 2 4 2 4-2 4-2"/><line x1="9" y1="9" x2="9.01" y2="9"/><line x1="15" y1="9" x2="15.01" y2="9"/></svg>
          <select v-model="form.mood" class="mood-pick">
            <option value="">心情</option>
            <option v-for="m in moods" :key="m.value" :value="m.value">{{ m.label }}</option>
          </select>
        </div>
        <div class="meta-item visibility-toggle" :class="{ active: form.visibility === 1 }" @click="form.visibility = form.visibility === 1 ? 0 : 1">
          <svg v-if="form.visibility === 1" width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/></svg>
          <svg v-else width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94"/><path d="M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19"/><path d="m14.12 14.12a3 3 0 1 1-4.24-4.24"/><line x1="1" y1="1" x2="23" y2="23"/></svg>
          <span>{{ form.visibility === 1 ? '双人可见' : '仅自己' }}</span>
        </div>
      </div>

      <textarea
        v-model="form.content"
        class="content-area"
        placeholder="写下你想说的话..."
        rows="1"
        @input="e => { e.target.style.height = 'auto'; e.target.style.height = e.target.scrollHeight + 'px' }"
      ></textarea>

      <div class="write-images">
        <p class="label">配图（可选）</p>
        <OssUpload v-model="form.imageKeys" accept="image/*" :max-size-MB="10" fileType="DIARY" />
      </div>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.diary-write-page {
  max-width: 720px; margin: 0 auto;
}

// ── Header ──
.write-header {
  display: flex; align-items: center; justify-content: space-between;
  margin-bottom: 40px;
  .back-link {
    display: inline-flex; align-items: center; gap: 6px;
    background: none; border: none; cursor: pointer;
    font-size: 14px; color: var(--text-placeholder);
    padding: 4px 0; transition: color 0.2s, transform 0.2s;
    &:hover { color: var(--text-secondary); transform: translateX(-2px); }
    svg { flex-shrink: 0; }
  }
  .save-btn {
    padding: 8px 24px; border-radius: 20px; border: none;
    background: var(--color-primary-dark); color: #fff;
    font-size: 14px; font-weight: 500; cursor: pointer;
    transition: all 0.2s ease;
    &:hover { background: var(--color-primary); transform: scale(1.03); }
    &:disabled { opacity: 0.6; cursor: not-allowed; transform: none; }
  }
}

// ── Editor Area ──
.editor-area {
  // Title
  .title-field {
    display: block; width: 100%;
    background: transparent; border: none; outline: none;
    font-size: 32px; font-weight: 700; color: var(--text-primary);
    padding: 0; margin-bottom: 20px;
    font-family: inherit;
    &::placeholder { color: var(--text-placeholder); font-weight: 400; }
  }

  // Meta row
  .meta-row {
    display: flex; gap: 16px; align-items: center;
    margin-bottom: 36px; padding-bottom: 20px;
    border-bottom: 1px solid rgba(128,128,128,0.1);
  }
  .meta-item {
    display: inline-flex; align-items: center; gap: 6px;
    color: var(--text-placeholder);
    svg { flex-shrink: 0; }
  }
  .date-pick {
    background: transparent; border: none; outline: none;
    font-size: 13px; color: var(--text-secondary); font-family: inherit;
    cursor: pointer; padding: 2px 0;
    &::-webkit-calendar-picker-indicator { filter: invert(0.5); cursor: pointer; }
  }
  .mood-pick {
    background: transparent; border: none; outline: none;
    font-size: 13px; color: var(--text-secondary); font-family: inherit;
    cursor: pointer; padding: 2px 0;
    option { background: var(--bg-card); color: var(--text-primary); }
  }
  .visibility-toggle {
    cursor: pointer; transition: color 0.2s;
    span { font-size: 13px; }
    &.active { color: var(--color-primary); }
    &:not(.active) { color: var(--text-placeholder); }
  }

  // Content textarea
  .content-area {
    display: block; width: 100%;
    background: transparent; border: none; outline: none;
    font-size: 16px; line-height: 1.8; color: rgba(255,255,255,0.85);
    min-height: 320px; resize: none; padding: 0;
    font-family: inherit; overflow: hidden;
    &::placeholder { color: var(--text-placeholder); }
  }

  // Images (unchanged structure)
  .write-images {
    margin-top: 40px; padding-top: 24px;
    border-top: 1px solid rgba(128,128,128,0.1);
    .label { font-size: 14px; color: var(--text-secondary); margin-bottom: 8px; }
  }
}

@media (max-width: 768px) {
  .editor-area .title-field { font-size: 24px; }
  .editor-area .content-area { min-height: 240px; }
}
</style>
