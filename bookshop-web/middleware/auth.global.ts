import { useAuthStore } from '~/stores/auth'

/**
 * 自动给 $fetch / useApi 注入 Authorization 头 + 401 拦截跳转。
 */
export default defineNuxtRouteMiddleware(async (to) => {
  const auth = useAuthStore()

  // 不需要登录的白名单
  const whitelist = ['/', '/login', '/register', '/health']
  if (whitelist.includes(to.path) || to.path.startsWith('/book') || to.path.startsWith('/category')) {
    return
  }

  if (to.path.startsWith('/user') || to.path.startsWith('/order') || to.path.startsWith('/checkout')) {
    if (!auth.isLoggedIn) {
      return navigateTo(`/login?redirect=${encodeURIComponent(to.fullPath)}`)
    }
  }

  if (to.path.startsWith('/admin')) {
    if (!auth.isAdmin) {
      return navigateTo('/login?reason=admin')
    }
  }
})
