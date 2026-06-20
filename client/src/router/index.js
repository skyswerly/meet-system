import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

/**
 * 路由表 — 按功能模块分组
 */
const routes = [
  // ── 认证模块 ──
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/auth/LoginPage.vue'),
    meta: { guest: true, title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/auth/RegisterPage.vue'),
    meta: { guest: true, title: '注册' }
  },

  // ── 情侣空间 ──
  {
    path: '/couple/create',
    name: 'CreateSpace',
    component: () => import('@/views/couple/CreateSpacePage.vue'),
    meta: { auth: true, title: '创建情侣空间' }
  },
  {
    path: '/couple/bind',
    name: 'BindCouple',
    component: () => import('@/views/couple/BindCouplePage.vue'),
    meta: { auth: true, title: '绑定邀请码' }
  },

  // ── 主布局（需认证 + 已绑定） ──
  {
    path: '/',
    component: () => import('@/components/layout/MainLayout.vue'),
    meta: { auth: true, requireBinding: true },
    redirect: '/home',
    children: [
      {
        path: 'home',
        name: 'Home',
        component: () => import('@/views/home/HomePage.vue'),
        meta: { title: '我们的空间' }
      },
      {
        path: 'anniversary',
        name: 'Anniversary',
        component: () => import('@/views/anniversary/AnniversaryPage.vue'),
        meta: { title: '纪念日' }
      },
      {
        path: 'diary',
        name: 'Diary',
        component: () => import('@/views/diary/DiaryListPage.vue'),
        meta: { title: '回忆日记' }
      },
      {
        path: 'diary/:id',
        name: 'DiaryDetail',
        component: () => import('@/views/diary/DiaryDetailPage.vue'),
        meta: { title: '日记详情' }
      },
      {
        path: 'diary/write/:id?',
        name: 'DiaryWrite',
        component: () => import('@/views/diary/DiaryWritePage.vue'),
        meta: { title: '写日记' }
      },
      {
        path: 'album',
        name: 'Album',
        component: () => import('@/views/album/AlbumPage.vue'),
        meta: { title: '我们的相册' }
      },
      {
        path: 'album/:id',
        name: 'AlbumDetail',
        component: () => import('@/views/album/AlbumDetailPage.vue'),
        meta: { title: '相册详情' }
      },
      {
        path: 'wish',
        name: 'Wish',
        component: () => import('@/views/wish/WishPage.vue'),
        meta: { title: '愿望清单' }
      },
      {
        path: 'date-plan',
        name: 'DatePlan',
        component: () => import('@/views/dateplan/DatePlanPage.vue'),
        meta: { title: '约会规划' }
      },
      {
        path: 'timeline',
        name: 'Timeline',
        component: () => import('@/views/timeline/TimelinePage.vue'),
        meta: { title: '时光轴' }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/profile/ProfilePage.vue'),
        meta: { title: '个人中心' }
      }
    ]
  },

  // ── 404 ──
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/error/NotFoundPage.vue'),
    meta: { title: '页面不存在' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior() {
    return { top: 0 }
  }
})

// ── 全局前置守卫 ──
router.beforeEach((to, from, next) => {
  // 设置页面标题
  document.title = to.meta.title ? `${to.meta.title} — 遇见` : '遇见'

  const authStore = useAuthStore()

  // 需要登录的页面 → 未登录跳转登录页
  if (to.meta.auth && !authStore.isLoggedIn) {
    return next({ name: 'Login', query: { redirect: to.fullPath } })
  }

  // 游客页面（登录/注册）→ 已登录跳转首页
  if (to.meta.guest && authStore.isLoggedIn) {
    return next({ name: 'Home' })
  }

  // 需要情侣绑定的页面 → 未绑定跳转创建/绑定页
  if (to.meta.requireBinding && !authStore.isBound) {
    return next({ name: 'CreateSpace' })
  }

  next()
})

export default router
