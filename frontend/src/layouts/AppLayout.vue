<!--
所属模块：页面布局
文件职责：登录后的导航、角色菜单与内容区。
对应计划：plan.md 第5、7步。
-->
<script setup>
import AppHeader from '../components/common/AppHeader.vue'
</script>

<template>
  <!-- 登录后的页面：顶部导航 + 内容区 -->
  <div class="app-layout">
    <AppHeader />
    <main class="app-content">
      <router-view />
    </main>
  </div>
</template>

<style scoped>
.app-layout {
  min-height: 100vh;
  background: #f5f7fa;
}
.app-content {
  padding: 24px;
  max-width: 1100px;
  margin: 0 auto;
}
</style>
