<template>
  <div class="user-mgmt">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title cyber-title">用户管理</h1>
        <p class="page-subtitle">管理系统用户，配置用户角色和权限</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" @click="handleAdd">
          <span>+ 新增用户</span>
        </el-button>
      </div>
    </div>

    <!-- 筛选栏 -->
    <div class="filter-bar">
      <el-form :inline="true" :model="queryForm" class="filter-form">
        <el-form-item label="用户名">
          <el-input v-model="queryForm.username" placeholder="请输入用户名" clearable class="cyber-input" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryForm.status" placeholder="请选择状态" clearable class="cyber-input">
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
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
        <el-table-column prop="nickname" label="昵称" min-width="120" />
        <el-table-column prop="email" label="邮箱" min-width="180" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="roleName" label="角色" width="120">
          <template #default="{ row }">
            <el-tag v-if="row.roleName" type="success">{{ row.roleName }}</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="lastLoginTime" label="最后登录" width="180" />
        <el-table-column label="操作" :width="isSmallScreen ? 80 : 280" fixed="right">
          <template #default="{ row }">
            <template v-if="isSmallScreen">
              <el-dropdown trigger="click" @command="(cmd) => handleAction(cmd, row)">
                <el-button link type="primary">
                  <span>操作</span>
                  <el-icon class="el-icon--right"><arrow-down /></el-icon>
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="edit">编辑</el-dropdown-item>
                    <el-dropdown-item command="assign">分配角色</el-dropdown-item>
                    <el-dropdown-item command="reset">重置密码</el-dropdown-item>
                    <el-dropdown-item command="delete" divided>删除</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </template>
            <template v-else>
              <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
              <el-button link type="primary" @click="handleAssignRoles(row)">分配角色</el-button>
              <el-button link type="warning" @click="handleResetPwd(row)">重置密码</el-button>
              <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
            </template>
          </template>
        </el-table-column>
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

    <!-- 用户表单弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="用户名" prop="username">
          <el-input v-model="formData.username" placeholder="请输入用户名" :disabled="!!formData.id" />
        </el-form-item>
        <el-form-item label="密码" prop="password" v-if="!formData.id">
          <el-input v-model="formData.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="formData.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="formData.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="formData.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 分配角色弹窗 -->
    <el-dialog v-model="roleDialogVisible" title="分配角色" width="500px">
      <el-form label-width="80px">
        <el-form-item label="用户名">
          <span>{{ currentUser?.username }}</span>
        </el-form-item>
        <el-form-item label="角色">
          <el-checkbox-group v-model="selectedRoleIds">
            <el-checkbox v-for="role in roleList" :key="role.id" :label="role.id">
              {{ role.name }}
            </el-checkbox>
          </el-checkbox-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="roleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitRoles">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowDown } from '@element-plus/icons-vue'

// 响应式状态
const windowWidth = ref(window.innerWidth)
const isSmallScreen = computed(() => windowWidth.value < 1200)

const handleResize = () => {
  windowWidth.value = window.innerWidth
}

onMounted(() => {
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
})

// 操作处理（小型屏幕下拉菜单）
const handleAction = (command, row) => {
  switch (command) {
    case 'edit':
      handleEdit(row)
      break
    case 'assign':
      handleAssignRoles(row)
      break
    case 'reset':
      handleResetPwd(row)
      break
    case 'delete':
      handleDelete(row)
      break
  }
}

// 查询表单
const queryForm = reactive({
  username: '',
  status: null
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

// 弹窗
const dialogVisible = ref(false)
const dialogTitle = ref('新增用户')
const formRef = ref(null)

// 表单数据
const formData = reactive({
  id: null,
  username: '',
  password: '',
  nickname: '',
  email: '',
  phone: '',
  status: 1
})

// 表单校验
const formRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度为3-20个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为6-20个字符', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ]
}

// 角色分配弹窗
const roleDialogVisible = ref(false)
const currentUser = ref(null)
const selectedRoleIds = ref([])
const roleList = ref([
  { id: 1, name: '超级管理员' },
  { id: 2, name: '普通用户' }
])

// 模拟数据
const mockTableData = [
  {
    id: 1,
    username: 'admin',
    nickname: '系统管理员',
    email: 'admin@example.com',
    phone: '13800138000',
    roleName: '超级管理员',
    status: 1,
    lastLoginTime: '2024-03-15 10:30:25'
  },
  {
    id: 2,
    username: 'user01',
    nickname: '测试用户',
    email: 'user01@example.com',
    phone: '13800138001',
    roleName: '普通用户',
    status: 1,
    lastLoginTime: '2024-03-15 09:15:10'
  },
  {
    id: 3,
    username: 'user02',
    nickname: '开发人员',
    email: 'user02@example.com',
    phone: '13800138002',
    roleName: '普通用户',
    status: 1,
    lastLoginTime: '2024-03-14 18:45:30'
  },
  {
    id: 4,
    username: 'test_user',
    nickname: '测试账号',
    email: 'test@example.com',
    phone: '13800138003',
    roleName: null,
    status: 0,
    lastLoginTime: '2024-03-10 08:45:30'
  }
]

// 获取列表
const fetchData = async () => {
  loading.value = true
  try {
    await new Promise(resolve => setTimeout(resolve, 300))
    tableData.value = mockTableData
    pagination.total = mockTableData.length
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
  handleQuery()
}

// 新增
const handleAdd = () => {
  dialogTitle.value = '新增用户'
  Object.keys(formData).forEach(key => {
    if (key === 'status') formData[key] = 1
    else if (key !== 'id') formData[key] = ''
  })
  formData.id = null
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row) => {
  dialogTitle.value = '编辑用户'
  Object.assign(formData, row)
  formData.password = ''
  dialogVisible.value = true
}

// 提交表单
const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  await new Promise(resolve => setTimeout(resolve, 300))
  ElMessage.success(formData.id ? '修改成功' : '创建成功')
  dialogVisible.value = false
  fetchData()
}

// 关闭弹窗
const handleDialogClose = () => {
  formRef.value?.resetFields()
}

// 分配角色
const handleAssignRoles = (row) => {
  currentUser.value = row
  selectedRoleIds.value = row.roleName ? [2] : []
  roleDialogVisible.value = true
}

// 提交角色分配
const handleSubmitRoles = async () => {
  await new Promise(resolve => setTimeout(resolve, 300))
  ElMessage.success('角色分配成功')
  roleDialogVisible.value = false
}

// 重置密码
const handleResetPwd = async (row) => {
  await ElMessageBox.confirm(`确定要重置用户"${row.username}"的密码吗？`, '提示', {
    type: 'warning'
  })
  await new Promise(resolve => setTimeout(resolve, 300))
  ElMessage.success('密码已重置为默认密码：123456')
}

// 删除
const handleDelete = async (row) => {
  await ElMessageBox.confirm(`确定要删除用户"${row.username}"吗？`, '警告', {
    type: 'warning'
  })
  await new Promise(resolve => setTimeout(resolve, 300))
  ElMessage.success('删除成功')
  fetchData()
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
.user-mgmt {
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

  // 下拉菜单样式
  :deep(.el-dropdown-menu) {
    background: var(--cyber-bg-card);
    border: 1px solid var(--cyber-border);
    padding: 4px 0;

    .el-dropdown-menu__item {
      color: var(--cyber-text-primary);
      padding: 8px 16px;

      &:hover {
        background: rgba(0, 240, 255, 0.1);
        color: var(--cyber-primary);
      }

      &.divided {
        border-top: 1px solid var(--cyber-border);
        margin-top: 4px;
      }
    }
  }

  :deep(.el-dropdown__popper) {
    z-index: 2050 !important;
  }
}

.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
