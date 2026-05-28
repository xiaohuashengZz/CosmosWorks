import { usePermissionStore } from '@/store/modules/permissionStore'

/**
 * 权限指令 v-permission
 * 用法: v-permission="'USER_ADD'" 或 v-permission="['USER_ADD', 'USER_EDIT']"
 */
export const permissionDirective = {
  mounted(el, binding) {
    const { value } = binding
    if (!value) return

    const permissionStore = usePermissionStore()

    // 获取权限列表
    const permissions = permissionStore.userPermissions

    if (typeof value === 'string') {
      // 单个权限
      if (!permissions.includes(value)) {
        el.parentNode?.removeChild(el)
      }
    } else if (Array.isArray(value)) {
      // 多个权限（满足其中一个即可）
      const hasPermission = value.some(p => permissions.includes(p))
      if (!hasPermission) {
        el.parentNode?.removeChild(el)
      }
    }
  }
}

/**
 * 权限检查函数
 */
export const checkPermission = (permission) => {
  const permissionStore = usePermissionStore()
  return permissionStore.checkPermission(permission)
}

/**
 * 批量权限检查
 */
export const checkPermissions = (permissions) => {
  const permissionStore = usePermissionStore()
  return permissions.every(p => permissionStore.checkPermission(p))
}

/**
 * 任意权限检查
 */
export const checkAnyPermission = (permissions) => {
  const permissionStore = usePermissionStore()
  return permissions.some(p => permissionStore.checkPermission(p))
}

export default {
  install(app) {
    app.directive('permission', permissionDirective)
  }
}
