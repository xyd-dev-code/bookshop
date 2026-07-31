<template>
  <div class="checkout-page">
    <el-row :gutter="24">
      <el-col :xs="24" :md="14">
        <el-card>
          <template #header><span>收货地址</span></template>
          <el-empty v-if="!addresses.length" description="还没有地址">
            <el-button type="primary" @click="$router.push('/user/addresses')">去添加</el-button>
          </el-empty>
          <el-radio-group v-else v-model="addressId" class="addr-list">
            <el-radio v-for="a in addresses" :key="a.id" :value="a.id" class="addr-card">
              <div class="card-row1">{{ a.receiverName }} · {{ a.receiverPhone }}</div>
              <div class="card-row2">{{ a.province }} {{ a.city }} {{ a.district }} {{ a.detail }}</div>
            </el-radio>
          </el-radio-group>
        </el-card>
      </el-col>

      <el-col :xs="24" :md="10">
        <el-card>
          <template #header><span>订单确认</span></template>
          <div v-for="it in items" :key="it.skuId" class="item">
            <span class="title">{{ it.title }} ({{ it.binding }}) × {{ it.qty }}</span>
            <span class="price">¥{{ (it.price * it.qty).toFixed(2) }}</span>
          </div>
          <el-divider />
          <div class="item"><span>运费</span><span>¥0.00</span></div>
          <div class="item"><span>优惠券</span>
            <el-select v-model="couponCode" placeholder="不使用" clearable style="width: 180px">
              <el-option v-for="c in myCoupons" :key="c.id" :value="String(c.id)" :label="`${c.couponName || ''} ${c.status === 0 ? '可用' : '已用'}`" />
            </el-select>
          </div>
          <div class="item total"><span>应付</span><span>¥{{ total.toFixed(2) }}</span></div>

          <el-button type="primary" :loading="placing" :disabled="!addressId || items.length === 0" class="submit" @click="onPlace">
            提交订单
          </el-button>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '~/stores/auth'
import { useApi } from '~/composables/useApi'

const auth = useAuthStore()
const addressId = ref<number | null>(null)
const addresses = ref<any[]>([])
const items = ref<any[]>([])
const myCoupons = ref<any[]>([])
const couponCode = ref('')

function headers() { return { Authorization: `Bearer ${auth.accessToken}` } }

async function load() {
  const cart = await useApi<{ data: any[] }>('/cart', { headers: headers() })
  items.value = (cart.data || []).filter(i => i.stockNum > 0)
  const addr = await useApi<{ data: any[] }>('/user/addresses', { headers: headers() })
  addresses.value = addr.data
  const def = addresses.value.find((a: any) => a.isDefault === 1)
  addressId.value = def ? def.id : (addresses.value[0]?.id ?? null)
  const cs = await useApi<{ data: any[] }>('/coupons/mine?status=0', { headers: headers() })
  myCoupons.value = cs.data
}

const total = computed(() => items.value.reduce((s, i) => s + i.qty * i.price, 0))
const placing = ref(false)

async function onPlace() {
  placing.value = true
  try {
    const r = await useApi<{ data: any }>('/orders', {
      method: 'POST', headers: headers(),
      body: { addressId: addressId.value, checkedOnly: false, couponCode: couponCode.value || undefined }
    })
    ElMessage.success('订单已创建')
    // 立即模拟支付
    await useApi(`/payments/quick?orderId=${r.data.id}&method=ALIPAY`, { method: 'POST', headers: headers() })
    ElMessage.success('支付成功')
    useRouter().push(`/orders/${r.data.id}`)
  } catch (e: any) {
    ElMessage.error(e?.data?.message || '下单失败')
  } finally {
    placing.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.checkout-page { max-width: 1100px; margin: 0 auto; }
.addr-list { display: flex; flex-direction: column; gap: 12px; }
.addr-card { width: 100%; padding: 12px; border: 1px solid var(--el-border-color-lighter); border-radius: 8px; }
.card-row1 { font-weight: 600; }
.card-row2 { margin-top: 4px; color: var(--el-text-color-secondary); font-size: 13px; }
.item { display: flex; justify-content: space-between; margin-bottom: 8px; }
.title { color: var(--el-text-color-regular); font-size: 13px; }
.price { color: var(--el-color-danger); }
.item.total { font-size: 18px; font-weight: 700; }
.submit { width: 100%; margin-top: 16px; }
</style>
