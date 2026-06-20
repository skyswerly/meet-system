<script setup>
import { ref, reactive } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { useThemeStore } from '@/stores/theme'
import { profileApi } from '@/api/modules/profile'
import { isValidEmail, isAllowedImage, isFileSizeValid } from '@/utils/validate'
import { uploadFileToOss } from '@/utils/upload'
import { ElMessage, ElMessageBox } from 'element-plus'

const authStore = useAuthStore()
const themeStore = useThemeStore()

const saving = ref(false)
const avatarUploading = ref(false)
const editing = ref(false)

const form = reactive({
  nickname: authStore.userInfo?.nickname || '',
  email: authStore.userInfo?.email || ''
})

function startEdit() {
  form.nickname = authStore.userInfo?.nickname || ''
  form.email = authStore.userInfo?.email || ''
  editing.value = true
}
function cancelEdit() {
  editing.value = false
}

/** 修改密码弹窗 */
const passwordDialog = reactive({
  visible: false,
  oldPassword: '',
  newPassword: '',
  confirmPassword: '',
  changing: false
})

/** 头像上传 */
const avatarInput = ref(null)

function triggerAvatarUpload() {
  avatarInput.value?.click()
}

async function handleAvatarChange(e) {
  const file = e.target.files?.[0]
  if (!file) return

  if (!isAllowedImage(file)) {
    return ElMessage.error('仅支持 JPG / PNG / GIF / WebP 格式')
  }
  if (!isFileSizeValid(file, 2)) {
    return ElMessage.error('头像大小不能超过 2MB')
  }

  avatarUploading.value = true
  try {
    const result = await uploadFileToOss(file, 'AVATAR', (pct) => {
      if (pct === 100) ElMessage.success('头像上传完成')
    })
    // 更新用户头像字段
    await profileApi.updateProfile({ avatarUrl: result.ossKey })
    await authStore.refreshUserInfo()
    ElMessage.success('头像已更新')
  } catch {
    // 拦截器已处理
  } finally {
    avatarUploading.value = false
  }
}

/** 保存个人资料 */
async function handleUpdateProfile() {
  if (!form.nickname.trim()) {
    return ElMessage.warning('昵称不能为空')
  }
  if (form.email && !isValidEmail(form.email)) {
    return ElMessage.warning('邮箱格式不正确')
  }
  saving.value = true
  try {
    await profileApi.updateProfile({
      nickname: form.nickname.trim(),
      email: form.email.trim() || null
    })
    await authStore.refreshUserInfo()
    editing.value = false
    ElMessage.success('资料已更新')
  } catch {
    // 错误已在拦截器中处理
  } finally {
    saving.value = false
  }
}

/** 打开密码弹窗 */
function openPasswordDialog() {
  passwordDialog.oldPassword = ''
  passwordDialog.newPassword = ''
  passwordDialog.confirmPassword = ''
  passwordDialog.changing = false
  passwordDialog.visible = true
}

/** 修改密码 */
async function handleChangePassword() {
  if (!passwordDialog.oldPassword) {
    return ElMessage.warning('请输入原密码')
  }
  if (passwordDialog.newPassword.length < 6) {
    return ElMessage.warning('新密码至少 6 位')
  }
  if (passwordDialog.newPassword !== passwordDialog.confirmPassword) {
    return ElMessage.warning('两次输入的新密码不一致')
  }
  passwordDialog.changing = true
  try {
    await profileApi.changePassword({
      oldPassword: passwordDialog.oldPassword,
      newPassword: passwordDialog.newPassword
    })
    ElMessage.success('密码修改成功，请重新登录')
    passwordDialog.visible = false
    setTimeout(() => authStore.logout(), 1500)
  } catch {
    // 错误已在拦截器中处理
  } finally {
    passwordDialog.changing = false
  }
}

function handleToggleTheme() {
  themeStore.toggle()
  ElMessage.success(`已切换为${themeStore.mode === 'dark' ? '夜间' : '浅色'}模式`)
}
</script>

<template>
  <div class="profile-page">
    <!-- Left: Profile Card -->
    <aside class="profile-sidebar">
      <div class="profile-card">
        <div class="avatar-wrapper" :class="{ uploading: avatarUploading }" @click="triggerAvatarUpload">
          <el-avatar :size="88" :src="authStore.userInfo?.avatarUrl" />
          <div class="avatar-overlay">
            <span v-if="avatarUploading">上传中...</span>
            <span v-else>更换</span>
          </div>
        </div>
        <input ref="avatarInput" type="file" accept="image/jpeg,image/png,image/gif,image/webp"
               style="display:none" @change="handleAvatarChange" />
        <h3 class="profile-name">{{ authStore.userInfo?.nickname }}</h3>
        <p class="profile-handle">@{{ authStore.userInfo?.username }}</p>
        <button class="logout-link" @click="authStore.logout()">退出登录</button>
      </div>
    </aside>

    <!-- Right: Settings -->
    <section class="profile-main">
      <div class="settings-panel">
        <div class="section-header-row">
          <h4 class="section-title">基本信息</h4>
          <button v-if="!editing" class="edit-btn" @click="startEdit">
            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M17 3a2.83 2.83 0 1 1 4 4L7.5 20.5 2 22l1.5-5.5Z"/></svg>
            编辑资料
          </button>
        </div>

        <!-- View mode -->
        <div v-if="!editing" class="info-display">
          <div class="info-row">
            <span class="info-label">昵称</span>
            <span class="info-value">{{ authStore.userInfo?.nickname }}</span>
          </div>
          <div class="info-row">
            <span class="info-label">邮箱</span>
            <span class="info-value">{{ authStore.userInfo?.email || '未设置' }}</span>
          </div>
        </div>

        <!-- Edit mode -->
        <el-form v-else :model="form" label-position="top" size="large" @submit.prevent="handleUpdateProfile">
          <el-form-item label="昵称">
            <el-input v-model="form.nickname" maxlength="50" placeholder="你的昵称" />
          </el-form-item>
          <el-form-item label="邮箱">
            <el-input v-model="form.email" placeholder="用于纪念日提醒" />
          </el-form-item>
          <div class="edit-actions">
            <button type="button" class="cancel-btn" @click="cancelEdit">取消</button>
            <button type="button" class="save-btn" :disabled="saving" @click="handleUpdateProfile">
              {{ saving ? '保存中...' : '保存' }}
            </button>
          </div>
        </el-form>

        <h4 class="section-title" style="margin-top:36px">安全与偏好</h4>
        <div class="setting-list">
          <div class="setting-row" @click="openPasswordDialog">
            <span>修改密码</span>
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="9 18 15 12 9 6"/></svg>
          </div>
          <div class="setting-row" @click="handleToggleTheme">
            <span>切换主题</span>
            <span class="setting-val">{{ themeStore.mode === 'light' ? '☀️ 浅色' : '🌙 夜间' }}</span>
          </div>
        </div>
      </div>
    </section>

    <!-- 修改密码弹窗 -->
    <el-dialog v-model="passwordDialog.visible" title="修改密码" width="400px" :close-on-click-modal="false">
      <el-form label-position="top" size="large">
        <el-form-item label="原密码">
          <el-input v-model="passwordDialog.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="passwordDialog.newPassword" type="password" show-password placeholder="至少 6 位" />
        </el-form-item>
        <el-form-item label="确认新密码">
          <el-input v-model="passwordDialog.confirmPassword" type="password" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="passwordDialog.visible = false">取消</el-button>
        <el-button type="primary" :loading="passwordDialog.changing" @click="handleChangePassword">确认修改</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style lang="scss" scoped>
.profile-page {
  max-width: 900px; margin: 0 auto;
  display: grid; grid-template-columns: 1fr 2fr; gap: 32px; align-items: start;
  @media (max-width: 768px) { grid-template-columns: 1fr; gap: 20px; }
}

// ── Left: Profile Card ──
.profile-sidebar {
  .profile-card {
    background: var(--bg-card); border-radius: 16px;
    padding: 40px 24px 24px; text-align: center;
    box-shadow: var(--shadow-sm);
  }
  .avatar-wrapper {
    position: relative; cursor: pointer; border-radius: 50%;
    overflow: hidden; display: inline-block;
    &:hover .avatar-overlay { opacity: 1; }
    &.uploading { pointer-events: none; }
  }
  .avatar-overlay {
    position: absolute; inset: 0;
    background: var(--bg-mask);
    display: flex; align-items: center; justify-content: center;
    color: #fff; font-size: 12px; opacity: 0;
    transition: opacity 0.3s; border-radius: 50%;
  }
  .profile-name { font-size: 20px; font-weight: 700; margin-top: 16px; }
  .profile-handle { font-size: 13px; color: var(--text-placeholder); margin-top: 4px; }
  .logout-link {
    margin-top: 28px; background: none; border: none; cursor: pointer;
    font-size: 13px; color: var(--color-danger); opacity: 0.6;
    transition: opacity 0.2s; padding: 4px 0;
    &:hover { opacity: 1; }
  }
}

// ── Right: Settings Panel ──
.profile-main {
  .settings-panel {
    background: var(--bg-card); border-radius: 16px;
    padding: 32px; box-shadow: var(--shadow-sm);
  }
  .section-title {
    font-size: 13px; font-weight: 600; text-transform: uppercase;
    letter-spacing: 1px; color: var(--text-placeholder); margin-bottom: 20px;
  }
  // Section header with edit button
  .section-header-row {
    display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px;
  }
  .edit-btn {
    display: inline-flex; align-items: center; gap: 5px;
    background: transparent; border: 1px solid rgba(128,128,128,0.25); border-radius: 8px;
    color: var(--text-secondary); font-size: 13px; padding: 6px 14px; cursor: pointer;
    transition: all 0.2s ease;
    &:hover { border-color: var(--color-primary); color: var(--color-primary); }
  }

  // Static info display
  .info-display { margin-bottom: 4px; }
  .info-row {
    display: flex; align-items: center; gap: 16px; padding: 16px 0;
    border-bottom: 1px solid rgba(128,128,128,0.06);
    &:last-child { border-bottom: none; }
    .info-label {
      width: 48px; flex-shrink: 0;
      font-size: 14px; color: rgba(128,128,128,0.5);
    }
    .info-value { font-size: 16px; color: var(--text-primary); }
  }

  // Edit mode form
  :deep(.el-form-item) { margin-bottom: 20px; }
  :deep(.el-form-item__label) {
    font-size: 12px; color: rgba(128,128,128,0.7); margin-bottom: 4px; font-weight: 400;
  }
  :deep(.el-input__inner) {
    background: transparent; color: var(--text-primary);
    border: none; border-bottom: 1px solid rgba(128,128,128,0.2);
    border-radius: 0; padding: 8px 0; height: 42px; font-size: 15px;
    transition: border-color 0.2s ease;
    &:hover { border-bottom-color: rgba(128,128,128,0.4); }
    &:focus { border-bottom-color: var(--color-primary); box-shadow: none; }
  }
  .edit-actions {
    display: flex; gap: 10px; margin-top: 16px;
    .cancel-btn {
      padding: 8px 20px; border-radius: 8px; border: 1px solid rgba(128,128,128,0.2);
      background: transparent; color: var(--text-secondary); font-size: 14px; cursor: pointer;
      transition: all 0.2s;
      &:hover { border-color: rgba(128,128,128,0.4); }
    }
    .save-btn {
      padding: 8px 20px; border-radius: 8px; border: none;
      background: var(--color-primary-dark); color: #fff; font-size: 14px; cursor: pointer;
      transition: all 0.2s;
      &:hover { background: var(--color-primary); transform: scale(1.03); }
      &:disabled { opacity: 0.6; cursor: not-allowed; transform: none; }
    }
  }
  // Setting list rows
  .setting-list { margin-top: 4px; }
  .setting-row {
    display: flex; justify-content: space-between; align-items: center;
    padding: 14px 0; cursor: pointer;
    border-bottom: 1px solid rgba(128,128,128,0.08);
    font-size: 14px; color: var(--text-primary);
    transition: background 0.15s; margin: 0 -12px; padding: 14px 12px; border-radius: 6px;
    &:last-child { border-bottom: none; }
    &:hover { background: rgba(128,128,128,0.04); }
    .setting-val { font-size: 13px; color: var(--text-secondary); }
    svg { color: var(--text-placeholder); }
  }
}
</style>
