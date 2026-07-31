<template>
  <el-container class="page admin">
    <el-aside width="200px">
      <el-menu :default-active="route.path" router class="menu">
        <el-menu-item index="/admin">概览</el-menu-item>
        <el-menu-item index="/admin/dashboard">数据看板</el-menu-item>
        <el-menu-item index="/admin/books">图书管理</el-menu-item>
        <el-menu-item index="/admin/categories">分类管理</el-menu-item>
        <el-menu-item index="/admin/orders">订单管理</el-menu-item>
        <el-menu-item index="/admin/users">用户管理</el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header><h3>后台管理</h3></el-header>
      <el-main>
        <NuxtPage />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { useRoute } from 'vue-router'
definePageMeta({ middleware: 'auth' })
const route = useRoute()
</script>

<style scoped>
.admin { min-height: calc(100vh - 60px); }
.menu { height: 100%; border-right: 1px solid var(--el-border-color-lighter); }
.el-header { border-bottom: 1px solid var(--el-border-color-lighter); }
.el-header h3 { margin: 0; line-height: 60px; }
</style>
