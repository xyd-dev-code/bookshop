<template>
  <div class="orders-page">
    <el-card>
      <template #header><span>我的订单</span></template>
      <el-empty v-if="!list.length" description="暂无订单">
        <el-button type="primary" @click="$router.push('/books')">去逛逛</el-button>
      </el-empty>
      <el-table v-else :data="list" stripe>
        <el-table-column prop="orderNo" label="订单号" width="220" />
        <el-table-column label="商品">
          <template #default="{ row }">
            <div v-for="it in row.items.slice(0,3)" :key="it.id" class="it">
              {{ it.bookTitle }} × {{ it.quantity }}
            </div>
            <div v-if="row.items.length > 3" class="more">+{{ row.items.length - 3 }}...</div>
          </template>
        </el-table-column>
        <el-table-column prop="totalAmount" label="金额" width="120">
          <template #default="{ row }">¥{{ Number(row.totalAmount).toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button size="small" @click="$router.push(`/orders/${row.id}`)">详情</el-button>
            <el-button v-if="row.status === 'PENDING'" size="small" type="primary" @click="pay(row)">支付</el-button>
            <el-button v-if="row.status === 'PENDING'" size="small" type="danger" plain @click="cancel(row)">取消</el-button>
          </template>
        </el-table-column>
      </el-table>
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
  const r = await useApi<{ data: any[] }>('/orders', { headers: headers() })
  list.value = r.data
}

async function pay(row: any) {
  await useApi(`/orders/${row.id}/pay`, { method: 'POST', headers: headers() })
  ElMessage.success('支付成功')
  load()
}
async function cancel(row: any) {
  await useApi(`/orders/${row.id}/cancel`, { method: 'POST', headers: headers() })
  ElMessage.success('已取消')
  load()
}

function statusType(s: string) {
  return ({
    PENDING: 'warning', PAID: 'success', SHIPPED: 'primary',
    COMPLETED: 'success', CANCELED: 'info', REFUNDING: 'danger', REFUNDED: 'info'
  } as any)[s] || ''
}
function statusLabel(s: string) {
  return ({
    PENDING: '待支付', PAID: '已支付', SHIPPED: '已发货',
    COMPLETED: '已完成', CANCELED: '已取消', REFUNDING: '退款中', REFUNDED: '已退款'
  } as any)[s] || s
}

onMounted(load)
</script>

<style scoped>
.orders-page { max-width: 1100px; margin: 0 auto; }
.it { font-size: 13px; color: var(--el-text-color-regular); }
.more { color: var(--el-text-color-secondary); font-size: 12px; }
</style>
