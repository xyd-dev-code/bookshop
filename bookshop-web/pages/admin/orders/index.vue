<template>
  <div class="admin-orders">
    <el-card>
      <template #header>
        <div class="head">
          <span>订单管理</span>
          <div class="filter">
            <el-input v-model="orderNo" placeholder="订单号" clearable style="width: 200px" />
            <el-select v-model="status" placeholder="状态" clearable style="width: 160px">
              <el-option v-for="s in statuses" :key="s" :value="s" :label="statusLabel(s)" />
            </el-select>
            <el-button type="primary" @click="load">查询</el-button>
          </div>
        </div>
      </template>

      <el-table :data="list" stripe>
        <el-table-column prop="orderNo" label="订单号" width="220" />
        <el-table-column prop="userId" label="用户ID" width="80" />
        <el-table-column label="金额" width="120">
          <template #default="{ row }">¥{{ Number(row.totalAmount).toFixed(2) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="收货人" width="180">
          <template #default="{ row }">{{ row.receiverName }} · {{ row.receiverPhone }}</template>
        </el-table-column>
        <el-table-column label="下单时间" width="170">
          <template #default="{ row }">{{ format(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="280">
          <template #default="{ row }">
            <el-button size="small" @click="openShip(row)" v-if="row.status === 'PAID'">发货</el-button>
            <el-button size="small" type="success" @click="complete(row)" v-if="row.status === 'SHIPPED'">完成</el-button>
            <el-button size="small" type="primary" plain @click="approveRefund(row)" v-if="row.status === 'REFUNDING'">退款通过</el-button>
            <el-button size="small" type="danger" @click="cancel(row)" v-if="row.status === 'PENDING'">取消</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="shipDialog" title="发货" width="420px">
      <el-form label-width="80px">
        <el-form-item label="物流公司"><el-input v-model="form.carrier" /></el-form-item>
        <el-form-item label="物流单号"><el-input v-model="form.trackingNo" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="shipDialog = false">取消</el-button>
        <el-button type="primary" @click="submitShip">确认发货</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '~/stores/auth'
import { useApi } from '~/composables/useApi'

const auth = useAuthStore()
const list = ref<any[]>([])
const orderNo = ref('')
const status = ref('')
const statuses = ['PENDING', 'PAID', 'SHIPPED', 'COMPLETED', 'CANCELED', 'REFUNDING', 'REFUNDED']
const shipDialog = ref(false)
const form = ref({ id: 0, carrier: '顺丰', trackingNo: '' })

function headers() { return { Authorization: `Bearer ${auth.accessToken}` } }

async function load() {
  const qs = new URLSearchParams()
  if (status.value) qs.set('status', status.value)
  if (orderNo.value) qs.set('orderNo', orderNo.value)
  const r = await useApi<{ data: any[] }>(`/admin/orders?${qs.toString()}`, { headers: headers() })
  list.value = r.data
}

function openShip(row: any) {
  form.value = { id: row.id, carrier: '顺丰', trackingNo: '' }
  shipDialog.value = true
}

async function submitShip() {
  await useApi(`/admin/orders/${form.value.id}/ship?carrier=${encodeURIComponent(form.value.carrier)}&trackingNo=${form.value.trackingNo}`, { method: 'POST', headers: headers() })
  ElMessage.success('已发货')
  shipDialog.value = false
  load()
}

async function complete(row: any) {
  await useApi(`/admin/orders/${row.id}/complete`, { method: 'POST', headers: headers() })
  ElMessage.success('已设为完成')
  load()
}

async function approveRefund(row: any) {
  await ElMessageBox.confirm('确认批准退款? 将回退库存和销量', '提示', { type: 'warning' }).catch(() => null)
  if (!row) return
  await useApi(`/admin/orders/${row.id}/refund/approve`, { method: 'POST', headers: headers() })
  ElMessage.success('已退款')
  load()
}

async function cancel(row: any) {
  await useApi(`/admin/orders/${row.id}/cancel`, { method: 'POST', headers: headers() })
  ElMessage.success('已取消')
  load()
}

function statusType(s: string) {
  return ({ PENDING: 'warning', PAID: 'success', SHIPPED: 'primary', COMPLETED: 'success', CANCELED: 'info', REFUNDING: 'danger', REFUNDED: 'info' } as any)[s] || ''
}
function statusLabel(s: string) {
  return ({ PENDING: '待支付', PAID: '已支付', SHIPPED: '已发货', COMPLETED: '已完成', CANCELED: '已取消', REFUNDING: '退款中', REFUNDED: '已退款' } as any)[s] || s
}
function format(t: string) { return t ? new Date(t).toLocaleString() : '' }

onMounted(load)
</script>

<style scoped>
.admin-orders { max-width: 1300px; margin: 0 auto; }
.head { display: flex; justify-content: space-between; align-items: center; }
.filter { display: flex; gap: 8px; }
</style>
