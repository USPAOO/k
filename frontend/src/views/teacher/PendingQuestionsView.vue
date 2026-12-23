<!--
所属模块：教师 F03
文件职责：教师待答问题及详情入口。
对应计划：plan.md 第9步。
-->
<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getPendingQuestions } from '../../api/questions'
import { statusLabel, statusTagType } from '../../constants/questionStatus'

const router = useRouter()
const list = ref([])
const loading = ref(false)

// 加载待答问题
async function load() {
  loading.value = true
  try {
    list.value = await getPendingQuestions()
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<template>
  <el-card>
    <template #header>待答问题</template>

    <el-table
      :data="list"
      v-loading="loading"
      empty-text="暂无待接单的问题"
      @row-click="(row) => router.push(`/app/questions/${row.id}`)"
    >
      <el-table-column prop="title" label="标题" min-width="220" />
      <el-table-column prop="content" label="问题内容" min-width="300" show-overflow-tooltip />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusTagType(row.status)">{{ statusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="发布时间" width="180" />
    </el-table>
  </el-card>
</template>

<style scoped>
:deep(.el-table__row) {
  cursor: pointer;
}
</style>
