<template>
  <div class="qa">
    <el-card>
      <template #header>
        <div class="head">
          <span>问答</span>
          <el-input v-model="keyword" placeholder="搜索关键词" style="width: 200px" @change="load" clearable />
        </div>
      </template>
      <el-button type="primary" @click="dialog = true">我要提问</el-button>
      <el-divider />
      <el-empty v-if="!list.length" description="暂无问答" />
      <div v-for="q in list" :key="q.id" class="qa-row">
        <h4>{{ q.title }}</h4>
        <p class="q">{{ q.content }}</p>
        <p v-if="q.answer" class="a"><strong>官方回答:</strong> {{ q.answer }}</p>
        <p v-else class="a pending">待解答</p>
      </div>
    </el-card>

    <el-dialog v-model="dialog" title="提问" width="480px">
      <el-form label-width="60px">
        <el-form-item label="标题"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="内容"><el-input v-model="form.content" type="textarea" rows="4" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" @click="submit">提交</el-button>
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
const keyword = ref('')
const dialog = ref(false)
const form = ref({ title: '', content: '' })

function headers() { return { Authorization: `Bearer ${auth.accessToken}` } }

async function load() {
  const qs = keyword.value ? `?keyword=${keyword.value}` : ''
  const r = await useApi<{ data: any[] }>(`/qa${qs}`)
  list.value = r.data
}

async function submit() {
  if (!auth.isLoggedIn) return ElMessage.warning('请登录')
  await useApi('/qa', { method: 'POST', headers: headers(), body: form.value })
  ElMessage.success('已提交')
  dialog.value = false
  form.value = { title: '', content: '' }
  load()
}

onMounted(load)
</script>

<style scoped>
.qa { max-width: 900px; margin: 0 auto; }
.head { display: flex; justify-content: space-between; align-items: center; }
.qa-row { padding: 12px 0; border-bottom: 1px solid var(--el-border-color-lighter); }
.qa-row h4 { margin: 0 0 6px; }
.qa-row .q { color: var(--el-text-color-regular); }
.qa-row .a { margin-top: 8px; color: var(--el-color-success); }
.qa-row .a.pending { color: var(--el-text-color-placeholder); }
</style>
