<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { diaryApi } from '@/api/modules/diary'
import { formatDate } from '@/utils/date'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const list = ref([])
const total = ref(0)
const page = ref(1)
const mood = ref('')
const loading = ref(false)

const moods = ['全部', '开心', '感动', '思念', '日常', '甜蜜']

async function fetchList() {
  loading.value = true
  try {
    const params = { page: page.value, size: 10 }
    if (mood.value) params.mood = mood.value
    const res = await diaryApi.page(params)
    list.value = res.data.records || []
    total.value = res.data.total || 0
  } catch { /* */ } finally { loading.value = false }
}

function goWrite(id) { router.push(id ? `/diary/write/${id}` : '/diary/write') }
function goDetail(id) { router.push(`/diary/${id}`) }

async function handleDelete(item) {
  try {
    await ElMessageBox.confirm(`确定删除「${item.title}」？`, '删除确认', { type: 'warning' })
    await diaryApi.delete(item.id)
    ElMessage.success('已删除')
    await fetchList()
  } catch { /* */ }
}

function moodFilter(m) {
  if (m === '全部') mood.value = ''
  else mood.value = mood.value === m ? '' : m
  page.value = 1
  fetchList()
}

onMounted(fetchList)
</script>

<template>
  <div class="diary-page">
    <div class="section-header">
      <h2 class="heart-dot">回忆日记</h2>
      <el-button type="primary" size="small" round @click="goWrite()">✏️ 写日记</el-button>
    </div>

    <div class="mood-filter" v-if="list.length || mood">
      <el-tag v-for="m in moods" :key="m" size="small"
              :type="mood === m ? 'primary' : 'info'"
              :effect="mood === m ? 'dark' : 'plain'"
              style="cursor:pointer;margin-right:6px"
              @click="moodFilter(m)">{{ m }}</el-tag>
    </div>

    <div v-if="loading" class="empty-hint"><p>加载中...</p></div>
    <div v-else-if="list.length === 0" class="empty-hint">
      <p>📖 写下你们的日常，记录每一份感动</p>
      <el-button type="primary" round @click="goWrite()" style="margin-top:16px">写第一篇日记</el-button>
    </div>

    <div v-else class="diary-list">
      <div v-for="item in list" :key="item.id" class="diary-card card-soft" @click="goDetail(item.id)">
        <div class="card-body">
          <div class="card-top">
            <span class="card-title">{{ item.title }}</span>
            <el-tag v-if="item.mood" size="small" effect="plain">{{ item.mood }}</el-tag>
            <el-tag v-if="item.visibility === 0" size="small" type="warning" effect="plain">🔒 私密</el-tag>
          </div>
          <div class="card-preview">{{ (item.content || '').replace(/<[^>]+>/g, '').substring(0, 120) }}</div>
          <div class="card-meta">
            <span>{{ formatDate(item.diaryDate) }}</span>
            <span v-if="item.createdByName">{{ item.createdByName }}</span>
          </div>
        </div>
        <div class="card-actions" @click.stop>
          <el-button type="primary" plain size="small" @click="goWrite(item.id)"><el-icon><Edit /></el-icon> 编辑</el-button>
          <el-button type="danger" plain size="small" @click="handleDelete(item)"><el-icon><Delete /></el-icon> 删除</el-button>
        </div>
      </div>
    </div>

    <el-pagination
      v-if="total > 10"
      v-model:current-page="page"
      :total="total" :page-size="10"
      layout="prev, pager, next"
      @current-change="fetchList"
      style="justify-content:center;margin-top:24px"
    />
  </div>
</template>

<style lang="scss" scoped>
.diary-page { max-width: 800px; margin: 0 auto; }
.section-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; h2 { font-size: 22px; font-weight: 600; } }
.mood-filter { margin-bottom: 16px; }
.empty-hint { text-align: center; padding: 60px 20px; color: var(--text-placeholder); }

.diary-list { display: flex; flex-direction: column; gap: 10px; }
.diary-card {
  display: flex; align-items: center; padding: 14px 18px; gap: 12px;
  cursor: pointer; transition: transform 0.2s;
  &:hover { transform: translateX(4px); box-shadow: var(--shadow-md); }
  .card-body { flex: 1; min-width: 0; }
  .card-top { display: flex; align-items: center; gap: 8px; margin-bottom: 4px; }
  .card-title { font-size: 16px; font-weight: 600; }
  .card-preview { font-size: 13px; color: var(--text-secondary); overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
  .card-meta { display: flex; gap: 16px; font-size: 12px; color: var(--text-placeholder); margin-top: 6px; }
  .card-actions { flex-shrink: 0; display: flex; gap: 4px; }
}

@media (max-width: 768px) {
  .diary-card { flex-direction: column; align-items: stretch; .card-actions { align-self: flex-end; } }
}
</style>
