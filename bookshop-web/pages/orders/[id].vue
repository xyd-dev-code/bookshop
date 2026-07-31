<template>
  <div class="order-detail">
    <el-card v-if="order">
      <template #header>
        <div class="head">
          <span>订单 {{ order.orderNo }}</span>
          <el-tag :type="statusType(order.status)">{{ statusLabel(order.status) }}</el-tag>
        </div>
      </template>

      <div class="block">
        <h4>收货信息</h4>
        <p>{{ order.receiverName }} · {{ order.receiverPhone }}</p>
        <p>{{ order.province }} {{ order.city }} {{ order.district }} {{ order.detail }}</p>
      </div>

      <div class="block">
        <h4>商品</h4>
        <el-table :data="order.items">
          <el-table-column label="图书">
            <template #default="{ row }">
              <div class="cell">
                <img v-if="row.cover" :src="row.cover" class="cover" />
                <div v-else class="cover ph">📖</div>
                <div>
                  <div>{{ row.bookTitle }}</div>
                  <div class="binding">{{ row.skuBinding }}</div>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="单价" width="120"><template #default="{ row }">¥{{ Number(row.price).toFixed(2) }}</template></el-table-column>
          <el-table-column prop="quantity" label="数量" width="80" />
          <el-table-column label="小计" width="120"><template #default="{ row }">¥{{ Number(row.amount).toFixed(2) }}</template></el-table-column>
        </el-table>
      </div>

      <div class="block total">
        <span>总计: <strong>¥{{ Number(order.totalAmount).toFixed(2) }}</strong></span>
        <el-space>
          <el-button v-if="order.status === 'PENDING'" type="primary" @click="pay">模拟支付</el-button>
          <el-button v-if="order.status === 'PENDING'" type="danger" plain @click="cancel">取消订单</el-button>
          <el-button v-if="order.status === 'SHIPPED'" type="success" @click="confirm">确认收货</el-button>
          <el-button v-if="order.status === 'PAID' || order.status === 'SHIPPED'" type="warning" plain @click="askRefund">申请退款</el-button>
          <el-button v-if="order.status === 'SHIPPED' || order.status === 'COMPLETED'" @click="showLogistics">查看物流</el-button>
        </el-space>
      </div>
    </el-card>

    <el-dialog v-model="logiDialog" title="物流信息" width="420px">
      <p>承运: <strong>{{ logistics?.carrier }}</strong></p>
      <p>单号: <strong>{{ logistics?.trackingNo }}</strong></p>
      <p>发货时间: <strong>{{ logistics?.shippedAt || '-' }}</strong></p>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRoute } from 'vue-router'
import { useAuthStore } from '~/stores/auth'
import { useApi } from '~/composables/useApi'

const route = useRoute()
const auth = useAuthStore()
const order = ref<any>(null)
const logiDialog = ref(false)
const logistics = ref<any>(null)

function headers() { return { Authorization: `Bearer ${auth.accessToken}` } }

async function load() {
  const r = await useApi<{ data: any }>(`/orders/${route.params.id}`, { headers: headers() })
  order.value = r.data
}

async function pay() {
  await useApi(`/orders/${order.value.id}/pay`, { method: 'POST', headers: headers() })
  ElMessage.success('支付成功'); load()
}
async function cancel() {
  await useApi(`/orders/${order.value.id}/cancel`, { method: 'POST', headers: headers() })
  ElMessage.success('已取消'); load()
}
async function confirm() {
  await useApi(`/orders/${order.value.id}/confirm`, { method: 'POST', headers: headers() })
  ElMessage.success('已确认收货'); load()
}
async function askRefund() {
  const { value } = await ElMessageBox.prompt('请输入退款原因', '申请退款', {
    confirmButtonText: '提交', cancelButtonText: '取消'
  }).catch(() => ({ value: null }))
  if (!value) return
  await useApi(`/orders/${order.value.id}/refund?reason=${encodeURIComponent(value)}`, { method: 'POST', headers: headers() })
  ElMessage.success('退款申请已提交'); load()
}
async function showLogistics() {
  const r = await useApi<{ data: any }>(`/orders/${order.value.id}/logistics`, { headers: headers() })
  logistics.value = r.data
  logiDialog.value = true
}

function statusType(s: string) {
  return ({ PENDING: 'warning', PAID: 'success', SHIPPED: 'primary', COMPLETED: 'success', CANCELED: 'info' } as any)[s] || ''
}
function statusLabel(s: string) {
  return ({ PENDING: '待支付', PAID: '已支付', SHIPPED: '已发货', COMPLETED: '已完成', CANCELED: '已取消' } as any)[s] || s
}

onMounted(load)
</script>

<style scoped>
.order-detail { max-width: 1000px; margin: 0 auto; }
.head { display: flex; justify-content: space-between; align-items: center; }
.block { margin-top: 16px; }
.cell { display: flex; gap: 12px; align-items: center; }
.cover { width: 48px; height: 64px; object-fit: cover; border-radius: 4px; }
.cover.ph { background: #f6f6f6; display: flex; align-items: center; justify-content: center; font-size: 24px; }
.binding { color: var(--el-text-color-secondary); font-size: 12px; }
.total {
  display: flex; justify-content: space-between; align-items: center;
  margin-top: 24px; padding-top: 16px; border-top: 1px solid var(--el-border-color-lighter);
}
.total strong { color: var(--el-color-danger); font-size: 20px; }
</style>
