<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { timelineApi } from '@/api/modules/timeline'
import ImagePreview from '@/components/common/ImagePreview.vue'

const router = useRouter()
const months = ref([])
const loading = ref(false)

const typeIcons = {
  diary: '📝',
  album: '📷',
  anniversary: '💕',
  wish: '⭐'
}

function goTo(type, id) {
  const routes = {
    diary: `/diary/${id}`,
    album: `/album/${id}`,
    anniversary: '/anniversary',
    wish: '/wish'
  }
  const path = routes[type]
  if (path) router.push(path)
}

onMounted(async () => {
  loading.value = true
  try {
    const res = await timelineApi.getTimeline()
    months.value = res.data.months || []
  } catch { /* */ } finally { loading.value = false }
})
</script>

<template>
  <div class="timeline-page">
    <h2 class="heart-dot" style="font-size:22px;font-weight:600;margin-bottom:24px">时光轴</h2>

    <div v-if="loading" class="empty-hint"><p>加载中...</p></div>
    <div v-else-if="months.length === 0" class="empty-hint">
      <p>⏳ 你们的回忆将在这里按时间汇聚</p>
    </div>

    <div v-else class="timeline">
      <div v-for="month in months" :key="month.yearMonth" class="month-group">
        <div class="month-label">{{ month.label }}</div>
        <div class="events">
          <div
            v-for="event in month.events"
            :key="event.date + event.type + event.targetId"
            class="event-card card-soft"
            @click="goTo(event.type, event.targetId)"
          >
            <div class="event-icon">{{ typeIcons[event.type] || '📌' }}</div>
            <div class="event-body">
              <div class="event-header">
                <span class="event-type">{{ event.typeLabel }}</span>
                <span class="event-date">{{ event.date }}</span>
              </div>
              <div class="event-title">{{ event.title }}</div>
              <div v-if="event.description" class="event-desc">{{ event.description }}</div>
            </div>
            <ImagePreview v-if="event.imageUrl" :src="event.imageUrl" alt="" class="event-thumb" :show-hint="false" />
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.timeline-page { max-width: 800px; margin: 0 auto; }
.empty-hint { text-align: center; padding: 60px 20px; color: var(--text-placeholder); }

.timeline { position: relative; }
.month-group { margin-bottom: 32px; }
.month-label {
  font-size: 16px; font-weight: 700; color: var(--color-primary);
  padding: 8px 0; margin-bottom: 12px;
  border-bottom: 2px solid var(--color-primary-light);
  position: sticky; top: 0; background: var(--bg-page); z-index: 2;
}
.events { display: flex; flex-direction: column; gap: 8px; }

.event-card {
  display: flex; align-items: center; gap: 12px;
  padding: 12px 16px; cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
  &:hover { transform: translateX(4px); box-shadow: var(--shadow-md); }
  .event-icon { font-size: 24px; flex-shrink: 0; width: 36px; text-align: center; }
  .event-body { flex: 1; min-width: 0; }
  .event-header { display: flex; align-items: center; gap: 8px; margin-bottom: 2px; }
  .event-type {
    font-size: 11px; padding: 1px 6px; border-radius: 4px;
    background: var(--color-primary-light); color: var(--color-primary-dark);
  }
  .event-date { font-size: 12px; color: var(--text-placeholder); }
  .event-title { font-size: 15px; font-weight: 600; }
  .event-desc { font-size: 12px; color: var(--text-secondary); margin-top: 2px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
  .event-thumb {
    flex-shrink: 0; width: 56px; height: 56px; border-radius: 8px; overflow: hidden;
    :deep(img) { width: 100%; height: 100%; object-fit: cover; display: block; }
  }
}

@media (max-width: 768px) {
  .month-label { font-size: 14px; }
  .event-card { padding: 10px 12px; }
}
</style>
