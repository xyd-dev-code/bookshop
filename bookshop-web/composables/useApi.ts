import type { FetchOptions } from 'ofetch'
import { useRuntimeConfig } from '#imports'

/**
 * 统一的 fetch 封装,自动拼 apiBase。
 * 阶段 2+ 在这里统一注入 token / refresh 重试逻辑。
 */
export function useApi<T = unknown>(path: string, opts: FetchOptions = {}): Promise<T> {
  const { apiBase } = useRuntimeConfig().public
  const url = path.startsWith('http') ? path : `${apiBase}${path}`
  return $fetch<T>(url, opts)
}
