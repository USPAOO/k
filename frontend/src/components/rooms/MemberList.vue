<!--
所属模块：成员 F05
文件职责：展示房间活跃成员，负责教师可移除受邀学生。
对应计划：plan.md 第10步。
-->
<script setup>
import { ElMessage, ElMessageBox } from 'element-plus'
import { removeRoomMember } from '../../api/rooms'

const props = defineProps({
  roomId: { type: [Number, String], required: true },
  members: { type: Array, default: () => [] },
  canRemoveMember: { type: Boolean, default: false },
})

const emit = defineEmits(['changed'])

const memberLabel = {
  QUESTIONER: '提问学生',
  TEACHER: '负责教师',
  INVITED: '受邀学生',
}

async function handleRemove(row) {
  try {
    await ElMessageBox.confirm(`确定移除「${row.displayName || row.username}」吗？`, '移除成员', {
      type: 'warning',
    })
  } catch {
    return
  }
  try {
    await removeRoomMember(props.roomId, row.id)
    ElMessage.success('已移除')
    emit('changed')
  } catch (e) {
    // request.js 已经弹出错误提示
  }
}
</script>

<template>
  <el-table :data="members" size="small">
    <el-table-column prop="displayName" label="显示名" />
    <el-table-column prop="username" label="用户名" />
    <el-table-column label="身份">
      <template #default="{ row }">{{ memberLabel[row.memberType] || row.memberType }}</template>
    </el-table-column>
    <el-table-column prop="joinedAt" label="加入时间" width="180" />
    <el-table-column v-if="canRemoveMember" label="操作" width="90">
      <template #default="{ row }">
        <el-button
          v-if="row.memberType === 'INVITED'"
          type="danger"
          link
          @click="handleRemove(row)"
        >移除</el-button>
      </template>
    </el-table-column>
  </el-table>
</template>
