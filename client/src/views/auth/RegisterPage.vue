<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { isValidUsername, isValidEmail } from '@/utils/validate'
import { ElMessage } from 'element-plus'

const router = useRouter()
const authStore = useAuthStore()

const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  nickname: '',
  email: ''
})

const validateUsername = (_rule, value, callback) => {
  if (!isValidUsername(value)) {
    callback(new Error('用户名需 2-50 个字符，支持中英文'))
  } else {
    callback()
  }
}

const validateConfirmPassword = (_rule, value, callback) => {
  if (value !== form.password) {
    callback(new Error('两次密码输入不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { validator: validateUsername, trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 100, message: '密码长度 6-100 位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' },
    { max: 50, message: '昵称最长 50 位', trigger: 'blur' }
  ]
}

async function handleRegister() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await authStore.register({
      username: form.username,
      password: form.password,
      nickname: form.nickname,
      email: form.email
    })
    ElMessage.success('注册成功！请登录 💕')
    router.push({ name: 'Login' })
  } catch {
    // 错误已在拦截器中处理
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="auth-page">
    <div class="auth-card glass-panel">
      <div class="auth-decoration">
        <div class="decor-hearts"><span>🌸</span><span>💝</span><span>✨</span></div>
        <h1 class="decor-title">初次遇见</h1>
        <p class="decor-subtitle">创建属于你们的专属空间</p>
      </div>

      <div class="auth-form">
        <h2 class="form-title">注册账号</h2>
        <p class="form-desc">开启你们的回忆之旅</p>

        <el-form ref="formRef" :model="form" :rules="rules" label-position="top" size="large">
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="用户名（字母/数字/下划线）" maxlength="50" />
          </el-form-item>

          <el-form-item prop="nickname">
            <el-input v-model="form.nickname" placeholder="你的昵称" maxlength="50" />
          </el-form-item>

          <el-form-item prop="email">
            <el-input v-model="form.email" placeholder="邮箱（可选，用于纪念日提醒）" />
          </el-form-item>

          <el-form-item prop="password">
            <el-input v-model="form.password" type="password" placeholder="密码（至少 6 位）" show-password />
          </el-form-item>

          <el-form-item prop="confirmPassword">
            <el-input v-model="form.confirmPassword" type="password" placeholder="再次输入密码" show-password />
          </el-form-item>

          <el-button type="primary" :loading="loading" class="submit-btn" round @click="handleRegister">
            {{ loading ? '注册中...' : '注册' }}
          </el-button>
        </el-form>

        <div class="form-footer">
          已有账号？<router-link to="/login">立即登录</router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<style lang="scss" scoped>
// 复用 LoginPage 样式（SCSS 作用域隔离，这里手动重写关键样式）
.auth-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #fef0f3 0%, #e8dfe8 50%, #dce8f5 100%);
  padding: 24px;
}
.auth-card {
  display: flex;
  max-width: 900px;
  width: 100%;
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 8px 32px rgba(232, 160, 180, 0.2);
}
.auth-decoration {
  flex: 1;
  background: linear-gradient(135deg, #f5d5df, #d0e2f5);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 48px;
  .decor-hearts { font-size: 28px; display: flex; gap: 12px; margin-bottom: 24px; }
  .decor-title { font-size: 36px; font-weight: 700; color: #fff; }
  .decor-subtitle { margin-top: 8px; color: rgba(255,255,255,0.85); font-size: 15px; }
}
.auth-form {
  flex: 1;
  padding: 48px 40px;
  background: #fff;
  .form-title { font-size: 26px; font-weight: 700; }
  .form-desc { color: #8a7e82; font-size: 14px; margin: 4px 0 24px; }
  .submit-btn { width: 100%; height: 48px; font-size: 16px; margin-top: 8px; }
  .form-footer { text-align: center; margin-top: 24px; font-size: 14px; color: #8a7e82; }
}
@media (max-width: 768px) { .auth-decoration { display: none; } .auth-form { padding: 32px 24px; } }
</style>
