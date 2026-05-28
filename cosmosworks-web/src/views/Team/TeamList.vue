<template>
  <div class="team-list-page">
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title cyber-title">团队管理</h1>
        <p class="page-subtitle">创建和管理你的 Agent 工作团队</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" @click="$router.push('/teams/create')">
          <span>+ 创建团队</span>
        </el-button>
      </div>
    </div>

    <div class="team-grid">
      <div
        v-for="(team, index) in teamStore.teams"
        :key="team.id"
        class="team-card cyber-card"
        :style="{ animationDelay: `${index * 0.1}s` }"
      >
        <div class="team-header">
          <div class="team-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/>
              <circle cx="9" cy="7" r="4"/>
              <path d="M23 21v-2a4 4 0 0 0-3-3.87"/>
              <path d="M16 3.13a4 4 0 0 1 0 7.75"/>
            </svg>
          </div>
          <div class="team-info">
            <h3 class="team-name">{{ team.name }}</h3>
            <span class="team-template" v-if="team.isTemplate">模板</span>
          </div>
          <div class="team-mode">
            {{ getModeName(team.collaborationMode) }}
          </div>
        </div>

        <p class="team-desc">{{ team.description }}</p>

        <div class="team-members">
          <div class="members-label">团队成员 ({{ team.memberCount }})</div>
          <div class="members-avatars">
            <div v-for="member in team.members.slice(0, 4)" :key="member.agentId" class="member-avatar">
              {{ getAgentAvatar(member.agentId) }}
            </div>
            <div v-if="team.members.length > 4" class="member-more">
              +{{ team.members.length - 4 }}
            </div>
          </div>
        </div>

        <div class="team-stats">
          <div class="stat-item">
            <span class="stat-value">{{ team.stats.tasksCompleted }}</span>
            <span class="stat-label">已完成</span>
          </div>
          <div class="stat-item">
            <span class="stat-value warning">{{ team.stats.activeTasks }}</span>
            <span class="stat-label">进行中</span>
          </div>
        </div>

        <div class="team-footer">
          <button class="action-btn" @click="$router.push(`/teams/edit/${team.id}`)">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"/>
              <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"/>
            </svg>
            编辑
          </button>
          <button class="action-btn primary" @click="$router.push('/tasks')">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M9 11l3 3L22 4"/>
              <path d="M21 12v7a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h11"/>
            </svg>
            使用团队
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { useTeamStore, useAgentStore } from '@/store'

const teamStore = useTeamStore()
const agentStore = useAgentStore()

const getModeName = (mode) => {
  const modes = { 1: '串行', 2: '并行', 3: '自由讨论' }
  return modes[mode] || '未知'
}

const getAgentAvatar = (agentId) => {
  const agent = agentStore.agents.find(a => a.id === agentId)
  return agent?.avatar || '🤖'
}

onMounted(async () => {
  await Promise.all([
    teamStore.fetchTeams(),
    agentStore.fetchAgents()
  ])
})
</script>

<style scoped lang="scss">
.team-list-page {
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

.team-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(400px, 1fr));
  gap: 20px;

  @media (max-width: 768px) {
    grid-template-columns: 1fr;
  }
}

.team-card {
  padding: 24px;
  animation: cardSlideIn 0.5s ease backwards;
}

@keyframes cardSlideIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.team-header {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-bottom: 14px;
}

.team-icon {
  width: 48px;
  height: 48px;
  padding: 12px;
  background: rgba(0, 240, 255, 0.1);
  border: 1px solid rgba(0, 240, 255, 0.3);
  border-radius: 10px;
  color: var(--cyber-primary);

  svg {
    width: 100%;
    height: 100%;
  }
}

.team-info {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 10px;
}

.team-name {
  font-size: 18px;
  font-weight: 600;
  color: var(--cyber-text-primary);
}

.team-template {
  padding: 2px 8px;
  background: rgba(255, 215, 0, 0.1);
  border: 1px solid rgba(255, 215, 0, 0.3);
  border-radius: 4px;
  font-size: 11px;
  color: var(--cyber-accent);
}

.team-mode {
  padding: 6px 12px;
  background: rgba(255, 0, 255, 0.1);
  border: 1px solid rgba(255, 0, 255, 0.3);
  border-radius: 6px;
  font-size: 12px;
  color: var(--cyber-secondary);
}

.team-desc {
  font-size: 14px;
  color: var(--cyber-text-secondary);
  margin-bottom: 16px;
  line-height: 1.5;
}

.team-members {
  margin-bottom: 16px;
}

.members-label {
  font-size: 12px;
  color: var(--cyber-text-muted);
  margin-bottom: 10px;
}

.members-avatars {
  display: flex;
  gap: 8px;
}

.member-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: rgba(0, 240, 255, 0.1);
  border: 2px solid rgba(0, 240, 255, 0.3);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
}

.member-more {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: rgba(100, 116, 139, 0.2);
  border: 2px solid rgba(100, 116, 139, 0.3);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  color: var(--cyber-text-muted);
}

.team-stats {
  display: flex;
  gap: 20px;
  padding: 14px;
  background: rgba(0, 240, 255, 0.03);
  border-radius: 8px;
  margin-bottom: 16px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.stat-value {
  font-family: 'Orbitron', sans-serif;
  font-size: 20px;
  color: var(--cyber-primary);

  &.warning {
    color: var(--cyber-warning);
  }
}

.stat-label {
  font-size: 11px;
  color: var(--cyber-text-muted);
}

.team-footer {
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
  background: transparent;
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
    background: rgba(0, 240, 255, 0.05);
    border-color: rgba(0, 240, 255, 0.4);
    color: var(--cyber-primary);
  }

  &.primary {
    background: rgba(0, 240, 255, 0.1);
    border-color: rgba(0, 240, 255, 0.3);
    color: var(--cyber-primary);

    &:hover {
      background: var(--cyber-primary);
      color: var(--cyber-bg-dark);
    }
  }
}
</style>
