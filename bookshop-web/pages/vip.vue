<template>
  <div class="vip-page">
    <el-card>
      <template #header><span>VIP 中心</span></template>
      <p>当前等级: <el-tag :type="userInfo.vipLevel > 0 ? 'warning' : 'info'">{{ vipLabel(userInfo.vipLevel) }}</el-tag>
        积分: <strong>{{ userInfo.points }}</strong></p>

      <el-row :gutter="16">
        <el-col :xs="24" :sm="8" v-for="lvl in [1,2,3]" :key="lvl">
          <el-card class="vip-card">
            <h3>{{ vipLabel(lvl) }}</h3>
            <p>全场 {{ discount(lvl) * 100 }} 折</p>
            <el-button type="primary" @click="upgrade(lvl)">升级</el-button>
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
const userInfo = ref<any>({ vipLevel: 0, points: 0 })

function headers() { return { Authorization: `Bearer ${auth.accessToken}` } }

async function load() {
  const r = await useApi<{ data: any }>('/user/me', { headers: headers() })
  userInfo.value = r.data
}

function vipLabel(l: number) { return ['普通', '银卡', '金卡', '钻石'][l || 0] }
function discount(l: number) { return [1, 0.98, 0.95, 0.90][l || 0] }

async function upgrade(lvl: number) {
  await useApi(`/payments/vip/upgrade?level=${lvl}`, { method: 'POST', headers: headers() })
  ElMessage.success('升级成功')
  load()
}

onMounted(load)
</script>

<style scoped>
.vip-page { max-width: 900px; margin: 0 auto; }
.vip-card { text-align: center; }
.vip-card h3 { margin: 0 0 12px; }
</style>
