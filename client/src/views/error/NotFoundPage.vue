<script setup>
import { useRouter } from 'vue-router'
const router = useRouter()
</script>

<template>
  <div class="not-found-page">
    <div class="not-found-content">
      <div class="error-illustration">🔍</div>
      <h1>404</h1>
      <p>你访问的页面走丢了</p>
      <el-button type="primary" round @click="router.push('/home')">
        回到首页
      </el-button>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.not-found-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--bg-page);
}
.not-found-content {
  text-align: center;
  .error-illustration { font-size: 64px; margin-bottom: 16px; }
  h1 { font-size: 72px; font-weight: 700; color: var(--color-primary); margin-bottom: 8px; }
  p { font-size: 16px; color: var(--text-secondary); margin-bottom: 32px; }
}
</style>
