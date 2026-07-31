<template>
  <div class="cat-admin">
    <el-card>
      <template #header>
        <div class="head">
          <span>分类管理</span>
          <el-button type="primary" @click="openEdit()">新增分类</el-button>
        </div>
      </template>
      <el-table :data="tree" row-key="id" :tree-props="{ children: 'children' }">
        <el-table-column prop="name" label="名称" />
        <el-table-column prop="sort" label="排序" width="100" />
        <el-table-column prop="icon" label="图标" width="100" />
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button size="small" @click="openEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialog" :title="form.id ? '编辑分类' : '新增分类'" width="420px">
      <el-form label-width="80px">
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="父ID"><el-input-number v-model="form.parentId" :min="0" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
        <el-form-item label="图标"><el-input v-model="form.icon" placeholder="emoji 或 URL" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '~/stores/auth'
import { useApi } from '~/composables/useApi'

const auth = useAuthStore()
const tree = ref<any[]>([])
const dialog = ref(false)
const form = ref({ id: 0, name: '', parentId: 0, sort: 0, icon: '' })

function headers() { return { Authorization: `Bearer ${auth.accessToken}` } }

async function load() {
  const r = await useApi<{ data: any[] }>('/admin/categories', { headers: headers() })
  tree.value = r.data
}

function openEdit(row?: any) {
  form.value = row ? { id: row.id, name: row.name, parentId: row.parentId || 0, sort: row.sort || 0, icon: row.icon || '' } : { id: 0, name: '', parentId: 0, sort: 0, icon: '' }
  dialog.value = true
}

async function submit() {
  if (form.value.id) {
    await useApi(`/admin/categories/${form.value.id}`, { method: 'PUT', headers: headers(), body: form.value })
  } else {
    await useApi(`/admin/categories`, { method: 'POST', headers: headers(), body: form.value })
  }
  ElMessage.success('已保存')
  dialog.value = false
  load()
}

async function remove(row: any) {
  await ElMessageBox.confirm(`确认删除分类 ${row.name}?`, '提示', { type: 'warning' }).catch(() => null)
  if (!row) return
  await useApi(`/admin/categories/${row.id}`, { method: 'DELETE', headers: headers() })
  ElMessage.success('已删除')
  load()
}

onMounted(load)
</script>

<style scoped>
.cat-admin { max-width: 900px; margin: 0 auto; }
.head { display: flex; justify-content: space-between; align-items: center; }
</style>
