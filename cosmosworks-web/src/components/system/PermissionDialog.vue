<template>
  <el-dialog
    v-model="visible"
    :title="title"
    width="500px"
    @close="handleClose"
  >
    <el-tree
      ref="treeRef"
      :data="permissionTree"
      :props="{ label: 'name', children: 'children' }"
      node-key="id"
      show-checkbox
      check-strictly
      default-expand-all
    />
    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" @click="handleSubmit">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, watch } from 'vue'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  title: {
    type: String,
    default: '分配权限'
  },
  permissionTree: {
    type: Array,
    default: () => []
  },
  defaultCheckedKeys: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['update:modelValue', 'confirm'])

const visible = ref(props.modelValue)
const treeRef = ref(null)

watch(() => props.modelValue, (val) => {
  visible.value = val
  if (val && props.defaultCheckedKeys.length > 0) {
    setTimeout(() => {
      treeRef.value?.setCheckedKeys(props.defaultCheckedKeys)
    }, 0)
  }
})

watch(visible, (val) => {
  emit('update:modelValue', val)
})

const handleClose = () => {
  visible.value = false
}

const handleSubmit = () => {
  const checkedKeys = treeRef.value?.getCheckedKeys() || []
  emit('confirm', checkedKeys)
  handleClose()
}
</script>
