<template>
  <div class="agent-list-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title cyber-title">Agent 管理</h1>
        <p class="page-subtitle">管理你的 AI Agent 团队，创建、配置和监控 Agent 状态</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" @click="$router.push('/agents/create')">
          <span>+ 创建 Agent</span>
        </el-button>
      </div>
    </div>

    <!-- 筛选栏 -->
    <div class="filter-bar">
      <div class="filter-tabs">
        <button
          v-for="tab in filterTabs"
          :key="tab.value"
          class="filter-tab"
          :class="{ active: currentFilter === tab.value }"
          @click="currentFilter = tab.value"
        >
          {{ tab.label }}
          <span class="tab-count">{{ getTabCount(tab.value) }}</span>
        </button>
      </div>
      <div class="filter-search">
        <el-input
          v-model="searchQuery"
          placeholder="搜索 Agent..."
          class="cyber-input"
          clearable
        >
          <template #prefix>
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" class="search-icon">
              <circle cx="11" cy="11" r="8"/>
              <path d="m21 21-4.35-4.35"/>
            </svg>
          </template>
        </el-input>
      </div>
    </div>

    <!-- Agent 列表 -->
    <div class="agent-grid">
      <div
        v-for="(agent, index) in filteredAgents"
        :key="agent.id"
        class="agent-card cyber-card"
        :style="{ animationDelay: `${index * 0.08}s` }"
      >
        <!-- 卡片头部 -->
        <div class="card-header">
          <div class="agent-avatar-large">{{ agent.avatar }}</div>
          <div class="agent-header-info">
            <h3 class="agent-name">{{ agent.name }}</h3>
            <span class="agent-role-badge">{{ agent.role }}</span>
          </div>
          <div class="agent-status-badge" :class="agent.status === 1 ? 'online' : 'offline'">
            <span class="status-dot"></span>
            {{ agent.status === 1 ? '在线' : '离线' }}
          </div>
        </div>

        <!-- 卡片内容 -->
        <div class="card-body">
          <div class="info-row">
            <span class="info-label">绑定模型</span>
            <span class="info-value">{{ agent.modelName }}</span>
          </div>
          <div class="info-row">
            <span class="info-label">Temperature</span>
            <span class="info-value">{{ agent.temperature }}</span>
          </div>
          <div class="info-row">
            <span class="info-label">记忆类型</span>
            <span class="info-value">{{ agent.memoryType === 1 ? '短期记忆' : '长期记忆' }}</span>
          </div>
          <div class="info-row">
            <span class="info-label">绑定工具</span>
            <div class="tools-list">
              <span v-for="tool in agent.tools.slice(0, 2)" :key="tool" class="tool-tag">{{ tool }}</span>
              <span v-if="agent.tools.length > 2" class="tool-more">+{{ agent.tools.length - 2 }}</span>
            </div>
          </div>
        </div>

        <!-- 统计数据 -->
        <div class="card-stats">
          <div class="stat-item">
            <span class="stat-value">{{ agent.stats.tasksCompleted }}</span>
            <span class="stat-label">完成任务</span>
          </div>
          <div class="stat-divider"></div>
          <div class="stat-item">
            <span class="stat-value success">{{ agent.stats.successRate }}%</span>
            <span class="stat-label">成功率</span>
          </div>
        </div>

        <!-- 卡片底部 -->
        <div class="card-footer">
          <button class="action-btn" @click="editAgent(agent)">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"/>
              <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"/>
            </svg>
            编辑
          </button>
          <button class="action-btn" @click="toggleAgentStatus(agent)">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path v-if="agent.status === 1" d="M18.36 6.64a9 9 0 1 1-12.73 0"/>
              <line v-if="agent.status === 1" x1="12" y1="2" x2="12" y2="12"/>
              <circle v-if="agent.status === 0" cx="12" cy="12" r="10"/>
              <polyline v-if="agent.status === 0" points="12 6 12 12 16 14"/>
            </svg>
            {{ agent.status === 1 ? '禁用' : '启用' }}
          </button>
          <button class="action-btn danger" @click="deleteAgent(agent)">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <polyline points="3 6 5 6 21 6"/>
              <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/>
            </svg>
            删除
          </button>
        </div>

        <!-- 装饰线 -->
        <div class="card-glow-line"></div>
      </div>
    </div>

    <!-- 空状态 -->
    <div v-if="filteredAgents.length === 0" class="empty-state">
      <div class="empty-icon">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
          <circle cx="12" cy="8" r="5"/>
          <path d="M20 21a8 8 0 1 0-16 0"/>
        </svg>
      </div>
      <h3>暂无 Agent</h3>
      <p>点击上方按钮创建你的第一个 AI Agent</p>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAgentStore } from '@/store'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const agentStore = useAgentStore()

const currentFilter = ref('all')
const searchQuery = ref('')

const filterTabs = [
  { label: '全部', value: 'all' },
  { label: '在线', value: 'online' },
  { label: '离线', value: 'offline' }
]

const filteredAgents = computed(() => {
  let agents = agentStore.agents

  // 状态筛选
  if (currentFilter.value === 'online') {
    agents = agents.filter(a => a.status === 1)
  } else if (currentFilter.value === 'offline') {
    agents = agents.filter(a => a.status === 0)
  }

  // 搜索筛选
  if (searchQuery.value) {
    const query = searchQuery.value.toLowerCase()
    agents = agents.filter(a =>
      a.name.toLowerCase().includes(query) ||
      a.role.toLowerCase().includes(query)
    )
  }

  return agents
})

const getTabCount = (tab) => {
  if (tab === 'all') return agentStore.agentCount
  if (tab === 'online') return agentStore.activeAgentCount
  if (tab === 'offline') return agentStore.agentCount - agentStore.activeAgentCount
  return 0
}

const editAgent = (agent) => {
  ElMessage.info(`编辑 ${agent.name}`)
}

const toggleAgentStatus = async (agent) => {
  await agentStore.toggleStatus(agent.id)
  ElMessage({
    message: `${agent.name} 已${agent.status === 1 ? '启用' : '禁用'}`,
    type: 'success'
  })
}

const deleteAgent = async (agent) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除 Agent「${agent.name}」吗？此操作不可撤销。`,
      '删除确认',
      {
        confirmButtonText: '确认删除',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    await agentStore.deleteAgent(agent.id)
    ElMessage.success('删除成功')
  } catch {
    // 用户取消
  }
}

onMounted(() => {
  agentStore.fetchAgents()
})
</script>

<style scoped lang="scss">
.agent-list-page {
  animation: fadeIn 0.5s ease;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 28px;
  flex-wrap: wrap;
  gap: 16px;
}

.page-title {
  font-size: 28px;
  font-weight: 700;
  margin-bottom: 6px;
}

.page-subtitle {
  color: var(--cyber-text-secondary);
  font-size: 14px;
}

.filter-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding: 16px 20px;
  background: var(--cyber-bg-card);
  border: 1px solid var(--cyber-border);
  border-radius: 10px;
  flex-wrap: wrap;
  gap: 16px;
}

.filter-tabs {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.filter-tab {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 16px;
  background: transparent;
  border: 1px solid transparent;
  border-radius: 6px;
  color: var(--cyber-text-secondary);
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s;

  &:hover {
    background: rgba(0, 240, 255, 0.05);
    color: var(--cyber-text-primary);
  }

  &.active {
    background: rgba(0, 240, 255, 0.1);
    border-color: rgba(0, 240, 255, 0.3);
    color: var(--cyber-primary);
  }
}

.tab-count {
  padding: 2px 8px;
  background: rgba(0, 240, 255, 0.15);
  border-radius: 10px;
  font-size: 12px;
  font-weight: 600;
}

.filter-search {
  width: 280px;
  min-width: 200px;
}

.search-icon {
  width: 16px;
  height: 16px;
}

.agent-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(360px, 1fr));
  gap: 20px;

  @media (max-width: 768px) {
    grid-template-columns: 1fr;
  }
}

.agent-card {
  position: relative;
  padding: 24px;
  background: var(--cyber-bg-card);
  border: 1px solid var(--cyber-border);
  border-radius: 12px;
  animation: cardSlideIn 0.5s ease backwards;
  overflow: hidden;

  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 2px;
    background: linear-gradient(90deg, var(--cyber-primary), var(--cyber-secondary));
    opacity: 0;
    transition: opacity 0.3s;
  }

  &:hover {
    border-color: rgba(0, 240, 255, 0.4);
    transform: translateY(-4px);
    box-shadow: 0 12px 40px rgba(0, 0, 0, 0.3), 0 0 20px rgba(0, 240, 255, 0.1);

    &::before {
      opacity: 1;
    }
  }
}

@keyframes cardSlideIn {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.card-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid rgba(0, 240, 255, 0.1);
}

.agent-avatar-large {
  font-size: 48px;
  filter: drop-shadow(0 0 10px rgba(0, 240, 255, 0.3));
}

.agent-header-info {
  flex: 1;
}

.agent-name {
  font-size: 18px;
  font-weight: 600;
  color: var(--cyber-text-primary);
  margin-bottom: 6px;
}

.agent-role-badge {
  display: inline-block;
  padding: 4px 10px;
  background: rgba(0, 240, 255, 0.1);
  border: 1px solid rgba(0, 240, 255, 0.3);
  border-radius: 4px;
  font-size: 12px;
  color: var(--cyber-primary);
}

.agent-status-badge {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;

  &.online {
    background: rgba(0, 255, 136, 0.1);
    border: 1px solid rgba(0, 255, 136, 0.3);
    color: var(--cyber-success);
  }

  &.offline {
    background: rgba(100, 116, 139, 0.1);
    border: 1px solid rgba(100, 116, 139, 0.3);
    color: var(--cyber-text-muted);
  }
}

.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: currentColor;
}

.online .status-dot {
  animation: statusPulse 2s ease-in-out infinite;
}

@keyframes statusPulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.4; }
}

.card-body {
  margin-bottom: 20px;
}

.info-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px solid rgba(0, 240, 255, 0.05);

  &:last-child {
    border-bottom: none;
  }
}

.info-label {
  font-size: 13px;
  color: var(--cyber-text-muted);
}

.info-value {
  font-size: 13px;
  color: var(--cyber-text-primary);
}

.tools-list {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
  justify-content: flex-end;
}

.tool-tag {
  padding: 2px 8px;
  background: rgba(255, 0, 255, 0.1);
  border: 1px solid rgba(255, 0, 255, 0.2);
  border-radius: 4px;
  font-size: 11px;
  color: var(--cyber-secondary);
}

.tool-more {
  font-size: 11px;
  color: var(--cyber-text-muted);
}

.card-stats {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 24px;
  padding: 16px;
  background: rgba(0, 240, 255, 0.03);
  border-radius: 8px;
  margin-bottom: 16px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.stat-value {
  font-family: 'Orbitron', sans-serif;
  font-size: 22px;
  font-weight: 700;
  color: var(--cyber-primary);
}

.stat-value.success {
  color: var(--cyber-success);
}

.stat-label {
  font-size: 11px;
  color: var(--cyber-text-muted);
  text-transform: uppercase;
  letter-spacing: 1px;
}

.stat-divider {
  width: 1px;
  height: 36px;
  background: linear-gradient(180deg, transparent, rgba(0, 240, 255, 0.3), transparent);
}

.card-footer {
  display: flex;
  gap: 10px;
}

.action-btn {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: 10px;
  background: rgba(0, 240, 255, 0.05);
  border: 1px solid rgba(0, 240, 255, 0.2);
  border-radius: 6px;
  color: var(--cyber-text-secondary);
  font-size: 13px;
  cursor: pointer;
  transition: all 0.3s;

  svg {
    width: 16px;
    height: 16px;
  }

  &:hover {
    background: rgba(0, 240, 255, 0.1);
    border-color: rgba(0, 240, 255, 0.4);
    color: var(--cyber-primary);
  }

  &.danger:hover {
    background: rgba(255, 51, 102, 0.1);
    border-color: rgba(255, 51, 102, 0.4);
    color: var(--cyber-danger);
  }
}

.card-glow-line {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 1px;
  background: linear-gradient(90deg, transparent, rgba(0, 240, 255, 0.3), transparent);
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 20px;
  text-align: center;
}

.empty-icon {
  width: 80px;
  height: 80px;
  margin-bottom: 20px;
  color: var(--cyber-text-muted);
  opacity: 0.5;

  svg {
    width: 100%;
    height: 100%;
  }
}

.empty-state h3 {
  font-size: 18px;
  color: var(--cyber-text-secondary);
  margin-bottom: 8px;
}

.empty-state p {
  font-size: 14px;
  color: var(--cyber-text-muted);
}
</style>
