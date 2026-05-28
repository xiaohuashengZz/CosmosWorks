<template>
  <div class="menu-mgmt">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title cyber-title">菜单管理</h1>
        <p class="page-subtitle">配置系统菜单结构，管理权限菜单和按钮</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" @click="handleAdd(null)">
          <span>+ 新增菜单</span>
        </el-button>
      </div>
    </div>

    <!-- 表格区域 -->
    <div class="table-container cyber-card">
      <el-table
        ref="tableRef"
        :data="menuTree"
        v-loading="loading"
        row-key="id"
        :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
        default-expand-all
        @row-click="handleRowClick"
        class="cyber-table"
      >
        <el-table-column prop="name" label="菜单名称" min-width="200">
          <template #default="{ row }">
            <span v-if="row.type === 1">
              <el-icon v-if="row.icon"><component :is="row.icon" /></el-icon>
              {{ row.name }}
            </span>
            <span v-else style="color: var(--cyber-success);">
              <el-icon v-if="row.icon"><component :is="row.icon" /></el-icon>
              {{ row.name }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="code" label="权限代码" min-width="150">
          <template #default="{ row }">
            {{ row.code || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="path" label="路由路径" min-width="200">
          <template #default="{ row }">
            {{ row.path || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="icon" label="图标" width="100" align="center">
          <template #default="{ row }">
            <el-icon v-if="row.icon"><component :is="row.icon" /></el-icon>
          </template>
        </el-table-column>
        <el-table-column prop="type" label="类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.type === 1" type="primary">菜单</el-tag>
            <el-tag v-else type="success">按钮</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sortOrder" label="排序" width="80" align="center" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              @change="handleStatusChange(row)"
            />
          </template>
        </el-table-column>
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
                    <el-dropdown-item command="addChild" v-if="row.type === 1" divided>新增子菜单</el-dropdown-item>
                    <el-dropdown-item command="edit">编辑</el-dropdown-item>
                    <el-dropdown-item command="delete">删除</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </template>
            <template v-else>
              <el-button link type="primary" @click="handleAdd(row)" v-if="row.type === 1">新增子菜单</el-button>
              <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
              <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
            </template>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 菜单表单弹窗 -->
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
        <el-form-item label="上级菜单" v-if="formData.parentId">
          <el-input :value="parentMenuName" disabled />
        </el-form-item>
        <el-form-item label="类型" prop="type">
          <el-radio-group v-model="formData.type" :disabled="!!formData.id" @change="handleTypeChange">
            <el-radio :label="1">菜单</el-radio>
            <el-radio :label="2">按钮</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="权限代码" prop="code" v-if="formData.type === 2">
          <el-input v-model="formData.code" placeholder="请输入权限代码，如：USER_ADD" />
        </el-form-item>
        <el-form-item label="菜单名称" prop="name">
          <el-input v-model="formData.name" placeholder="请输入菜单名称" />
        </el-form-item>
        <el-form-item label="路由路径" prop="path" v-if="formData.type === 1">
          <el-input v-model="formData.path" placeholder="请输入路由路径" />
        </el-form-item>
        <el-form-item label="图标" prop="icon" v-if="formData.type === 1">
          <el-select v-model="formData.icon" placeholder="请选择图标" filterable clearable>
            <el-option v-for="icon in iconList" :key="icon" :label="icon" :value="icon">
              <span style="display: flex; align-items: center;">
                <el-icon><component :is="icon" /></el-icon>
                <span style="margin-left: 8px;">{{ icon }}</span>
              </span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="formData.sortOrder" :min="0" :max="999" />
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
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowDown } from '@element-plus/icons-vue'

const loading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增菜单')
const formRef = ref(null)
const tableRef = ref(null)
const parentMenuName = ref('')

// 响应式状态
const windowWidth = ref(window.innerWidth)
const isSmallScreen = computed(() => windowWidth.value < 1200)

const handleResize = () => {
  windowWidth.value = window.innerWidth
}

onMounted(() => {
  window.addEventListener('resize', handleResize)
  loading.value = false
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
})

// 点击行展开/折叠
const handleRowClick = (row) => {
  if (row.children && row.children.length > 0) {
    tableRef.value?.toggleRowExpansion(row)
  }
}

// 操作处理（小型屏幕下拉菜单）
const handleAction = (command, row) => {
  switch (command) {
    case 'addChild':
      handleAdd(row)
      break
    case 'edit':
      handleEdit(row)
      break
    case 'delete':
      handleDelete(row)
      break
  }
}

// 菜单树数据
const menuTree = ref([
  {
    id: 1,
    name: '控制台',
    code: 'DASHBOARD',
    path: '/dashboard',
    icon: 'HomeFilled',
    type: 1,
    sortOrder: 1,
    status: 1,
    children: []
  },
  {
    id: 2,
    name: 'Agent管理',
    code: 'AGENT',
    path: '/agents',
    icon: 'Robot',
    type: 1,
    sortOrder: 10,
    status: 1,
    children: [
      { id: 21, name: 'Agent列表', code: 'AGENT_LIST', path: '/agents', icon: 'List', type: 1, sortOrder: 1, status: 1 },
      { id: 22, name: '创建Agent', code: 'AGENT_CREATE', type: 2, sortOrder: 2, status: 1 },
      { id: 23, name: '编辑Agent', code: 'AGENT_EDIT', type: 2, sortOrder: 3, status: 1 },
      { id: 24, name: '删除Agent', code: 'AGENT_DELETE', type: 2, sortOrder: 4, status: 1 }
    ]
  },
  {
    id: 3,
    name: '团队管理',
    code: 'TEAM',
    path: '/teams',
    icon: 'Users',
    type: 1,
    sortOrder: 20,
    status: 1,
    children: []
  },
  {
    id: 4,
    name: '任务大厅',
    code: 'TASK',
    path: '/tasks',
    icon: 'Document',
    type: 1,
    sortOrder: 30,
    status: 1,
    children: []
  },
  {
    id: 5,
    name: '知识库',
    code: 'KNOWLEDGE',
    path: '/knowledge',
    icon: 'Books',
    type: 1,
    sortOrder: 40,
    status: 1,
    children: []
  },
  {
    id: 6,
    name: '系统管理',
    code: 'SYSTEM',
    path: '/system',
    icon: 'Setting',
    type: 1,
    sortOrder: 100,
    status: 1,
    children: [
      {
        id: 61,
        name: '用户管理',
        code: 'USER_MGMT',
        path: '/system/user',
        icon: 'User',
        type: 1,
        sortOrder: 1,
        status: 1,
        children: [
          { id: 611, name: '新增用户', code: 'USER_ADD', type: 2, sortOrder: 1, status: 1 },
          { id: 612, name: '编辑用户', code: 'USER_EDIT', type: 2, sortOrder: 2, status: 1 },
          { id: 613, name: '删除用户', code: 'USER_DELETE', type: 2, sortOrder: 3, status: 1 },
          { id: 614, name: '重置密码', code: 'USER_RESET_PWD', type: 2, sortOrder: 4, status: 1 }
        ]
      },
      {
        id: 62,
        name: '角色管理',
        code: 'ROLE_MGMT',
        path: '/system/role',
        icon: 'Wallet',
        type: 1,
        sortOrder: 2,
        status: 1,
        children: [
          { id: 621, name: '新增角色', code: 'ROLE_ADD', type: 2, sortOrder: 1, status: 1 },
          { id: 622, name: '编辑角色', code: 'ROLE_EDIT', type: 2, sortOrder: 2, status: 1 },
          { id: 623, name: '删除角色', code: 'ROLE_DELETE', type: 2, sortOrder: 3, status: 1 },
          { id: 624, name: '分配权限', code: 'ROLE_ASSIGN', type: 2, sortOrder: 4, status: 1 }
        ]
      },
      {
        id: 63,
        name: '菜单管理',
        code: 'MENU_MGMT',
        path: '/system/menu',
        icon: 'Menu',
        type: 1,
        sortOrder: 3,
        status: 1
      },
      {
        id: 64,
        name: '日志管理',
        code: 'LOG_MGMT',
        path: '/system/log',
        icon: 'Document',
        type: 1,
        sortOrder: 4,
        status: 1,
        children: [
          { id: 641, name: '登录日志', code: 'LOGIN_LOG', path: '/system/log/login', type: 1, sortOrder: 1, status: 1 },
          { id: 642, name: '操作日志', code: 'OPERATION_LOG', path: '/system/log/operation', type: 1, sortOrder: 2, status: 1 }
        ]
      }
    ]
  }
])

// 图标列表
const iconList = [
  'HomeFilled', 'User', 'UserFilled', 'Robot', 'Users', 'Document',
  'DocumentChecked', 'Folder', 'FolderOpened', 'Files', 'Books',
  'List', 'Setting', 'Settings', 'Tools', 'Grid', 'Menu',
  'Plus', 'Edit', 'Delete', 'Search', 'Refresh', 'Download',
  'Upload', 'Share', 'Connection', 'Link', 'Position', 'Location',
  'Phone', 'Message', 'Bell', 'Clock', 'Calendar', 'View',
  'Hide', 'Show', 'Key', 'Lock', 'Unlock', 'Wifi',
  'ConnectionFilled', 'Monitor', 'Mouse', 'Keyboard', 'Printer', 'FolderAdd'
]

// 表单数据
const formData = reactive({
  id: null,
  parentId: null,
  type: 1,
  code: '',
  name: '',
  path: '',
  icon: '',
  sortOrder: 0,
  status: 1
})

// 表单校验
const formRules = {
  name: [
    { required: true, message: '请输入菜单名称', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入权限代码', trigger: 'blur' }
  ],
  path: [
    { required: true, message: '请输入路由路径', trigger: 'blur' }
  ]
}

// 类型变更
const handleTypeChange = (type) => {
  if (type === 2) {
    formData.path = ''
    formData.icon = ''
  }
}

// 新增
const handleAdd = (parent) => {
  dialogTitle.value = parent ? '新增子菜单' : '新增菜单'
  Object.keys(formData).forEach(key => {
    if (key === 'type') formData[key] = 1
    else if (key === 'status') formData[key] = 1
    else if (key === 'sortOrder') formData[key] = 0
    else formData[key] = ''
  })
  formData.id = null
  if (parent) {
    formData.parentId = parent.id
    parentMenuName.value = parent.name
  } else {
    formData.parentId = null
    parentMenuName.value = ''
  }
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row) => {
  dialogTitle.value = '编辑菜单'
  Object.assign(formData, row)
  formData.parentId = null
  dialogVisible.value = true
}

// 提交表单
const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  await new Promise(resolve => setTimeout(resolve, 300))
  ElMessage.success(formData.id ? '修改成功' : '创建成功')
  dialogVisible.value = false
}

// 关闭弹窗
const handleDialogClose = () => {
  formRef.value?.resetFields()
}

// 状态变更
const handleStatusChange = async (row) => {
  await new Promise(resolve => setTimeout(resolve, 100))
  ElMessage.success(`${row.status === 1 ? '启用' : '禁用'}成功`)
}

// 删除
const handleDelete = async (row) => {
  if (row.children && row.children.length > 0) {
    ElMessage.warning('该菜单下有子菜单，无法删除')
    return
  }
  await ElMessageBox.confirm(`确定要删除菜单"${row.name}"吗？`, '警告', {
    type: 'warning'
  })
  await new Promise(resolve => setTimeout(resolve, 300))
  ElMessage.success('删除成功')
}
</script>

<style scoped lang="scss">
.menu-mgmt {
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
      cursor: pointer;
    }

    th {
      background-color: var(--cyber-bg-medium) !important;
      color: var(--cyber-text-primary);
      font-weight: 600;
    }

    td {
      color: var(--cyber-text-primary);
    }

    // 展开折叠图标样式
    .el-table__expand-icon {
      color: var(--cyber-primary);
      transition: transform 0.3s ease;

      &:hover {
        color: var(--cyber-primary-light);
      }

      .el-icon {
        font-size: 14px;
      }

      // 展开状态
      &.el-table__expand-icon--expanded {
        transform: rotate(90deg);
        color: var(--cyber-primary);
      }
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
</style>
