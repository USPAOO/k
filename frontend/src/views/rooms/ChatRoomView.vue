<!--
所属模块：实时答疑 F04—F07
文件职责：房间详情、成员、消息与答案组件组合。
对应计划：plan.md 第11—12步。
-->
<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getRoomDetail } from '../../api/rooms'
import { statusLabel, statusTagType } from '../../constants/questionStatus'
import InvitationDialog from '../../components/rooms/InvitationDialog.vue'
import MemberList from '../../components/rooms/MemberList.vue'

const route = useRoute()
const router = useRouter()

const detail = ref(null)
const loading = ref(false)
const error = ref('')
const invitationRef = ref(null)

// 加载房间详情
async function load() {
  loading.value = true
  error.value = ''
  try {
    detail.value = await getRoomDetail(route.params.id)
  } catch (e) {
    error.value = e.message || '无法进入该房间'
    detail.value = null
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<template>
  <el-card v-loading="loading">
    <template #header>
      <div class="card-header">
        <span>答疑室</span>
        <div>
          <el-button
            v-if="detail && detail.canInvite"
            type="primary"
            @click="invitationRef && invitationRef.open()"
          >邀请学生</el-button>
          <el-button @click="router.back()">返回</el-button>
        </div>
      </div>
    </template>

    <el-empty v-if="error" :description="error" />

    <template v-else-if="detail">
      <h2 class="title">{{ detail.questionTitle }}</h2>
      <div class="meta">
        <el-tag :type="statusTagType(detail.questionStatus)">{{ statusLabel(detail.questionStatus) }}</el-tag>
        <span>课程：{{ detail.courseName }}</span>
        <span>提问人：{{ detail.studentName }}</span>
        <span>负责教师：{{ detail.teacherName }}</span>
      </div>

      <div class="section">
        <h3>问题描述</h3>
        <div class="content">{{ detail.questionContent }}</div>
      </div>

      <div class="section">
        <h3>房间成员（{{ detail.members.length }} 人）</h3>
        <MemberList
          :room-id="detail.id"
          :members="detail.members"
          :can-remove-member="detail.canRemoveMember"
          @changed="load"
        />
      </div>

      <el-alert
        v-if="!detail.answering"
        title="当前问题已结单，房间为只读状态"
        type="info"
        :closable="false"
      />
      <p class="tip">实时聊天与最终答案将在 F04—F07 中实现。</p>

      <InvitationDialog
        v-if="detail.canInvite"
        ref="invitationRef"
        :room-id="detail.id"
        @success="load"
      />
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
.section {
  margin-top: 16px;
}
.section h3 {
  font-size: 15px;
  margin: 0 0 8px;
}
.content {
  white-space: pre-wrap;
  line-height: 1.7;
  padding: 12px;
  background: #fafafa;
  border-radius: 4px;
}
.tip {
  margin-top: 16px;
  color: #909399;
  font-size: 13px;
}
</style>
