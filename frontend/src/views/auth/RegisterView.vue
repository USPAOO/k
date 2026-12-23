<!--
所属模块：认证 F01
文件职责：学生注册表单及校验。
对应计划：plan.md 第7步。
-->
<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../../stores/auth'

const auth = useAuthStore()
const router = useRouter()

// 注册表单
const form = ref({ username: '', displayName: '', password: '', confirmPassword: '' })
const loading = ref(false)

// 简单校验，详细规则以后端为准
function validate() {
  const { username, displayName, password, confirmPassword } = form.value
  if (!username || !displayName || !password) {
    ElMessage.warning('请填写完整信息')
    return false
  }
  if (username.length < 3 || username.length > 50) {
    ElMessage.warning('用户名长度需为 3—50 个字符')
    return false
  }
  if (!/^[A-Za-z0-9_]+$/.test(username)) {
    ElMessage.warning('用户名只能包含字母、数字和下划线')
    return false
  }
  if (password.length < 6) {
    ElMessage.warning('密码至少 6 位')
    return false
  }
  if (password !== confirmPassword) {
    ElMessage.warning('两次输入的密码不一致')
    return false
  }
  return true
}

// 提交注册
async function handleRegister() {
  if (!validate()) return
  loading.value = true
  try {
    const { username, displayName, password } = form.value
    await auth.register({ username, displayName, password })
    ElMessage.success('注册成功，请登录')
    router.push({ name: 'login' })
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <el-form @submit.prevent="handleRegister">
    <el-form-item>
      <el-input v-model="form.username" placeholder="用户名（3—50 个字符）" />
    </el-form-item>
    <el-form-item>
      <el-input v-model="form.displayName" placeholder="显示名称" />
    </el-form-item>
    <el-form-item>
      <el-input v-model="form.password" type="password" placeholder="密码（至少 6 位）" show-password />
    </el-form-item>
    <el-form-item>
      <el-input v-model="form.confirmPassword" type="password" placeholder="确认密码" show-password />
    </el-form-item>
    <el-button type="primary" :loading="loading" style="width: 100%" @click="handleRegister">
      注册
    </el-button>
  </el-form>
  <p class="switch-tip">
    已有账号？
    <router-link to="/login">去登录</router-link>
  </p>
</template>

<style scoped>
.switch-tip {
  text-align: center;
  margin-top: 16px;
  font-size: 14px;
  color: #909399;
}
</style>
