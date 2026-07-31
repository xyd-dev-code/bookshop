<template>
  <div class="dashboard">
    <el-row :gutter="16">
      <el-col :xs="12" :sm="6" v-for="item in cards" :key="item.label">
        <el-card class="card">
          <div class="label">{{ item.label }}</div>
          <div class="value" :style="{ color: item.color }">{{ item.value || '—' }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-top: 16px">
      <el-col :xs="24" :md="12">
        <el-card>
          <template #header>销量 TOP 10</template>
          <el-table :data="top" stripe>
            <el-table-column prop="title" label="图书" />
            <el-table-column prop="binding" label="规格" width="120">
              <template #default="{ row }">{{ row.binding || '—' }}</template>
            </el-table-column>
            <el-table-column prop="sales" label="销量" width="80" />
            <el-table-column prop="stock" label="库存" width="80" />
          </el-table>
        </el-card>
      </el-col>

      <el-col :xs="24" :md="12">
        <el-card>
          <template #header>库存预警(≤10)</template>
          <el-table :data="warn" stripe>
            <el-table-column prop="title" label="图书" />
            <el-table-column prop="binding" label="规格" width="120" />
            <el-table-column prop="stock" label="库存" width="80" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <el-card style="margin-top: 16px">
      <template #header>用户热搜词</template>
      <el-space wrap>
        <el-tag v-for="kw in hot" :key="kw.word" type="info">{{ kw.word }} ({{ kw.count }})</el-tag>
      </el-space>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useAuthStore } from '~/stores/auth'
import { useApi } from '~/composables/useApi'

const auth = useAuthStore()
const overview = ref<any>({})
const top = ref<any[]>([])
const warn = ref<any[]>([])
const hot = ref<any[]>([])

function headers() { return { Authorization: `Bearer ${auth.accessToken}` } }

async function load() {
  overview.value = (await useApi<{ data: any }>('/admin/dashboard/overview', { headers: headers() })).data
  top.value = (await useApi<{ data: any[] }>('/admin/dashboard/top-selling', { headers: headers() })).data
  warn.value = (await useApi<{ data: any[] }>('/admin/dashboard/inventory-warning', { headers: headers() })).data
  hot.value = (await useApi<{ data: any[] }>('/admin/dashboard/hot-keywords', { headers: headers() })).data
}

const cards = computed(() => [
  { label: '注册用户', value: overview.value.userCount, color: '#409EFF' },
  { label: '图书 SKU', value: overview.value.skuCount, color: '#67C23A' },
  { label: '今日订单', value: overview.value.orderToday, color: '#E6A23C' },
  { label: 'GMV (¥)', value: overview.value.gmv, color: '#F56C6C' }
])

onMounted(load)
</script>

<style scoped>
.dashboard { max-width: 1300px; margin: 0 auto; }
.card .label { color: var(--el-text-color-secondary); font-size: 13px; }
.card .value { font-size: 28px; font-weight: 700; margin-top: 8px; }
</style>
