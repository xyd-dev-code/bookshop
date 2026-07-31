import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { useApi } from '~/composables/useApi'

export interface UserInfo {
  id: number
  email: string
  nickname: string
  avatar: string
  phone: string
  vipLevel: number
  points: number
  status: number
}

interface LoginResp {
  code: number
  message: string
  data: {
    accessToken: string
    refreshToken: string
    accessTtlSec: number
    user: UserInfo
    roles: string[]
  }
}

/**
 * 全局 auth store。
 * Access / Refresh 都通过 cookie 持久化,SSR 友好。
 */
export const useAuthStore = defineStore('auth', () => {
  const accessTokenCookie = useCookie<string | null>('bookshop_at', { sameSite: 'lax', path: '/' })
  const refreshTokenCookie = useCookie<string | null>('bookshop_rt', { sameSite: 'lax', path: '/' })
  const userCookie = useCookie<UserInfo | null>('bookshop_user',
    { sameSite: 'lax', path: '/', maxAge: 60 * 60 * 24 * 7 })

  const accessToken = ref<string | null>(accessTokenCookie.value)
  const refreshToken = ref<string | null>(refreshTokenCookie.value)
  const user = ref<UserInfo | null>(userCookie.value)

  const isLoggedIn = computed(() => !!accessToken.value && !!user.value)
  const isAdmin = computed(() => (user.value as any)?.role === 'ROLE_ADMIN')

  function persist() {
    accessTokenCookie.value = accessToken.value
    refreshTokenCookie.value = refreshToken.value
    userCookie.value = user.value
  }

  async function login(email: string, password: string) {
    const resp = await useApi<LoginResp>('/auth/login', {
      method: 'POST',
      body: { email, password }
    })
    accessToken.value = resp.data.accessToken
    refreshToken.value = resp.data.refreshToken
    user.value = resp.data.user
    persist()
    return resp
  }

  async function register(email: string, password: string, nickname: string) {
    const resp = await useApi<{ code: number; message: string; data: UserInfo }>('/auth/register', {
      method: 'POST',
      body: { email, password, nickname }
    })
    // 注册后自动登录,提升体验
    await login(email, password)
    return resp
  }

  async function logout() {
    try {
      await useApi('/auth/logout', {
        method: 'POST',
        body: { refreshToken: refreshToken.value },
        headers: { Authorization: `Bearer ${accessToken.value}` }
      })
    } catch {}
    accessToken.value = null
    refreshToken.value = null
    user.value = null
    persist()
  }

  async function refreshProfile() {
    const resp = await useApi<{ code: number; data: UserInfo }>('/user/me', {
      headers: { Authorization: `Bearer ${accessToken.value}` }
    })
    user.value = resp.data
    persist()
  }

  return {
    accessToken, refreshToken, user, isLoggedIn, isAdmin,
    login, register, logout, refreshProfile
  }
})
