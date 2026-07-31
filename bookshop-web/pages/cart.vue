<template>
  <el-container class="page cart-page">
    <el-card>
      <template #header>
        <div class="head">
          <span>购物车</span>
          <el-button @click="$router.push('/books')">继续购物</el-button>
        </div>
      </template>

      <el-empty v-if="!items.length" description="购物车空空如也">
        <el-button type="primary" @click="$router.push('/books')">去逛逛</el-button>
      </el-empty>

      <template v-else>
        <el-table :data="items" @selection-change="onSelChange">
          <el-table-column type="selection" width="55" :selectable="row => row.stockNum > 0" />
          <el-table-column label="图书">
            <template #default="{ row }">
              <div class="book-cell">
                <img v-if="row.cover" :src="row.cover" class="cover" />
                <div v-else class="cover ph">📖</div>
                <div>
                  <div class="title">{{ row.title }}</div>
                  <div class="binding">{{ row.binding }}</div>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="单价" width="100">
            <template #default="{ row }">¥{{ Number(row.price).toFixed(2) }}</template>
          </el-table-column>
          <el-table-column label="数量" width="200">
            <template #default="{ row }">
              <el-input-number :model-value="row.qty" :min="1" :max="row.stockNum || 99" @change="v => onQtyChange(row, v)" />
            </template>
          </el-table-column>
          <el-table-column label="小计" width="120">
            <template #default="{ row }">¥{{ (row.price * row.qty).toFixed(2) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="100">
            <template #default="{ row }">
              <el-button size="small" type="danger" plain @click="remove(row.skuId)">移除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <div class="footer">
          <div>已选 <strong>{{ checkedCount }}</strong> 件,合计: <strong class="total">¥{{ total.toFixed(2) }}</strong></div>
          <el-button type="primary" :disabled="!checkedCount" @click="$router.push('/checkout')">去结算</el-button>
        </div>
      </template>
    </el-card>
  </el-container>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '~/stores/auth'
import { useApi } from '~/composables/useApi'

const auth = useAuthStore()
const items = ref<any[]>([])
const checkedSkuIds = ref<number[]>([])

function headers() { return { Authorization: `Bearer ${auth.accessToken}` } }

async function load() {
  const r = await useApi<{ data: any[] }>('/cart', { headers: headers() })
  items.value = r.data
  // 默认全选
  checkedSkuIds.value = items.value.filter(i => i.stockNum > 0).map(i => i.skuId)
}

const checkedItems = computed(() => items.value.filter(i => checkedSkuIds.value.includes(i.skuId)))
const checkedCount = computed(() => checkedItems.value.reduce((s, i) => s + i.qty, 0))
const total = computed(() => checkedItems.value.reduce((s, i) => s + i.qty * i.price, 0))

async function onQtyChange(row: any, v: number) {
  await useApi(`/cart/${row.skuId}`, { method: 'PATCH', body: { qty: v }, headers: headers() })
  row.qty = v
}

async function remove(skuId: number) {
  await useApi(`/cart/${skuId}`, { method: 'DELETE', headers: headers() })
  ElMessage.success('已移除')
  load()
}

function onSelChange(sel: any[]) {
  checkedSkuIds.value = sel.map(s => s.skuId)
}

onMounted(load)
</script>

<style scoped>
.cart-page .head { display: flex; justify-content: space-between; align-items: center; }
.book-cell { display: flex; gap: 12px; align-items: center; }
.book-cell .cover { width: 60px; height: 80px; object-fit: cover; border-radius: 4px; }
.book-cell .cover.ph { background: #f6f6f6; display: flex; align-items: center; justify-content: center; font-size: 28px; }
.book-cell .title { font-size: 14px; }
.book-cell .binding { font-size: 12px; color: var(--el-text-color-secondary); margin-top: 4px; }
.footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid var(--el-border-color-lighter);
}
.footer .total {
  color: var(--el-color-danger);
  font-size: 20px;
}
</style>
