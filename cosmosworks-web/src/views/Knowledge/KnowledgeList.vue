<template>
  <div class="knowledge-page">
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title cyber-title">知识库</h1>
        <p class="page-subtitle">管理 RAG 知识库，为 Agent 提供文档检索增强</p>
      </div>
      <div class="header-actions">
        <button class="cyber-btn">
          <span>+ 导入文档</span>
        </button>
      </div>
    </div>

    <div class="knowledge-stats">
      <div class="stat-card">
        <div class="stat-icon">📚</div>
        <div class="stat-info">
          <span class="stat-value">12</span>
          <span class="stat-label">文档数量</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon">📄</div>
        <div class="stat-info">
          <span class="stat-value">2,847</span>
          <span class="stat-label">文档块</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon">🔍</div>
        <div class="stat-info">
          <span class="stat-value">156</span>
          <span class="stat-label">检索次数</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon">✅</div>
        <div class="stat-info">
          <span class="stat-value">98.5%</span>
          <span class="stat-label">准确率</span>
        </div>
      </div>
    </div>

    <div class="knowledge-content">
      <div class="documents-panel">
        <div class="panel-header">
          <h3>文档列表</h3>
          <div class="search-box">
            <input type="text" placeholder="搜索文档..." v-model="searchQuery" />
          </div>
        </div>

        <div class="documents-list">
          <div v-for="doc in documents" :key="doc.id" class="document-item">
            <div class="doc-icon">{{ doc.icon }}</div>
            <div class="doc-info">
              <span class="doc-name">{{ doc.name }}</span>
              <span class="doc-meta">{{ doc.pages }} 页 | {{ doc.size }}</span>
            </div>
            <div class="doc-status" :class="doc.status">
              {{ doc.status === 'ready' ? '就绪' : '处理中' }}
            </div>
            <div class="doc-actions">
              <button class="action-btn">查看</button>
              <button class="action-btn danger">删除</button>
            </div>
          </div>
        </div>
      </div>

      <div class="test-panel">
        <div class="panel-header">
          <h3>检索测试</h3>
        </div>
        <div class="test-area">
          <textarea
            v-model="testQuery"
            placeholder="输入检索内容..."
            class="test-input"
          ></textarea>
          <button class="cyber-btn" @click="testSearch">
            <span>开始检索</span>
          </button>
        </div>
        <div class="test-results" v-if="testResults.length">
          <div v-for="result in testResults" :key="result.id" class="result-item">
            <div class="result-score">相似度 {{ result.score }}%</div>
            <div class="result-content">{{ result.content }}</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'

const searchQuery = ref('')
const testQuery = ref('')
const testResults = ref([])

const documents = ref([
  { id: 1, name: 'SpringBoot 最佳实践', icon: '📕', pages: 156, size: '2.3MB', status: 'ready' },
  { id: 2, name: 'Vue3 组件开发指南', icon: '📗', pages: 89, size: '1.8MB', status: 'ready' },
  { id: 3, name: '微服务架构设计', icon: '📘', pages: 234, size: '4.1MB', status: 'ready' },
  { id: 4, name: '数据库设计规范', icon: '📙', pages: 67, size: '1.2MB', status: 'processing' },
  { id: 5, name: 'API 接口文档', icon: '📓', pages: 45, size: '0.8MB', status: 'ready' }
])

const testSearch = () => {
  if (!testQuery.value) return

  testResults.value = [
    { id: 1, score: 94, content: 'SpringBoot 的核心是自动配置，通过 @SpringBootApplication 注解可以启用自动配置...' },
    { id: 2, score: 87, content: 'Vue3 引入了 Composition API，使得代码组织更加灵活，逻辑复用更加方便...' },
    { id: 3, score: 82, content: '微服务架构强调服务拆分和服务治理，需要考虑服务注册、发现和熔断等机制...' }
  ]
}
</script>

<style scoped lang="scss">
.knowledge-page {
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

.knowledge-stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 24px;

  @media (max-width: 1024px) {
    grid-template-columns: repeat(2, 1fr);
  }

  @media (max-width: 480px) {
    grid-template-columns: 1fr;
  }
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background: var(--cyber-bg-card);
  border: 1px solid var(--cyber-border);
  border-radius: 10px;
}

.stat-icon {
  font-size: 36px;
}

.stat-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.stat-value {
  font-family: 'Orbitron', sans-serif;
  font-size: 24px;
  color: var(--cyber-primary);
}

.stat-label {
  font-size: 12px;
  color: var(--cyber-text-muted);
}

.knowledge-content {
  display: grid;
  grid-template-columns: 1fr 400px;
  gap: 20px;

  @media (max-width: 1024px) {
    grid-template-columns: 1fr;
  }
}

.documents-panel,
.test-panel {
  background: var(--cyber-bg-card);
  border: 1px solid var(--cyber-border);
  border-radius: 12px;
  padding: 20px;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;

  h3 {
    font-size: 16px;
    color: var(--cyber-text-primary);
  }
}

.search-box input {
  padding: 10px 16px;
  background: var(--cyber-bg-medium);
  border: 1px solid rgba(0, 240, 255, 0.2);
  border-radius: 6px;
  color: var(--cyber-text-primary);
  outline: none;

  &:focus {
    border-color: var(--cyber-primary);
  }
}

.documents-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.document-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px;
  background: rgba(0, 240, 255, 0.03);
  border: 1px solid rgba(0, 240, 255, 0.1);
  border-radius: 8px;
  flex-wrap: wrap;

  @media (max-width: 600px) {
    flex-direction: column;
    align-items: flex-start;
  }
}

.doc-icon {
  font-size: 28px;
}

.doc-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.doc-name {
  font-size: 14px;
  color: var(--cyber-text-primary);
}

.doc-meta {
  font-size: 12px;
  color: var(--cyber-text-muted);
}

.doc-status {
  padding: 4px 10px;
  border-radius: 4px;
  font-size: 11px;
  font-weight: 600;

  &.ready {
    background: rgba(0, 255, 136, 0.1);
    color: var(--cyber-success);
  }

  &.processing {
    background: rgba(255, 170, 0, 0.1);
    color: var(--cyber-warning);
  }
}

.doc-actions {
  display: flex;
  gap: 8px;
}

.action-btn {
  padding: 6px 12px;
  background: transparent;
  border: 1px solid rgba(0, 240, 255, 0.2);
  border-radius: 4px;
  color: var(--cyber-text-secondary);
  font-size: 12px;
  cursor: pointer;
  transition: all 0.3s;

  &:hover {
    background: rgba(0, 240, 255, 0.1);
    color: var(--cyber-primary);
  }

  &.danger:hover {
    background: rgba(255, 51, 102, 0.1);
    color: var(--cyber-danger);
  }
}

.test-area {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 16px;
}

.test-input {
  width: 100%;
  height: 100px;
  padding: 14px;
  background: var(--cyber-bg-medium);
  border: 1px solid rgba(0, 240, 255, 0.2);
  border-radius: 8px;
  color: var(--cyber-text-primary);
  resize: none;
  outline: none;

  &:focus {
    border-color: var(--cyber-primary);
  }
}

.test-results {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.result-item {
  padding: 14px;
  background: rgba(0, 240, 255, 0.03);
  border: 1px solid rgba(0, 240, 255, 0.1);
  border-radius: 8px;
}

.result-score {
  font-size: 12px;
  color: var(--cyber-primary);
  font-weight: 600;
  margin-bottom: 8px;
}

.result-content {
  font-size: 13px;
  color: var(--cyber-text-secondary);
  line-height: 1.5;
}
</style>
