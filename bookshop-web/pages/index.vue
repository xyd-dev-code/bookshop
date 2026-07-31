<template>
  <div class="home">
    <section class="hero">
      <h1>线上书城销售系统</h1>
      <p class="lead">{{ tip }}</p>
      <el-space>
        <el-button type="primary" size="large" @click="$router.push('/books')">浏览全部图书</el-button>
        <el-button size="large" @click="loadRecommend">猜你喜欢</el-button>
      </el-space>
    </section>

    <section class="categories">
      <h2>分类</h2>
      <el-row :gutter="16">
        <el-col v-for="c in categories" :key="c.id" :xs="12" :sm="8" :md="6" :lg="4" class="cat-col">
          <el-card shadow="hover" class="cat-card" @click="$router.push(`/books?category=${c.id}`)">
            <div class="cat-name">{{ c.name }}</div>
            <div v-if="c.children?.length" class="cat-sub">
              {{ c.children.slice(0, 3).map(x => x.name).join(' / ') }}
            </div>
          </el-card>
        </el-col>
      </el-row>
    </section>

    <section class="recommend" v-if="recommends.length">
      <h2>猜你喜欢</h2>
      <el-row :gutter="16">
        <el-col v-for="b in recommends" :key="b.id" :xs="12" :sm="8" :md="6" :lg="4" class="rec-col">
          <el-card shadow="hover" @click="$router.push(`/books/${b.id}`)">
            <img v-if="b.cover" :src="b.cover" class="cover" />
            <div v-else class="cover ph">📖</div>
            <div class="title">{{ b.title }}</div>
            <div class="meta">¥{{ bookMinPrice(b) }} · 评分 {{ b.rating }}</div>
          </el-card>
        </el-col>
      </el-row>
    </section>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useApi } from '~/composables/useApi'

const tip = '阶段 3:图书浏览 + 搜索 + 分类(ES 已集成,降级可走 MySQL)'
const categories = ref<any[]>([])
const recommends = ref<any[]>([])

async function loadCategories() {
  const r = await useApi<{ code: number; data: any[] }>('/categories')
  categories.value = r.data
}
async function loadRecommend() {
  const r = await useApi<{ code: number; data: any[] }>('/books/recommend?limit=8')
  recommends.value = r.data
}
function bookMinPrice(b: any) {
  if (!b.skus?.length) return '—'
  return Math.min(...b.skus.map((s: any) => Number(s.price))).toFixed(2)
}

onMounted(async () => {
  await loadCategories()
  await loadRecommend()
})
</script>

<style scoped>
.hero {
  text-align: center;
  padding: 56px 0 32px;
}
.hero h1 {
  font-size: 36px;
  margin: 0;
}
.hero .lead {
  color: var(--el-text-color-secondary);
  margin: 8px 0 24px;
}
h2 {
  margin: 24px 0 16px;
  font-size: 20px;
}
.cat-col, .rec-col {
  margin-bottom: 16px;
}
.cat-card {
  text-align: center;
  cursor: pointer;
}
.cat-name {
  font-weight: 600;
  font-size: 16px;
}
.cat-sub {
  margin-top: 4px;
  font-size: 12px;
  color: var(--el-text-color-secondary);
}
.cover {
  width: 100%;
  height: 180px;
  object-fit: cover;
  border-radius: 4px;
  background: #f6f6f6;
}
.cover.ph {
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 56px;
}
.title {
  margin-top: 8px;
  font-size: 14px;
  line-height: 1.4;
  height: 38px;
  overflow: hidden;
}
.meta {
  margin-top: 4px;
  color: var(--el-color-danger);
  font-size: 13px;
}
</style>
