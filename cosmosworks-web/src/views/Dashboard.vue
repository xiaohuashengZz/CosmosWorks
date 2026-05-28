<template>
  <div class="dashboard">
    <!-- 标题区域 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title cyber-title">控制台</h1>
        <p class="page-subtitle">实时监控 AI Agent 团队协作平台运行状态</p>
      </div>
      <div class="header-actions">
        <button class="cyber-btn" @click="$router.push('/tasks/create')">
          <span>新建任务</span>
        </button>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-grid">
      <div
        v-for="(stat, index) in statsData"
        :key="stat.label"
        class="stat-card"
        :class="[`stat-card--${stat.type}`]"
        :style="{ animationDelay: `${index * 0.1}s` }"
      >
        <div class="stat-bg-effect"></div>
        <div class="stat-icon" v-html="stat.icon"></div>
        <div class="stat-content">
          <span class="stat-value" :class="`cyber-text-glow--${stat.color}`">
            {{ stat.value }}
          </span>
          <span class="stat-label">{{ stat.label }}</span>
        </div>
        <div class="stat-trend" :class="{ positive: stat.trend > 0 }">
          <span v-if="stat.trend > 0">↑</span>
          <span v-else>↓</span>
          {{ Math.abs(stat.trend) }}%
        </div>
        <div class="stat-glow-line"></div>
      </div>
    </div>

    <!-- 快捷入口 & 活跃任务 -->
    <div class="content-grid">
      <!-- 快捷入口 -->
      <div class="panel quick-access">
        <div class="panel-header">
          <h3 class="panel-title">
            <span class="title-icon" v-html="accessIcon"></span>
            快捷入口
          </h3>
        </div>
        <div class="quick-actions">
          <div
            v-for="action in quickActions"
            :key="action.label"
            class="quick-action-item"
            @click="$router.push(action.path)"
          >
            <div class="action-icon" v-html="action.icon"></div>
            <span class="action-label">{{ action.label }}</span>
            <div class="action-arrow">→</div>
          </div>
        </div>
      </div>

      <!-- 活跃任务 -->
      <div class="panel active-tasks">
        <div class="panel-header">
          <h3 class="panel-title">
            <span class="title-icon" v-html="taskIcon"></span>
            进行中的任务
          </h3>
          <span class="panel-badge">{{ runningTasks.length }}</span>
        </div>
        <div class="task-list">
          <div
            v-for="task in runningTasks"
            :key="task.id"
            class="task-item"
            @click="$router.push(`/tasks/${task.id}`)"
          >
            <div class="task-info">
              <span class="task-title">{{ task.title }}</span>
              <span class="task-team">{{ task.teamName }}</span>
            </div>
            <div class="task-progress">
              <div class="progress-bar">
                <div class="progress-fill" :style="{ width: `${task.progress}%` }"></div>
              </div>
              <span class="progress-text">{{ task.progress }}%</span>
            </div>
            <div class="task-status">
              <span class="status-indicator running"></span>
            </div>
          </div>
          <div v-if="runningTasks.length === 0" class="empty-state">
            <span>暂无进行中的任务</span>
          </div>
        </div>
      </div>
    </div>

    <!-- Agent 状态 & 最近活动 -->
    <div class="content-grid">
      <!-- Agent 状态 -->
      <div class="panel agent-status">
        <div class="panel-header">
          <h3 class="panel-title">
            <span class="title-icon" v-html="agentIcon"></span>
            Agent 状态监控
          </h3>
        </div>
        <div class="agent-grid">
          <div
            v-for="agent in topAgents"
            :key="agent.id"
            class="agent-card"
            :class="{ inactive: agent.status === 0 }"
          >
            <div class="agent-avatar">{{ agent.avatar }}</div>
            <div class="agent-info">
              <span class="agent-name">{{ agent.name }}</span>
              <span class="agent-role">{{ agent.role }}</span>
            </div>
            <div class="agent-stats">
              <div class="stat-item">
                <span class="stat-num">{{ agent.stats.tasksCompleted }}</span>
                <span class="stat-desc">已完成</span>
              </div>
              <div class="stat-item">
                <span class="stat-num success">{{ agent.stats.successRate }}%</span>
                <span class="stat-desc">成功率</span>
              </div>
            </div>
            <div class="agent-status-indicator" :class="agent.status === 1 ? 'online' : 'offline'">
              {{ agent.status === 1 ? '在线' : '离线' }}
            </div>
          </div>
        </div>
      </div>

      <!-- 最近活动 -->
      <div class="panel recent-activity">
        <div class="panel-header">
          <h3 class="panel-title">
            <span class="title-icon" v-html="activityIcon"></span>
            最近活动
          </h3>
        </div>
        <div class="activity-list">
          <div
            v-for="(activity, index) in recentActivities"
            :key="index"
            class="activity-item"
          >
            <div class="activity-time">{{ activity.time }}</div>
            <div class="activity-content">
              <span class="activity-icon" v-html="activity.icon"></span>
              <span class="activity-text">{{ activity.text }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useAgentStore, useTeamStore, useTaskStore } from '@/store'

const agentStore = useAgentStore()
const teamStore = useTeamStore()
const taskStore = useTaskStore()

const accessIcon = '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M13 2L3 14h9l-1 8 10-12h-9l1-8z"/></svg>'
const taskIcon = '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="10"/><polyline points="12 6 12 12 16 14"/></svg>'
const agentIcon = '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="8" r="5"/><path d="M20 21a8 8 0 1 0-16 0"/></svg>'
const activityIcon = '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="22 12 18 12 15 21 9 3 6 12 2 12"/></svg>'

const statsData = ref([
  {
    label: 'Agent 总数',
    value: 0,
    type: 'primary',
    color: 'primary',
    icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="8" r="5"/><path d="M20 21a8 8 0 1 0-16 0"/></svg>',
    trend: 12
  },
  {
    label: '团队数量',
    value: 0,
    type: 'secondary',
    color: 'secondary',
    icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M23 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/></svg>',
    trend: 8
  },
  {
    label: '任务总数',
    value: 0,
    type: 'accent',
    color: 'accent',
    icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M9 11l3 3L22 4"/><path d="M21 12v7a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h11"/></svg>',
    trend: 24
  },
  {
    label: '今日完成',
    value: 0,
    type: 'success',
    color: 'success',
    icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/><polyline points="22 4 12 14.01 9 11.01"/></svg>',
    trend: 15
  }
])

const quickActions = [
  {
    label: '创建 Agent',
    path: '/agents/create',
    icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="8" r="5"/><path d="M20 21a8 8 0 1 0-16 0"/><line x1="12" y1="11" x2="12" y2="17"/><line x1="9" y1="14" x2="15" y2="14"/></svg>'
  },
  {
    label: '创建团队',
    path: '/teams/create',
    icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><line x1="19" y1="8" x2="19" y2="14"/><line x1="16" y1="11" x2="22" y2="11"/></svg>'
  },
  {
    label: '下发任务',
    path: '/tasks',
    icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M9 11l3 3L22 4"/><path d="M21 12v7a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h11"/></svg>'
  },
  {
    label: '知识库管理',
    path: '/knowledge',
    icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20"/><path d="M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2z"/></svg>'
  }
]

const recentActivities = ref([
  { time: '10:32', icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/><polyline points="22 4 12 14.01 9 11.01"/></svg>', text: '任务「电商接口开发」已完成' },
  { time: '10:15', icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="8" r="5"/><path d="M20 21a8 8 0 1 0-16 0"/></svg>', text: 'Java-Dev Agent 开始执行任务' },
  { time: '09:48', icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M9 11l3 3L22 4"/><path d="M21 12v7a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h11"/></svg>', text: '新任务「Vue组件库设计」已创建' },
  { time: '09:30', icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="10"/><polyline points="12 6 12 12 16 14"/></svg>', text: 'PM-Agent 完成需求分析' },
  { time: '昨天', icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M23 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/></svg>', text: '架构设计团队新增成员 Architect' }
])

const runningTasks = computed(() => taskStore.tasks.filter(t => t.status === 1))
const topAgents = computed(() => agentStore.agents.slice(0, 4))

const animateStats = () => {
  statsData.value[0].value = agentStore.agentCount
  statsData.value[1].value = teamStore.teamCount
  statsData.value[2].value = taskStore.taskStats.total
  statsData.value[3].value = taskStore.taskStats.completed
}

onMounted(async () => {
  await Promise.all([
    agentStore.fetchAgents(),
    teamStore.fetchTeams(),
    taskStore.fetchTasks()
  ])
  animateStats()
})
</script>

<style scoped lang="scss">
.dashboard {
  animation: fadeIn 0.5s ease;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32px;
  flex-wrap: wrap;
  gap: 16px;
}

.page-title {
  font-size: 32px;
  font-weight: 700;
  margin-bottom: 8px;
}

.page-subtitle {
  color: var(--cyber-text-secondary);
  font-size: 14px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 24px;

  @media (max-width: 1024px) {
    grid-template-columns: repeat(2, 1fr);
  }

  @media (max-width: 480px) {
    grid-template-columns: 1fr;
  }
}

.stat-card {
  position: relative;
  padding: 24px;
  background: var(--cyber-bg-card);
  border: 1px solid var(--cyber-border);
  border-radius: 12px;
  display: flex;
  align-items: center;
  gap: 16px;
  overflow: hidden;
  animation: statSlideIn 0.6s ease backwards;

  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 3px;
  }

  &--primary::before { background: linear-gradient(90deg, var(--cyber-primary), transparent); }
  &--secondary::before { background: linear-gradient(90deg, var(--cyber-secondary), transparent); }
  &--accent::before { background: linear-gradient(90deg, var(--cyber-accent), transparent); }
  &--success::before { background: linear-gradient(90deg, var(--cyber-success), transparent); }
}

@keyframes statSlideIn {
  from {
    opacity: 0;
    transform: translateX(-30px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

.stat-bg-effect {
  position: absolute;
  right: -20px;
  top: -20px;
  width: 100px;
  height: 100px;
  border-radius: 50%;
  opacity: 0.1;
}

.stat-card--primary .stat-bg-effect { background: var(--cyber-primary); }
.stat-card--secondary .stat-bg-effect { background: var(--cyber-secondary); }
.stat-card--accent .stat-bg-effect { background: var(--cyber-accent); }
.stat-card--success .stat-bg-effect { background: var(--cyber-success); }

.stat-icon {
  width: 48px;
  height: 48px;
  padding: 12px;
  border-radius: 10px;
  background: rgba(0, 240, 255, 0.1);
  color: var(--cyber-primary);

  :deep(svg) {
    width: 100%;
    height: 100%;
  }
}

.stat-card--secondary .stat-icon {
  background: rgba(255, 0, 255, 0.1);
  color: var(--cyber-secondary);
}

.stat-card--accent .stat-icon {
  background: rgba(255, 215, 0, 0.1);
  color: var(--cyber-accent);
}

.stat-card--success .stat-icon {
  background: rgba(0, 255, 136, 0.1);
  color: var(--cyber-success);
}

.stat-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.stat-value {
  font-family: 'Orbitron', sans-serif;
  font-size: 32px;
  font-weight: 700;
}

.stat-label {
  font-size: 14px;
  color: var(--cyber-text-secondary);
}

.stat-trend {
  font-size: 12px;
  color: var(--cyber-danger);
  font-weight: 600;
}

.stat-trend.positive {
  color: var(--cyber-success);
}

.stat-glow-line {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 1px;
  background: linear-gradient(90deg, transparent, rgba(0, 240, 255, 0.5), transparent);
}

.content-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  margin-bottom: 20px;

  @media (max-width: 1024px) {
    grid-template-columns: 1fr;
  }
}

.panel {
  background: var(--cyber-bg-card);
  border: 1px solid var(--cyber-border);
  border-radius: 12px;
  padding: 20px;
  animation: panelFadeIn 0.6s ease backwards;
}

@keyframes panelFadeIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 1px solid rgba(0, 240, 255, 0.1);
}

.panel-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 16px;
  font-weight: 600;
  color: var(--cyber-text-primary);
}

.title-icon {
  width: 20px;
  height: 20px;
  color: var(--cyber-primary);

  :deep(svg) {
    width: 100%;
    height: 100%;
  }
}

.panel-badge {
  padding: 4px 10px;
  background: var(--cyber-primary);
  color: var(--cyber-bg-dark);
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
}

.quick-actions {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;

  @media (max-width: 480px) {
    grid-template-columns: 1fr;
  }
}

.quick-action-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  background: rgba(0, 240, 255, 0.03);
  border: 1px solid rgba(0, 240, 255, 0.1);
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;

  &:hover {
    background: rgba(0, 240, 255, 0.08);
    border-color: rgba(0, 240, 255, 0.3);
    transform: translateX(5px);

    .action-arrow {
      transform: translateX(5px);
      opacity: 1;
    }
  }
}

.action-icon {
  width: 36px;
  height: 36px;
  padding: 8px;
  background: rgba(0, 240, 255, 0.1);
  border-radius: 8px;
  color: var(--cyber-primary);

  :deep(svg) {
    width: 100%;
    height: 100%;
  }
}

.action-label {
  flex: 1;
  font-size: 14px;
  color: var(--cyber-text-primary);
}

.action-arrow {
  color: var(--cyber-text-muted);
  transition: all 0.3s;
  opacity: 0;
}

.task-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.task-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 14px 16px;
  background: rgba(0, 240, 255, 0.03);
  border: 1px solid rgba(0, 240, 255, 0.1);
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;

  &:hover {
    background: rgba(0, 240, 255, 0.08);
    border-color: rgba(0, 240, 255, 0.2);
  }
}

.task-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.task-title {
  font-size: 14px;
  color: var(--cyber-text-primary);
}

.task-team {
  font-size: 12px;
  color: var(--cyber-text-muted);
}

.task-progress {
  display: flex;
  align-items: center;
  gap: 10px;
}

.progress-bar {
  width: 80px;
  height: 6px;
  background: rgba(0, 240, 255, 0.1);
  border-radius: 3px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, var(--cyber-primary), var(--cyber-secondary));
  border-radius: 3px;
  transition: width 0.5s ease;
}

.progress-text {
  font-size: 12px;
  color: var(--cyber-primary);
  font-weight: 600;
}

.status-indicator {
  width: 10px;
  height: 10px;
  border-radius: 50%;
}

.status-indicator.running {
  background: var(--cyber-success);
  animation: taskPulse 1.5s ease-in-out infinite;
}

@keyframes taskPulse {
  0%, 100% { box-shadow: 0 0 0 0 rgba(0, 255, 136, 0.4); }
  50% { box-shadow: 0 0 0 8px rgba(0, 255, 136, 0); }
}

.empty-state {
  padding: 40px;
  text-align: center;
  color: var(--cyber-text-muted);
}

.agent-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;

  @media (max-width: 600px) {
    grid-template-columns: 1fr;
  }
}

.agent-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px;
  background: rgba(0, 240, 255, 0.03);
  border: 1px solid rgba(0, 240, 255, 0.1);
  border-radius: 8px;
  transition: all 0.3s;

  &:hover {
    background: rgba(0, 240, 255, 0.08);
  }

  &.inactive {
    opacity: 0.5;
  }
}

.agent-avatar {
  font-size: 32px;
}

.agent-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.agent-name {
  font-size: 14px;
  color: var(--cyber-text-primary);
  font-weight: 500;
}

.agent-role {
  font-size: 12px;
  color: var(--cyber-text-muted);
}

.agent-stats {
  display: flex;
  gap: 12px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
}

.stat-num {
  font-family: 'Orbitron', sans-serif;
  font-size: 14px;
  color: var(--cyber-primary);
}

.stat-num.success {
  color: var(--cyber-success);
}

.stat-desc {
  font-size: 10px;
  color: var(--cyber-text-muted);
}

.agent-status-indicator {
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 10px;
  font-weight: 600;
  text-transform: uppercase;

  &.online {
    background: rgba(0, 255, 136, 0.1);
    color: var(--cyber-success);
    border: 1px solid rgba(0, 255, 136, 0.3);
  }

  &.offline {
    background: rgba(100, 116, 139, 0.1);
    color: var(--cyber-text-muted);
    border: 1px solid rgba(100, 116, 139, 0.3);
  }
}

.activity-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.activity-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 10px;
  background: rgba(0, 240, 255, 0.02);
  border-radius: 6px;
  transition: all 0.3s;

  &:hover {
    background: rgba(0, 240, 255, 0.05);
  }
}

.activity-time {
  font-family: 'Orbitron', sans-serif;
  font-size: 12px;
  color: var(--cyber-text-muted);
  min-width: 50px;
}

.activity-content {
  display: flex;
  align-items: center;
  gap: 10px;
  flex: 1;
}

.activity-icon {
  width: 18px;
  height: 18px;
  color: var(--cyber-success);

  :deep(svg) {
    width: 100%;
    height: 100%;
  }
}

.activity-text {
  font-size: 13px;
  color: var(--cyber-text-secondary);
}
</style>
