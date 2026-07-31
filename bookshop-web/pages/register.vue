<template>
  <el-container class="page">
    <div class="bg">
      <div class="card">
        <h2 class="title">注册</h2>
        <p class="subtitle">通过邮箱创建账号</p>

        <el-form ref="form" :model="form" :rules="rules" label-position="top" @submit.prevent="onSubmit">
          <el-form-item label="昵称" prop="nickname">
            <el-input v-model="form.nickname" placeholder="你的昵称" clearable />
          </el-form-item>
          <el-form-item label="邮箱" prop="email">
            <el-input v-model="form.email" placeholder="[email protected]" clearable />
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input v-model="form.password" type="password" show-password clearable />
          </el-form-item>
          <el-form-item label="确认密码" prop="password2">
            <el-input v-model="form.password2" type="password" show-password clearable @keyup.enter="onSubmit" />
          </el-form-item>
          <el-button type="primary" :loading="loading" class="submit" @click="onSubmit">
            注册并登录
          </el-button>
        </el-form>

        <p class="foot">
          已有账号?<NuxtLink to="/login">直接登录</NuxtLink>
        </p>
      </div>
    </div>
  </el-container>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '~/stores/auth'

definePageMeta({ layout: false })

const auth = useAuthStore()
const router = useRouter()

const form = reactive({ nickname: '', email: '', password: '', password2: '' })
const validatePass2 = (_: any, v: string, cb: any) => {
  if (v !== form.password) cb(new Error('两次密码不一致'))
  else cb()
}
const rules = {
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }, { max: 64, message: '最多 64 字', trigger: 'blur' }],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }
  ],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }, { min: 6, max: 32, message: '密码 6~32 位', trigger: 'blur' }],
  password2: [{ required: true, message: '请再次输入', trigger: 'blur' }, { validator: validatePass2, trigger: 'blur' }]
}
const formRef = ref<any>()
const loading = ref(false)

async function onSubmit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid: boolean) => {
    if (!valid) return
    loading.value = true
    try {
      await auth.register(form.email, form.password, form.nickname)
      ElMessage.success('注册成功,已自动登录')
      router.push('/user')
    } catch (e: any) {
      ElMessage.error(e?.data?.message || '注册失败')
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.page {
  min-height: 100vh;
  background: linear-gradient(135deg, #ffe0d9, #fff5e6);
}
.bg {
  width: 100%;
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
}
.card {
  background: #fff;
  width: 420px;
  border-radius: 12px;
  padding: 32px 28px;
  box-shadow: 0 18px 48px rgba(0, 0, 0, 0.08);
}
.title {
  margin: 0;
  font-size: 24px;
}
.subtitle {
  margin: 4px 0 24px;
  color: var(--el-text-color-secondary);
}
.submit {
  width: 100%;
  margin-top: 8px;
}
.foot {
  margin-top: 18px;
  text-align: center;
  font-size: 13px;
  color: var(--el-text-color-secondary);
}
.foot a {
  color: var(--el-color-primary);
  text-decoration: none;
  margin-left: 4px;
}
</style>
