<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { wishApi } from '@/api/modules/wish'
import OssUpload from '@/components/common/OssUpload.vue'
import ImagePreview from '@/components/common/ImagePreview.vue'
import ImageCarousel from '@/components/common/ImageCarousel.vue'

const list = ref([])
const loading = ref(false)
const filter = ref('all')

const dialogVisible = ref(false)
const dialogTitle = ref('添加愿望')
const isEdit = ref(false)
const saving = ref(false)
const form = reactive({ id: null, title: '', description: '' })

// 完成打卡弹窗
const completeDialog = ref(false)
const completeForm = reactive({ wishId: null, imageKeys: [], completedNote: '' })

// 已完成愿望详情弹窗
const detailDialog = ref(false)
const detailWish = ref(null)

function openDetail(item) {
  detailWish.value = item
  detailDialog.value = true
}

async function fetchList() {
  loading.value = true
  try {
    const statusParam = filter.value === 'all' ? null : filter.value === 'done' ? 1 : 0
    const res = await wishApi.list(statusParam)
    list.value = res.data
  } catch { /* */ } finally { loading.value = false }
}

function openAdd() {
  Object.assign(form, { id: null, title: '', description: '' })
  dialogTitle.value = '添加愿望'; isEdit.value = false; dialogVisible.value = true
}

function openEdit(item) {
  Object.assign(form, { id: item.id, title: item.title, description: item.description || '' })
  dialogTitle.value = '编辑愿望'; isEdit.value = true; dialogVisible.value = true
}

async function handleSubmit() {
  if (!form.title.trim()) return ElMessage.warning('请输入愿望标题')
  saving.value = true
  try {
    const payload = { title: form.title.trim(), description: form.description || null }
    if (isEdit.value) await wishApi.update(form.id, payload)
    else await wishApi.create(payload)
    ElMessage.success(isEdit.value ? '已更新' : '已添加')
    dialogVisible.value = false
    await fetchList()
  } catch { /* */ } finally { saving.value = false }
}

async function handleDelete(item) {
  try {
    await ElMessageBox.confirm(`确定删除「${item.title}」？`, '删除确认', { type: 'warning' })
    await wishApi.delete(item.id)
    ElMessage.success('已删除')
    await fetchList()
  } catch { /* */ }
}

function openComplete(item) {
  completeForm.wishId = item.id
  completeForm.imageKeys = []
  completeForm.completedNote = ''
  completeDialog.value = true
}

async function handleComplete() {
  try {
    const keys = completeForm.imageKeys.map(k => typeof k === 'object' ? k.ossKey : k).filter(Boolean)
    await wishApi.complete(completeForm.wishId, {
      completedImageKeys: keys.length > 0 ? keys : null,
      completedNote: completeForm.completedNote || null
    })
    ElMessage.success('愿望打卡成功！')
    completeDialog.value = false
    await fetchList()
  } catch { /* */ }
}

onMounted(fetchList)
</script>

<template>
  <div class="wish-page">
    <div class="section-header">
      <h2 class="heart-dot">愿望清单</h2>
      <el-button type="primary" size="small" round @click="openAdd">+ 添加愿望</el-button>
    </div>
    <div class="tabs">
      <el-radio-group v-model="filter" size="small" @change="fetchList">
        <el-radio-button value="all">全部</el-radio-button>
        <el-radio-button value="pending">待完成</el-radio-button>
        <el-radio-button value="done">已完成</el-radio-button>
      </el-radio-group>
    </div>

    <div v-if="loading" class="empty-hint"><p>加载中...</p></div>
    <div v-else-if="list.length === 0" class="empty-hint">
      <p>⭐ 写下你们想一起做的事吧</p>
      <el-button type="primary" round @click="openAdd" style="margin-top:16px">+ 添加第一个愿望</el-button>
    </div>

    <div v-else class="wish-list">
      <div v-for="item in list" :key="item.id" class="wish-card card-soft"
           :class="{ done: item.status === 1, clickable: item.status === 1 }"
           @click="item.status === 1 && openDetail(item)">
        <div class="card-body">
          <div class="card-top">
            <span class="card-title">{{ item.title }}</span>
            <span :class="['status-tag', item.status === 1 ? 'done' : 'pending']">{{ item.statusDesc }}</span>
          </div>
          <div v-if="item.description" class="card-desc">{{ item.description }}</div>
          <div v-if="item.status === 1" class="card-completed">
            <div v-if="item.completedImageUrls?.length" class="wish-imgs">
              <ImagePreview v-for="(url, i) in item.completedImageUrls" :key="i" :src="url" class="wish-img" :show-hint="false" />
            </div>
            <ImagePreview v-else-if="item.completedImageUrl" :src="item.completedImageUrl" class="wish-img" :show-hint="false" />
            <span v-if="item.completedNote">💬 {{ item.completedNote }}</span>
            <span class="completed-time">{{ item.completedAt?.substring(0,10) }}</span>
          </div>
        </div>
        <div class="card-actions" v-if="item.status === 0">
          <el-button size="small" type="success" @click.stop="openComplete(item)">打卡</el-button>
          <el-button size="small" @click.stop="openEdit(item)">编辑</el-button>
          <el-button size="small" type="danger" @click.stop="handleDelete(item)">删除</el-button>
        </div>
      </div>
    </div>

    <!-- 添加/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="440px" :close-on-click-modal="false">
      <el-form :model="form" label-position="top" size="large">
        <el-form-item label="愿望标题" required>
          <el-input v-model="form.title" maxlength="200" placeholder="例如：一起看一场日出" />
        </el-form-item>
        <el-form-item label="详细描述">
          <el-input v-model="form.description" type="textarea" :rows="3" maxlength="500" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSubmit">{{ isEdit ? '保存' : '添加' }}</el-button>
      </template>
    </el-dialog>

    <!-- 已完成愿望详情弹窗 -->
    <el-dialog v-model="detailDialog" title="愿望详情" width="520px" :close-on-click-modal="false">
      <template v-if="detailWish">
        <div class="detail-body">
          <ImageCarousel v-if="detailWish.completedImageUrls?.length"
                         :images="detailWish.completedImageUrls" height="340px" />
          <ImagePreview v-else-if="detailWish.completedImageUrl" :src="detailWish.completedImageUrl"
                        class="detail-img" :show-hint="false" />
          <h2 class="detail-title" style="margin-top:16px">✅ {{ detailWish.title }}</h2>
          <p v-if="detailWish.description" class="detail-desc">{{ detailWish.description }}</p>
          <div class="detail-meta">
            <span v-if="detailWish.completedNote">💬 {{ detailWish.completedNote }}</span>
            <span class="detail-time">完成于 {{ detailWish.completedAt?.substring(0,10) }}</span>
          </div>
        </div>
      </template>
    </el-dialog>

    <!-- 完成打卡弹窗 -->
    <el-dialog v-model="completeDialog" title="愿望打卡" width="440px">
      <el-form label-position="top" size="large">
        <el-form-item label="打卡照片（可选）">
          <OssUpload v-model="completeForm.imageKeys" accept="image/*" :max-size-MB="10" fileType="WISH" />
        </el-form-item>
        <el-form-item label="完成感言">
          <el-input v-model="completeForm.completedNote" type="textarea" :rows="2" maxlength="200" show-word-limit placeholder="说说完成这个愿望的感受..." />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="completeDialog = false">取消</el-button>
        <el-button type="primary" @click="handleComplete">确认打卡</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style lang="scss" scoped>
.wish-page { max-width: 800px; margin: 0 auto; }
.section-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; h2 { font-size: 22px; font-weight: 600; } }
.tabs { margin-bottom: 24px; }
.empty-hint { text-align: center; padding: 60px 20px; color: var(--text-placeholder); }
.wish-list { display: flex; flex-direction: column; gap: 12px; }
.wish-card {
  display: flex; align-items: center; padding: 16px 20px; gap: 16px;
  &.done { opacity: 0.85; }
  &.clickable { cursor: pointer; transition: transform 0.2s, box-shadow 0.2s; &:hover { transform: translateY(-1px); box-shadow: var(--shadow-md); } }
  .card-body { flex: 1; min-width: 0; }
  .card-top { display: flex; align-items: center; gap: 8px; margin-bottom: 4px; }
  .card-title { font-size: 16px; font-weight: 600; }
  .card-desc { font-size: 13px; color: var(--text-secondary); margin-top: 4px; }
  .card-completed { margin-top: 6px; font-size: 12px; color: var(--text-placeholder); display: flex; flex-wrap: wrap; gap: 8px; align-items: center; }
  .wish-imgs { display: flex; gap: 6px; flex-wrap: wrap; }
  .wish-img { width: 60px; height: 60px; border-radius: 8px; overflow: hidden; flex-shrink: 0; }
  .completed-time { color: var(--color-success); }

.detail-body { text-align: center; }
.detail-imgs { display: flex; flex-wrap: wrap; gap: 8px; justify-content: center; margin-bottom: 20px; }
.detail-img { width: 100%; max-height: 360px; border-radius: 12px; overflow: hidden; margin-bottom: 20px;
  :deep(img) { object-fit: contain; width: 100%; max-height: 360px; }
}
.detail-imgs .detail-img { width: calc(50% - 4px); margin-bottom: 0; }
.detail-title { font-size: 20px; font-weight: 700; margin-bottom: 8px; }
.detail-desc { font-size: 14px; color: var(--text-secondary); margin-bottom: 12px; }
.detail-meta { display: flex; justify-content: center; gap: 16px; font-size: 13px; color: var(--text-placeholder); }
.detail-time { color: var(--color-success); }
  .card-actions { flex-shrink: 0; display: flex; gap: 6px; }
}
.status-tag { font-size: 11px; padding: 2px 8px; border-radius: 10px;
  &.pending { background: #fef5e0; color: #c99a3e; }
  &.done { background: #e8f5ee; color: #5a9a75; }
}
@media (max-width: 768px) { .wish-card { flex-direction: column; align-items: stretch; .card-actions { justify-content: flex-end; } } }
</style>
