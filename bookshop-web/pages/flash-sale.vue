<template>
  <div class="flash">
    <el-card>
      <template #header><span>限时秒杀</span></template>
      <el-empty v-if="!list.length" description="暂无秒杀活动" />
      <el-row :gutter="16">
        <el-col v-for="t in list" :key="t.id" :xs="24" :sm="12" :md="8">
          <el-card class="item">
            <h3>SKU #{{ t.skuId }}</h3>
            <p class="price">¥{{ t.flashPrice }} <s>原价</s></p>
            <p>库存: {{ t.flashStock - t.sold }} / {{ t.flashStock }}</p>
            <p>开始: {{ format(t.startAt) }}</p>
            <p>结束: {{ format(t.endAt) }}</p>
            <el-button type="danger" @click="acquire(t)">立即抢购</el-button>
          </el-card>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '~/stores/auth'
import { useApi } from '~/composables/useApi'

const auth = useAuthStore()
const list = ref<any[]>([])

function headers() { return { Authorization: `Bearer ${auth.accessToken}` } }

async function load() {
  const r = await useApi<{ data: any[] }>('/flash-sale')
  list.value = r.data
}

async function acquire(t: any) {
  if (!auth.isLoggedIn) return ElMessage.warning('请登录')
  try {
    const r = await useApi<{ data: boolean }>(`/flash-sale/${t.id}/acquire`, { method: 'POST', headers: headers() })
    if (r.data) ElMessage.success('抢购成功! 请到购物车结算')
    else ElMessage.error('已被抢光或您已参与')
  } catch (e: any) {
    ElMessage.error(e?.data?.message || '失败')
  }
}

function format(t: string) { return t ? new Date(t).toLocaleString() : '' }

onMounted(load)
</script>

<style scoped>
.flash { max-width: 1100px; margin: 0 auto; }
.item { text-align: center; }
.item h3 { margin: 0 0 8px; }
.item .price { font-size: 24px; color: var(--el-color-danger); margin: 8px 0; }
.item .price s { color: var(--el-text-color-placeholder); font-size: 14px; margin-left: 8px; }
</style>
