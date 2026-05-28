<template>
  <div class="role-mgmt">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title cyber-title">角色管理</h1>
        <p class="page-subtitle">管理系统角色，配置角色权限和访问控制</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" @click="handleAdd">
          <span>+ 新增角色</span>
        </el-button>
      </div>
    </div>

    <!-- 筛选栏 -->
    <div class="filter-bar">
      <el-form :inline="true" :model="queryForm" class="filter-form">
        <el-form-item label="角色名称">
          <el-input v-model="queryForm.name" placeholder="请输入角色名称" clearable class="cyber-input" />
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
        <el-table-column prop="code" label="角色代码" min-width="150" />
        <el-table-column prop="name" label="角色名称" min-width="120" />
        <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="userCount" label="用户数" width="100" align="center" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" :width="isSmallScreen ? 80 : 200" fixed="right">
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
                    <el-dropdown-item command="assign">分配权限</el-dropdown-item>
                    <el-dropdown-item command="delete" divided>删除</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </template>
            <template v-else>
              <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
              <el-button link type="primary" @click="handleAssignPermissions(row)">分配权限</el-button>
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

    <!-- 角色表单弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="角色代码" prop="code">
          <el-input v-model="formData.code" placeholder="请输入角色代码" :disabled="!!formData.id" />
        </el-form-item>
        <el-form-item label="角色名称" prop="name">
          <el-input v-model="formData.name" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="formData.description" type="textarea" :rows="3" placeholder="请输入描述" />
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

    <!-- 分配权限弹窗 -->
    <el-dialog v-model="permissionDialogVisible" title="分配权限" width="600px">
      <el-form label-width="80px">
        <el-form-item label="角色">
          <span>{{ currentRole?.name }}</span>
        </el-form-item>
        <el-form-item label="权限">
          <el-tree
            ref="permissionTreeRef"
            :data="permissionTree"
            :props="{ label: 'name', children: 'children' }"
            node-key="id"
            show-checkbox
            default-expand-all
            check-strictly
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="permissionDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitPermissions">确定</el-button>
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
      handleAssignPermissions(row)
      break
    case 'delete':
      handleDelete(row)
      break
  }
}

// 查询表单
const queryForm = reactive({
  name: '',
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
const dialogTitle = ref('新增角色')
const formRef = ref(null)
const permissionTreeRef = ref(null)

// 表单数据
const formData = reactive({
  id: null,
  code: '',
  name: '',
  description: '',
  status: 1
})

// 表单校验
const formRules = {
  code: [
    { required: true, message: '请输入角色代码', trigger: 'blur' },
    { pattern: /^[A-Z_]+$/, message: '角色代码只能包含大写字母和下划线', trigger: 'blur' }
  ],
  name: [
    { required: true, message: '请输入角色名称', trigger: 'blur' }
  ]
}

// 权限分配弹窗
const permissionDialogVisible = ref(false)
const currentRole = ref(null)
const permissionTree = ref([
  {
    id: 1,
    name: '系统管理',
    children: [
      { id: 11, name: '用户管理', children: [
        { id: 111, name: '新增用户' },
        { id: 112, name: '编辑用户' },
        { id: 113, name: '删除用户' },
        { id: 114, name: '重置密码' }
      ]},
      { id: 12, name: '角色管理', children: [
        { id: 121, name: '新增角色' },
        { id: 122, name: '编辑角色' },
        { id: 123, name: '删除角色' },
        { id: 124, name: '分配权限' }
      ]},
      { id: 13, name: '菜单管理' },
      { id: 14, name: '日志管理' }
    ]
  },
  {
    id: 2,
    name: 'Agent管理',
    children: [
      { id: 21, name: 'Agent列表' },
      { id: 22, name: '创建Agent' },
      { id: 23, name: '编辑Agent' },
      { id: 24, name: '删除Agent' }
    ]
  },
  {
    id: 3,
    name: '团队管理',
    children: [
      { id: 31, name: '团队列表' },
      { id: 32, name: '创建团队' },
      { id: 33, name: '编辑团队' },
      { id: 34, name: '删除团队' }
    ]
  },
  {
    id: 4,
    name: '任务管理',
    children: [
      { id: 41, name: '任务列表' },
      { id: 42, name: '创建任务' },
      { id: 43, name: '查看任务' },
      { id: 44, name: '删除任务' }
    ]
  }
])

// 模拟数据
const mockTableData = [
  {
    id: 1,
    code: 'SUPER_ADMIN',
    name: '超级管理员',
    description: '拥有系统所有权限',
    userCount: 1,
    status: 1,
    createTime: '2024-01-01 00:00:00'
  },
  {
    id: 2,
    code: 'USER',
    name: '普通用户',
    description: '拥有基础功能权限',
    userCount: 15,
    status: 1,
    createTime: '2024-01-01 00:00:00'
  },
  {
    id: 3,
    code: 'AGENT_ADMIN',
    name: 'Agent管理员',
    description: '负责管理Agent和团队',
    userCount: 3,
    status: 1,
    createTime: '2024-02-15 10:30:00'
  },
  {
    id: 4,
    code: 'VIEWER',
    name: '访客',
    description: '只读权限',
    userCount: 0,
    status: 0,
    createTime: '2024-03-01 08:00:00'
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
  queryForm.name = ''
  queryForm.status = null
  handleQuery()
}

// 新增
const handleAdd = () => {
  dialogTitle.value = '新增角色'
  Object.keys(formData).forEach(key => {
    if (key === 'status') formData[key] = 1
    else if (key !== 'id') formData[key] = ''
  })
  formData.id = null
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row) => {
  dialogTitle.value = '编辑角色'
  Object.assign(formData, row)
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

// 分配权限
const handleAssignPermissions = (row) => {
  currentRole.value = row
  permissionTreeRef.value?.setCheckedKeys([111, 112, 121, 122, 124])
  permissionDialogVisible.value = true
}

// 提交权限分配
const handleSubmitPermissions = async () => {
  const checkedKeys = permissionTreeRef.value?.getCheckedKeys() || []
  await new Promise(resolve => setTimeout(resolve, 300))
  ElMessage.success(`已分配 ${checkedKeys.length} 个权限`)
  permissionDialogVisible.value = false
}

// 删除
const handleDelete = async (row) => {
  if (row.userCount > 0) {
    ElMessage.warning('该角色下有用户，无法删除')
    return
  }
  await ElMessageBox.confirm(`确定要删除角色"${row.name}"吗？`, '警告', {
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
.role-mgmt {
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
