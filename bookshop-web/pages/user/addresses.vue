<template>
  <div class="addr-page">
    <el-card>
      <template #header>
        <div class="head">
          <span>收货地址</span>
          <el-button type="primary" @click="openCreate">新增地址</el-button>
        </div>
      </template>

      <el-empty v-if="!addresses.length" description="还没有地址" />

      <div v-else class="list">
        <el-card v-for="a in addresses" :key="a.id" shadow="hover" class="item">
          <div class="row1">
            <strong>{{ a.receiverName }}</strong>
            <span>{{ a.receiverPhone }}</span>
            <el-tag v-if="a.isDefault === 1" type="success" size="small">默认</el-tag>
          </div>
          <div class="row2">{{ a.province }} {{ a.city }} {{ a.district }} {{ a.detail }}</div>
          <div class="row3">
            <el-button size="small" :disabled="a.isDefault === 1" @click="setDefault(a.id)">设为默认</el-button>
            <el-button size="small" @click="openEdit(a)">编辑</el-button>
            <el-button size="small" type="danger" plain @click="remove(a.id)">删除</el-button>
          </div>
        </el-card>
      </div>
    </el-card>

    <el-dialog v-model="dialog.visible" :title="dialog.id ? '编辑地址' : '新增地址'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="收件人" prop="receiverName"><el-input v-model="form.receiverName" /></el-form-item>
        <el-form-item label="手机号" prop="receiverPhone"><el-input v-model="form.receiverPhone" /></el-form-item>
        <el-form-item label="省" prop="province"><el-input v-model="form.province" /></el-form-item>
        <el-form-item label="市" prop="city"><el-input v-model="form.city" /></el-form-item>
        <el-form-item label="区/县" prop="district"><el-input v-model="form.district" /></el-form-item>
        <el-form-item label="详细地址" prop="detail"><el-input v-model="form.detail" type="textarea" :rows="2" /></el-form-item>
        <el-form-item label="设为默认">
          <el-switch v-model="form.isDefault" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog.visible = false">取消</el-button>
        <el-button type="primary" :loading="dialog.saving" @click="onSubmit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '~/stores/auth'
import { useApi } from '~/composables/useApi'

interface Address {
  id: number
  receiverName: string
  receiverPhone: string
  province: string
  city: string
  district: string
  detail: string
  isDefault: number
}

const auth = useAuthStore()
const addresses = ref<Address[]>([])
const formRef = ref<any>()
const form = reactive({
  receiverName: '', receiverPhone: '',
  province: '', city: '', district: '', detail: '',
  isDefault: 0 as 0 | 1
})
const rules = {
  receiverName: [{ required: true, message: '必填' }],
  receiverPhone: [
    { required: true, message: '必填' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式错误' }
  ],
  province: [{ required: true, message: '必填' }],
  city: [{ required: true, message: '必填' }],
  district: [{ required: true, message: '必填' }],
  detail: [{ required: true, message: '必填' }]
}
const dialog = reactive({ visible: false, id: null as number | null, saving: false })

function authed() { return { Authorization: `Bearer ${auth.accessToken}` } }

async function load() {
  const r = await useApi<{ code: number; data: Address[] }>('/user/addresses', {
    headers: authed()
  })
  addresses.value = r.data
}
onMounted(load)

function openCreate() {
  dialog.id = null
  Object.assign(form, { receiverName: '', receiverPhone: '', province: '', city: '', district: '', detail: '', isDefault: 0 })
  dialog.visible = true
}
function openEdit(a: Address) {
  dialog.id = a.id
  Object.assign(form, {
    receiverName: a.receiverName, receiverPhone: a.receiverPhone,
    province: a.province, city: a.city, district: a.district, detail: a.detail, isDefault: a.isDefault as 0 | 1
  })
  dialog.visible = true
}

async function onSubmit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid: boolean) => {
    if (!valid) return
    dialog.saving = true
    try {
      if (dialog.id) {
        await useApi(`/user/addresses/${dialog.id}`, { method: 'PATCH', body: form, headers: authed() })
        ElMessage.success('已修改')
      } else {
        await useApi('/user/addresses', { method: 'POST', body: form, headers: authed() })
        ElMessage.success('已新增')
      }
      dialog.visible = false
      load()
    } catch (e: any) {
      ElMessage.error(e?.data?.message || '保存失败')
    } finally {
      dialog.saving = false
    }
  })
}

async function setDefault(id: number) {
  await useApi(`/user/addresses/${id}/default`, { method: 'PATCH', headers: authed() })
  ElMessage.success('已设为默认')
  load()
}

async function remove(id: number) {
  await ElMessageBox.confirm('确认删除该地址?', '提示', { type: 'warning' }).catch(() => {})
  try {
    await useApi(`/user/addresses/${id}`, { method: 'DELETE', headers: authed() })
    ElMessage.success('已删除')
    load()
  } catch {}
}
</script>

<style scoped>
.addr-page {
  max-width: 880px;
  margin: 0 auto;
}
.head {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.list {
  display: grid;
  gap: 12px;
}
.item .row1 {
  display: flex;
  gap: 12px;
  align-items: center;
}
.item .row2 {
  margin: 8px 0;
  color: var(--el-text-color-secondary);
}
.item .row3 {
  display: flex;
  gap: 8px;
}
</style>
