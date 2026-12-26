<!--
所属模块：公共导航
文件职责：当前账号信息与退出入口。
对应计划：plan.md 第7步。
-->
<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAuthStore } from '../../stores/auth'

const auth = useAuthStore()
const router = useRouter()
const route = useRoute()

// 按角色显示菜单：学生看大厅/我的问题，教师看大厅/待答
const menus = computed(() => {
  const items = [{ name: 'home', label: '问题大厅' }]
  if (auth.role === 'STUDENT') {
    items.push({ name: 'my-questions', label: '我的问题' })
  }
  if (auth.role === 'TEACHER') {
    items.push({ name: 'teacher-pending', label: '待答问题' })
  }
  if (auth.role === 'STUDENT' || auth.role === 'TEACHER') {
    items.push({ name: 'my-rooms', label: '我的答疑室' })
  }
  return items
})

// 角色中文名
const roleLabel = computed(
  () => ({ STUDENT: '学生', TEACHER: '教师', ADMIN: '管理员' })[auth.role] || auth.role,
)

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
      <!-- 角色菜单 -->
      <nav class="menu" v-if="auth.user">
        <router-link
          v-for="m in menus"
          :key="m.name"
          :to="{ name: m.name }"
          class="menu-item"
          :class="{ active: route.name === m.name }"
        >
          {{ m.label }}
        </router-link>
      </nav>
      <div class="header-right" v-if="auth.user">
        <span class="user-info">{{ auth.user.displayName }}（{{ roleLabel }}）</span>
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
  gap: 32px;
}
.brand {
  font-weight: 600;
  color: #303133;
}
.menu {
  display: flex;
  gap: 8px;
  flex: 1;
}
.menu-item {
  padding: 6px 12px;
  border-radius: 4px;
  color: #606266;
  text-decoration: none;
  font-size: 14px;
}
.menu-item:hover {
  background: #f5f7fa;
}
.menu-item.active {
  color: #409eff;
  background: #ecf5ff;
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
