import { computed } from 'vue'
import { usePermissionStore, useUserStore } from '@/store'

/**
 * 权限钩子
 */
export function usePermission() {
  const permissionStore = usePermissionStore()
  const userStore = useUserStore()

  // 用户权限列表
  const permissions = computed(() => permissionStore.userPermissions)

  // 是否是管理员
  const isAdmin = computed(() => userStore.isAdmin)

  // 是否有某个权限
  const hasPermission = (code) => {
    if (isAdmin.value) return true
    return permissions.value.includes(code)
  }

  // 是否有所有指定的权限
  const hasPermissions = (codes) => {
    if (isAdmin.value) return true
    return codes.every(code => permissions.value.includes(code))
  }

  // 是否有任意一个权限
  const hasAnyPermission = (codes) => {
    if (isAdmin.value) return true
    return codes.some(code => permissions.value.includes(code))
  }

  // 权限指令绑定函数
  const vPermission = (el, binding) => {
    const { value } = binding
    if (!value) return

    if (!hasPermission(value)) {
      el.parentNode?.removeChild(el)
    }
  }

  // 获取用户菜单
  const menus = computed(() => permissionStore.menuTree)

  return {
    permissions,
    isAdmin,
    hasPermission,
    hasPermissions,
    hasAnyPermission,
    menus,
    vPermission
  }
}

/**
 * 路由守卫权限检查
 */
export function checkRoutePermission(route) {
  const permissionStore = usePermissionStore()
  const userStore = useUserStore()

  // 如果是管理员，直接通过
  if (userStore.isAdmin) return true

  // 如果没有设置权限要求，直接通过
  if (!route.meta?.permission) return true

  // 检查权限
  return permissionStore.checkPermission(route.meta.permission)
}

export default usePermission
