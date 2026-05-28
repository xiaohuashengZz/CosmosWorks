<template>
  <div class="agent-create-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title cyber-title">创建 Agent</h1>
        <p class="page-subtitle">配置你的 AI Agent，设置人设、模型和工具</p>
      </div>
    </div>

    <!-- 创建表单 -->
    <div class="create-container">
      <div class="form-panel">
        <div class="panel-header">
          <div class="panel-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="12" cy="8" r="5"/>
              <path d="M20 21a8 8 0 1 0-16 0"/>
            </svg>
          </div>
          <h2>基础配置</h2>
        </div>

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-position="top"
          class="cyber-form"
        >
          <el-form-item label="Agent 名称" prop="name">
            <el-input
              v-model="form.name"
              placeholder="输入 Agent 名称"
              class="cyber-input"
            />
          </el-form-item>

          <el-form-item label="Agent 角色" prop="role">
            <el-select v-model="form.role" placeholder="选择角色" class="cyber-select">
              <el-option label="产品经理" value="产品经理" />
              <el-option label="Java 开发" value="Java开发" />
              <el-option label="Vue 前端开发" value="Vue前端开发" />
              <el-option label="测试工程师" value="测试工程师" />
              <el-option label="架构师" value="架构师" />
              <el-option label="运维工程师" value="运维工程师" />
              <el-option label="数据分析师" value="数据分析师" />
            </el-select>
          </el-form-item>

          <el-form-item label="系统人设 (System Prompt)" prop="systemPrompt">
            <el-input
              v-model="form.systemPrompt"
              type="textarea"
              :rows="6"
              placeholder="定义 Agent 的身份、职责、说话风格..."
              class="cyber-textarea"
            />
          </el-form-item>

          <div class="form-row">
            <el-form-item label="绑定模型" prop="modelId" class="form-col">
              <el-select v-model="form.modelId" placeholder="选择模型" class="cyber-select">
                <el-option label="GPT-4" value="1" />
                <el-option label="GPT-3.5" value="2" />
                <el-option label="DeepSeek-V2" value="3" />
                <el-option label="通义千问" value="4" />
              </el-select>
            </el-form-item>

            <el-form-item label="Temperature" prop="temperature" class="form-col">
              <el-slider
                v-model="form.temperature"
                :min="0"
                :max="1"
                :step="0.1"
                :show-tooltip="true"
                class="cyber-slider"
              />
              <span class="slider-value">{{ form.temperature }}</span>
            </el-form-item>
          </div>

          <el-form-item label="记忆类型" prop="memoryType">
            <el-radio-group v-model="form.memoryType" class="cyber-radio">
              <el-radio :label="1">短期记忆</el-radio>
              <el-radio :label="2">长期记忆</el-radio>
            </el-radio-group>
          </el-form-item>

          <el-form-item label="绑定工具">
            <div class="tools-grid">
              <div
                v-for="tool in availableTools"
                :key="tool"
                class="tool-option"
                :class="{ selected: form.tools.includes(tool) }"
                @click="toggleTool(tool)"
              >
                <span class="tool-check" v-if="form.tools.includes(tool)">✓</span>
                {{ tool }}
              </div>
            </div>
          </el-form-item>
        </el-form>
      </div>

      <!-- 预览面板 -->
      <div class="preview-panel">
        <div class="panel-header">
          <div class="panel-icon secondary">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/>
              <circle cx="12" cy="12" r="3"/>
            </svg>
          </div>
          <h2>Agent 预览</h2>
        </div>

        <div class="preview-card">
          <div class="preview-avatar">{{ form.avatar || '🤖' }}</div>
          <div class="preview-info">
            <h3>{{ form.name || '未命名 Agent' }}</h3>
            <span class="preview-role">{{ form.role || '选择角色' }}</span>
          </div>
          <div class="preview-status online">
            <span class="status-dot"></span>
            就绪
          </div>
        </div>

        <div class="preview-prompt">
          <h4>人设预览</h4>
          <div class="prompt-content">
            {{ form.systemPrompt || '请输入系统人设...' }}
          </div>
        </div>

        <div class="preview-config">
          <div class="config-item">
            <span class="config-label">模型</span>
            <span class="config-value">{{ getModelName(form.modelId) }}</span>
          </div>
          <div class="config-item">
            <span class="config-label">温度</span>
            <span class="config-value">{{ form.temperature }}</span>
          </div>
          <div class="config-item">
            <span class="config-label">记忆</span>
            <span class="config-value">{{ form.memoryType === 1 ? '短期' : '长期' }}</span>
          </div>
        </div>

        <div class="preview-tools">
          <h4>工具</h4>
          <div class="tools-tags">
            <span v-if="form.tools.length === 0" class="no-tools">未选择工具</span>
            <span v-for="tool in form.tools" :key="tool" class="tool-tag">{{ tool }}</span>
          </div>
        </div>

        <div class="preview-actions">
          <button class="cyber-btn" @click="handleSubmit">
            <span>创建 Agent</span>
          </button>
          <button class="cyber-btn secondary" @click="$router.back()">
            <span>取消</span>
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useAgentStore } from '@/store'
import { ElMessage } from 'element-plus'

const router = useRouter()
const agentStore = useAgentStore()

const formRef = ref(null)

const form = reactive({
  name: '',
  role: '',
  systemPrompt: '',
  modelId: '1',
  temperature: 0.7,
  memoryType: 1,
  tools: []
})

const availableTools = [
  '代码生成', '代码审查', '接口设计', '需求分析', '文档生成',
  '原型设计', '测试用例', '日志分析', '架构设计', '性能优化'
]

const rules = {
  name: [{ required: true, message: '请输入 Agent 名称', trigger: 'blur' }],
  role: [{ required: true, message: '请选择 Agent 角色', trigger: 'change' }],
  systemPrompt: [{ required: true, message: '请输入系统人设', trigger: 'blur' }],
  modelId: [{ required: true, message: '请选择模型', trigger: 'change' }]
}

const toggleTool = (tool) => {
  const index = form.tools.indexOf(tool)
  if (index === -1) {
    form.tools.push(tool)
  } else {
    form.tools.splice(index, 1)
  }
}

const getModelName = (modelId) => {
  const models = {
    '1': 'GPT-4',
    '2': 'GPT-3.5',
    '3': 'DeepSeek-V2',
    '4': '通义千问'
  }
  return models[modelId] || '未选择'
}

const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      await agentStore.createAgent({ ...form })
      ElMessage.success('Agent 创建成功！')
      router.push('/agents')
    }
  })
}
</script>

<style scoped lang="scss">
.agent-create-page {
  animation: fadeIn 0.5s ease;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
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
  grid-template-columns: 1fr 400px;
  gap: 24px;
}

.form-panel,
.preview-panel {
  background: var(--cyber-bg-card);
  border: 1px solid var(--cyber-border);
  border-radius: 12px;
  padding: 28px;
}

.panel-header {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-bottom: 28px;
  padding-bottom: 16px;
  border-bottom: 1px solid rgba(0, 240, 255, 0.1);

  h2 {
    font-size: 18px;
    font-weight: 600;
    color: var(--cyber-text-primary);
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

.cyber-form {
  :deep(.el-form-item__label) {
    color: var(--cyber-text-primary);
    font-weight: 500;
    margin-bottom: 8px;
  }

  :deep(.el-form-item__error) {
    color: var(--cyber-danger);
  }
}

.cyber-input {
  :deep(.el-input__wrapper) {
    background: var(--cyber-bg-medium);
    border: 1px solid rgba(0, 240, 255, 0.2);
    box-shadow: none;

    &:hover {
      border-color: rgba(0, 240, 255, 0.4);
    }

    &.is-focus {
      border-color: var(--cyber-primary);
      box-shadow: 0 0 0 1px var(--cyber-primary), 0 0 20px rgba(0, 240, 255, 0.2);
    }
  }
}

.cyber-select {
  width: 100%;

  :deep(.el-select__wrapper) {
    background: var(--cyber-bg-medium);
    border: 1px solid rgba(0, 240, 255, 0.2);
    box-shadow: none;

    &:hover {
      border-color: rgba(0, 240, 255, 0.4);
    }

    &.is-focused {
      border-color: var(--cyber-primary);
      box-shadow: 0 0 0 1px var(--cyber-primary), 0 0 20px rgba(0, 240, 255, 0.2);
    }
  }
}

.cyber-textarea {
  :deep(.el-textarea__inner) {
    background: var(--cyber-bg-medium);
    border: 1px solid rgba(0, 240, 255, 0.2);
    color: var(--cyber-text-primary);
    resize: none;

    &:hover {
      border-color: rgba(0, 240, 255, 0.4);
    }

    &:focus {
      border-color: var(--cyber-primary);
      box-shadow: 0 0 0 1px var(--cyber-primary), 0 0 20px rgba(0, 240, 255, 0.2);
    }
  }
}

.form-row {
  display: flex;
  gap: 20px;
}

.form-col {
  flex: 1;
}

.cyber-slider {
  width: 100%;

  :deep(.el-slider__runway) {
    background: rgba(0, 240, 255, 0.2);
  }

  :deep(.el-slider__bar) {
    background: linear-gradient(90deg, var(--cyber-primary), var(--cyber-secondary));
  }

  :deep(.el-slider__button) {
    border-color: var(--cyber-primary);
    background: var(--cyber-bg-dark);
  }
}

.slider-value {
  display: inline-block;
  margin-left: 12px;
  font-family: 'Orbitron', sans-serif;
  color: var(--cyber-primary);
}

.cyber-radio {
  :deep(.el-radio__input.is-checked .el-radio__inner) {
    background: var(--cyber-primary);
    border-color: var(--cyber-primary);
  }

  :deep(.el-radio__input.is-checked + .el-radio__label) {
    color: var(--cyber-primary);
  }

  :deep(.el-radio__inner) {
    background: transparent;
    border-color: rgba(0, 240, 255, 0.3);
  }
}

.tools-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
}

.tool-option {
  position: relative;
  padding: 12px 16px;
  background: rgba(0, 240, 255, 0.03);
  border: 1px solid rgba(0, 240, 255, 0.15);
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s;
  text-align: center;
  font-size: 13px;
  color: var(--cyber-text-secondary);

  &:hover {
    background: rgba(0, 240, 255, 0.08);
    border-color: rgba(0, 240, 255, 0.3);
  }

  &.selected {
    background: rgba(255, 0, 255, 0.1);
    border-color: rgba(255, 0, 255, 0.4);
    color: var(--cyber-secondary);
  }
}

.tool-check {
  position: absolute;
  top: 4px;
  right: 8px;
  font-size: 10px;
  color: var(--cyber-secondary);
}

// 预览面板
.preview-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background: rgba(0, 240, 255, 0.03);
  border: 1px solid rgba(0, 240, 255, 0.15);
  border-radius: 10px;
  margin-bottom: 20px;
}

.preview-avatar {
  font-size: 48px;
}

.preview-info {
  flex: 1;

  h3 {
    font-size: 18px;
    color: var(--cyber-text-primary);
    margin-bottom: 4px;
  }
}

.preview-role {
  font-size: 13px;
  color: var(--cyber-text-muted);
}

.preview-status {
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
}

.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: currentColor;
  animation: pulse 2s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.4; }
}

.preview-prompt {
  margin-bottom: 20px;

  h4 {
    font-size: 13px;
    color: var(--cyber-text-muted);
    margin-bottom: 10px;
    text-transform: uppercase;
    letter-spacing: 1px;
  }
}

.prompt-content {
  padding: 14px;
  background: rgba(0, 0, 0, 0.3);
  border-radius: 6px;
  font-size: 13px;
  color: var(--cyber-text-secondary);
  line-height: 1.6;
  min-height: 100px;
  font-style: italic;
}

.preview-config {
  display: flex;
  gap: 16px;
  margin-bottom: 20px;
}

.config-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding: 12px;
  background: rgba(0, 240, 255, 0.03);
  border-radius: 6px;
}

.config-label {
  font-size: 11px;
  color: var(--cyber-text-muted);
  text-transform: uppercase;
  letter-spacing: 1px;
}

.config-value {
  font-size: 14px;
  color: var(--cyber-primary);
  font-weight: 600;
}

.preview-tools {
  margin-bottom: 24px;

  h4 {
    font-size: 13px;
    color: var(--cyber-text-muted);
    margin-bottom: 10px;
    text-transform: uppercase;
    letter-spacing: 1px;
  }
}

.tools-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.tool-tag {
  padding: 4px 10px;
  background: rgba(255, 0, 255, 0.1);
  border: 1px solid rgba(255, 0, 255, 0.3);
  border-radius: 4px;
  font-size: 12px;
  color: var(--cyber-secondary);
}

.no-tools {
  font-size: 13px;
  color: var(--cyber-text-muted);
  font-style: italic;
}

.preview-actions {
  display: flex;
  gap: 12px;

  .cyber-btn {
    flex: 1;
    height: 46px;
  }
}
</style>
