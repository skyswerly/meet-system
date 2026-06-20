<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { datePlanApi } from '@/api/modules/dateplan'

const list = ref([])
const loading = ref(false)
const filter = ref('all')

const dialogVisible = ref(false)
const dialogTitle = ref('计划约会')
const isEdit = ref(false)
const saving = ref(false)

const emptyForm = () => ({
  id: null, title: '', location: '', planDate: '',
  budget: null, todoListText: '', notes: ''
})
const form = reactive(emptyForm())

async function fetchList() {
  loading.value = true
  try {
    const statusParam = filter.value === 'all' ? null : filter.value === 'done' ? 1 : filter.value === 'cancelled' ? 2 : 0
    const res = await datePlanApi.list(statusParam)
    list.value = res.data
  } catch { /* */ } finally { loading.value = false }
}

function openAdd() {
  Object.assign(form, emptyForm())
  dialogTitle.value = '计划约会'; isEdit.value = false; dialogVisible.value = true
}

function openEdit(item) {
  Object.assign(form, {
    id: item.id, title: item.title, location: item.location || '',
    planDate: item.planDate ? item.planDate.substring(0, 16) : '',
    budget: item.budget, todoListText: (item.todoList || []).join('\n'), notes: item.notes || ''
  })
  dialogTitle.value = '编辑约会'; isEdit.value = true; dialogVisible.value = true
}

async function handleSubmit() {
  if (!form.title.trim()) return ElMessage.warning('请输入约会标题')
  saving.value = true
  try {
    const payload = {
      title: form.title.trim(), location: form.location || null,
      planDate: form.planDate ? form.planDate.replace(' ', 'T') + ':00' : null,
      budget: form.budget, notes: form.notes || null,
      todoList: form.todoListText.trim() ? form.todoListText.trim().split('\n').filter(Boolean) : null
    }
    if (isEdit.value) await datePlanApi.update(form.id, payload)
    else await datePlanApi.create(payload)
    ElMessage.success(isEdit.value ? '已更新' : '已添加')
    dialogVisible.value = false
    await fetchList()
  } catch { /* */ } finally { saving.value = false }
}

async function handleDelete(item) {
  try {
    await ElMessageBox.confirm(`确定删除「${item.title}」？`, '删除确认', { type: 'warning' })
    await datePlanApi.delete(item.id)
    ElMessage.success('已删除')
    await fetchList()
  } catch { /* */ }
}

async function handleComplete(item) {
  try { await datePlanApi.complete(item.id); ElMessage.success('约会已完成！'); await fetchList() } catch { /* */ }
}

async function handleCancel(item) {
  try { await datePlanApi.cancel(item.id); ElMessage.success('已取消'); await fetchList() } catch { /* */ }
}

function statusClass(status) {
  return status === 0 ? 'pending' : status === 1 ? 'done' : 'cancelled'
}

function fmtDate(str) {
  if (!str) return ''
  const d = str.substring(0, 10)
  const [y, m, day] = d.split('-')
  return `${y}年${m}月${day}日`
}

const statusOptions = [
  { value: 'all', label: '全部' },
  { value: 'pending', label: '待进行' },
  { value: 'done', label: '已完成' },
  { value: 'cancelled', label: '已取消' }
]

onMounted(fetchList)
</script>

<template>
  <div class="dateplan-page">
    <div class="section-header">
      <h2 class="heart-dot">约会规划</h2>
      <el-button type="primary" size="small" round @click="openAdd">+ 计划约会</el-button>
    </div>
    <div class="tabs">
      <el-radio-group v-model="filter" size="small" @change="fetchList">
        <el-radio-button v-for="opt in statusOptions" :key="opt.value" :value="opt.value">{{ opt.label }}</el-radio-button>
      </el-radio-group>
    </div>

    <div v-if="loading" class="empty-hint"><p>加载中...</p></div>
    <div v-else-if="list.length === 0" class="empty-hint">
      <p>🗓️ 规划你们的下一次约会</p>
      <el-button type="primary" round @click="openAdd" style="margin-top:16px">+ 计划第一次约会</el-button>
    </div>

    <div v-else class="plan-list">
      <div v-for="item in list" :key="item.id" class="plan-card card-soft">
        <div class="card-body">
          <div class="card-top">
            <span class="card-title">{{ item.title }}</span>
            <span :class="['status-tag', statusClass(item.status)]">{{ item.statusDesc }}</span>
          </div>
          <div class="card-meta">
            <span v-if="item.location">📍 {{ item.location }}</span>
            <span v-if="item.planDate">📅 {{ fmtDate(item.planDate) }}</span>
            <span v-if="item.budget">💰 ¥{{ item.budget }}</span>
          </div>
          <div v-if="item.todoList?.length" class="card-todos">
            <span v-for="(t, i) in item.todoList" :key="i" class="todo-chip">☐ {{ t }}</span>
          </div>
          <div v-if="item.notes" class="card-notes">{{ item.notes }}</div>
        </div>
        <div class="card-actions" v-if="item.status === 0">
          <el-button size="small" type="success" @click="handleComplete(item)">完成</el-button>
          <el-button size="small" @click="openEdit(item)">编辑</el-button>
          <el-button size="small" type="warning" @click="handleCancel(item)">取消</el-button>
        </div>
      </div>
    </div>

    <!-- 添加/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px" :close-on-click-modal="false">
      <el-form :model="form" label-position="top" size="large">
        <el-form-item label="约会标题" required>
          <el-input v-model="form.title" maxlength="200" placeholder="例如：烛光晚餐" />
        </el-form-item>
        <el-form-item label="地点">
          <el-input v-model="form.location" maxlength="300" placeholder="约会地点" />
        </el-form-item>
        <el-form-item label="计划时间">
          <el-date-picker v-model="form.planDate" type="datetime" placeholder="选择时间"
            style="width:100%" format="YYYY-MM-DD HH:mm" value-format="YYYY-MM-DD HH:mm" />
        </el-form-item>
        <el-form-item label="预算 (¥)">
          <el-input-number v-model="form.budget" :min="0" :precision="2" style="width:100%" />
        </el-form-item>
        <el-form-item label="待办事项（每行一项）">
          <el-input v-model="form.todoListText" type="textarea" :rows="3" placeholder="订餐厅&#10;买花&#10;..." />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.notes" type="textarea" :rows="2" maxlength="200" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSubmit">{{ isEdit ? '保存' : '添加' }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style lang="scss" scoped>
.dateplan-page { max-width: 800px; margin: 0 auto; }
.section-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; h2 { font-size: 22px; font-weight: 600; } }
.tabs { margin-bottom: 24px; }
.empty-hint { text-align: center; padding: 60px 20px; color: var(--text-placeholder); }
.plan-list { display: flex; flex-direction: column; gap: 12px; }
.plan-card { display: flex; align-items: flex-start; padding: 16px 20px; gap: 16px;
  .card-body { flex: 1; min-width: 0; }
  .card-top { display: flex; align-items: center; gap: 8px; margin-bottom: 6px; }
  .card-title { font-size: 16px; font-weight: 600; }
  .card-meta { display: flex; flex-wrap: wrap; gap: 12px; font-size: 13px; color: var(--text-secondary); margin-bottom: 4px; }
  .card-todos { display: flex; flex-wrap: wrap; gap: 6px; margin-top: 6px; }
  .todo-chip { font-size: 12px; background: var(--bg-hover); padding: 2px 8px; border-radius: 4px; color: var(--text-secondary); }
  .card-notes { font-size: 12px; color: var(--text-placeholder); margin-top: 6px; }
  .card-actions { flex-shrink: 0; display: flex; gap: 6px; }
}
.status-tag { font-size: 11px; padding: 2px 8px; border-radius: 10px;
  &.pending { background: #fef5e0; color: #c99a3e; }
  &.done { background: #e8f5ee; color: #5a9a75; }
  &.cancelled { background: #fde8ef; color: #999; }
}
@media (max-width: 768px) { .plan-card { flex-direction: column; .card-actions { width: 100%; justify-content: flex-end; } } }
</style>
