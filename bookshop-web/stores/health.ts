import { defineStore } from 'pinia'
import { ref } from 'vue'

interface HealthResponse {
  code: number
  message: string
  data: string
}

/**
 * 阶段 1:把 /api/health 的结果缓存到 store,便于跨页面复用。
 * 阶段 2 起改为缓存 token / 用户信息。
 */
export const useHealthStore = defineStore('health', () => {
  const status = ref<string | null>(null)
  const loading = ref(false)
  const error = ref<string | null>(null)

  async function callHealth(_hint?: string) {
    loading.value = true
    error.value = null
    try {
      const { apiBase } = useRuntimeConfig().public
      const res = await $fetch<HealthResponse>(`${apiBase}/health`, {
        method: 'GET'
      })
      status.value = res.data
    } catch (e: any) {
      error.value = e?.message || '调用失败'
      status.value = null
    } finally {
      loading.value = false
    }
  }

  return { status, loading, error, callHealth }
})
