<!--
所属模块：问题 F02、F03
文件职责：授权详情、教师接单及进入房间入口。
对应计划：plan.md 第8—9步。
-->
<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getQuestionDetail, withdrawQuestion, acceptQuestion } from '../../api/questions'
import { statusLabel, statusTagType } from '../../constants/questionStatus'

const route = useRoute()
const router = useRouter()

const detail = ref(null)
const loading = ref(false)
const error = ref('')

// 加载详情
async function load() {
  loading.value = true
  error.value = ''
  try {
    detail.value = await getQuestionDetail(route.params.id)
  } catch (e) {
    error.value = e.message || '加载失败'
    detail.value = null
  } finally {
    loading.value = false
  }
}

// 撤回
async function withdraw() {
  try {
    await ElMessageBox.confirm('确定撤回这个问题吗？', '撤回确认', { type: 'warning' })
  } catch {
    return
  }
  try {
    await withdrawQuestion(detail.value.id)
    ElMessage.success('已撤回')
    load()
  } catch (e) {
    console.error(e)
  }
}

// 教师接单
async function accept() {
  try {
    const data = await acceptQuestion(detail.value.id)
    ElMessage.success('接单成功，已建立答疑室')
    router.push(`/app/rooms/${data.roomId}`)
  } catch (e) {
    console.error(e)
  }
}

onMounted(load)
</script>

<template>
  <el-card v-loading="loading">
    <template #header>
      <div class="card-header">
        <span>问题详情</span>
        <el-button @click="router.back()">返回</el-button>
      </div>
    </template>

    <!-- 无权限或不存在 -->
    <el-empty v-if="error" :description="error" />

    <template v-else-if="detail">
      <h2 class="title">{{ detail.title }}</h2>
      <div class="meta">
        <el-tag :type="statusTagType(detail.status)">{{ statusLabel(detail.status) }}</el-tag>
        <span>课程：{{ detail.courseName }}</span>
        <span>提问人：{{ detail.studentName }}</span>
        <span v-if="detail.teacherName">负责教师：{{ detail.teacherName }}</span>
        <span>发布时间：{{ detail.createdAt }}</span>
      </div>

      <div class="content">{{ detail.content }}</div>

      <!-- 关闭原因 -->
      <el-alert
        v-if="detail.closeReason"
        :title="`关闭原因：${detail.closeReason}`"
        type="info"
        :closable="false"
        class="reason"
      />

      <!-- 可执行的操作，由后端返回的 canWithdraw / canAccept 决定 -->
      <div class="actions">
        <el-button v-if="detail.canWithdraw" type="danger" plain @click="withdraw">撤回问题</el-button>
        <el-button v-if="detail.canAccept" type="primary" @click="accept">接单并进入答疑室</el-button>
      </div>
    </template>
  </el-card>
</template>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.title {
  margin: 0 0 12px;
  font-size: 20px;
}
.meta {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  align-items: center;
  color: #909399;
  font-size: 14px;
  margin-bottom: 16px;
}
.content {
  white-space: pre-wrap;
  line-height: 1.7;
  padding: 16px;
  background: #fafafa;
  border-radius: 4px;
}
.reason {
  margin-top: 16px;
}
.actions {
  margin-top: 16px;
  display: flex;
  gap: 12px;
}
</style>
