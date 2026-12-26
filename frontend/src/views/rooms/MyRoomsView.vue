<!--
所属模块：成员 F05
文件职责：本人可进入房间，包含受邀房间。
对应计划：plan.md 第10步。
-->
<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getMyRooms } from '../../api/rooms'
import { statusLabel, statusTagType } from '../../constants/questionStatus'

const router = useRouter()
const list = ref([])
const loading = ref(false)

// 加载我的房间
async function load() {
  loading.value = true
  try {
    list.value = await getMyRooms()
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const memberLabel = { QUESTIONER: '提问学生', TEACHER: '负责教师', INVITED: '受邀学生' }

onMounted(load)
</script>

<template>
  <el-card>
    <template #header>我的答疑室</template>

    <el-table :data="list" v-loading="loading" empty-text="还没有可进入的答疑室">
      <el-table-column prop="questionTitle" label="问题标题" min-width="220">
        <template #default="{ row }">
          <el-link type="primary" @click="router.push(`/app/rooms/${row.id}`)">{{ row.questionTitle }}</el-link>
        </template>
      </el-table-column>
      <el-table-column prop="courseName" label="课程" width="140" />
      <el-table-column label="我的身份" width="110">
        <template #default="{ row }">{{ memberLabel[row.myMemberType] || '管理员' }}</template>
      </el-table-column>
      <el-table-column label="成员数" width="90">
        <template #default="{ row }">{{ row.members?.length || 0 }}</template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusTagType(row.questionStatus)">{{ statusLabel(row.questionStatus) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="90">
        <template #default="{ row }">
          <el-button size="small" @click="router.push(`/app/rooms/${row.id}`)">进入</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>
