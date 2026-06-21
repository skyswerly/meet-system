<script setup>
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useCoupleStore } from '@/stores/couple'
import { useThemeStore } from '@/stores/theme'
import { useResponsive } from '@/composables/useResponsive'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()
const coupleStore = useCoupleStore()
const themeStore = useThemeStore()
const { isMobile } = useResponsive()

const sidebarCollapsed = ref(isMobile.value)

const navItems = [
  { path: '/home',        icon: 'HomeFilled',     label: '首页' },
  { path: '/anniversary', icon: 'Clock',           label: '纪念日' },
  { path: '/diary',       icon: 'Notebook',         label: '日记' },
  { path: '/album',       icon: 'PictureFilled',    label: '相册' },
  { path: '/date-plan',   icon: 'Calendar',         label: '约会' },
  { path: '/wish',        icon: 'Star',             label: '愿望' },
  { path: '/timeline',    icon: 'Timer',            label: '时光' },
  { path: '/profile',     icon: 'UserFilled',       label: '我的' }
]

const activeNav = computed(() => {
  const path = route.path
  return navItems.find(item => path.startsWith(item.path))?.path || '/home'
})

function navigateTo(item) {
  router.push(item.path)
}

const showLogout = ref(false)
let hideTimer = null

// 移动端底部导航 — 含 SVG 图标
const mobileNavItems = [
  { ...navItems[0], svg: '<svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><path d="m3 9 9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"/><polyline points="9 22 9 12 15 12 15 22"/></svg>' },
  { ...navItems[1], svg: '<svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><path d="M21 7.5V6a2 2 0 0 0-2-2H5a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h3.5"/><path d="M18 2v4"/><path d="M8 2v4"/><path d="M3 10h18"/><path d="M21 14v4a2 2 0 0 1-2 2"/><path d="M17 20a3 3 0 1 1 0-6 3 3 0 0 1 0 6Z"/></svg>' },
  { ...navItems[2], svg: '<svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20"/><path d="M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2z"/></svg>' },
  { ...navItems[3], svg: '<svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><rect x="3" y="3" width="18" height="18" rx="2" ry="2"/><circle cx="8.5" cy="8.5" r="1.5"/><polyline points="21 15 16 10 5 21"/></svg>' },
  { ...navItems[4], svg: '<svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"/></svg>' },
  { ...navItems[5], svg: '<svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/></svg>' },
  { ...navItems[7], svg: '<svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/><circle cx="12" cy="7" r="4"/></svg>' },
]

function goProfile() { router.push('/profile') }

function onAvatarEnter() { clearTimeout(hideTimer); showLogout.value = true }
function onAvatarLeave() { hideTimer = setTimeout(() => showLogout.value = false, 200) }
function onDropdownEnter() { clearTimeout(hideTimer) }
function onDropdownLeave() { showLogout.value = false }

function handleToggleTheme() {
  themeStore.toggle()
  ElMessage.success(`已切换为${themeStore.mode === 'dark' ? '夜间' : '浅色'}模式`)
}

function handleLogout() {
  ElMessageBox.confirm('确定要退出登录吗？', '退出登录', {
    confirmButtonText: '退出', cancelButtonText: '取消', type: 'warning'
  }).then(() => authStore.logout()).catch(() => {})
}

coupleStore.fetchSpaceInfo()
</script>

<template>
  <div class="main-layout" :class="{ 'is-mobile': isMobile }">
    <!-- 桌面端侧边栏 -->
    <aside v-if="!isMobile" class="sidebar" :class="{ collapsed: sidebarCollapsed }">
      <div class="sidebar-header">
        <span class="logo">💕 {{ coupleStore.spaceName }}</span>
      </div>

      <nav class="sidebar-nav">
        <div
          v-for="item in navItems"
          :key="item.path"
          class="nav-item"
          :class="{ active: activeNav === item.path }"
          @click="navigateTo(item)"
        >
          <el-icon :size="20"><component :is="item.icon" /></el-icon>
          <span v-if="!sidebarCollapsed" class="nav-label">{{ item.label }}</span>
        </div>
      </nav>

      <div class="sidebar-footer">
        <el-icon :size="18" @click="themeStore.toggle()" class="theme-toggle">
          <component :is="themeStore.mode === 'light' ? 'Moon' : 'Sunny'" />
        </el-icon>
        <el-icon :size="18" @click="authStore.logout()" class="logout-icon">
          <SwitchButton />
        </el-icon>
      </div>
    </aside>

    <!-- 主内容区 -->
    <main class="main-content">
      <!-- 顶部导航栏 -->
      <header v-if="!isMobile" class="top-bar">
        <div class="top-left">
          <el-icon :size="20" @click="sidebarCollapsed = !sidebarCollapsed" class="collapse-btn">
            <Fold v-if="!sidebarCollapsed" />
            <Expand v-else />
          </el-icon>
          <span class="page-title">{{ route.meta.title }}</span>
        </div>
        <div class="top-right">
          <span class="theme-btn" @click="handleToggleTheme" :title="themeStore.mode === 'light' ? '切换夜间' : '切换浅色'">
            {{ themeStore.mode === 'light' ? '🌙' : '☀️' }}
          </span>
          <span class="greeting">{{ authStore.userInfo?.nickname || '亲爱的' }}</span>
          <div class="avatar-dropdown" @mouseenter="onAvatarEnter" @mouseleave="onAvatarLeave">
            <el-avatar :size="32" :src="authStore.userInfo?.avatarUrl" class="user-avatar" @click="goProfile" />
            <div v-if="showLogout" class="logout-dropdown" @mouseenter="onDropdownEnter" @mouseleave="onDropdownLeave">
              <div class="dropdown-item" @click="handleLogout">
                <el-icon :size="16"><SwitchButton /></el-icon>
                <span>退出登录</span>
              </div>
            </div>
          </div>
        </div>
      </header>

      <!-- 页面内容 -->
      <section class="page-body">
        <router-view />
      </section>
    </main>

    <!-- 移动端底部导航 -->
    <nav v-if="isMobile" class="bottom-nav">
      <div v-for="item in mobileNavItems" :key="item.path"
           class="bottom-nav-item" :class="{ active: activeNav === item.path }"
           @click="navigateTo(item)">
        <div class="nav-icon" v-html="item.svg" />
        <span class="bottom-nav-label">{{ item.label }}</span>
      </div>
    </nav>
  </div>
</template>

<style lang="scss" scoped>
.main-layout {
  display: flex;
  min-height: 100vh;
  background: var(--bg-page);

  // ── 桌面侧边栏 ──
  .sidebar {
    width: 220px;
    min-height: 100vh;
    background: var(--bg-card);
    border-right: 1px solid var(--border-card);
    display: flex;
    flex-direction: column;
    transition: width 0.3s ease;
    position: sticky;
    top: 0;

    &.collapsed { width: 72px; }

    .sidebar-header {
      padding: 24px 20px;
      .logo {
        font-size: 16px;
        font-weight: 600;
        color: var(--color-primary);
        white-space: nowrap;
        overflow: hidden;
      }
    }

    .sidebar-nav {
      flex: 1;
      padding: 0 12px;
      .nav-item {
        display: flex;
        align-items: center;
        gap: 12px;
        padding: 12px 16px;
        border-radius: var(--radius-sm);
        cursor: pointer;
        color: var(--text-secondary);
        transition: all 0.25s ease;
        margin-bottom: 4px;

        &:hover {
          background: var(--bg-hover);
          color: var(--color-primary);
        }
        &.active {
          background: var(--color-primary-light);
          color: var(--color-primary);
          font-weight: 600;
        }
        .nav-label { font-size: 14px; white-space: nowrap; }
      }
    }

    .sidebar-footer {
      padding: 16px 20px;
      border-top: 1px solid var(--border-light);
      display: flex;
      justify-content: space-around;
      .theme-toggle, .logout-icon {
        cursor: pointer;
        color: var(--text-secondary);
        &:hover { color: var(--color-primary); }
      }
    }
  }

  // ── 主内容 ──
  .main-content {
    flex: 1;
    display: flex;
    flex-direction: column;
    min-height: 100vh;
  }

  .top-bar {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 16px 32px;
    background: var(--bg-card);
    border-bottom: 1px solid var(--border-light);
    position: sticky;
    top: 0;
    z-index: 10;

    .top-left {
      display: flex;
      align-items: center;
      gap: 16px;
      .collapse-btn { cursor: pointer; color: var(--text-secondary); }
      .page-title { font-size: 18px; font-weight: 600; }
    }
    .top-right {
      display: flex;
      align-items: center;
      gap: 12px;
      .theme-btn { cursor: pointer; font-size: 18px; user-select: none; &:hover { transform: scale(1.2); } }
      .greeting { font-size: 14px; color: var(--text-secondary); }
      .avatar-dropdown { position: relative; }
      .user-avatar { border: 2px solid var(--color-primary-light); cursor: pointer; transition: transform 0.2s; &:hover { transform: scale(1.1); } }
      .logout-dropdown {
        position: absolute; top: calc(100% + 8px); right: 0; z-index: 100;
        background: var(--bg-card); border-radius: var(--radius-sm);
        box-shadow: var(--shadow-md); min-width: 120px; overflow: hidden;
        .dropdown-item {
          display: flex; align-items: center; gap: 8px; padding: 10px 16px;
          cursor: pointer; font-size: 14px; color: var(--text-secondary);
          transition: background 0.2s;
          &:hover { background: var(--bg-hover); color: var(--color-danger); }
        }
      }
    }
  }

  .page-body {
    flex: 1;
    padding: 24px 32px;

    @media (max-width: 768px) {
      padding: 16px;
      // 底部导航空间
      padding-bottom: 80px;
    }
  }

  // ── 移动端底部导航 ──
  .bottom-nav {
    position: fixed; bottom: 0; left: 0; right: 0;
    height: 60px;
    background: rgba(255,255,255,0.82);
    backdrop-filter: blur(12px);
    -webkit-backdrop-filter: blur(12px);
    border-top: 1px solid rgba(0,0,0,0.06);
    display: flex; justify-content: space-around; align-items: center;
    z-index: 100;
    padding: 0 4px;
    padding-bottom: env(safe-area-inset-bottom);

    .bottom-nav-item {
      display: flex; flex-direction: column; align-items: center; gap: 2px;
      cursor: pointer; color: rgba(0,0,0,0.35);
      transition: all 0.2s ease; padding: 6px 10px; border-radius: 10px;
      flex: 1; max-width: 64px;

      &.active {
        color: var(--color-primary);
        .nav-icon { transform: scale(1.1); }
      }
      .nav-icon {
        transition: transform 0.2s ease;
        display: flex; align-items: center; justify-content: center;
        :deep(svg) { display: block; }
      }
      .bottom-nav-label { font-size: 10px; font-weight: 500; white-space: nowrap; }
    }
  }

  // 夜间模式底部导航
  &.is-mobile .bottom-nav {
    background: rgba(36,36,43,0.85);
    border-top: 1px solid rgba(255,255,255,0.06);
    .bottom-nav-item { color: rgba(255,255,255,0.35); }
  }
}
</style>
