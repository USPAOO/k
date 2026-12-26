<!--
所属模块：教师 F03
文件职责：教师待答问题及详情入口。
对应计划：plan.md 第9步。
-->
<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getPendingQuestions, acceptQuestion } from '../../api/questions'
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

// 快捷接单
async function accept(row) {
  try {
    const data = await acceptQuestion(row.id)
    ElMessage.success('接单成功，已建立答疑室')
    router.push(`/app/rooms/${data.roomId}`)
  } catch (e) {
    console.error(e)
  }
}

onMounted(load)
</script>

<template>
  <el-card>
    <template #header>待答问题</template>

    <el-table :data="list" v-loading="loading" empty-text="暂无待接单的问题">
      <el-table-column prop="title" label="标题" min-width="200">
        <template #default="{ row }">
          <el-link type="primary" @click="router.push(`/app/questions/${row.id}`)">{{ row.title }}</el-link>
        </template>
      </el-table-column>
      <el-table-column prop="content" label="问题内容" min-width="280" show-overflow-tooltip />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusTagType(row.status)">{{ statusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="发布时间" width="180" />
      <el-table-column label="操作" width="110">
        <template #default="{ row }">
          <el-button size="small" type="primary" @click="accept(row)">接单</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<style scoped>
:deep(.el-table__row) {
  cursor: pointer;
}
</style>
