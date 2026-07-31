<template>
  <div class="book-list">
    <el-row :gutter="24">
      <el-col :xs="24" :sm="6" :md="5">
        <el-card shadow="never" class="filter">
          <h3>筛选</h3>
          <el-form>
            <el-form-item label="关键词">
              <el-input v-model="query.q" placeholder="书名 / 作者 / 出版社" clearable @keyup.enter="onSearch" />
            </el-form-item>
            <el-form-item label="分类">
              <el-cascader :options="catTree" :props="{ value: 'id', label: 'name', children: 'children', checkStrictly: true, expandTrigger: 'hover' }" clearable v-model="catIds" @change="onCatChange" />
            </el-form-item>
            <el-form-item label="价格区间">
              <el-input-number v-model="query.priceMin" :min="0" placeholder="最低" controls-position="right" />
              <span style="margin: 0 8px">-</span>
              <el-input-number v-model="query.priceMax" :min="0" placeholder="最高" controls-position="right" />
            </el-form-item>
            <el-form-item label="评分 ≥">
              <el-rate v-model="query.ratingMin" :max="5" allow-half />
            </el-form-item>
            <el-button type="primary" @click="onSearch" style="width: 100%">搜索</el-button>
            <el-button @click="onReset" style="width: 100%; margin-top: 8px">重置</el-button>
          </el-form>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="18" :md="19">
        <el-card shadow="never">
          <div v-if="loading" class="loading"><el-icon class="is-loading"><Loading /></el-icon> 搜索中...</div>
          <el-empty v-else-if="!records.length" description="没有匹配的图书" />
          <el-row v-else :gutter="16">
            <el-col v-for="b in records" :key="b.id" :xs="12" :sm="8" :md="6" :lg="6" class="b-col">
              <el-card shadow="hover" class="book" @click="$router.push(`/books/${b.id}`)">
                <div class="cover">
                  <img v-if="b.cover" :src="b.cover" />
                  <div v-else class="ph">📖</div>
                </div>
                <div class="title" v-html="b.title || b.title" />
                <div class="authors" v-html="b.authors || ''" />
                <div class="meta">
                  <span class="price">¥{{ formatPrice(b) }}</span>
                  <span class="rating">★ {{ b.rating ?? '—' }}</span>
                </div>
              </el-card>
            </el-col>
          </el-row>

          <el-pagination
            class="pager"
            v-model:current-page="query.pageNum"
            v-model:page-size="query.pageSize"
            :total="total"
            layout="prev, pager, next, jumper, total"
            @current-change="onSearch"
            @size-change="onSearch"
          />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { useApi } from '~/composables/useApi'

const route = useRoute()
const loading = ref(false)
const records = ref<any[]>([])
const total = ref(0)

const query = reactive<any>({
  q: '',
  categoryId: undefined as number | undefined,
  priceMin: undefined as number | undefined,
  priceMax: undefined as number | undefined,
  ratingMin: undefined as number | undefined,
  pageNum: 1,
  pageSize: 12
})

const catTree = ref<any[]>([])
const catIds = ref<number[]>([])

async function loadCats() {
  const r = await useApi<{ data: any[] }>('/categories')
  catTree.value = r.data
}

function formatPrice(b: any) {
  return (b.minPrice ?? b.maxPrice ?? 0).toFixed(2)
}

async function onSearch() {
  loading.value = true
  try {
    const r = await useApi<{ data: any }>('/books/search', {
      query: {
        q: query.q || undefined,
        categoryId: query.categoryId,
        priceMin: query.priceMin,
        priceMax: query.priceMax,
        ratingMin: query.ratingMin,
        pageNum: query.pageNum,
        pageSize: query.pageSize
      }
    })
    records.value = r.data.records || []
    total.value = r.data.total || 0
  } finally {
    loading.value = false
  }
}

function onCatChange(values: any[]) {
  query.categoryId = values?.length ? Number(values[values.length - 1]) : undefined
  query.pageNum = 1
  onSearch()
}

function onReset() {
  Object.assign(query, { q: '', categoryId: undefined, priceMin: undefined, priceMax: undefined, ratingMin: undefined, pageNum: 1, pageSize: 12 })
  catIds.value = []
  onSearch()
}

onMounted(async () => {
  await loadCats()
  if (route.query.category) {
    catIds.value = [Number(route.query.category)]
    query.categoryId = Number(route.query.category)
  }
  if (route.query.q) query.q = String(route.query.q)
  await onSearch()
})
</script>

<style scoped>
.filter h3 { margin-top: 0; }
.loading { padding: 32px; text-align: center; }
.b-col { margin-bottom: 16px; }
.book { cursor: pointer; }
.book .cover {
  width: 100%;
  height: 200px;
  background: #f6f6f6;
  border-radius: 4px;
  overflow: hidden;
  display: flex; align-items: center; justify-content: center;
}
.book .cover img { width: 100%; height: 100%; object-fit: cover; }
.book .cover .ph { font-size: 56px; }
.book .title { margin-top: 8px; font-size: 14px; line-height: 1.4; height: 38px; overflow: hidden; }
.book .authors { color: var(--el-text-color-secondary); font-size: 12px; margin-top: 4px; height: 18px; overflow: hidden; }
.book .meta { display: flex; justify-content: space-between; margin-top: 8px; }
.book .price { color: var(--el-color-danger); font-weight: 600; }
.book .rating { color: #e8a23a; }
.pager { margin-top: 16px; justify-content: center; }
</style>
