<template>
  <el-container class="page">
    <div class="bg">
      <div class="card">
        <h2 class="title">登录</h2>
        <p class="subtitle">使用邮箱 + 密码登录</p>

        <el-form ref="form" :model="form" :rules="rules" label-position="top" @submit.prevent="onSubmit">
          <el-form-item label="邮箱" prop="email">
            <el-input v-model="form.email" placeholder="[email protected]" clearable />
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input v-model="form.password" type="password" show-password clearable @keyup.enter="onSubmit" />
          </el-form-item>
          <el-button type="primary" :loading="loading" class="submit" @click="onSubmit">
            登录
          </el-button>
        </el-form>

        <p class="foot">
          还没有账号?<NuxtLink to="/register">立即注册</NuxtLink>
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

const route = useRoute()
const auth = useAuthStore()
const router = useRouter()

const form = reactive({ email: '', password: '' })
const rules = {
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码至少 6 位', trigger: 'blur' }
  ]
}
const loading = ref(false)

async function onSubmit() {
  loading.value = true
  try {
    await auth.login(form.email, form.password)
    ElMessage.success('登录成功')
    const redirect = (route.query.redirect as string) || '/user'
    router.push(redirect)
  } catch (e: any) {
    ElMessage.error(e?.data?.message || '登录失败')
  } finally {
    loading.value = false
  }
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
  width: 380px;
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
