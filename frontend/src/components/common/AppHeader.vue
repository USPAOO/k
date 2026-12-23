<!--
所属模块：公共导航
文件职责：当前账号信息与退出入口。
对应计划：plan.md 第7步。
-->
<script setup>
import { useRouter } from 'vue-router'
import { useAuthStore } from '../../stores/auth'

const auth = useAuthStore()
const router = useRouter()

// 退出登录并回到登录页
async function handleLogout() {
  await auth.logout()
  router.push({ name: 'login' })
}
</script>

<template>
  <header class="app-header">
    <div class="header-inner">
      <span class="brand">在线协同答疑系统</span>
      <div class="header-right" v-if="auth.user">
        <span class="user-info">
          {{ auth.user.displayName }}（{{ auth.user.role }}）
        </span>
        <el-button size="small" @click="handleLogout">退出登录</el-button>
      </div>
    </div>
  </header>
</template>

<style scoped>
.app-header {
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
}
.header-inner {
  max-width: 1100px;
  margin: 0 auto;
  padding: 12px 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.brand {
  font-weight: 600;
  color: #303133;
}
.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}
.user-info {
  font-size: 14px;
  color: #606266;
}
</style>
