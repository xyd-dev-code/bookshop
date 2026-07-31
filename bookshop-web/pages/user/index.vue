<template>
  <div class="user-page">
    <el-row :gutter="24">
      <el-col :xs="24" :md="8">
        <el-card>
          <div class="profile">
            <el-avatar :size="72" :src="auth.user?.avatar">
              {{ auth.user?.nickname?.slice(0, 1) }}
            </el-avatar>
            <h3 class="name">{{ auth.user?.nickname || '未登录' }}</h3>
            <div class="email">{{ auth.user?.email }}</div>
            <el-tag size="small" effect="plain" class="level">VIP{{ auth.user?.vipLevel ?? 0 }}</el-tag>
            <p class="points">积分: <strong>{{ auth.user?.points ?? 0 }}</strong></p>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :md="16">
        <el-card>
          <template #header>
            <span>个人信息</span>
          </template>
          <el-form :model="form" label-width="100px">
            <el-form-item label="昵称">
              <el-input v-model="form.nickname" maxlength="64" show-word-limit />
            </el-form-item>
            <el-form-item label="手机号">
              <el-input v-model="form.phone" maxlength="32" />
            </el-form-item>
            <el-form-item label="头像 URL">
              <el-input v-model="form.avatar" placeholder="可后续阶段接入 MinIO 上传" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="saving" @click="onSave">保存</el-button>
              <el-button @click="auth.refreshProfile">刷新</el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <el-card class="block">
          <template #header>
            <span>快捷入口</span>
          </template>
          <el-space wrap>
            <el-button @click="$router.push('/user/addresses')">收货地址</el-button>
            <el-button @click="$router.push('/')">回到首页</el-button>
            <el-button type="danger" plain @click="onLogout">退出登录</el-button>
          </el-space>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '~/stores/auth'
import { useApi } from '~/composables/useApi'

const auth = useAuthStore()
const router = useRouter()

const form = reactive({ nickname: '', avatar: '', phone: '' })
const saving = ref(false)

function syncForm() {
  form.nickname = auth.user?.nickname || ''
  form.avatar = auth.user?.avatar || ''
  form.phone = auth.user?.phone || ''
}
onMounted(async () => {
  if (auth.isLoggedIn) await auth.refreshProfile()
  syncForm()
})
watch(() => auth.user, syncForm)

async function onSave() {
  saving.value = true
  try {
    await useApi('/user/me', {
      method: 'PATCH',
      body: form,
      headers: { Authorization: `Bearer ${auth.accessToken}` }
    })
    await auth.refreshProfile()
    ElMessage.success('已保存')
  } catch (e: any) {
    ElMessage.error(e?.data?.message || '保存失败')
  } finally {
    saving.value = false
  }
}

async function onLogout() {
  await auth.logout()
  ElMessage.info('已退出')
  router.push('/login')
}
</script>

<style scoped>
.user-page {
  max-width: 1080px;
  margin: 0 auto;
}
.profile {
  text-align: center;
}
.profile .name {
  margin: 12px 0 4px;
}
.profile .email {
  color: var(--el-text-color-secondary);
  font-size: 13px;
}
.profile .level {
  margin-top: 8px;
}
.profile .points {
  margin-top: 12px;
  color: var(--el-text-color-secondary);
  font-size: 14px;
}
.block {
  margin-top: 24px;
}
</style>
