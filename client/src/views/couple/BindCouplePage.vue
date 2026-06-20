<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { ElMessage } from 'element-plus'

const router = useRouter()
const authStore = useAuthStore()

const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  inviteCode: '',
  roleInCouple: null  // 1-男生 2-女生
})

const rules = {
  inviteCode: [{ required: true, message: '请输入邀请码', trigger: 'blur' }],
  roleInCouple: [{ required: true, message: '请选择你的角色', trigger: 'change' }]
}

async function handleBind() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await authStore.bindCouple({
      inviteCode: form.inviteCode.toUpperCase(),
      roleInCouple: form.roleInCouple
    })
    ElMessage.success('绑定成功！欢迎加入情侣空间 💕')
    router.push({ name: 'Home' })
  } catch {
    // 处理
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="couple-page">
    <div class="couple-card">
      <div class="page-header">
        <h1>💌 绑定情侣空间</h1>
        <p>输入另一半分享的邀请码，完成绑定</p>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" size="large">
        <el-form-item label="邀请码" prop="inviteCode">
          <el-input v-model="form.inviteCode" placeholder="输入 8 位邀请码" maxlength="8" style="text-transform: uppercase" />
        </el-form-item>

        <el-form-item label="你的角色" prop="roleInCouple">
          <el-radio-group v-model="form.roleInCouple">
            <el-radio :value="1" size="large">🙋 男生</el-radio>
            <el-radio :value="2" size="large">🙋‍♀️ 女生</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-button type="primary" :loading="loading" class="submit-btn" round @click="handleBind">
          绑定 💝
        </el-button>
      </el-form>

      <div class="form-footer">
        <router-link to="/couple/create">创建一个新空间</router-link>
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
  max-width: 460px;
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
  a { color: #e8a0b4; }
}
</style>
