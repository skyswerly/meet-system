<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { diaryApi } from '@/api/modules/diary'
import { formatDate } from '@/utils/date'
import { sanitizeHtml } from '@/utils/sanitize'
import ImageCarousel from '@/components/common/ImageCarousel.vue'

const route = useRoute()
const router = useRouter()
const diary = ref(null)
const loading = ref(true)
const error = ref(false)

onMounted(async () => {
  try {
    const res = await diaryApi.getById(route.params.id)
    diary.value = res.data
  } catch {
    error.value = true
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <div class="diary-detail-page">
    <!-- 加载中 -->
    <div v-if="loading" class="state-state">
      <el-icon :size="32" class="loading-icon"><Loading /></el-icon>
      <p>加载中...</p>
    </div>

    <!-- 加载失败 -->
    <div v-else-if="error" class="state-state error">
      <p>😢 日记加载失败</p>
      <el-button type="primary" size="small" round @click="$router.back()">返回</el-button>
    </div>

    <!-- 正常内容 -->
    <template v-else-if="diary">
      <div class="detail-header">
        <el-button text @click="$router.back()">← 返回</el-button>
        <div>
          <el-tag v-if="diary.mood" size="small">{{ diary.mood }}</el-tag>
          <el-tag v-if="diary.visibility === 0" type="warning" size="small">🔒 私密</el-tag>
        </div>
      </div>

      <article class="diary-article">
        <h1>{{ diary.title }}</h1>
        <div class="article-meta">
          <span>{{ formatDate(diary.diaryDate) }}</span>
          <span v-if="diary.mood"> · {{ diary.mood }}</span>
          <span v-if="diary.createdByName"> · {{ diary.createdByName }}</span>
        </div>
        <div class="article-content" v-html="sanitizeHtml(diary.content || '')" />
        <ImageCarousel v-if="diary.images && diary.images.length"
                       :images="diary.images" height="360px" />
      </article>
    </template>
  </div>
</template>

<style lang="scss" scoped>
.diary-detail-page {
  max-width: 800px;
  margin: 0 auto;
}
.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}
.diary-article {
  background: var(--bg-card);
  border-radius: var(--radius-md);
  padding: 32px;
  h1 { font-size: 26px; font-weight: 700; margin-bottom: 12px; }
  .article-meta { font-size: 14px; color: var(--text-placeholder); margin-bottom: 24px; }
  .article-content { line-height: 1.8; font-size: 16px; }
}

/* 加载/错误/空 状态 */
.state-state {
  text-align: center;
  padding: 80px 20px;
  color: var(--text-placeholder);
  p { margin: 12px 0; font-size: 15px; }
  .loading-icon {
    animation: spin 1s linear infinite;
    color: var(--color-primary);
  }
  &.error {
    color: var(--color-danger);
  }
}
@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}
</style>
