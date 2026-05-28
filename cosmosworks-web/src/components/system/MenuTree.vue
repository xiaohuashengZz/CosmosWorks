<template>
  <el-tree
    ref="treeRef"
    :data="treeData"
    :props="treeProps"
    node-key="id"
    :show-checkbox="showCheckbox"
    :check-strictly="checkStrictly"
    :default-expand-all="defaultExpandAll"
    :expand-on-click-node="false"
    @node-click="handleNodeClick"
    @check-change="handleCheckChange"
  >
    <template #default="{ node, data }">
      <span class="tree-node">
        <span class="node-icon">
          <el-icon v-if="data.icon"><component :is="data.icon" /></el-icon>
        </span>
        <span class="node-label">{{ data.name }}</span>
        <span class="node-code" v-if="data.code">{{ data.code }}</span>
      </span>
    </template>
  </el-tree>
</template>

<script setup>
import { ref } from 'vue'

const props = defineProps({
  treeData: {
    type: Array,
    default: () => []
  },
  showCheckbox: {
    type: Boolean,
    default: false
  },
  checkStrictly: {
    type: Boolean,
    default: false
  },
  defaultExpandAll: {
    type: Boolean,
    default: true
  }
})

const emit = defineEmits(['node-click', 'check-change'])

const treeRef = ref(null)
const treeProps = {
  label: 'name',
  children: 'children'
}

const handleNodeClick = (data) => {
  emit('node-click', data)
}

const handleCheckChange = (data, checked) => {
  emit('check-change', data, checked)
}

// 获取选中的节点
const getCheckedNodes = () => {
  return treeRef.value?.getCheckedNodes() || []
}

// 获取选中的keys
const getCheckedKeys = () => {
  return treeRef.value?.getCheckedKeys() || []
}

// 设置选中
const setCheckedKeys = (keys) => {
  treeRef.value?.setCheckedKeys(keys)
}

// 暴露方法
defineExpose({
  getCheckedNodes,
  getCheckedKeys,
  setCheckedKeys
})
</script>

<style scoped>
.tree-node {
  display: flex;
  align-items: center;
  gap: 8px;
}

.node-icon {
  display: flex;
  align-items: center;
}

.node-label {
  font-size: 14px;
}

.node-code {
  font-size: 12px;
  color: #909399;
  background: #f4f4f5;
  padding: 2px 6px;
  border-radius: 3px;
}
</style>
