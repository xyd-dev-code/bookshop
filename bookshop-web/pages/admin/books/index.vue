<template>
  <div class="admin-books">
    <el-card>
      <template #header>
        <div class="head">
          <span>图书管理</span>
          <el-space>
            <el-input v-model="keyword" placeholder="搜索书名/ISBN" clearable style="width: 220px" @keyup.enter="load" />
            <el-button type="primary" @click="$router.push('/admin/books/new')">新增图书</el-button>
          </el-space>
        </div>
      </template>

      <el-table :data="page.records" stripe>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="title" label="书名" />
        <el-table-column prop="isbn" label="ISBN" width="140" />
        <el-table-column prop="authors" label="作者" />
        <el-table-column prop="publisher" label="出版社" />
        <el-table-column prop="stockTotal" label="库存" width="80" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '上架' : '下架' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button size="small" @click="$router.push(`/admin/books/${row.id}`)">编辑</el-button>
            <el-button size="small" type="danger" plain :disabled="row.status === 0" @click="del(row.id)">下架</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pn"
        v-model:page-size="ps"
        :total="page.total"
        layout="prev, pager, next, jumper, total"
        @current-change="load"
      />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '~/stores/auth'
import { useApi } from '~/composables/useApi'

definePageMeta({ middleware: 'auth' })

const auth = useAuthStore()
const keyword = ref('')
const pn = ref(1); const ps = ref(10)
const page = reactive<any>({ records: [], total: 0 })

function headers() { return { Authorization: `Bearer ${auth.accessToken}` } }

async function load() {
  const r = await useApi<{ data: any }>('/admin/books', {
    query: { pageNum: pn.value, pageSize: ps.value, keyword: keyword.value || undefined },
    headers: headers()
  })
  page.records = r.data.records
  page.total = r.data.total
}

async function del(id: number) {
  await ElMessageBox.confirm(`确认下架图书 #${id}?`, '提示', { type: 'warning' }).catch(() => {})
  try {
    await useApi(`/admin/books/${id}`, { method: 'DELETE', headers: headers() })
    ElMessage.success('已下架')
    load()
  } catch {}
}

onMounted(load)
</script>

<style scoped>
.admin-books { max-width: 1200px; margin: 0 auto; }
.head { display: flex; justify-content: space-between; align-items: center; }
</style>
