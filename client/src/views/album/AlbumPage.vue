<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { albumApi } from '@/api/modules/album'

const router = useRouter()
const list = ref([])
const total = ref(0)
const page = ref(1)
const loading = ref(false)

const dialogVisible = ref(false)
const isEdit = ref(false)
const saving = ref(false)
const form = reactive({ id: null, name: '', description: '' })

async function fetchList() {
  loading.value = true
  try {
    const res = await albumApi.page({ page: page.value, size: 20 })
    list.value = res.data.records || []
    total.value = res.data.total || 0
  } catch { /* */ } finally { loading.value = false }
}

function openCreate() {
  Object.assign(form, { id: null, name: '', description: '' })
  isEdit.value = false; dialogVisible.value = true
}

function openEdit(item) {
  Object.assign(form, { id: item.id, name: item.name, description: item.description || '' })
  isEdit.value = true; dialogVisible.value = true
}

async function handleSubmit() {
  if (!form.name.trim()) return ElMessage.warning('请输入相册名称')
  saving.value = true
  try {
    const payload = { name: form.name.trim(), description: form.description || null }
    if (isEdit.value) await albumApi.update(form.id, payload)
    else await albumApi.create(payload)
    ElMessage.success(isEdit.value ? '已更新' : '已创建')
    dialogVisible.value = false
    await fetchList()
  } catch { /* */ } finally { saving.value = false }
}

async function handleDelete(item) {
  try {
    await ElMessageBox.confirm(`确定删除「${item.name}」及其所有照片？`, '删除确认', { type: 'warning' })
    await albumApi.delete(item.id)
    ElMessage.success('已删除')
    await fetchList()
  } catch { /* */ }
}

function goDetail(id) { router.push(`/album/${id}`) }

onMounted(fetchList)
</script>

<template>
  <div class="album-page">
    <div class="section-header">
      <h2 class="heart-dot">我们的相册</h2>
      <el-button type="primary" size="small" round @click="openCreate">+ 新建相册</el-button>
    </div>

    <div v-if="loading" class="empty-hint"><p>加载中...</p></div>
    <div v-else-if="list.length === 0" class="empty-hint">
      <p>📸 创建相册，收藏你们的每一张照片</p>
      <el-button type="primary" round @click="openCreate" style="margin-top:16px">+ 新建第一个相册</el-button>
    </div>

    <div v-else class="album-grid">
      <div v-for="item in list" :key="item.id" class="album-card card-soft" @click="goDetail(item.id)">
        <div class="album-cover">
          <img v-if="item.latestThumbnail" :src="item.latestThumbnail" alt="" />
          <div v-else class="cover-placeholder">📷</div>
        </div>
        <div class="album-info">
          <span class="album-name">{{ item.name }}</span>
          <span class="album-count">{{ item.itemCount || 0 }} 张</span>
        </div>
        <div class="album-actions" @click.stop>
          <el-button type="primary" plain size="small" @click="openEdit(item)"><el-icon><Edit /></el-icon> 编辑</el-button>
          <el-button type="danger" plain size="small" @click="handleDelete(item)"><el-icon><Delete /></el-icon> 删除</el-button>
        </div>
      </div>
    </div>

    <el-pagination
      v-if="total > 20"
      v-model:current-page="page"
      :total="total"
      :page-size="20"
      layout="prev, pager, next"
      @current-change="fetchList"
      style="justify-content:center;margin-top:24px"
    />

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑相册' : '新建相册'" width="420px" :close-on-click-modal="false">
      <el-form :model="form" label-position="top" size="large">
        <el-form-item label="相册名称" required>
          <el-input v-model="form.name" maxlength="100" placeholder="例如：我们的第一次旅行" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="2" maxlength="200" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSubmit">{{ isEdit ? '保存' : '创建' }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style lang="scss" scoped>
.album-page { max-width: 900px; margin: 0 auto; }
.section-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px; h2 { font-size: 22px; font-weight: 600; } }
.empty-hint { text-align: center; padding: 60px 20px; color: var(--text-placeholder); }

.album-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 16px;
}

.album-card {
  position: relative;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
  &:hover { transform: translateY(-2px); box-shadow: var(--shadow-md); }
  .album-cover {
    aspect-ratio: 1;
    overflow: hidden;
    border-radius: var(--radius-md) var(--radius-md) 0 0;
    background: var(--bg-hover);
    img { width: 100%; height: 100%; object-fit: cover; display: block; }
    .cover-placeholder {
      width: 100%; height: 100%;
      display: flex; align-items: center; justify-content: center;
      font-size: 40px; color: var(--text-placeholder);
    }
  }
  .album-info {
    padding: 12px 16px;
    display: flex; justify-content: space-between; align-items: center;
    .album-name { font-size: 15px; font-weight: 600; }
    .album-count { font-size: 12px; color: var(--text-secondary); }
  }
  .album-actions {
    padding: 0 16px 12px;
    display: flex; gap: 6px;
  }
}

@media (max-width: 768px) {
  .album-grid { grid-template-columns: repeat(2, 1fr); gap: 10px; }
}
</style>
