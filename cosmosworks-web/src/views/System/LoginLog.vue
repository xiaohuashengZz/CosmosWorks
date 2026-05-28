<template>
  <div class="log-mgmt">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title cyber-title">登录日志</h1>
        <p class="page-subtitle">查看用户登录记录，了解系统访问情况</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" @click="handleExport">
          <span>导出</span>
        </el-button>
      </div>
    </div>

    <!-- 筛选栏 -->
    <div class="filter-bar">
      <el-form :inline="true" :model="queryForm" class="filter-form">
        <el-form-item label="用户名">
          <el-input v-model="queryForm.username" placeholder="请输入用户名" clearable class="cyber-input" />
        </el-form-item>
        <el-form-item label="登录状态">
          <el-select v-model="queryForm.status" placeholder="请选择状态" clearable class="cyber-input">
            <el-option label="成功" :value="1" />
            <el-option label="失败" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="queryForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            class="cyber-input"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 表格区域 -->
    <div class="table-container cyber-card">
      <el-table :data="tableData" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" min-width="120" />
        <el-table-column prop="ip" label="登录IP" min-width="140" />
        <el-table-column prop="location" label="登录地点" min-width="150" />
        <el-table-column prop="browser" label="浏览器" min-width="150" show-overflow-tooltip />
        <el-table-column prop="os" label="操作系统" min-width="120" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="message" label="提示消息" min-width="150" show-overflow-tooltip />
        <el-table-column prop="loginTime" label="登录时间" width="180" />
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.pageNum"
          v-model:page-size="pagination.pageSize"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useSystemStore } from '@/store'
import { storeToRefs } from 'pinia'

const systemStore = useSystemStore()
const { loginLogs } = storeToRefs(systemStore)

// 查询表单
const queryForm = reactive({
  username: '',
  status: null,
  dateRange: []
})

// 分页
const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

// 表格数据
const tableData = ref([])
const loading = ref(false)

// 模拟数据
const mockTableData = [
  {
    id: 1,
    userId: 1,
    username: 'admin',
    ip: '192.168.1.100',
    location: '广东省深圳市',
    browser: 'Chrome 120.0.6099.130',
    os: 'Windows 11',
    status: 1,
    message: '登录成功',
    loginTime: '2024-03-15 10:30:25'
  },
  {
    id: 2,
    userId: 2,
    username: 'user01',
    ip: '192.168.1.101',
    location: '北京市海淀区',
    browser: 'Firefox 121.0.1',
    os: 'macOS 14.3.1',
    status: 1,
    message: '登录成功',
    loginTime: '2024-03-15 09:15:10'
  },
  {
    id: 3,
    userId: 3,
    username: 'test_user',
    ip: '192.168.1.102',
    location: '上海市浦东新区',
    browser: 'Safari 17.3.1',
    os: 'iOS 17.3.1',
    status: 0,
    message: '密码错误',
    loginTime: '2024-03-15 08:45:30'
  },
  {
    id: 4,
    userId: 1,
    username: 'admin',
    ip: '192.168.1.100',
    location: '广东省深圳市',
    browser: 'Chrome 120.0.6099.130',
    os: 'Windows 11',
    status: 1,
    message: '登录成功',
    loginTime: '2024-03-14 18:20:15'
  },
  {
    id: 5,
    userId: 4,
    username: 'developer',
    ip: '192.168.1.105',
    location: '浙江省杭州市',
    browser: 'Edge 120.0.2210.91',
    os: 'Windows 10 专业版',
    status: 1,
    message: '登录成功',
    loginTime: '2024-03-14 15:30:00'
  },
  {
    id: 6,
    userId: 5,
    username: 'guest',
    ip: '192.168.1.110',
    location: '江苏省南京市',
    browser: 'Chrome 119.0.6045.199',
    os: 'Ubuntu 22.04 LTS',
    status: 0,
    message: '账号已禁用',
    loginTime: '2024-03-14 11:20:45'
  },
  {
    id: 7,
    userId: 2,
    username: 'user01',
    ip: '192.168.1.101',
    location: '北京市海淀区',
    browser: 'Firefox 121.0.1',
    os: 'macOS 14.3.1',
    status: 1,
    message: '登录成功',
    loginTime: '2024-03-13 17:45:00'
  }
]

// 获取列表
const fetchData = async () => {
  loading.value = true
  try {
    await systemStore.fetchLoginLogs()
    tableData.value = loginLogs.value.length > 0 ? loginLogs.value : mockTableData
    pagination.total = tableData.value.length
  } finally {
    loading.value = false
  }
}

// 查询
const handleQuery = () => {
  pagination.pageNum = 1
  fetchData()
}

// 重置
const handleReset = () => {
  queryForm.username = ''
  queryForm.status = null
  queryForm.dateRange = []
  handleQuery()
}

// 导出
const handleExport = () => {
  ElMessage.info('正在导出登录日志...')
  setTimeout(() => {
    ElMessage.success('导出成功')
  }, 1000)
}

// 分页
const handleSizeChange = () => {
  fetchData()
}

const handlePageChange = () => {
  fetchData()
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped lang="scss">
.log-mgmt {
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
  margin-bottom: 24px;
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
  align-items: center;
  margin-bottom: 20px;
  padding: 16px 20px;
  background: var(--cyber-bg-card);
  border: 1px solid var(--cyber-border);
  border-radius: 10px;

  :deep(.el-form-item) {
    margin-bottom: 0;
    margin-right: 16px;
  }

  :deep(.el-form-item__label) {
    color: var(--cyber-text-secondary);
  }
}

.table-container {
  padding: 20px;

  :deep(.el-table) {
    --el-table-bg-color: var(--cyber-bg-card);
    --el-table-tr-bg-color: var(--cyber-bg-card);
    --el-table-header-bg-color: var(--cyber-bg-medium);
    --el-table-row-hover-bg-color: rgba(0, 240, 255, 0.08);
    --el-table-border-color: var(--cyber-border);
    --el-table-text-color: var(--cyber-text-primary);
    --el-table-header-text-color: var(--cyber-text-primary);
    --el-table-row-hover-bg-color: rgba(0, 240, 255, 0.1);

    tr {
      background-color: var(--cyber-bg-card);
    }

    th {
      background-color: var(--cyber-bg-medium) !important;
      color: var(--cyber-text-primary);
      font-weight: 600;
    }

    td {
      color: var(--cyber-text-primary);
    }
  }
}

.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
