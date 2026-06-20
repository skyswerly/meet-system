# Vue 3 + Element Plus 前端开发 Skill（Spring Boot 对接）

> 基于「遇见系统」项目实战总结。适用 Vue 3 Composition API + Element Plus + Vite + Axios + Pinia 技术栈。

---

## 一、项目结构规范

```
client/src/
├── api/
│   ├── request.js          # Axios 实例（拦截器、Token 注入、错误处理）
│   └── modules/            # 按业务模块拆分的 API 调用
│       ├── auth.js
│       ├── diary.js
│       └── ...
├── components/
│   ├── common/             # 全局通用组件
│   │   ├── OssUpload.vue
│   │   ├── ImagePreview.vue
│   │   └── ImageCarousel.vue
│   └── layout/             # 布局组件
│       └── MainLayout.vue
├── composables/            # 组合式函数（hooks）
├── router/
│   └── index.js            # 路由表 + beforeEach 守卫
├── stores/                 # Pinia 状态管理
│   ├── auth.js
│   └── couple.js
├── styles/
│   ├── variables.scss      # CSS 变量 + SCSS 变量
│   └── global.scss         # 全局样式 + Element Plus 覆盖
├── utils/
│   ├── date.js             # 日期工具
│   ├── upload.js           # 文件上传工具
│   └── validate.js         # 校验规则
└── views/                  # 页面视图（按模块）
    ├── auth/
    ├── diary/
    ├── album/
    └── ...
```

---

## 二、Axios 请求封装

### 2.1 实例创建

```js
// api/request.js
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'

const request = axios.create({
  baseURL: '/api/v1',       // Vite proxy 转发到 Spring Boot
  timeout: 30000,
  headers: { 'Content-Type': 'application/json' }
})
```

### 2.2 请求拦截器 — Token 注入

```js
request.interceptors.request.use((config) => {
  const authStore = useAuthStore()
  if (authStore.accessToken) {
    config.headers.Authorization = `Bearer ${authStore.accessToken}`
  }
  return config
})
```

### 2.3 响应拦截器 — 统一错误处理

```js
request.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code !== 200) {
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message))
    }
    return res
  },
  (error) => {
    const { response } = error
    if (response) {
      switch (response.status) {
        case 401: /* Token 过期 → 跳登录 */ break
        case 403: ElMessage.error('无权访问'); break
        case 500: ElMessage.error('服务器异常'); break
      }
    } else {
      ElMessage.error('网络异常')
    }
    return Promise.reject(error)
  }
)
```

---

## 三、API 模块模式

每个业务模块一个文件，按资源组织：

```js
// api/modules/diary.js
import request from '@/api/request'

export const diaryApi = {
  page:   (params) => request.get('/diaries', { params }),
  create: (data)   => request.post('/diaries', data),
  update: (id, data) => request.patch(`/diaries/${id}`, data),
  delete: (id)     => request.delete(`/diaries/${id}`),
  getById:(id)     => request.get(`/diaries/${id}`),
}
```

---

## 四、Pinia Store 模式

```js
// stores/auth.js
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useAuthStore = defineStore('auth', () => {
  const accessToken = ref('')
  const userInfo = ref(null)

  const isLoggedIn = computed(() => !!accessToken.value)
  const isBound = computed(() => userInfo.value?.bindStatus === 1)

  async function login(credentials) {
    const res = await authApi.login(credentials)
    accessToken.value = res.data.accessToken
    userInfo.value = res.data.userInfo
  }

  function logout() {
    accessToken.value = ''
    userInfo.value = null
    window.location.href = '/login'
  }

  return { accessToken, userInfo, isLoggedIn, isBound, login, logout }
}, {
  persist: {                              // pinia-plugin-persistedstate
    key: 'meet-auth',
    storage: localStorage,
    pick: ['accessToken', 'userInfo']
  }
})
```

---

## 五、Element Plus 中文化

```js
// main.js
import ElementPlus from 'element-plus'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'

app.use(ElementPlus, { locale: zhCn })
```

**覆盖效果**：所有 `el-date-picker` 月份中文、`el-pagination` 文字中文、`ElMessageBox` 按钮「确定/取消」。

---

## 六、Vite 代理配置

```js
// vite.config.js
server: {
  port: 5173,
  proxy: {
    '/api': {
      target: 'http://localhost:8080',
      changeOrigin: true
    }
  }
}
```

前后端联调时，前端请求 `/api/v1/*` 自动转发到 `localhost:8080`。

---

## 七、组件设计模式

### 7.1 文件上传组件

```vue
<!-- OssUpload.vue — 核心接口 -->
<script setup>
const props = defineProps({
  modelValue: { type: Array, default: () => [] },
  fileType:   { type: String, default: 'ALBUM' }, // AVATAR/DIARY/ALBUM/WISH
  multiple:   { type: Boolean, default: true },
  maxSizeMB:  { type: Number, default: 10 },
})
const emit = defineEmits(['update:modelValue'])
</script>
```

**使用**：
```html
<OssUpload v-model="form.imageKeys" accept="image/*" :max-size-MB="10" fileType="DIARY" />
```

**关键设计**：`modelValue` 数组元素为 `{ossKey, url}` 对象 — `url` 用于预览，`ossKey` 用于提交。

### 7.2 图片预览组件

```vue
<!-- ImagePreview.vue — 基于 Viewer.js -->
<ImagePreview :src="url" :show-hint="false" />
```

`show-hint` 控制是否显示悬浮放大镜图标（时光轴等小缩略图场景应设为 `false`）。

### 7.3 图片轮播组件

```vue
<!-- ImageCarousel.vue -->
<ImageCarousel :images="urls" height="340px" />
```

多图横向滑动 + 圆点指示器 + `1/N` 计数器。

---

## 八、前端常见问题排查清单

### 8.1 请求发不出去

- 检查 Vite proxy 是否运行（`netstat -ano | grep 5173`）
- 检查 Token 是否过期（F12 → Application → localStorage → `meet-auth`）
- 检查 Axios `baseURL` 是否正确（应为 `/api/v1`）

### 8.2 图片不显示

- **OSS Key 被当作 URL**：检查是否需要 `ossUtil.getAccessibleUrl()` 转换
- **跨域问题**：优先用后端中转上传（`POST /oss/upload`）而非直传 OSS
- **缩略图 CSS**：确认 `object-fit: cover` + 容器固定尺寸

### 8.3 编辑/删除「不存在」

- 检查是否为 **JS 大整数精度丢失**：后端 Long 型 ID 需全局配置 Jackson `ToStringSerializer`
- 检查请求 URL 是否正确拼接了 ID（Vue Router 参数）

### 8.4 日期显示异常

- 后端 `LocalDateTime` 返回 `2026-06-18T00:00` → 前端 `substring(0,10)` 或 `formatDate()`
- 前端提交日期必须是 ISO 格式 `2026-06-18T19:00:00`（`T` 分隔，非空格）

### 8.5 组件不响应

- **Vite HMR 缓存**：强制刷新 `Ctrl+Shift+R`
- **Element Plus 图标不显示**：用 emoji 替代复杂图标名（`Moon`/`Sunny` 等不保证可用）

---

## 九、CSS 变量体系

```scss
// 浅色主题（默认）
.theme-light {
  --color-primary: #e8a0b4;       // 主色调
  --color-primary-dark: #d4859a;
  --bg-page: #fdf6f8;
  --bg-card: #ffffff;
  --text-primary: #4a3f42;
  --text-secondary: #8a7e82;
  --text-placeholder: #b8aeb2;
  --border-light: #f0e0e4;
  --shadow-sm: 0 2px 8px rgba(232,160,180,0.12);
  --radius-sm: 8px;
  --radius-md: 14px;
}

// 夜间主题
.theme-dark {
  --bg-page: #1a1a1f;
  --bg-card: #24242b;
  --text-primary: #e8dfe2;
  --border-light: #333038;
}
```

**规范**：
- 卡片圆角：`border-radius: var(--radius-md)` (14px) 或 `12px`
- 输入框圆角：`8px`
- 过渡动效：`transition: all 0.2s ease`
- 暗色输入框背景：`rgba(255,255,255,0.04)`
- 毛玻璃遮罩：`backdrop-filter: blur(8px)`

---

## 十、Element Plus 表单常见模式

### 10.1 日期选择器

```html
<!-- 日期：YYYY-MM-DD -->
<el-date-picker v-model="form.date" type="date"
  value-format="YYYY-MM-DD" />

<!-- 日期时间：传给后端必须转 ISO -->
<el-date-picker v-model="form.planDate" type="datetime"
  format="YYYY-MM-DD HH:mm" value-format="YYYY-MM-DD HH:mm" />
```
```js
// 提交前转 ISO 格式！
planDate: form.planDate.replace(' ', 'T') + ':00'
```

### 10.2 Switch 开关

```html
<!-- ❌ 避免用 :active-value="1" 数字值，存在类型问题 -->
<!-- ✅ 用 boolean + 提交时转换 -->
<el-switch v-model="form.repeatYearly" />
```
```js
// 提交时
payload.repeatYearly = form.repeatYearly ? 1 : 0
```

### 10.3 确认弹窗

```js
await ElMessageBox.confirm('确定删除？', '删除确认', {
  confirmButtonText: '确认删除',
  cancelButtonText: '取消',
  type: 'warning'
})
```

---

## 十一、路由守卫模式

```js
router.beforeEach((to, from, next) => {
  const authStore = useAuthStore()

  if (to.meta.auth && !authStore.isLoggedIn)
    return next({ name: 'Login', query: { redirect: to.fullPath } })

  if (to.meta.guest && authStore.isLoggedIn)
    return next({ name: 'Home' })

  if (to.meta.requireBinding && !authStore.isBound)
    return next({ name: 'CreateSpace' })

  next()
})
```
