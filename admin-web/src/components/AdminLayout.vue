<template>
  <div class="layout-shell">
    <aside class="sidebar card">
      <div>
        <p class="brand-kicker">舌象健康建议系统</p>
        <h1 class="brand-title">管理端</h1>
        <p class="brand-desc">围绕识别记录、用户、日志和基础数据开展统一管理。</p>
      </div>
      <nav class="menu-list">
        <RouterLink v-for="item in menuItems" :key="item.path" :to="item.path" class="menu-link" active-class="active-link">
          {{ item.label }}
        </RouterLink>
      </nav>
      <div class="sidebar-footer">
        <p>当前账号：{{ username || '管理员' }}</p>
        <button class="secondary-btn" @click="handleLogout">退出登录</button>
      </div>
    </aside>
    <main class="content-panel">
      <slot />
    </main>
  </div>
</template>

<script setup>
import { RouterLink, useRouter } from 'vue-router'

import http from '../api/http'
import { clearAuth, getUsername } from '../state/auth'

const router = useRouter()
const username = getUsername()
const menuItems = [
  { path: '/dashboard', label: '仪表盘' },
  { path: '/users', label: '用户管理' },
  { path: '/records', label: '舌象记录' },
  { path: '/knowledge', label: '基础数据' },
  { path: '/ai-config', label: 'AI配置' },
  { path: '/logs', label: '操作日志' },
  { path: '/profile', label: '个人中心' },
]

async function handleLogout() {
  try {
    await http.post('/auth/logout')
  } catch (error) {
    console.warn(error)
  }
  clearAuth()
  router.push('/login')
}
</script>

<style scoped>
.layout-shell {
  min-height: 100vh;
  display: grid;
  grid-template-columns: 300px 1fr;
  gap: 22px;
  padding: 22px;
}

.sidebar {
  padding: 24px;
  display: flex;
  flex-direction: column;
  background: linear-gradient(180deg, rgba(255, 250, 244, 0.98), rgba(245, 228, 209, 0.92));
}

.brand-kicker {
  margin: 0;
  font-size: 13px;
  color: var(--accent);
  letter-spacing: 0.2em;
}

.brand-title {
  margin: 10px 0 8px;
  font-size: 34px;
}

.brand-desc {
  margin: 0;
  color: var(--muted);
  line-height: 1.7;
}

.menu-list {
  display: grid;
  gap: 12px;
  margin: 28px 0;
  flex: 0 0 auto;
}

.menu-link {
  padding: 14px 16px;
  border-radius: 16px;
  color: var(--text);
  text-decoration: none;
  background: rgba(255, 255, 255, 0.52);
  border: 1px solid transparent;
}

.active-link {
  color: #fff;
  background: linear-gradient(120deg, var(--accent), var(--accent-deep));
}

.sidebar-footer {
  color: var(--muted);
  display: grid;
  gap: 12px;
  margin-top: auto;
}

.content-panel {
  min-width: 0;
}

@media (max-width: 960px) {
  .layout-shell {
    grid-template-columns: 1fr;
  }
}
</style>
