<template>
  <div class="admin-edit">
    <el-card>
      <template #header>
        <span>{{ isNew ? '新增图书' : '编辑图书 #' + bookId }}</span>
      </template>
      <el-form :model="form" label-width="100px" v-loading="loading">
        <el-form-item label="书名"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="ISBN"><el-input v-model="form.isbn" /></el-form-item>
        <el-form-item label="作者"><el-input v-model="form.authors" /></el-form-item>
        <el-form-item label="出版社"><el-input v-model="form.publisher" /></el-form-item>
        <el-form-item label="出版日期"><el-date-picker v-model="form.pubDate" type="date" value-format="YYYY-MM-DD" /></el-form-item>
        <el-form-item label="分类">
          <el-cascader :options="catTree" :props="{ value: 'id', label: 'name', children: 'children', checkStrictly: true, expandTrigger: 'hover' }" v-model="catIds" @change="onCatChange" />
        </el-form-item>
        <el-form-item label="封面 URL"><el-input v-model="form.cover" /></el-form-item>
        <el-form-item label="简介"><el-input v-model="form.description" type="textarea" :rows="3" /></el-form-item>
        <el-form-item label="目录预览"><el-input v-model="form.catalog" type="textarea" :rows="4" /></el-form-item>
        <el-form-item label="评分"><el-input-number v-model="form.rating" :min="0" :max="5" :step="0.1" :precision="1" /></el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">上架</el-radio>
            <el-radio :value="0">下架</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-divider>SKU</el-divider>

        <el-table :data="form.skus">
          <el-table-column label="装帧">
            <template #default="{ row }">
              <el-input v-model="row.binding" placeholder="平装 / 精装 / 电子书" />
            </template>
          </el-table-column>
          <el-table-column label="售价">
            <template #default="{ row }"><el-input-number v-model="row.price" :min="0" :precision="2" /></template>
          </el-table-column>
          <el-table-column label="定价">
            <template #default="{ row }"><el-input-number v-model="row.originalPrice" :min="0" :precision="2" /></template>
          </el-table-column>
          <el-table-column label="库存">
            <template #default="{ row }"><el-input-number v-model="row.stockNum" :min="0" /></template>
          </el-table-column>
          <el-table-column label="操作" width="120">
            <template #default="{ $index }">
              <el-button size="small" type="danger" plain @click="form.skus.splice($index, 1)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-button @click="form.skus.push({ binding: '平装', price: 0, originalPrice: 0, stockNum: 0 })">+ 新增 SKU</el-button>

        <el-divider />

        <el-button type="primary" :loading="saving" @click="onSave">保存</el-button>
        <el-button @click="$router.push('/admin/books')">返回</el-button>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '~/stores/auth'
import { useApi } from '~/composables/useApi'

definePageMeta({ middleware: 'auth' })

const route = useRoute()
const auth = useAuthStore()
const isNew = computed(() => !route.params.id)
const bookId = computed(() => Number(route.params.id))
const loading = ref(false)
const saving = ref(false)
const catTree = ref<any[]>([])
const catIds = ref<number[]>([])

const form = reactive<any>({
  title: '', isbn: '', authors: '', publisher: '',
  pubDate: '', categoryId: undefined as number | undefined,
  cover: '', description: '', catalog: '',
  rating: 5.0, status: 1,
  skus: [] as any[]
})

function headers() { return { Authorization: `Bearer ${auth.accessToken}` } }

async function loadCats() {
  const r = await useApi<{ data: any[] }>('/admin/books/categories/tree', { headers: headers() })
  catTree.value = r.data
}

async function load() {
  if (isNew.value) return
  loading.value = true
  try {
    const r = await useApi<{ data: any }>(`/admin/books/${bookId.value}`, { headers: headers() })
    Object.assign(form, r.data)
    if (r.data.categoryId) catIds.value = [r.data.categoryId]
    if (!form.skus) form.skus = []
  } finally {
    loading.value = false
  }
}

function onCatChange(values: any[]) {
  form.categoryId = values?.length ? Number(values[values.length - 1]) : undefined
}

async function onSave() {
  if (!form.title) return ElMessage.error('请填书名')
  if (!form.skus?.length) return ElMessage.error('请至少添加一个 SKU')
  saving.value = true
  try {
    const method = isNew.value ? 'POST' : 'PATCH'
    const url = isNew.value ? '/admin/books' : `/admin/books/${bookId.value}`
    await useApi(url, { method, body: form, headers: headers() })
    ElMessage.success('已保存')
    router.push('/admin/books')
  } finally {
    saving.value = false
  }
}

const router = useRouter()

onMounted(async () => {
  await loadCats()
  await load()
})
</script>

<style scoped>
.admin-edit { max-width: 1000px; margin: 0 auto; }
</style>
