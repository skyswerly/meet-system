<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { anniversaryApi } from '@/api/modules/anniversary'

const list = ref([])
const loading = ref(false)
const showUpcomingOnly = ref(false)
const upcomingDays = ref(30)

const dialogVisible = ref(false)
const dialogTitle = ref('添加纪念日')
const isEdit = ref(false)
const saving = ref(false)
const formRef = ref(null)

const defaultForm = () => ({
  id: null, title: '', date: '', type: 'CUSTOM',
  repeatYearly: true,
  remindEnabled: false,
  remindBeforeDays: 1,
  notes: ''
})
const form = reactive(defaultForm())

const typeOptions = [
  { value: 'LOVE_DATE', label: '💕 恋爱日' },
  { value: 'BIRTHDAY',  label: '🎂 生日' },
  { value: 'FESTIVAL',  label: '🎉 节日' },
  { value: 'MEET_DATE', label: '💌 见面日' },
  { value: 'CUSTOM',    label: '✨ 自定义' }
]

const typeClassMap = {
  LOVE_DATE: 'type-love', BIRTHDAY: 'type-birthday',
  FESTIVAL: 'type-festival', MEET_DATE: 'type-meet', CUSTOM: 'type-custom'
}

const upcomingList = computed(() => {
  if (!showUpcomingOnly.value) return list.value
  return list.value.filter(a => a.daysUntil != null && a.daysUntil >= 0 && a.daysUntil <= upcomingDays.value)
})

async function fetchList() {
  loading.value = true
  try { const res = await anniversaryApi.list(); list.value = res.data || [] }
  catch (e) { console.error('Failed to load anniversaries:', e) }
  finally { loading.value = false }
}

function openAdd() {
  Object.assign(form, defaultForm())
  dialogTitle.value = '添加纪念日'; isEdit.value = false; dialogVisible.value = true
}

function openEdit(item) {
  Object.assign(form, {
    id: item.id, title: item.title, date: item.date, type: item.type,
    repeatYearly: item.repeatYearly === 1,
    remindEnabled: item.remindEnabled === 1,
    remindBeforeDays: item.remindBeforeDays || 0,
    notes: item.notes || ''
  })
  dialogTitle.value = '编辑纪念日'; isEdit.value = true; dialogVisible.value = true
}

async function handleSubmit() {
  if (!form.title.trim()) return ElMessage.warning('请输入纪念日名称')
  if (!form.date) return ElMessage.warning('请选择日期')
  saving.value = true
  try {
    const payload = {
      title: form.title.trim(), date: form.date, type: form.type,
      repeatYearly: form.repeatYearly ? 1 : 0,
      remindEnabled: form.remindEnabled ? 1 : 0,
      remindBeforeDays: form.remindEnabled ? form.remindBeforeDays : 0,
      notes: form.notes || null
    }
    if (isEdit.value) {
      await anniversaryApi.update(form.id, payload)
      ElMessage.success('纪念日已更新')
    } else {
      await anniversaryApi.create(payload)
      ElMessage.success('纪念日已添加')
    }
    dialogVisible.value = false
    await fetchList()
  } catch (e) { console.error('Save anniversary failed:', e) }
  finally { saving.value = false }
}

async function handleDelete(item) {
  try {
    await ElMessageBox.confirm(
      `确定删除「${item.title}」？删除后不可恢复。`,
      '删除确认',
      { confirmButtonText: '确认删除', cancelButtonText: '取消', type: 'warning' }
    )
    await anniversaryApi.delete(item.id)
    ElMessage.success('已删除')
    await fetchList()
  } catch (e) { if (e !== 'cancel') console.error('Delete failed:', e) }
}

function daysLabel(days) {
  if (days == null) return ''
  if (days === 0) return '🎉 就是今天！'
  if (days > 0) return `还有 ${days} 天`
  return `已过 ${Math.abs(days)} 天`
}

function daysClass(days) {
  if (days == null) return ''
  if (days === 0) return 'day-today'
  if (days > 0 && days <= 7) return 'day-soon'
  if (days > 0) return 'day-upcoming'
  return 'day-past'
}

onMounted(fetchList)
</script>

<template>
  <div class="anniversary-page">
    <div class="section-header">
      <h2 class="heart-dot">纪念日</h2>
      <div class="header-actions">
        <el-switch v-model="showUpcomingOnly" active-text="近期" inactive-text="全部" size="small" style="margin-right:12px" />
        <el-button type="primary" size="small" round @click="openAdd">+ 添加纪念日</el-button>
      </div>
    </div>

    <div v-if="loading" class="loading-hint"><p>加载中...</p></div>
    <div v-else-if="list.length === 0" class="empty-hint">
      <p>💫 还没有纪念日</p>
      <p class="sub">添加你们的重要日子，一起倒数期待</p>
      <el-button type="primary" round @click="openAdd" style="margin-top:16px">+ 添加第一个纪念日</el-button>
    </div>

    <div v-else class="anniversary-list">
      <div v-for="item in upcomingList" :key="item.id" class="anniversary-card card-soft">
        <div class="card-left">
          <span :class="['type-badge', typeClassMap[item.type]]">{{ item.typeDesc || item.type }}</span>
        </div>
        <div class="card-body">
          <div class="card-top">
            <span class="card-title">{{ item.title }}</span>
            <span v-if="item.repeatYearly" class="repeat-tag">每年</span>
          </div>
          <div class="card-date">{{ item.thisYearDate }}</div>
          <div v-if="item.notes" class="card-notes">{{ item.notes }}</div>
        </div>
        <div class="card-right">
          <span :class="['days-badge', daysClass(item.daysUntil)]">{{ daysLabel(item.daysUntil) }}</span>
          <div class="card-actions">
            <el-button type="primary" plain size="small" @click="openEdit(item)">
              <el-icon><Edit /></el-icon> 编辑
            </el-button>
            <el-button type="danger" plain size="small" @click="handleDelete(item)">
              <el-icon><Delete /></el-icon> 删除
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <div v-if="showUpcomingOnly && upcomingList.length === 0 && list.length > 0" class="empty-hint">
      <p>📅 未来 {{ upcomingDays }} 天内没有纪念日</p>
    </div>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="480px" :close-on-click-modal="false" destroy-on-close>
      <el-form ref="formRef" :model="form" label-position="top" size="large">
        <el-form-item label="纪念日名称" required>
          <el-input v-model="form.title" maxlength="50" placeholder="例如：我们在一起的日子" />
        </el-form-item>
        <el-form-item label="日期" required>
          <el-date-picker v-model="form.date" type="date" placeholder="选择日期"
            style="width:100%" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="form.type" style="width:100%">
            <el-option v-for="opt in typeOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="每年重复提醒">
          <el-switch v-model="form.repeatYearly" />
        </el-form-item>
        <el-form-item label="开启邮件提醒">
          <el-switch v-model="form.remindEnabled" />
        </el-form-item>
        <el-form-item v-if="form.remindEnabled" label="提前几天提醒">
          <el-input-number v-model="form.remindBeforeDays" :min="0" :max="30" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.notes" type="textarea" :rows="2" maxlength="200" show-word-limit placeholder="纪念日的小故事..." />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSubmit">
          {{ isEdit ? '保存修改' : '添加' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style lang="scss" scoped>
.anniversary-page { max-width: 800px; margin: 0 auto; }
.section-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px;
  h2 { font-size: 22px; font-weight: 600; }
  .header-actions { display: flex; align-items: center; }
}
.loading-hint, .empty-hint { text-align: center; padding: 60px 20px; color: var(--text-placeholder);
  .sub { font-size: 13px; color: var(--text-secondary); margin-top: 4px; }
}
.anniversary-list { display: flex; flex-direction: column; gap: 12px; }
.anniversary-card {
  display: flex; align-items: center; padding: 16px 20px; gap: 16px;
  transition: transform 0.2s, box-shadow 0.2s;
  &:hover { transform: translateY(-1px); box-shadow: var(--shadow-md); }
  .card-left { flex-shrink: 0; }
  .card-body { flex: 1; min-width: 0; }
  .card-right { flex-shrink: 0; text-align: right; display: flex; flex-direction: column; align-items: flex-end; gap: 8px; }
  .card-top { display: flex; align-items: center; gap: 8px; margin-bottom: 4px; }
  .card-title { font-size: 16px; font-weight: 600; }
  .repeat-tag { font-size: 11px; background: var(--color-secondary-light); color: var(--color-secondary); padding: 2px 6px; border-radius: 4px; }
  .card-date { font-size: 13px; color: var(--text-secondary); }
  .card-notes { font-size: 12px; color: var(--text-placeholder); margin-top: 4px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
  .card-actions { display: flex; gap: 6px; }
}
.type-badge { font-size: 12px; padding: 4px 10px; border-radius: 20px; white-space: nowrap;
  &.type-love    { background: #fde8ef; color: #d4859a; }
  &.type-birthday { background: #e8f0fb; color: #6a8fb8; }
  &.type-festival { background: #fef5e0; color: #c99a3e; }
  &.type-meet    { background: #e8f5ee; color: #5a9a75; }
  &.type-custom  { background: #f2e8f5; color: #8a6fa8; }
}
.days-badge { font-size: 13px; font-weight: 600; white-space: nowrap;
  &.day-today    { color: #d4859a; }
  &.day-soon     { color: #c99a3e; }
  &.day-upcoming { color: var(--color-secondary); }
  &.day-past     { color: var(--text-placeholder); font-weight: 400; }
}
@media (max-width: 768px) {
  .section-header { flex-direction: column; align-items: flex-start; gap: 12px; }
  .anniversary-card { flex-direction: column; align-items: flex-start;
    .card-right { flex-direction: row; align-items: center; width: 100%; justify-content: space-between; }
  }
}
</style>
