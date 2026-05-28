<template>
  <div class="settings-page">
    <div class="page-header">
      <h1 class="page-title cyber-title">系统设置</h1>
      <p class="page-subtitle">配置平台全局参数和模型设置</p>
    </div>

    <div class="settings-grid">
      <!-- 模型配置 -->
      <div class="settings-card">
        <div class="card-header">
          <div class="card-icon">🤖</div>
          <h3>模型配置</h3>
        </div>
        <div class="settings-list">
          <div class="setting-item">
            <div class="setting-info">
              <span class="setting-label">默认模型</span>
              <span class="setting-desc">任务执行时使用的默认大模型</span>
            </div>
            <el-select v-model="settings.defaultModel" class="cyber-select">
              <el-option label="GPT-4" value="gpt-4" />
              <el-option label="GPT-3.5" value="gpt-3.5" />
              <el-option label="DeepSeek-V2" value="deepseek-v2" />
              <el-option label="通义千问" value="qwen" />
            </el-select>
          </div>
          <div class="setting-item">
            <div class="setting-info">
              <span class="setting-label">Temperature</span>
              <span class="setting-desc">模型输出的随机性程度</span>
            </div>
            <el-slider v-model="settings.temperature" :min="0" :max="1" :step="0.1" class="cyber-slider" />
          </div>
          <div class="setting-item">
            <div class="setting-info">
              <span class="setting-label">最大 Token</span>
              <span class="setting-desc">单次响应的最大 token 数</span>
            </div>
            <el-input-number v-model="settings.maxTokens" :min="100" :max="32000" :step="100" />
          </div>
        </div>
      </div>

      <!-- 协作配置 -->
      <div class="settings-card">
        <div class="card-header">
          <div class="card-icon">⚡</div>
          <h3>协作设置</h3>
        </div>
        <div class="settings-list">
          <div class="setting-item">
            <div class="setting-info">
              <span class="setting-label">默认协作模式</span>
              <span class="setting-desc">新建任务时的默认协作模式</span>
            </div>
            <el-select v-model="settings.defaultMode" class="cyber-select">
              <el-option label="串行模式" :value="1" />
              <el-option label="并行模式" :value="2" />
              <el-option label="自由讨论" :value="3" />
            </el-select>
          </div>
          <div class="setting-item">
            <div class="setting-info">
              <span class="setting-label">Agent 超时时间</span>
              <span class="setting-desc">单个 Agent 任务超时时间（秒）</span>
            </div>
            <el-input-number v-model="settings.agentTimeout" :min="10" :max="300" />
          </div>
          <div class="setting-item">
            <div class="setting-info">
              <span class="setting-label">并发数限制</span>
              <span class="setting-desc">最大并发执行的 Agent 数量</span>
            </div>
            <el-input-number v-model="settings.maxConcurrent" :min="1" :max="10" />
          </div>
        </div>
      </div>

      <!-- 界面配置 -->
      <div class="settings-card">
        <div class="card-header">
          <div class="card-icon">🎨</div>
          <h3>界面设置</h3>
        </div>
        <div class="settings-list">
          <div class="setting-item">
            <div class="setting-info">
              <span class="setting-label">主题模式</span>
              <span class="setting-desc">界面显示主题</span>
            </div>
            <el-select v-model="settings.theme" class="cyber-select">
              <el-option label="赛博朋克" value="cyber" />
              <el-option label="暗夜模式" value="dark" />
              <el-option label="纯黑模式" value="black" />
            </el-select>
          </div>
          <div class="setting-item">
            <div class="setting-info">
              <span class="setting-label">动画效果</span>
              <span class="setting-desc">界面动画和过渡效果</span>
            </div>
            <el-switch v-model="settings.animations" />
          </div>
          <div class="setting-item">
            <div class="setting-info">
              <span class="setting-label">扫描线效果</span>
              <span class="setting-desc">CRT 扫描线视觉效果</span>
            </div>
            <el-switch v-model="settings.scanlines" />
          </div>
        </div>
      </div>

      <!-- 系统信息 -->
      <div class="settings-card">
        <div class="card-header">
          <div class="card-icon">ℹ️</div>
          <h3>系统信息</h3>
        </div>
        <div class="system-info">
          <div class="info-row">
            <span class="info-label">系统版本</span>
            <span class="info-value">v2.0.0</span>
          </div>
          <div class="info-row">
            <span class="info-label">前端框架</span>
            <span class="info-value">Vue3 + Vite</span>
          </div>
          <div class="info-row">
            <span class="info-label">UI 组件库</span>
            <span class="info-value">Element Plus</span>
          </div>
          <div class="info-row">
            <span class="info-label">后端框架</span>
            <span class="info-value">SpringBoot 3 + LangChain4j</span>
          </div>
          <div class="info-row">
            <span class="info-label">数据库</span>
            <span class="info-value">MySQL 8 + Redis</span>
          </div>
        </div>
      </div>
    </div>

    <div class="settings-actions">
      <button class="cyber-btn" @click="saveSettings">
        <span>保存设置</span>
      </button>
      <button class="cyber-btn secondary" @click="resetSettings">
        <span>重置默认</span>
      </button>
    </div>
  </div>
</template>

<script setup>
import { reactive } from 'vue'
import { ElMessage } from 'element-plus'

const settings = reactive({
  defaultModel: 'gpt-4',
  temperature: 0.7,
  maxTokens: 4000,
  defaultMode: 1,
  agentTimeout: 60,
  maxConcurrent: 3,
  theme: 'cyber',
  animations: true,
  scanlines: true
})

const saveSettings = () => {
  ElMessage.success('设置已保存')
}

const resetSettings = () => {
  Object.assign(settings, {
    defaultModel: 'gpt-4',
    temperature: 0.7,
    maxTokens: 4000,
    defaultMode: 1,
    agentTimeout: 60,
    maxConcurrent: 3,
    theme: 'cyber',
    animations: true,
    scanlines: true
  })
  ElMessage.info('已重置为默认设置')
}
</script>

<style scoped lang="scss">
.settings-page {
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

.settings-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}

.settings-card {
  background: var(--cyber-bg-card);
  border: 1px solid var(--cyber-border);
  border-radius: 12px;
  padding: 24px;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-bottom: 20px;
  padding-bottom: 14px;
  border-bottom: 1px solid rgba(0, 240, 255, 0.1);

  h3 {
    font-size: 16px;
    color: var(--cyber-text-primary);
  }
}

.card-icon {
  font-size: 32px;
}

.settings-list {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.setting-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 20px;
}

.setting-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.setting-label {
  font-size: 14px;
  color: var(--cyber-text-primary);
  font-weight: 500;
}

.setting-desc {
  font-size: 12px;
  color: var(--cyber-text-muted);
}

.cyber-select {
  width: 180px;

  :deep(.el-select__wrapper) {
    background: var(--cyber-bg-medium);
    border: 1px solid rgba(0, 240, 255, 0.2);
    box-shadow: none;

    &:hover {
      border-color: rgba(0, 240, 255, 0.4);
    }
  }
}

.cyber-slider {
  width: 150px;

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

.system-info {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.info-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px;
  background: rgba(0, 240, 255, 0.03);
  border-radius: 6px;
}

.info-label {
  font-size: 13px;
  color: var(--cyber-text-muted);
}

.info-value {
  font-size: 13px;
  color: var(--cyber-primary);
  font-family: 'Orbitron', sans-serif;
}

.settings-actions {
  display: flex;
  gap: 12px;

  .cyber-btn {
    min-width: 140px;
    height: 48px;
  }
}
</style>
