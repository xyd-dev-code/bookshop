<template>
  <div class="admin-new">
    <el-card><el-result icon="info" title="新增图书" sub-title="请直接到 /admin/books/new 即可。" /></el-card>
  </div>
</template>
<script setup lang="ts">
import { onMounted } from 'vue'
const router = useRouter()
definePageMeta({ middleware: 'auth' })
onMounted(() => router.replace('/admin/books'))
</script>
