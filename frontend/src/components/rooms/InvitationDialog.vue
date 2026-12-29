<!--
所属模块：邀请 F05
文件职责：教师输入学生用户名邀请其加入答疑室。
对应计划：plan.md 第10步。
-->
<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { inviteStudent } from '../../api/rooms'

const props = defineProps({
  roomId: { type: [Number, String], required: true },
})

const emit = defineEmits(['success'])

const visible = ref(false)
const username = ref('')
const submitting = ref(false)

function open() {
  username.value = ''
  visible.value = true
}

async function handleConfirm() {
  const name = username.value.trim()
  if (!name) {
    ElMessage.warning('请输入学生用户名')
    return
  }
  submitting.value = true
  try {
    await inviteStudent(props.roomId, name)
    ElMessage.success('邀请成功')
    visible.value = false
    emit('success')
  } catch (e) {
    // request.js 已经弹出错误提示，这里不再重复
  } finally {
    submitting.value = false
  }
}

defineExpose({ open })
</script>

<template>
  <el-dialog v-model="visible" title="邀请学生加入" width="420px" @closed="username = ''">
    <el-form @submit.prevent="handleConfirm">
      <el-form-item label="学生用户名">
        <el-input
          v-model="username"
          placeholder="请输入学生的登录用户名"
          maxlength="50"
          clearable
          @keyup.enter="handleConfirm"
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="handleConfirm">确认邀请</el-button>
    </template>
  </el-dialog>
</template>
