<template>
  <div class="task-list-page">
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title cyber-title">任务大厅</h1>
        <p class="page-subtitle">管理所有任务，查看任务执行状态和结果</p>
      </div>
      <div class="header-actions">
        <button class="cyber-btn" @click="showCreateDialog = true">
          <span>+ 新建任务</span>
        </button>
      </div>
    </div>

    <!-- 状态统计 -->
    <div class="stats-bar">
      <div class="stat-item" :class="{ active: statusFilter === 'all' }" @click="statusFilter = 'all'">
        <span class="stat-value">{{ taskStore.taskStats.total }}</span>
        <span class="stat-label">全部任务</span>
      </div>
      <div class="stat-item" :class="{ active: statusFilter === 'pending' }" @click="statusFilter = 'pending'">
        <span class="stat-value pending">{{ taskStore.taskStats.pending }}</span>
        <span class="stat-label">待执行</span>
      </div>
      <div class="stat-item" :class="{ active: statusFilter === 'running' }" @click="statusFilter = 'running'">
        <span class="stat-value running">{{ taskStore.taskStats.running }}</span>
        <span class="stat-label">进行中</span>
      </div>
      <div class="stat-item" :class="{ active: statusFilter === 'completed' }" @click="statusFilter = 'completed'">
        <span class="stat-value completed">{{ taskStore.taskStats.completed }}</span>
        <span class="stat-label">已完成</span>
      </div>
    </div>

    <!-- 任务列表 -->
    <div class="task-grid">
      <div
        v-for="(task, index) in filteredTasks"
        :key="task.id"
        class="task-card cyber-card"
        :style="{ animationDelay: `${index * 0.08}s` }"
        @click="$router.push(`/tasks/${task.id}`)"
      >
        <div class="task-header">
          <div class="task-status-badge" :class="getStatusClass(task.status)">
            <span class="status-dot"></span>
            {{ getStatusName(task.status) }}
          </div>
          <span class="task-mode">{{ getModeName(task.collaborationMode) }}</span>
        </div>

        <h3 class="task-title">{{ task.title }}</h3>
        <p class="task-content">{{ task.content }}</p>

        <div class="task-team">
          <span class="team-icon">👥</span>
          <span class="team-name">{{ task.teamName }}</span>
        </div>

        <div class="task-progress" v-if="task.status === 1">
          <div class="progress-bar">
            <div class="progress-fill" :style="{ width: `${task.progress}%` }"></div>
          </div>
          <span class="progress-text">{{ task.progress }}%</span>
        </div>

        <div class="task-footer">
          <div class="task-time">
            <span v-if="task.finishTime">完成于 {{ task.finishTime }}</span>
            <span v-else>创建于 {{ task.createTime }}</span>
          </div>
          <div class="task-actions" @click.stop>
            <button v-if="task.status === 0" class="action-btn" @click="startTask(task)">
              开始
            </button>
            <button v-if="task.status === 1" class="action-btn" @click="$router.push(`/tasks/${task.id}`)">
              查看
            </button>
            <button v-if="task.status === 2" class="action-btn primary" @click="$router.push(`/tasks/${task.id}`)">
              查看结果
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- 新建任务弹窗 -->
    <el-dialog v-model="showCreateDialog" title="新建任务" width="600px" class="cyber-dialog">
      <el-form :model="newTask" label-position="top">
        <el-form-item label="任务名称">
          <el-input v-model="newTask.title" placeholder="输入任务名称" />
        </el-form-item>
        <el-form-item label="任务描述">
          <el-input v-model="newTask.content" type="textarea" :rows="4" placeholder="描述任务需求..." />
        </el-form-item>
        <el-form-item label="执行团队">
          <el-select v-model="newTask.teamId" placeholder="选择团队">
            <el-option v-for="team in teamStore.teams" :key="team.id" :label="team.name" :value="team.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="协作模式">
          <el-select v-model="newTask.collaborationMode">
            <el-option label="串行" :value="1" />
            <el-option label="并行" :value="2" />
            <el-option label="自由讨论" :value="3" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="createTask">创建</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useTaskStore, useTeamStore } from '@/store'
import { ElMessage } from 'element-plus'

const router = useRouter()
const taskStore = useTaskStore()
const teamStore = useTeamStore()

const statusFilter = ref('all')
const showCreateDialog = ref(false)

const newTask = reactive({
  title: '',
  content: '',
  teamId: '',
  collaborationMode: 1
})

const filteredTasks = computed(() => {
  if (statusFilter.value === 'all') return taskStore.tasks
  const statusMap = { pending: 0, running: 1, completed: 2 }
  return taskStore.tasks.filter(t => t.status === statusMap[statusFilter.value])
})

const getStatusClass = (status) => {
  return { 0: 'pending', 1: 'running', 2: 'completed' }[status]
}

const getStatusName = (status) => {
  return { 0: '待执行', 1: '进行中', 2: '已完成', 3: '失败' }[status]
}

const getModeName = (mode) => {
  return { 1: '串行', 2: '并行', 3: '自由讨论' }[mode]
}

const startTask = async (task) => {
  await taskStore.startTask(task.id)
  ElMessage.success('任务已开始执行')
}

const createTask = async () => {
  if (!newTask.title || !newTask.content || !newTask.teamId) {
    ElMessage.warning('请填写完整信息')
    return
  }

  const team = teamStore.teams.find(t => t.id === newTask.teamId)
  await taskStore.createTask({
    ...newTask,
    teamName: team.name
  })

  ElMessage.success('任务创建成功！')
  showCreateDialog.value = false
}

onMounted(async () => {
  await Promise.all([
    taskStore.fetchTasks(),
    teamStore.fetchTeams()
  ])
})
</script>

<style scoped lang="scss">
.task-list-page {
  animation: fadeIn 0.5s ease;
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

.stats-bar {
  display: flex;
  gap: 16px;
  margin-bottom: 24px;
  padding: 20px;
  background: var(--cyber-bg-card);
  border: 1px solid var(--cyber-border);
  border-radius: 12px;
  flex-wrap: wrap;

  @media (max-width: 768px) {
    flex-direction: column;
  }
}

.stat-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  padding: 16px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  min-width: 120px;

  &:hover {
    background: rgba(0, 240, 255, 0.05);
  }

  &.active {
    background: rgba(0, 240, 255, 0.1);
  }
}

.stat-value {
  font-family: 'Orbitron', sans-serif;
  font-size: 28px;
  font-weight: 700;
  color: var(--cyber-primary);

  &.pending { color: var(--cyber-warning); }
  &.running { color: var(--cyber-info); }
  &.completed { color: var(--cyber-success); }
}

.stat-label {
  font-size: 13px;
  color: var(--cyber-text-secondary);
}

.task-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(380px, 1fr));
  gap: 20px;

  @media (max-width: 768px) {
    grid-template-columns: 1fr;
  }
}

.task-card {
  padding: 20px;
  cursor: pointer;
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

.task-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 14px;
}

.task-status-badge {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;

  .status-dot {
    width: 8px;
    height: 8px;
    border-radius: 50%;
    background: currentColor;
  }

  &.pending {
    background: rgba(255, 170, 0, 0.1);
    border: 1px solid rgba(255, 170, 0, 0.3);
    color: var(--cyber-warning);
  }

  &.running {
    background: rgba(0, 170, 255, 0.1);
    border: 1px solid rgba(0, 170, 255, 0.3);
    color: var(--cyber-info);
    .status-dot { animation: pulse 1.5s ease-in-out infinite; }
  }

  &.completed {
    background: rgba(0, 255, 136, 0.1);
    border: 1px solid rgba(0, 255, 136, 0.3);
    color: var(--cyber-success);
  }
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.4; }
}

.task-mode {
  padding: 4px 10px;
  background: rgba(255, 0, 255, 0.1);
  border: 1px solid rgba(255, 0, 255, 0.2);
  border-radius: 4px;
  font-size: 11px;
  color: var(--cyber-secondary);
}

.task-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--cyber-text-primary);
  margin-bottom: 8px;
}

.task-content {
  font-size: 13px;
  color: var(--cyber-text-secondary);
  line-height: 1.5;
  margin-bottom: 14px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.task-team {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 14px;
  padding: 8px 12px;
  background: rgba(0, 240, 255, 0.03);
  border-radius: 6px;
}

.team-icon {
  font-size: 16px;
}

.team-name {
  font-size: 13px;
  color: var(--cyber-text-secondary);
}

.task-progress {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 14px;
}

.progress-bar {
  flex: 1;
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
  font-weight: 600;
  color: var(--cyber-primary);
  min-width: 40px;
}

.task-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 12px;
  border-top: 1px solid rgba(0, 240, 255, 0.1);
}

.task-time {
  font-size: 12px;
  color: var(--cyber-text-muted);
}

.task-actions {
  display: flex;
  gap: 8px;
}

.action-btn {
  padding: 6px 14px;
  background: transparent;
  border: 1px solid rgba(0, 240, 255, 0.3);
  border-radius: 4px;
  color: var(--cyber-primary);
  font-size: 12px;
  cursor: pointer;
  transition: all 0.3s;

  &:hover {
    background: rgba(0, 240, 255, 0.1);
  }

  &.primary {
    background: var(--cyber-primary);
    color: var(--cyber-bg-dark);

    &:hover {
      background: var(--cyber-primary-light);
    }
  }
}

.cyber-dialog {
  :deep(.el-dialog) {
    background: var(--cyber-bg-card);
    border: 1px solid var(--cyber-border);
  }

  :deep(.el-dialog__title) {
    color: var(--cyber-primary);
  }
}
</style>
