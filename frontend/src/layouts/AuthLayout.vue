<!--
所属模块：认证布局
文件职责：登录注册页面公共容器。
对应计划：plan.md 第7步。
-->
<template>
  <!-- 未登录页面：居中卡片 -->
  <div class="auth-layout">
    <div class="auth-card">
      <h1 class="auth-title">在线协同答疑系统</h1>
      <router-view />
    </div>
  </div>
</template>

<style scoped>
.auth-layout {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
}
.auth-card {
  width: 360px;
  padding: 32px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}
.auth-title {
  text-align: center;
  font-size: 20px;
  margin: 0 0 24px;
  color: #303133;
}
</style>
