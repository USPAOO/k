<!--
所属模块：问题 F02
文件职责：问题大厅、课程状态筛选与分页。
对应计划：plan.md 第8步。
-->
<script setup>
import { useAuthStore } from '../../stores/auth'

const auth = useAuthStore()
</script>

<template>
  <!-- F02 问题大厅将在后续步骤实现，这里先显示登录信息 -->
  <el-card>
    <template #header>问题大厅</template>
    <p>欢迎，{{ auth.user?.displayName }}（{{ auth.user?.role }}）。</p>
    <p class="tip">问题列表、发布问题、接单等功能将在 F02/F03 中实现。</p>
  </el-card>
</template>

<style scoped>
.tip {
  color: #909399;
  font-size: 14px;
}
</style>
