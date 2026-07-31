<template>
  <div class="booklists">
    <el-card>
      <template #header>
        <div class="head">
          <span>书单</span>
          <el-button type="primary" @click="dialog = true">创建书单</el-button>
        </div>
      </template>
      <el-empty v-if="!list.length" description="暂无公开书单" />
      <el-row :gutter="16">
        <el-col v-for="b in list" :key="b.id" :xs="24" :sm="12" :md="8">
          <el-card class="card">
            <h4>{{ b.title }}</h4>
            <p>{{ b.description }}</p>
            <p class="books">含 {{ b.books ? b.books.split(',').length : 0 }} 本书</p>
            <p class="date">{{ format(b.createdAt) }}</p>
          </el-card>
        </el-col>
      </el-row>
    </el-card>

    <el-dialog v-model="dialog" title="新建书单" width="480px">
      <el-form label-width="80px">
        <el-form-item label="标题"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description" type="textarea" rows="3" /></el-form-item>
        <el-form-item label="图书ID"><el-input v-model="form.bookIds" placeholder="逗号分隔: 1,2,3" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" @click="submit">创建</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '~/stores/auth'
import { useApi } from '~/composables/useApi'

const auth = useAuthStore()
const list = ref<any[]>([])
const dialog = ref(false)
const form = ref({ title: '', description: '', bookIds: '' })

function headers() { return { Authorization: `Bearer ${auth.accessToken}` } }

async function load() {
  const r = await useApi<{ data: any[] }>('/book-lists')
  list.value = r.data
}

async function submit() {
  if (!auth.isLoggedIn) return ElMessage.warning('请登录')
  await useApi('/book-lists', { method: 'POST', headers: headers(), body: form.value })
  ElMessage.success('已创建')
  dialog.value = false
  form.value = { title: '', description: '', bookIds: '' }
  load()
}

function format(t: string) { return t ? new Date(t).toLocaleDateString() : '' }

onMounted(load)
</script>

<style scoped>
.booklists { max-width: 1100px; margin: 0 auto; }
.head { display: flex; justify-content: space-between; align-items: center; }
.card { margin-bottom: 16px; }
.card h4 { margin: 0 0 8px; }
.card .books { font-size: 13px; color: var(--el-color-primary); }
.card .date { font-size: 12px; color: var(--el-text-color-placeholder); }
</style>
