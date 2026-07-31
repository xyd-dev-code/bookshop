<template>
  <div class="coupons">
    <el-card>
      <template #header><span>优惠券中心</span></template>
      <el-row :gutter="16">
        <el-col v-for="c in list" :key="c.id" :xs="24" :sm="12" :md="8">
          <el-card class="coupon" :class="c.owned === 1 ? 'owned' : ''">
            <div class="amt">{{ c.type === 'AMOUNT' ? '¥' + c.amount : (Number(c.discount) * 10).toFixed(1) + '折' }}</div>
            <div class="rule">满 ¥{{ c.threshold }} 可用</div>
            <div class="name">{{ c.name }}</div>
            <div class="period">{{ format(c.startAt) }} ~ {{ format(c.endAt) }}</div>
            <el-button v-if="c.owned === 0" type="primary" size="small" @click="claim(c)">领取</el-button>
            <el-tag v-else type="success">已领取</el-tag>
          </el-card>
        </el-col>
      </el-row>
      <el-empty v-if="!list.length" description="暂无券" />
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
  const r = await useApi<{ data: any[] }>('/coupons', { headers: headers() })
  list.value = r.data
}

async function claim(c: any) {
  await useApi(`/coupons/${c.id}/claim`, { method: 'POST', headers: headers() })
  ElMessage.success('已领取')
  load()
}

function format(t: string) { return t ? new Date(t).toLocaleDateString() : '' }

onMounted(load)
</script>

<style scoped>
.coupons { max-width: 1100px; margin: 0 auto; }
.coupon { text-align: center; margin-bottom: 16px; background: linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%); color: #fff; }
.coupon.owned { background: linear-gradient(135deg, #ddd 0%, #bbb 100%); }
.coupon .amt { font-size: 32px; font-weight: 700; }
.coupon .rule { margin-top: 8px; }
.coupon .name { margin-top: 8px; font-weight: 600; }
.coupon .period { font-size: 12px; opacity: 0.9; margin: 8px 0; }
</style>
