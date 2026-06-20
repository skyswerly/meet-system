<script setup>
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()

const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  email: '',
  password: ''
})

const rules = {
  email: [{ required: true, message: '请输入邮箱', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function handleLogin() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await authStore.login({ email: form.email, password: form.password })
    ElMessage.success('登录成功，欢迎回来 💕')

    // 根据绑定状态跳转
    const redirect = route.query.redirect
    if (redirect) {
      router.push(redirect)
    } else if (!authStore.isBound) {
      router.push({ name: 'CreateSpace' })
    } else {
      router.push({ name: 'Home' })
    }
  } catch {
    // 错误已在拦截器中统一处理
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="auth-page">
    <div class="auth-card glass-panel">
      <!-- 左侧装饰 -->
      <div class="auth-decoration">
        <div class="decor-circle" />
        <div class="decor-hearts">
          <span>💕</span><span>💗</span><span>💖</span>
        </div>
        <h1 class="decor-title">遇见</h1>
        <p class="decor-subtitle">记录属于我们的每一刻</p>
      </div>

      <!-- 右侧表单 -->
      <div class="auth-form">
        <h2 class="form-title">欢迎回来</h2>
        <p class="form-desc">登录你们的专属空间</p>

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-position="top"
          size="large"
          @submit.prevent="handleLogin"
        >
          <el-form-item prop="email">
            <el-input
              v-model="form.email"
              placeholder="邮箱"
              :prefix-icon="Message"
              maxlength="100"
            />
          </el-form-item>

          <el-form-item prop="password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="密码"
              :prefix-icon="Lock"
              show-password
            />
          </el-form-item>

          <el-button
            type="primary"
            native-type="submit"
            :loading="loading"
            class="submit-btn"
            round
          >
            {{ loading ? '登录中...' : '进入我们的空间' }}
          </el-button>
        </el-form>

        <div class="form-footer">
          还没有账号？
          <router-link to="/register">立即注册</router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<style lang="scss" scoped>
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
  border-radius: var(--radius-lg);
  overflow: hidden;
  box-shadow: var(--shadow-lg);
}

// ── 装饰区 ──
.auth-decoration {
  flex: 1;
  background: linear-gradient(135deg, var(--color-primary-light), var(--color-secondary-light));
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 48px;
  position: relative;
  overflow: hidden;

  @media (max-width: 768px) { display: none; }

  .decor-circle {
    position: absolute;
    width: 300px;
    height: 300px;
    border-radius: 50%;
    background: rgba(255,255,255,0.3);
    top: -80px;
    right: -80px;
  }
  .decor-hearts {
    font-size: 28px;
    display: flex;
    gap: 12px;
    margin-bottom: 24px;
    animation: float 3s ease-in-out infinite;
  }
  .decor-title {
    font-size: 36px;
    font-weight: 700;
    color: #fff;
    text-shadow: 0 2px 8px rgba(0,0,0,0.1);
  }
  .decor-subtitle {
    margin-top: 8px;
    color: rgba(255,255,255,0.85);
    font-size: 15px;
  }
}

// ── 表单区 ──
.auth-form {
  flex: 1;
  padding: 48px 40px;
  background: var(--bg-card);

  @media (max-width: 768px) { padding: 32px 24px; }

  .form-title {
    font-size: 26px;
    font-weight: 700;
    color: var(--text-primary);
  }
  .form-desc {
    color: var(--text-secondary);
    font-size: 14px;
    margin: 4px 0 32px;
  }

  .submit-btn {
    width: 100%;
    height: 48px;
    font-size: 16px;
    margin-top: 8px;
    background: linear-gradient(135deg, var(--color-primary-light), var(--color-primary));
    border: none;
  }

  .form-footer {
    text-align: center;
    margin-top: 24px;
    font-size: 14px;
    color: var(--text-secondary);
    a { font-weight: 500; }
  }
}

@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-8px); }
}
</style>
