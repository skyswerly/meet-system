<script setup>
import { ref, onMounted } from 'vue'
import { useCoupleStore } from '@/stores/couple'
import { useAuthStore } from '@/stores/auth'
import DayCounter from '@/components/common/DayCounter.vue'
import { anniversaryApi } from '@/api/modules/anniversary'
import { timelineApi } from '@/api/modules/timeline'

const coupleStore = useCoupleStore()
const authStore = useAuthStore()

const loadError = ref(false)
const nextAnniversary = ref(null)
const recentEvents = ref([])

onMounted(async () => {
  try {
    await coupleStore.fetchSpaceInfo()
    await Promise.all([fetchNextAnniversary(), fetchRecentEvents()])
  } catch {
    loadError.value = true
  }
})

async function fetchNextAnniversary() {
  try {
    const res = await anniversaryApi.listUpcoming(365)
    if (res.data && res.data.length > 0) {
      nextAnniversary.value = res.data[0]
    }
  } catch { /* ignore */ }
}

async function fetchRecentEvents() {
  try {
    const res = await timelineApi.getTimeline()
    const months = res.data?.months || []
    // 取当前月的 events，最多 3 条
    const now = new Date()
    const thisMonth = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`
    const current = months.find(m => m.yearMonth === thisMonth)
    if (current && current.events.length) {
      recentEvents.value = current.events.slice(-3).reverse()
    }
  } catch { /* ignore */ }
}

// 快捷功能入口
const quickActions = [
  { emoji: '📝', label: '写日记', path: '/diary/write' },
  { emoji: '📷', label: '传照片', path: '/album' },
  { emoji: '⭐', label: '许愿',   path: '/wish' },
  { emoji: '💕', label: '约会',   path: '/date-plan' }
]
</script>

<template>
  <div class="home-page">
    <!-- 恋爱天数卡片 -->
    <div class="hero-card card-soft">
      <div class="hero-bg" />
      <div class="hero-content">
        <p class="hero-label">我们已经在一起</p>
        <DayCounter v-if="!coupleStore.isLoading && coupleStore.loveDays > 0" :days="coupleStore.loveDays" />
        <div v-else-if="coupleStore.isLoading" class="hero-placeholder">...</div>
        <div v-else class="hero-placeholder">--</div>
        <p class="hero-unit">天</p>
        <p class="hero-slogan" v-if="coupleStore.spaceInfo?.slogan">
          "{{ coupleStore.spaceInfo.slogan }}"
        </p>
      </div>
    </div>

    <!-- 下一个纪念日倒计时 -->
    <div class="countdown-card card-soft">
      <div class="countdown-header">
        <el-icon :size="18" color="#e8a0b4"><Clock /></el-icon>
        <span>下一个纪念日</span>
      </div>
      <div class="countdown-body">
        <template v-if="nextAnniversary">
          <span class="countdown-title">{{ nextAnniversary.title }}</span>
          <div class="countdown-row">
            <span v-if="nextAnniversary.daysUntil > 0" class="countdown-prefix">还有</span>
            <span class="countdown-days">{{ nextAnniversary.daysUntil === 0 ? '🎉' : nextAnniversary.daysUntil }}</span>
            <span class="countdown-label">{{ nextAnniversary.daysUntil === 0 ? '就是今天！' : '天' }}</span>
          </div>
          <span class="countdown-date">{{ nextAnniversary.thisYearDate }}</span>
        </template>
        <template v-else>
          <span class="countdown-days">--</span>
          <span class="countdown-label">天</span>
        </template>
      </div>
    </div>

    <!-- 快捷入口 -->
    <div class="quick-actions">
      <div
        v-for="action in quickActions"
        :key="action.label"
        class="action-item card-soft"
        @click="$router.push(action.path)"
      >
        <span class="action-emoji">{{ action.emoji }}</span>
        <span class="action-label">{{ action.label }}</span>
      </div>
    </div>

    <!-- 近期回忆 -->
    <div class="section">
      <div class="section-header">
        <h3 class="heart-dot">近期回忆</h3>
        <router-link to="/timeline" class="see-all">查看全部 →</router-link>
      </div>
      <div v-if="recentEvents.length === 0" class="empty-hint">
        <p>📝 还没有回忆，写一篇日记或上传一张照片吧</p>
      </div>
      <div v-else class="recent-list">
        <div v-for="ev in recentEvents" :key="ev.date + ev.type + ev.targetId" class="recent-item card-soft">
          <span class="recent-emoji">{{ ev.type === 'diary' ? '📝' : ev.type === 'album' ? '📷' : ev.type === 'anniversary' ? '💕' : '⭐' }}</span>
          <div class="recent-body">
            <span class="recent-title">{{ ev.title }}</span>
            <span class="recent-date">{{ ev.date }}</span>
          </div>
          <span class="recent-type">{{ ev.typeLabel }}</span>
        </div>
      </div>
    </div>

    <!-- 加载失败提示 -->
    <div class="section" v-if="loadError">
      <div class="error-banner card-soft">
        <p>😢 信息加载失败</p>
        <el-button size="small" round @click="loadError = false; coupleStore.fetchSpaceInfo()">重试</el-button>
      </div>
    </div>

    <!-- 情侣空间信息 -->
    <div class="section" v-if="coupleStore.spaceInfo?.inviteCode">
      <div class="section-header">
        <h3 class="heart-dot">邀请另一半</h3>
      </div>
      <div class="invite-box card-soft">
        <div class="invite-code">{{ coupleStore.spaceInfo.inviteCode }}</div>
        <p class="invite-hint">将此邀请码分享给你的另一半，TA 注册后输入即可绑定</p>
        <p class="invite-expire" v-if="coupleStore.spaceInfo.inviteCodeExpire">
          有效期至 {{ coupleStore.spaceInfo.inviteCodeExpire }}
        </p>
      </div>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.home-page {
  max-width: 800px;
  margin: 0 auto;
}

// ── 恋爱天数 ──
.hero-card {
  position: relative;
  padding: 40px;
  text-align: center;
  background: linear-gradient(135deg, #fef0f3, #fff);
  margin-bottom: 20px;

  .hero-content {
    position: relative;
    z-index: 1;
  }
  .hero-label { font-size: 15px; color: var(--text-secondary); margin-bottom: 8px; }
  .hero-unit { font-size: 20px; color: var(--color-primary); margin-top: 4px; }
  .hero-slogan { margin-top: 16px; font-style: italic; color: var(--text-secondary); font-size: 14px; }
}

// ── 倒计时 ──
.countdown-card {
  padding: 24px;
  margin-bottom: 20px;
  .countdown-header {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 14px;
    color: var(--text-secondary);
    margin-bottom: 12px;
  }
  .countdown-body {
    text-align: center;
    .countdown-title { font-size: 14px; color: var(--text-secondary); }
    .countdown-row { margin: 4px 0; }
    .countdown-prefix { font-size: 18px; color: var(--text-secondary); margin-right: 4px; }
    .countdown-days { font-size: 40px; font-weight: 700; color: var(--color-primary); }
    .countdown-label { font-size: 18px; color: var(--text-secondary); margin-left: 4px; }
    .countdown-date { font-size: 12px; color: var(--text-placeholder); }
  }
}

// ── 快捷入口 ──
.quick-actions {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
  margin-bottom: 32px;

  @media (max-width: 768px) { gap: 10px; }

  .action-item {
    padding: 20px 8px;
    text-align: center;
    cursor: pointer;
    transition: transform 0.2s, box-shadow 0.2s;
    &:hover { transform: translateY(-2px); box-shadow: var(--shadow-md); }

    .action-emoji {
      font-size: 28px;
      display: block;
      margin-bottom: 8px;
    }
    .action-label {
      font-size: 13px;
      color: var(--text-secondary);
      font-weight: 500;
    }
  }
}

// ── 分区 ──
.section {
  margin-bottom: 32px;
  .section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;
    h3 { font-size: 18px; font-weight: 600; }
    .see-all { font-size: 13px; }
  }
}

.empty-hint {
  text-align: center;
  padding: 40px;
  color: var(--text-placeholder);
  font-size: 14px;
}

.recent-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.recent-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  .recent-emoji { font-size: 20px; flex-shrink: 0; }
  .recent-body { flex: 1; min-width: 0; display: flex; flex-direction: column; }
  .recent-title { font-size: 14px; font-weight: 500; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
  .recent-date { font-size: 12px; color: var(--text-placeholder); }
  .recent-type { font-size: 11px; color: var(--color-primary); flex-shrink: 0; padding: 2px 8px; background: var(--color-primary-light); border-radius: 10px; }
}

.hero-placeholder {
  font-size: 48px;
  font-weight: 700;
  color: var(--text-placeholder);
  @media (max-width: 768px) { font-size: 36px; }
}

.error-banner {
  padding: 24px;
  text-align: center;
  color: var(--color-danger);
  p { margin-bottom: 12px; }
}

// ── 邀请码 ──
.invite-box {
  padding: 24px;
  text-align: center;
  .invite-code {
    font-size: 32px;
    font-weight: 700;
    letter-spacing: 6px;
    color: var(--color-primary);
    font-family: monospace;
    margin-bottom: 12px;
  }
  .invite-hint { font-size: 13px; color: var(--text-secondary); }
  .invite-expire { margin-top: 8px; font-size: 12px; color: var(--color-danger); }
}

@media (max-width: 768px) {
  .hero-card { padding: 32px 20px; }
}
</style>
