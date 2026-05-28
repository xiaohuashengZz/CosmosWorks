<template>
  <div class="task-detail-page">
    <!-- 顶部信息栏 -->
    <div class="detail-header">
      <button class="back-btn" @click="$router.back()">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M19 12H5M12 19l-7-7 7-7"/>
        </svg>
        返回
      </button>

      <div class="task-info" v-if="taskStore.currentTask">
        <h1 class="task-title">{{ taskStore.currentTask.title }}</h1>
        <div class="task-meta">
          <span class="meta-item">
            <span class="meta-icon">👥</span>
            {{ taskStore.currentTask.teamName }}
          </span>
          <span class="meta-item">
            <span class="meta-icon">🔄</span>
            {{ getModeName(taskStore.currentTask.collaborationMode) }}
          </span>
          <span class="meta-item status" :class="getStatusClass(taskStore.currentTask.status)">
            <span class="status-dot"></span>
            {{ getStatusName(taskStore.currentTask.status) }}
          </span>
        </div>
      </div>

      <div class="header-actions" v-if="taskStore.currentTask">
        <div class="progress-info" v-if="taskStore.currentTask.status === 1">
          <span class="progress-label">执行进度</span>
          <div class="progress-bar">
            <div class="progress-fill" :style="{ width: `${taskStore.currentTask.progress}%` }"></div>
          </div>
          <span class="progress-value">{{ taskStore.currentTask.progress }}%</span>
        </div>
        <button v-if="taskStore.currentTask.status === 0" class="cyber-btn" @click="startTask">
          <span>开始执行</span>
        </button>
        <button v-if="taskStore.currentTask.status === 2" class="cyber-btn secondary">
          <span>导出结果</span>
        </button>
      </div>
    </div>

    <div class="detail-content">
      <!-- 协作面板 -->
      <div class="collaboration-panel">
        <div class="panel-header">
          <div class="panel-title">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" class="title-icon">
              <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/>
            </svg>
            协作过程
          </div>
          <div class="panel-status" v-if="taskStore.currentTask?.status === 1">
            <span class="live-indicator"></span>
            实时协作中
          </div>
        </div>

        <!-- 对话列表 -->
        <div class="chat-container" ref="chatContainer">
          <div
            v-for="(chat, index) in taskStore.taskChats"
            :key="chat.id"
            class="chat-item"
            :class="chat.role"
            :style="{ animationDelay: `${index * 0.1}s` }"
          >
            <div class="chat-avatar">{{ chat.agentAvatar }}</div>
            <div class="chat-bubble">
              <div class="chat-header">
                <span class="chat-name">{{ chat.agentName }}</span>
                <span class="chat-time">{{ chat.sendTime }}</span>
              </div>
              <div class="chat-content" :class="{ thinking: chat.thinking }">
                <span class="typing-indicator" v-if="chat.thinking">
                  <span></span><span></span><span></span>
                </span>
                {{ chat.content }}
              </div>
              <div class="chat-glow"></div>
            </div>
          </div>

          <!-- 正在输入指示器 -->
          <div v-if="isTyping" class="chat-item agent">
            <div class="chat-avatar">🤖</div>
            <div class="chat-bubble">
              <div class="chat-header">
                <span class="chat-name">Agent</span>
              </div>
              <div class="chat-content thinking">
                <span class="typing-indicator">
                  <span></span><span></span><span></span>
                </span>
              </div>
            </div>
          </div>
        </div>

        <!-- 输入区域 -->
        <div class="input-area">
          <input
            v-model="userInput"
            placeholder="输入消息..."
            class="chat-input"
            @keyup.enter="sendMessage"
          />
          <button class="send-btn" @click="sendMessage">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <line x1="22" y1="2" x2="11" y2="13"/>
              <polygon points="22 2 15 22 11 13 2 9 22 2"/>
            </svg>
          </button>
        </div>
      </div>

      <!-- 任务信息侧边栏 -->
      <div class="info-sidebar" v-if="taskStore.currentTask">
        <div class="info-card">
          <h3>任务描述</h3>
          <p>{{ taskStore.currentTask.content }}</p>
        </div>

        <div class="info-card">
          <h3>执行团队</h3>
          <div class="team-members">
            <div v-for="member in teamMembers" :key="member.agentId" class="member-item">
              <span class="member-avatar">{{ getAgentAvatar(member.agentId) }}</span>
              <span class="member-name">{{ member.name }}</span>
              <span class="member-role">{{ member.role }}</span>
            </div>
          </div>
        </div>

        <div class="info-card">
          <h3>任务时间</h3>
          <div class="time-info">
            <div class="time-item">
              <span class="time-label">创建时间</span>
              <span class="time-value">{{ taskStore.currentTask.createTime }}</span>
            </div>
            <div class="time-item" v-if="taskStore.currentTask.finishTime">
              <span class="time-label">完成时间</span>
              <span class="time-value">{{ taskStore.currentTask.finishTime }}</span>
            </div>
          </div>
        </div>

        <div class="info-card" v-if="taskStore.currentTask.result">
          <h3>执行结果</h3>
          <div class="result-content">
            {{ taskStore.currentTask.result }}
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick } from 'vue'
import { useRoute } from 'vue-router'
import { useTaskStore, useTeamStore, useAgentStore } from '@/store'

const route = useRoute()
const taskStore = useTaskStore()
const teamStore = useTeamStore()
const agentStore = useAgentStore()

const chatContainer = ref(null)
const userInput = ref('')
const isTyping = ref(false)

const teamMembers = computed(() => {
  const team = teamStore.teams.find(t => t.id === taskStore.currentTask?.teamId)
  return team?.members || []
})

const getStatusClass = (status) => ({ 0: 'pending', 1: 'running', 2: 'completed' }[status])
const getStatusName = (status) => ({ 0: '待执行', 1: '进行中', 2: '已完成' }[status])
const getModeName = (mode) => ({ 1: '串行', 2: '并行', 3: '自由讨论' }[mode])

const getAgentAvatar = (agentId) => {
  const agent = agentStore.agents.find(a => a.id === agentId)
  return agent?.avatar || '🤖'
}

const startTask = async () => {
  await taskStore.startTask(taskStore.currentTask.id)
  simulateCollaboration()
}

const simulateCollaboration = () => {
  const messages = [
    { agentId: 1, agentName: 'PM-Agent', agentAvatar: '👩‍💼', content: '收到任务需求，开始进行需求分析...', thinking: false },
    { agentId: 6, agentName: 'Architect', agentAvatar: '🏗️', content: '基于需求分析结果，设计系统架构方案...', thinking: true },
    { agentId: 2, agentName: 'Java-Dev', agentAvatar: '👨‍💻', content: '根据架构设计，开始进行数据库表结构设计和接口定义...', thinking: true },
    { agentId: 3, agentName: 'Vue-Dev', agentAvatar: '👨‍🎨', content: '前端架构已设计完成，开始设计组件结构...', thinking: true },
    { agentId: 4, agentName: 'Test-Agent', agentAvatar: '🔍', content: '测试计划已制定，开始编写测试用例...', thinking: false }
  ]

  let index = 0
  const interval = setInterval(() => {
    if (index < messages.length) {
      isTyping.value = true
      setTimeout(() => {
        taskStore.taskChats.push({
          id: Date.now() + index,
          taskId: taskStore.currentTask.id,
          ...messages[index],
          role: 'agent',
          sendTime: new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit', second: '2-digit' }),
          orderNum: taskStore.taskChats.length + 1
        })
        isTyping.value = false
        scrollToBottom()
        index++
      }, 1500)
    } else {
      clearInterval(interval)
    }
  }, 2500)
}

const scrollToBottom = async () => {
  await nextTick()
  if (chatContainer.value) {
    chatContainer.value.scrollTop = chatContainer.value.scrollHeight
  }
}

const sendMessage = () => {
  if (!userInput.value.trim()) return

  taskStore.taskChats.push({
    id: Date.now(),
    taskId: taskStore.currentTask.id,
    agentId: 0,
    agentName: '用户',
    agentAvatar: '👤',
    content: userInput.value,
    role: 'user',
    sendTime: new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit', second: '2-digit' }),
    orderNum: taskStore.taskChats.length + 1
  })

  userInput.value = ''
  scrollToBottom()
}

onMounted(async () => {
  await Promise.all([
    taskStore.fetchTaskDetail(route.params.id),
    teamStore.fetchTeams(),
    agentStore.fetchAgents()
  ])
  scrollToBottom()
})
</script>

<style scoped lang="scss">
.task-detail-page {
  animation: fadeIn 0.5s ease;
  height: 100%;
  display: flex;
  flex-direction: column;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

.detail-header {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 20px 24px;
  background: var(--cyber-bg-card);
  border: 1px solid var(--cyber-border);
  border-radius: 12px;
  margin-bottom: 20px;
}

.back-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 16px;
  background: transparent;
  border: 1px solid rgba(0, 240, 255, 0.2);
  border-radius: 6px;
  color: var(--cyber-text-secondary);
  cursor: pointer;
  transition: all 0.3s;

  svg {
    width: 18px;
    height: 18px;
  }

  &:hover {
    background: rgba(0, 240, 255, 0.05);
    border-color: rgba(0, 240, 255, 0.4);
    color: var(--cyber-primary);
  }
}

.task-info {
  flex: 1;
}

.task-title {
  font-size: 20px;
  font-weight: 600;
  color: var(--cyber-text-primary);
  margin-bottom: 8px;
}

.task-meta {
  display: flex;
  gap: 20px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: var(--cyber-text-secondary);

  &.status {
    padding: 4px 12px;
    border-radius: 20px;
    font-weight: 600;

    .status-dot {
      width: 8px;
      height: 8px;
      border-radius: 50%;
      background: currentColor;
    }

    &.pending {
      background: rgba(255, 170, 0, 0.1);
      color: var(--cyber-warning);
    }

    &.running {
      background: rgba(0, 170, 255, 0.1);
      color: var(--cyber-info);
      .status-dot { animation: pulse 1.5s ease-in-out infinite; }
    }

    &.completed {
      background: rgba(0, 255, 136, 0.1);
      color: var(--cyber-success);
    }
  }
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.4; }
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 20px;
}

.progress-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.progress-label {
  font-size: 12px;
  color: var(--cyber-text-muted);
}

.progress-bar {
  width: 120px;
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

.progress-value {
  font-family: 'Orbitron', sans-serif;
  font-size: 14px;
  color: var(--cyber-primary);
}

.detail-content {
  flex: 1;
  display: grid;
  grid-template-columns: 1fr 320px;
  gap: 20px;
  min-height: 0;
}

.collaboration-panel {
  display: flex;
  flex-direction: column;
  background: var(--cyber-bg-card);
  border: 1px solid var(--cyber-border);
  border-radius: 12px;
  overflow: hidden;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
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
}

.panel-status {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 12px;
  background: rgba(0, 255, 136, 0.1);
  border: 1px solid rgba(0, 255, 136, 0.3);
  border-radius: 20px;
  font-size: 12px;
  color: var(--cyber-success);
}

.live-indicator {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--cyber-success);
  animation: livePulse 1.5s ease-in-out infinite;
}

@keyframes livePulse {
  0%, 100% {
    box-shadow: 0 0 0 0 rgba(0, 255, 136, 0.4);
  }
  50% {
    box-shadow: 0 0 0 8px rgba(0, 255, 136, 0);
  }
}

.chat-container {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.chat-item {
  display: flex;
  gap: 12px;
  animation: chatSlideIn 0.4s ease backwards;

  &.user {
    flex-direction: row-reverse;

    .chat-bubble {
      background: rgba(0, 240, 255, 0.1);
      border-color: rgba(0, 240, 255, 0.2);

      &::before {
        right: -8px;
        left: auto;
        border-left-color: rgba(0, 240, 255, 0.2);
        border-right: none;
      }
    }
  }
}

@keyframes chatSlideIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.chat-avatar {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  background: rgba(0, 240, 255, 0.1);
  border: 1px solid rgba(0, 240, 255, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  flex-shrink: 0;
}

.chat-bubble {
  position: relative;
  max-width: 70%;
  padding: 14px 18px;
  background: rgba(255, 0, 255, 0.05);
  border: 1px solid rgba(255, 0, 255, 0.2);
  border-radius: 12px;

  &::before {
    content: '';
    position: absolute;
    left: -8px;
    top: 12px;
    border: 6px solid transparent;
    border-right-color: rgba(255, 0, 255, 0.2);
  }
}

.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
  margin-bottom: 8px;
}

.chat-name {
  font-size: 13px;
  font-weight: 600;
  color: var(--cyber-primary);
}

.chat-time {
  font-size: 11px;
  color: var(--cyber-text-muted);
}

.chat-content {
  font-size: 14px;
  color: var(--cyber-text-primary);
  line-height: 1.6;

  &.thinking {
    display: flex;
    align-items: center;
    gap: 4px;
  }
}

.typing-indicator {
  display: flex;
  gap: 4px;

  span {
    width: 8px;
    height: 8px;
    border-radius: 50%;
    background: var(--cyber-primary);
    animation: typingBounce 1.4s ease-in-out infinite;

    &:nth-child(2) { animation-delay: 0.2s; }
    &:nth-child(3) { animation-delay: 0.4s; }
  }
}

@keyframes typingBounce {
  0%, 60%, 100% { transform: translateY(0); }
  30% { transform: translateY(-8px); }
}

.chat-glow {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 20px;
  background: linear-gradient(to top, rgba(0, 240, 255, 0.1), transparent);
  border-radius: 0 0 12px 12px;
  pointer-events: none;
}

.input-area {
  display: flex;
  gap: 12px;
  padding: 16px 20px;
  border-top: 1px solid rgba(0, 240, 255, 0.1);
}

.chat-input {
  flex: 1;
  padding: 14px 18px;
  background: var(--cyber-bg-medium);
  border: 1px solid rgba(0, 240, 255, 0.2);
  border-radius: 8px;
  color: var(--cyber-text-primary);
  font-size: 14px;
  outline: none;
  transition: all 0.3s;

  &::placeholder {
    color: var(--cyber-text-muted);
  }

  &:focus {
    border-color: rgba(0, 240, 255, 0.5);
    box-shadow: 0 0 0 1px rgba(0, 240, 255, 0.2);
  }
}

.send-btn {
  width: 48px;
  height: 48px;
  padding: 12px;
  background: var(--cyber-primary);
  border: none;
  border-radius: 8px;
  color: var(--cyber-bg-dark);
  cursor: pointer;
  transition: all 0.3s;

  svg {
    width: 100%;
    height: 100%;
  }

  &:hover {
    background: var(--cyber-primary-light);
    box-shadow: 0 0 20px rgba(0, 240, 255, 0.4);
  }
}

.info-sidebar {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.info-card {
  padding: 20px;
  background: var(--cyber-bg-card);
  border: 1px solid var(--cyber-border);
  border-radius: 12px;

  h3 {
    font-size: 14px;
    font-weight: 600;
    color: var(--cyber-text-primary);
    margin-bottom: 12px;
    padding-bottom: 10px;
    border-bottom: 1px solid rgba(0, 240, 255, 0.1);
  }

  p {
    font-size: 13px;
    color: var(--cyber-text-secondary);
    line-height: 1.6;
  }
}

.team-members {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.member-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px;
  background: rgba(0, 240, 255, 0.03);
  border-radius: 6px;
}

.member-avatar {
  font-size: 24px;
}

.member-name {
  flex: 1;
  font-size: 13px;
  color: var(--cyber-text-primary);
}

.member-role {
  font-size: 11px;
  color: var(--cyber-text-muted);
}

.time-info {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.time-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.time-label {
  font-size: 12px;
  color: var(--cyber-text-muted);
}

.time-value {
  font-size: 12px;
  color: var(--cyber-text-secondary);
}

.result-content {
  padding: 14px;
  background: rgba(0, 255, 136, 0.05);
  border: 1px solid rgba(0, 255, 136, 0.2);
  border-radius: 6px;
  font-size: 13px;
  color: var(--cyber-success);
  line-height: 1.6;
}
</style>
