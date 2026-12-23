<!--
所属模块：问题 F02
文件职责：本人问题与待接单撤回入口。
对应计划：plan.md 第8步。
-->
<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMyQuestions, withdrawQuestion } from '../../api/questions'
import { QUESTION_STATUS, statusLabel, statusTagType } from '../../constants/questionStatus'

const router = useRouter()
const list = ref([])
const loading = ref(false)

// 加载我的问题
async function load() {
  loading.value = true
  try {
    list.value = await getMyQuestions()
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

// 撤回：二次确认后调用接口
async function withdraw(row) {
  try {
    await ElMessageBox.confirm('确定撤回这个问题吗？撤回后不可恢复。', '撤回确认', { type: 'warning' })
  } catch {
    return // 用户取消
  }
  try {
    await withdrawQuestion(row.id)
    ElMessage.success('已撤回')
    load()
  } catch (e) {
    console.error(e)
  }
}

onMounted(load)
</script>

<template>
  <el-card>
    <template #header>
      <div class="card-header">
        <span>我的问题</span>
        <el-button type="primary" @click="router.push('/app/questions/create')">发布问题</el-button>
      </div>
    </template>

    <el-table :data="list" v-loading="loading" empty-text="还没有发布过问题">
      <el-table-column prop="title" label="标题" min-width="240">
        <template #default="{ row }">
          <el-link type="primary" @click="router.push(`/app/questions/${row.id}`)">{{ row.title }}</el-link>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusTagType(row.status)">{{ statusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="发布时间" width="180" />
      <el-table-column label="操作" width="120">
        <template #default="{ row }">
          <!-- 只有待接单的问题可以撤回 -->
          <el-button
            v-if="row.status === QUESTION_STATUS.WAITING"
            size="small"
            type="danger"
            plain
            @click="withdraw(row)"
          >
            撤回
          </el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
