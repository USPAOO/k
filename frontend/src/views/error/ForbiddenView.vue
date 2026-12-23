<!--
所属模块：公共页面
文件职责：无权限提示。
对应计划：plan.md 第7步。
-->
<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()
</script>

<template>
  <div class="error-page">
    <el-result icon="warning" title="403" sub-title="没有权限访问该页面">
      <template #extra>
        <el-button type="primary" @click="router.back()">返回上一页</el-button>
      </template>
    </el-result>
  </div>
</template>

<style scoped>
.error-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>
