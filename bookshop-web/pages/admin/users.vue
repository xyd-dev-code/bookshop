<template>
  <div class="user-admin">
    <el-card>
      <template #header>
        <div class="head">
          <span>用户管理</span>
          <el-input v-model="keyword" placeholder="邮箱" clearable style="width: 240px" @change="load" />
        </div>
      </template>

      <el-table :data="list" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="email" label="邮箱" />
        <el-table-column prop="nickname" label="昵称" />
        <el-table-column prop="role" label="角色" width="120" />
        <el-table-column prop="vipLevel" label="VIP" width="80" />
        <el-table-column prop="points" label="积分" width="80" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '正常' : '禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button size="small" @click="toggle(row)">{{ row.status === 1 ? '禁用' : '启用' }}</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pageNo"
        v-model:page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next, jumper"
        @current-change="load"
        style="margin-top: 16px; text-align: right" />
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
const total = ref(0)
const pageNo = ref(1)
const pageSize = ref(10)
const keyword = ref('')

function headers() { return { Authorization: `Bearer ${auth.accessToken}` } }

async function load() {
  const r = await useApi<{ data: any[]; total: number }>(`/admin/users?pageNo=${pageNo.value}&pageSize=${pageSize.value}&keyword=${keyword.value}`, { headers: headers() })
  list.value = r.data.list
  total.value = r.data.total
}

async function toggle(row: any) {
  await useApi(`/admin/users/${row.id}/toggle`, { method: 'POST', headers: headers() })
  ElMessage.success('操作成功')
  load()
}

onMounted(load)
</script>

<style scoped>
.user-admin { max-width: 1100px; margin: 0 auto; }
.head { display: flex; justify-content: space-between; align-items: center; }
</style>
