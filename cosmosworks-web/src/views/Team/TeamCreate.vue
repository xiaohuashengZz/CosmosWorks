<template>
  <div class="team-create-page">
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title cyber-title">创建团队</h1>
        <p class="page-subtitle">组建你的 AI Agent 工作团队</p>
      </div>
    </div>

    <div class="create-container">
      <!-- 团队信息面板 -->
      <div class="form-panel">
        <div class="panel-header">
          <div class="panel-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/>
              <circle cx="9" cy="7" r="4"/>
              <line x1="19" y1="8" x2="19" y2="14"/>
              <line x1="16" y1="11" x2="22" y2="11"/>
            </svg>
          </div>
          <h2>团队信息</h2>
        </div>

        <!-- 团队名称 -->
        <div class="form-group">
          <label class="form-label">团队名称</label>
          <el-input v-model="form.name" placeholder="输入团队名称" class="form-input" />
        </div>

        <!-- 团队描述 -->
        <div class="form-group">
          <label class="form-label">团队描述</label>
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="4"
            placeholder="描述团队职责..."
            class="form-textarea"
          />
        </div>

        <!-- 协作模式 -->
        <div class="form-group">
          <label class="form-label">协作模式</label>
          <div class="mode-cards">
            <div
              class="mode-card"
              :class="{ active: form.collaborationMode === 1 }"
              @click="form.collaborationMode = 1"
            >
              <span class="mode-icon">🔗</span>
              <span class="mode-name">串行模式</span>
              <span class="mode-desc">按顺序执行任务</span>
            </div>
            <div
              class="mode-card"
              :class="{ active: form.collaborationMode === 2 }"
              @click="form.collaborationMode = 2"
            >
              <span class="mode-icon">⚡</span>
              <span class="mode-name">并行模式</span>
              <span class="mode-desc">同时执行任务</span>
            </div>
            <div
              class="mode-card"
              :class="{ active: form.collaborationMode === 3 }"
              @click="form.collaborationMode = 3"
            >
              <span class="mode-icon">💬</span>
              <span class="mode-name">自由讨论</span>
              <span class="mode-desc">多Agent头脑风暴</span>
            </div>
          </div>
        </div>

        <!-- 设为模板 -->
        <div class="form-group">
          <label class="form-label">设为模板</label>
          <el-switch v-model="form.isTemplate" />
        </div>
      </div>

      <!-- Agent选择面板 -->
      <div class="agents-panel">
        <div class="panel-header">
          <div class="panel-icon secondary">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="12" cy="8" r="5"/>
              <path d="M20 21a8 8 0 1 0-16 0"/>
            </svg>
          </div>
          <h2>选择 Agent</h2>
          <span class="selected-count">已选 {{ selectedAgents.length }} 个</span>
        </div>

        <div class="agents-list">
          <div
            v-for="agent in agentStore.agents"
            :key="agent.id"
            class="agent-item"
            :class="{ selected: selectedAgents.includes(agent.id) }"
            @click="toggleAgent(agent.id)"
          >
            <div class="agent-checkbox">
              <span v-if="selectedAgents.includes(agent.id)">✓</span>
            </div>
            <div class="agent-avatar">{{ agent.avatar }}</div>
            <div class="agent-info">
              <span class="agent-name">{{ agent.name }}</span>
              <span class="agent-role">{{ agent.role }}</span>
            </div>
            <div class="agent-status" :class="agent.status === 1 ? 'online' : 'offline'">
              {{ agent.status === 1 ? '在线' : '离线' }}
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="form-actions">
      <button class="cyber-btn" @click="handleSubmit">
        <span>创建团队</span>
      </button>
      <button class="cyber-btn secondary" @click="$router.back()">
        <span>取消</span>
      </button>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useTeamStore, useAgentStore } from '@/store'
import { ElMessage } from 'element-plus'

const router = useRouter()
const teamStore = useTeamStore()
const agentStore = useAgentStore()

const selectedAgents = ref([])

const form = reactive({
  name: '',
  description: '',
  collaborationMode: 1,
  isTemplate: false
})

const toggleAgent = (id) => {
  const index = selectedAgents.value.indexOf(id)
  if (index === -1) {
    selectedAgents.value.push(id)
  } else {
    selectedAgents.value.splice(index, 1)
  }
}

const handleSubmit = async () => {
  if (!form.name) {
    ElMessage.warning('请输入团队名称')
    return
  }
  if (selectedAgents.value.length === 0) {
    ElMessage.warning('请至少选择一个 Agent')
    return
  }

  const members = selectedAgents.value.map((id, index) => {
    const agent = agentStore.agents.find(a => a.id === id)
    return {
      agentId: id,
      name: agent.name,
      role: agent.role,
      orderNum: index + 1
    }
  })

  await teamStore.createTeam({
    ...form,
    members,
    memberCount: members.length
  })

  ElMessage.success('团队创建成功！')
  router.push('/teams')
}

onMounted(() => {
  agentStore.fetchAgents()
})
</script>

<style scoped lang="scss">
.team-create-page {
  animation: fadeIn 0.5s ease;
}

.page-header {
  margin-bottom: 28px;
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

.create-container {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 24px;
  margin-bottom: 24px;
}

.form-panel,
.agents-panel {
  background: var(--cyber-bg-card);
  border: 1px solid var(--cyber-border);
  border-radius: 12px;
  padding: 24px;
}

.panel-header {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid rgba(0, 240, 255, 0.1);

  h2 {
    font-size: 18px;
    font-weight: 600;
    color: var(--cyber-text-primary);
    flex: 1;
  }
}

.panel-icon {
  width: 44px;
  height: 44px;
  padding: 10px;
  background: rgba(0, 240, 255, 0.1);
  border: 1px solid rgba(0, 240, 255, 0.3);
  border-radius: 10px;
  color: var(--cyber-primary);

  svg {
    width: 100%;
    height: 100%;
  }

  &.secondary {
    background: rgba(255, 0, 255, 0.1);
    border-color: rgba(255, 0, 255, 0.3);
    color: var(--cyber-secondary);
  }
}

.selected-count {
  padding: 4px 12px;
  background: rgba(0, 240, 255, 0.1);
  border-radius: 20px;
  font-size: 13px;
  color: var(--cyber-primary);
}

// 表单组样式
.form-group {
  margin-bottom: 24px;

  &:last-child {
    margin-bottom: 0;
  }
}

.form-label {
  display: block;
  color: var(--cyber-text-primary);
  font-weight: 600;
  font-size: 15px;
  margin-bottom: 12px;
  line-height: 1.5;
}

.form-input {
  width: 100%;

  :deep(.el-input__wrapper) {
    background: var(--cyber-bg-medium);
    border: 1px solid rgba(0, 240, 255, 0.2);
    box-shadow: none !important;
    padding: 12px 16px;

    &:hover {
      border-color: rgba(0, 240, 255, 0.4);
    }

    &.is-focus {
      border-color: var(--cyber-primary);
      box-shadow: 0 0 0 1px var(--cyber-primary) !important;
    }
  }

  :deep(.el-input__inner) {
    color: var(--cyber-text-primary);
    font-size: 14px;
  }
}

.form-textarea {
  width: 100%;

  :deep(.el-textarea__inner) {
    background: var(--cyber-bg-medium);
    border: 1px solid rgba(0, 240, 255, 0.2);
    box-shadow: none !important;
    color: var(--cyber-text-primary);
    font-size: 14px;
    resize: vertical;
    min-height: 100px;
    padding: 12px 16px;

    &:hover {
      border-color: rgba(0, 240, 255, 0.4);
    }

    &:focus {
      border-color: var(--cyber-primary);
      box-shadow: 0 0 0 1px var(--cyber-primary) !important;
    }
  }
}

// 协作模式卡片
.mode-cards {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.mode-card {
  flex: 1;
  min-width: 100px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 20px 16px;
  background: rgba(0, 240, 255, 0.03);
  border: 1px solid rgba(0, 240, 255, 0.15);
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.3s;
  text-align: center;

  &:hover {
    border-color: rgba(0, 240, 255, 0.4);
    background: rgba(0, 240, 255, 0.06);
  }

  &.active {
    background: rgba(0, 240, 255, 0.12);
    border-color: var(--cyber-primary);
    box-shadow: 0 0 20px rgba(0, 240, 255, 0.25);
  }

  .mode-icon {
    font-size: 28px;
  }

  .mode-name {
    font-size: 14px;
    font-weight: 600;
    color: var(--cyber-text-primary);
  }

  .mode-desc {
    font-size: 12px;
    color: var(--cyber-text-muted);
  }
}

// Agent 列表
.agents-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  max-height: 420px;
  overflow-y: auto;
}

.agent-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px;
  background: rgba(0, 240, 255, 0.03);
  border: 1px solid rgba(0, 240, 255, 0.1);
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;

  &:hover {
    background: rgba(0, 240, 255, 0.08);
    border-color: rgba(0, 240, 255, 0.2);
  }

  &.selected {
    background: rgba(0, 240, 255, 0.1);
    border-color: rgba(0, 240, 255, 0.4);
  }
}

.agent-checkbox {
  width: 22px;
  height: 22px;
  border: 2px solid rgba(0, 240, 255, 0.3);
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  color: var(--cyber-primary);
  transition: all 0.3s;

  .selected & {
    background: var(--cyber-primary);
    border-color: var(--cyber-primary);
    color: var(--cyber-bg-dark);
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

.agent-status {
  padding: 4px 10px;
  border-radius: 4px;
  font-size: 11px;
  font-weight: 600;

  &.online {
    background: rgba(0, 255, 136, 0.1);
    color: var(--cyber-success);
  }

  &.offline {
    background: rgba(100, 116, 139, 0.1);
    color: var(--cyber-text-muted);
  }
}

.form-actions {
  display: flex;
  gap: 12px;

  .cyber-btn {
    min-width: 140px;
    height: 48px;
  }
}
</style>
