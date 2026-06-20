<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useCoupleStore } from '@/stores/couple'
import { ElMessage } from 'element-plus'

const router = useRouter()
const authStore = useAuthStore()
const coupleStore = useCoupleStore()

const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  name: '',
  loveDate: '',
  slogan: '',
  roleInCouple: null
})

const rules = {
  name: [{ required: true, message: '给你们的空间取个名字吧', trigger: 'blur' }],
  loveDate: [{ required: true, message: '请选择你们的恋爱起始日', trigger: 'change' }],
  roleInCouple: [{ required: true, message: '请选择你的角色', trigger: 'change' }]
}

async function handleCreate() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    const res = await coupleStore.createSpace(form)
    await authStore.refreshUserInfo()
    ElMessage.success(`情侣空间"${res.data.name}"创建成功！💕`)
    router.push({ name: 'Home' })
  } catch {
    // 错误已在拦截器处理
  } finally {
    loading.value = false
  }
}

function goBackToLogin() {
  authStore.logout()
}
</script>

<template>
  <div class="couple-page">
    <div class="couple-card">
      <div class="page-header">
        <h1>💕 创建属于我们的空间</h1>
        <p>设定你们的恋爱起始日，系统会自动计算在一起的天数</p>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" size="large">
        <el-form-item label="空间名称" prop="name">
          <el-input v-model="form.name" placeholder="如：小明 & 小红的窝" maxlength="100" />
        </el-form-item>

        <el-form-item label="恋爱起始日" prop="loveDate">
          <el-date-picker
            v-model="form.loveDate"
            type="date"
            placeholder="选择你们在一起的那一天"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="你的角色" prop="roleInCouple">
          <el-radio-group v-model="form.roleInCouple">
            <el-radio :value="1" size="large">🙋 男生</el-radio>
            <el-radio :value="2" size="large">🙋‍♀️ 女生</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="专属标语（可选）">
          <el-input v-model="form.slogan" placeholder="写一句属于你们的话..." maxlength="200" type="textarea" :rows="2" />
        </el-form-item>

        <el-button type="primary" :loading="loading" class="submit-btn" round @click="handleCreate">
          创建我们的空间 💝
        </el-button>
      </el-form>

      <div class="form-footer">
        <el-button text type="default" @click="goBackToLogin">← 返回登录</el-button>
      </div>
      <div class="form-footer">
        已有另一半的邀请码？
        <router-link to="/couple/bind">绑定情侣空间</router-link>
      </div>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.couple-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #fef0f3, #e8dfe8);
  padding: 24px;
}
.couple-card {
  max-width: 480px;
  width: 100%;
  background: #fff;
  border-radius: 20px;
  padding: 40px 36px;
  box-shadow: 0 8px 32px rgba(232,160,180,0.2);
}
.page-header {
  text-align: center;
  margin-bottom: 32px;
  h1 { font-size: 22px; font-weight: 700; color: #4a3f42; }
  p { margin-top: 8px; font-size: 14px; color: #8a7e82; }
}
.submit-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  margin-top: 8px;
}
.form-footer {
  text-align: center;
  margin-top: 20px;
  font-size: 14px;
  color: #8a7e82;
}
</style>
