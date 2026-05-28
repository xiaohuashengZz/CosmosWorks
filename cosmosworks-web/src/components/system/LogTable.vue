<template>
  <el-table :data="data" v-loading="loading" stripe>
    <el-table-column prop="id" label="ID" width="80" />
    <el-table-column prop="username" label="用户名" min-width="120" />
    <el-table-column prop="module" label="操作模块" min-width="120" />
    <el-table-column prop="action" label="操作类型" min-width="120" />
    <el-table-column prop="method" label="请求方法" width="200" show-overflow-tooltip />
    <el-table-column prop="ip" label="IP地址" width="140" />
    <el-table-column prop="status" label="状态" width="100" align="center">
      <template #default="{ row }">
        <el-tag :type="row.status === 1 ? 'success' : 'danger'">
          {{ row.status === 1 ? '成功' : '失败' }}
        </el-tag>
      </template>
    </el-table-column>
    <el-table-column prop="createTime" label="操作时间" width="180" />
  </el-table>
</template>

<script setup>
defineProps({
  data: {
    type: Array,
    default: () => []
  },
  loading: {
    type: Boolean,
    default: false
  }
})
</script>
