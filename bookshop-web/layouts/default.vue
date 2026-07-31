<template>
  <el-container class="app-shell">
    <el-header class="app-header">
      <NuxtLink to="/" class="brand">
        <span class="logo">📚</span>
        <span class="title">线上书城</span>
        <el-tag type="info" size="small" effect="plain" round>beta</el-tag>
      </NuxtLink>
      <div class="nav">
        <NuxtLink to="/" class="nav-item">首页</NuxtLink>
        <NuxtLink to="/books" class="nav-item">图书</NuxtLink>
        <NuxtLink to="/flash-sale" class="nav-item">秒杀</NuxtLink>
        <NuxtLink to="/coupons" class="nav-item">优惠券</NuxtLink>
        <NuxtLink to="/qa" class="nav-item">问答</NuxtLink>
        <NuxtLink to="/book-lists" class="nav-item">书单</NuxtLink>
        <NuxtLink to="/vip" class="nav-item">VIP</NuxtLink>
        <a class="nav-item" href="http://localhost:8080/api/doc.html" target="_blank">API 文档</a>
      </div>
      <div class="user-area">
        <template v-if="auth.isLoggedIn">
          <el-dropdown>
            <span class="user-trigger">
              <el-avatar :size="28" :src="auth.user?.avatar">
                {{ auth.user?.nickname?.slice(0, 1) }}
              </el-avatar>
              <span class="uname">{{ auth.user?.nickname }}</span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="$router.push('/user')">个人中心</el-dropdown-item>
                <el-dropdown-item @click="$router.push('/user/addresses')">收货地址</el-dropdown-item>
                <el-dropdown-item @click="$router.push('/orders')">我的订单</el-dropdown-item>
                <el-dropdown-item @click="$router.push('/cart')">购物车</el-dropdown-item>
                <el-dropdown-item @click="$router.push('/admin')" v-if="auth.user?.email === 'admin@bookshop.com'">后台管理</el-dropdown-item>
                <el-dropdown-item divided @click="onLogout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
        <template v-else>
          <el-button text @click="$router.push('/login')">登录</el-button>
          <el-button type="primary" size="small" @click="$router.push('/register')">注册</el-button>
        </template>
      </div>
    </el-header>
    <el-main class="app-main">
      <slot />
    </el-main>
    <el-footer class="app-footer">
      © 2026 bookshop · 毕业设计 · 当前阶段:用户中心
    </el-footer>
  </el-container>
</template>

<script setup lang="ts">
import { useAuthStore } from '~/stores/auth'
import { ElMessage } from 'element-plus'

const auth = useAuthStore()
const router = useRouter()
async function onLogout() {
  await auth.logout()
  ElMessage.info('已退出')
  router.push('/')
}
</script>

<style scoped>
.app-shell {
  min-height: 100vh;
}
.app-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid var(--el-border-color-lighter);
  background: #fff;
  padding: 0 24px;
}
.brand {
  display: flex;
  align-items: center;
  gap: 8px;
  text-decoration: none;
  color: inherit;
}
.brand .logo {
  font-size: 24px;
}
.brand .title {
  font-size: 18px;
  font-weight: 600;
}
.nav {
  display: flex;
  gap: 16px;
  flex: 1;
  margin-left: 36px;
}
.nav-item {
  text-decoration: none;
  color: var(--el-text-color-secondary);
}
.nav-item:hover,
.nav-item.router-link-active {
  color: var(--el-color-primary);
}
.user-area {
  display: flex;
  gap: 12px;
  align-items: center;
}
.user-trigger {
  display: flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
}
.uname {
  font-size: 13px;
  color: var(--el-text-color-regular);
}
.app-main {
  padding: 32px;
  background: var(--el-bg-color-page);
}
.app-footer {
  text-align: center;
  color: var(--el-text-color-placeholder);
  font-size: 12px;
}
</style>
