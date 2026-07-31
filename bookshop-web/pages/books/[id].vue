<template>
  <div class="detail">
    <el-card v-if="book" shadow="never">
      <el-row :gutter="24">
        <el-col :xs="24" :sm="8">
          <img v-if="book.cover" :src="book.cover" class="cover" />
          <div v-else class="cover ph">📖</div>
        </el-col>
        <el-col :xs="24" :sm="16">
          <h1 class="title">{{ book.title }}</h1>
          <p class="meta">{{ book.authors }} · {{ book.publisher }} · {{ book.pubDate }}</p>
          <el-rate v-model="rating" disabled show-score :max="5" />
          <p class="isbn">ISBN: {{ book.isbn }}</p>
          <p class="desc">{{ book.description }}</p>

          <el-divider />

          <h4>选择版本(SKU)</h4>
          <el-radio-group v-model="skuId" class="sku-group">
            <el-radio-button v-for="s in book.skus" :key="s.id" :value="s.id" :disabled="s.stockNum <= 0">
              {{ s.binding }} ¥{{ s.price }} (库存 {{ s.stockNum }})
            </el-radio-button>
          </el-radio-group>

          <div class="actions">
            <el-input-number v-model="qty" :min="1" :max="99" />
            <el-button type="primary" @click="addToCart" :disabled="!skuId">加入购物车</el-button>
            <el-button type="danger" @click="buyNow" :disabled="!skuId">立即购买</el-button>
          </div>
        </el-col>
      </el-row>

      <el-divider />

      <h4>目录预览</h4>
      <pre class="catalog">{{ book.catalog || '暂无目录' }}</pre>

      <el-divider />

      <h4>书评 ({{ reviews.length }})</h4>
      <div v-if="auth.isLoggedIn" class="review-form">
        <el-rate v-model="reviewRating" :max="5" />
        <el-input v-model="reviewContent" type="textarea" rows="3" placeholder="写下你的看法" />
        <el-button type="primary" @click="submitReview">发表书评</el-button>
      </div>
      <el-empty v-else description="登录后参与评论" />
      <div v-for="r in reviews" :key="r.id" class="review">
        <div class="meta"><strong>{{ r.nickname || '匿名' }}</strong> <el-rate :model-value="r.rating" disabled /> <span class="date">{{ format(r.createdAt) }}</span></div>
        <p>{{ r.content }}</p>
      </div>
    </el-card>
    <el-empty v-else description="未找到该图书" />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useApi } from '~/composables/useApi'
import { useAuthStore } from '~/stores/auth'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const book = ref<any>(null)
const skuId = ref<number | null>(null)
const qty = ref(1)
const rating = ref(5)
const reviews = ref<any[]>([])
const reviewRating = ref(5)
const reviewContent = ref('')

async function load() {
  const r = await useApi<{ data: any }>(`/books/${route.params.id}`)
  book.value = r.data
  rating.value = Number(r.data.rating || 5)
  if (book.value.skus?.length) skuId.value = book.value.skus[0].id
  loadReviews()
}

async function loadReviews() {
  const r = await useApi<{ data: any[] }>(`/reviews/book/${route.params.id}`)
  reviews.value = r.data
}

async function submitReview() {
  if (!reviewContent.value) return ElMessage.warning('请写点内容')
  await useApi('/reviews', { method: 'POST', headers: headers(), body: { bookId: Number(route.params.id), rating: reviewRating.value, content: reviewContent.value } })
  ElMessage.success('已发布')
  reviewContent.value = ''
  loadReviews()
}

function format(t: string) { return t ? new Date(t).toLocaleString() : '' }

function headers() { return { Authorization: `Bearer ${auth.accessToken}` } }

async function addToCart() {
  if (!auth.isLoggedIn) {
    ElMessage.warning('请先登录')
    return router.push('/login')
  }
  try {
    await useApi('/cart', { method: 'POST', headers: headers(), body: { skuId: skuId.value, qty: qty.value } })
    ElMessage.success('已加入购物车')
  } catch (e: any) {
    ElMessage.error(e?.data?.message || '加入购物车失败')
  }
}

async function buyNow() {
  if (!auth.isLoggedIn) {
    ElMessage.warning('请先登录')
    return router.push('/login')
  }
  try {
    await useApi('/cart', { method: 'POST', headers: headers(), body: { skuId: skuId.value, qty: qty.value } })
    router.push('/checkout')
  } catch (e: any) {
    ElMessage.error(e?.data?.message || '请重试')
  }
}

onMounted(load)
</script>

<style scoped>
.detail { max-width: 1080px; margin: 0 auto; }
.cover {
  width: 100%;
  max-width: 320px;
  aspect-ratio: 3/4;
  object-fit: cover;
  border-radius: 8px;
  background: #f6f6f6;
  display: flex; align-items: center; justify-content: center;
}
.cover.ph { font-size: 96px; }
.title { margin: 0 0 8px; font-size: 24px; }
.meta { color: var(--el-text-color-secondary); margin: 0 0 12px; }
.isbn { color: var(--el-text-color-placeholder); font-size: 12px; }
.desc { color: var(--el-text-color-regular); line-height: 1.6; }
.sku-group { display: flex; flex-wrap: wrap; }
.actions { margin-top: 16px; display: flex; gap: 12px; align-items: center; }
.catalog {
  background: var(--el-bg-color-page);
  padding: 16px;
  border-radius: 4px;
  white-space: pre-wrap;
  font-family: inherit;
  font-size: 14px;
  color: var(--el-text-color-regular);
}
.review-form { display: flex; flex-direction: column; gap: 8px; max-width: 600px; margin-bottom: 16px; }
.review { padding: 12px 0; border-bottom: 1px solid var(--el-border-color-lighter); }
.review .meta { display: flex; align-items: center; gap: 12px; }
.review .meta .date { font-size: 12px; color: var(--el-text-color-placeholder); }
</style>
