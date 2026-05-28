<template>
  <div class="home-container">
    <!-- 顶部导航 -->
    <header class="header">
      <div class="header-left">
        <div class="logo" @click="$router.push('/dashboard')">
          <svg viewBox="0 0 40 40" class="logo-icon">
            <circle cx="20" cy="20" r="18" fill="none" stroke="url(#headerLogoGrad)" stroke-width="1.5"/>
            <circle cx="20" cy="20" r="5" fill="#00f0ff"/>
          </svg>
          <span class="logo-text">COSMOS</span>
        </div>
      </div>

      <div class="header-center">
        <div class="search-box">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" class="search-icon">
            <circle cx="11" cy="11" r="8"/>
            <path d="m21 21-4.35-4.35"/>
          </svg>
          <input type="text" placeholder="搜索 Agent、团队、任务..." class="search-input" />
          <span class="search-shortcut">Ctrl+K</span>
        </div>
      </div>

      <div class="header-right">
        <div class="header-time">
          <span class="time-value">{{ currentTime }}</span>
          <span class="time-date">{{ currentDate }}</span>
        </div>
        <div class="header-divider"></div>
        <el-dropdown trigger="click">
          <div class="user-info">
            <div class="user-avatar">{{ userStore.userInfo.avatar }}</div>
            <span class="user-name">{{ userStore.userInfo.nickname }}</span>
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" class="dropdown-icon">
              <path d="m6 9 6 6 6-6"/>
            </svg>
          </div>
          <template #dropdown>
            <el-dropdown-menu class="cyber-dropdown">
              <el-dropdown-item @click="$router.push('/settings/profile')">个人中心</el-dropdown-item>
              <el-dropdown-item @click="$router.push('/settings')">系统设置</el-dropdown-item>
              <el-dropdown-item divided @click="handleLogout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </header>

    <!-- 主体内容 -->
    <div class="main-content">
      <!-- 侧边栏 -->
      <aside class="sidebar">
        <div class="sidebar-menu">
          <router-link
            v-for="item in menuItems"
            :key="item.path"
            :to="item.path"
            class="menu-item"
            :class="{ active: isActive(item.path), 'has-submenu': item.children }"
          >
            <div class="menu-icon" v-html="item.icon"></div>
            <span class="menu-text">{{ item.label }}</span>
            <span v-if="item.badge" class="menu-badge">{{ item.badge }}</span>
            <span v-if="item.children" class="submenu-arrow">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" :class="{ expanded: isActive(item.path) }">
                <path d="m9 18 6-6-6-6"/>
              </svg>
            </span>
          </router-link>
          <!-- 子菜单 -->
          <template v-if="isActive('/system') && systemSubmenu.length">
            <router-link
              v-for="sub in systemSubmenu"
              :key="sub.path"
              :to="sub.path"
              class="menu-item submenu-item"
              :class="{ active: route.path === sub.path }"
            >
              <span class="submenu-dot"></span>
              <span class="menu-text">{{ sub.label }}</span>
            </router-link>
          </template>
        </div>

        <div class="sidebar-footer">
          <div class="system-status">
            <div class="status-indicator">
              <span class="status-dot"></span>
              <span class="status-text">系统正常</span>
            </div>
          </div>
        </div>
      </aside>

      <!-- 内容区域 -->
      <main class="content-area">
        <router-view v-slot="{ Component }">
          <transition name="slide" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/store'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const currentTime = ref('')
const currentDate = ref('')
let timeInterval = null

const menuItems = [
  {
    path: '/dashboard',
    label: '控制台',
    icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="3" width="7" height="9"/><rect x="14" y="3" width="7" height="5"/><rect x="14" y="12" width="7" height="9"/><rect x="3" y="16" width="7" height="5"/></svg>'
  },
  {
    path: '/agents',
    label: 'Agent管理',
    icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="8" r="5"/><path d="M20 21a8 8 0 1 0-16 0"/><path d="m9 12 2 2 4-4"/></svg>'
  },
  {
    path: '/teams',
    label: '团队管理',
    icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M23 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/></svg>'
  },
  {
    path: '/tasks',
    label: '任务大厅',
    icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M9 11l3 3L22 4"/><path d="M21 12v7a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h11"/></svg>',
    badge: 3
  },
  {
    path: '/knowledge',
    label: '知识库',
    icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20"/><path d="M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2z"/></svg>'
  },
  {
    path: '/settings',
    label: '系统设置',
    icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="3"/><path d="M12 1v6m0 6v6m11-7h-6m-6 0H1m17.36-5.64-4.24 4.24m-2.24 2.24-4.24 4.24m0-10.48 4.24 4.24m2.24 2.24 4.24 4.24"/></svg>'
  },
  {
    path: '/system',
    label: '系统管理',
    icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10"/><path d="m9 12 2 2 4-4"/></svg>',
    children: true
  }
]

const systemSubmenu = [
  { path: '/system/user', label: '用户管理' },
  { path: '/system/role', label: '角色管理' },
  { path: '/system/menu', label: '菜单管理' },
  { path: '/system/log/login', label: '登录日志' }
]

const isActive = (path) => {
  if (path === '/dashboard') {
    return route.path === '/dashboard' || route.path === '/'
  }
  if (path === '/system') {
    return route.path.startsWith('/system')
  }
  return route.path.startsWith(path)
}

const updateTime = () => {
  const now = new Date()
  currentTime.value = now.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit', second: '2-digit' })
  currentDate.value = now.toLocaleDateString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit', weekday: 'short' })
}

const handleLogout = () => {
  userStore.logout()
  ElMessage.success('已退出登录')
  router.push('/login')
}

onMounted(() => {
  updateTime()
  timeInterval = setInterval(updateTime, 1000)
})

onUnmounted(() => {
  if (timeInterval) {
    clearInterval(timeInterval)
  }
})
</script>

<style scoped lang="scss">
.home-container {
  width: 100%;
  height: 100vh;
  display: flex;
  flex-direction: column;
  position: relative;
}

.header {
  height: 70px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  background: rgba(10, 14, 23, 0.95);
  border-bottom: 1px solid rgba(0, 240, 255, 0.2);
  backdrop-filter: blur(10px);
  position: relative;
  z-index: 100;

  &::after {
    content: '';
    position: absolute;
    bottom: 0;
    left: 0;
    right: 0;
    height: 1px;
    background: linear-gradient(90deg, transparent, rgba(0, 240, 255, 0.5), transparent);
  }
}

.header-left {
  display: flex;
  align-items: center;
}

.logo {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  transition: all 0.3s;

  &:hover {
    transform: scale(1.02);
  }
}

.logo-icon {
  width: 40px;
  height: 40px;
}

.logo-text {
  font-family: 'Orbitron', sans-serif;
  font-size: 20px;
  font-weight: 700;
  background: linear-gradient(90deg, #00f0ff, #ff00ff);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  letter-spacing: 3px;
}

.header-center {
  flex: 1;
  display: flex;
  justify-content: center;
  padding: 0 40px;
}

.search-box {
  width: 100%;
  max-width: 500px;
  display: flex;
  align-items: center;
  padding: 10px 16px;
  background: rgba(17, 24, 39, 0.8);
  border: 1px solid rgba(0, 240, 255, 0.2);
  border-radius: 8px;
  transition: all 0.3s;

  &:focus-within {
    border-color: rgba(0, 240, 255, 0.5);
    box-shadow: 0 0 20px rgba(0, 240, 255, 0.1);
  }
}

.search-icon {
  width: 18px;
  height: 18px;
  color: var(--cyber-text-muted);
  margin-right: 10px;
}

.search-input {
  flex: 1;
  background: transparent;
  border: none;
  outline: none;
  color: var(--cyber-text-primary);
  font-size: 14px;

  &::placeholder {
    color: var(--cyber-text-muted);
  }
}

.search-shortcut {
  font-size: 11px;
  color: var(--cyber-text-muted);
  padding: 2px 8px;
  background: rgba(0, 240, 255, 0.1);
  border-radius: 4px;
  margin-left: 10px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.header-time {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 2px;
}

.time-value {
  font-family: 'Orbitron', sans-serif;
  font-size: 18px;
  color: var(--cyber-primary);
  text-shadow: 0 0 10px rgba(0, 240, 255, 0.5);
}

.time-date {
  font-size: 11px;
  color: var(--cyber-text-muted);
}

.header-divider {
  width: 1px;
  height: 36px;
  background: linear-gradient(180deg, transparent, rgba(0, 240, 255, 0.3), transparent);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 6px 12px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;

  &:hover {
    background: rgba(0, 240, 255, 0.1);
  }
}

.user-avatar {
  font-size: 24px;
}

.user-name {
  color: var(--cyber-text-primary);
  font-size: 14px;
}

.dropdown-icon {
  width: 16px;
  height: 16px;
  color: var(--cyber-text-muted);
}

.main-content {
  flex: 1;
  display: flex;
  overflow: hidden;
}

.sidebar {
  width: 220px;
  background: rgba(10, 14, 23, 0.95);
  border-right: 1px solid rgba(0, 240, 255, 0.15);
  display: flex;
  flex-direction: column;
  padding: 20px 0;
}

.sidebar-menu {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding: 0 12px;
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px 16px;
  border-radius: 8px;
  color: var(--cyber-text-secondary);
  text-decoration: none;
  transition: all 0.3s;
  position: relative;
  overflow: hidden;

  &::before {
    content: '';
    position: absolute;
    left: 0;
    top: 50%;
    transform: translateY(-50%);
    width: 3px;
    height: 0;
    background: var(--cyber-primary);
    border-radius: 0 2px 2px 0;
    transition: height 0.3s;
    box-shadow: 0 0 10px var(--cyber-primary);
  }

  &:hover {
    background: rgba(0, 240, 255, 0.05);
    color: var(--cyber-primary);

    .menu-icon {
      filter: drop-shadow(0 0 5px var(--cyber-primary));
    }
  }

  &.active {
    background: rgba(0, 240, 255, 0.1);
    color: var(--cyber-primary);

    &::before {
      height: 24px;
    }

    .menu-icon {
      filter: drop-shadow(0 0 8px var(--cyber-primary));
    }
  }
}

.menu-icon {
  width: 22px;
  height: 22px;
  transition: filter 0.3s;

  :deep(svg) {
    width: 100%;
    height: 100%;
  }
}

.menu-text {
  font-size: 15px;
  font-weight: 500;
  letter-spacing: 0.5px;
}

.menu-badge {
  margin-left: auto;
  padding: 2px 8px;
  background: var(--cyber-danger);
  border-radius: 10px;
  font-size: 11px;
  font-weight: 600;
  color: white;
  animation: badgePulse 2s ease-in-out infinite;
}

@keyframes badgePulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.1); }
}

.submenu-arrow {
  margin-left: auto;
  display: flex;
  align-items: center;

  svg {
    width: 16px;
    height: 16px;
    transition: transform 0.3s;

    &.expanded {
      transform: rotate(90deg);
    }
  }
}

.submenu-item {
  padding-left: 52px !important;
  font-size: 14px !important;

  .submenu-dot {
    width: 6px;
    height: 6px;
    background: var(--cyber-text-muted);
    border-radius: 50%;
    margin-right: 10px;
    transition: all 0.3s;
  }

  &.active {
    .submenu-dot {
      background: var(--cyber-primary);
      box-shadow: 0 0 8px var(--cyber-primary);
    }
  }
}

.sidebar-footer {
  padding: 16px 12px;
  border-top: 1px solid rgba(0, 240, 255, 0.1);
}

.system-status {
  padding: 12px;
  background: rgba(0, 255, 136, 0.05);
  border: 1px solid rgba(0, 255, 136, 0.2);
  border-radius: 8px;
}

.status-indicator {
  display: flex;
  align-items: center;
  gap: 8px;
}

.status-dot {
  width: 8px;
  height: 8px;
  background: var(--cyber-success);
  border-radius: 50%;
  animation: statusGlow 2s ease-in-out infinite;
}

@keyframes statusGlow {
  0%, 100% { box-shadow: 0 0 5px var(--cyber-success); }
  50% { box-shadow: 0 0 15px var(--cyber-success), 0 0 25px var(--cyber-success); }
}

.status-text {
  font-size: 12px;
  color: var(--cyber-success);
  font-weight: 500;
}

.content-area {
  flex: 1;
  overflow: auto;
  padding: 24px;
  position: relative;
}

.slide-enter-active,
.slide-leave-active {
  transition: all 0.3s ease;
}

.slide-enter-from {
  opacity: 0;
  transform: translateX(20px);
}

.slide-leave-to {
  opacity: 0;
  transform: translateX(-20px);
}

.cyber-dropdown {
  background: rgba(17, 24, 39, 0.98) !important;
  border: 1px solid rgba(0, 240, 255, 0.3) !important;
  backdrop-filter: blur(20px);

  :deep(.el-dropdown-menu__item) {
    color: var(--cyber-text-primary);

    &:hover {
      background: rgba(0, 240, 255, 0.1) !important;
      color: var(--cyber-primary) !important;
    }
  }
}
</style>
