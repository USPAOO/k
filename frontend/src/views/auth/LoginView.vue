<!--
所属模块：认证 F01
文件职责：登录表单和登录反馈。
对应计划：plan.md 第7步。
-->
<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../../stores/auth'

const auth = useAuthStore()
const router = useRouter()

// 表单数据
const form = ref({ username: '', password: '' })
// 提交中状态，防止重复点击
const loading = ref(false)

// 提交登录
async function handleLogin() {
  if (!form.value.username || !form.value.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  loading.value = true
  try {
    await auth.login(form.value.username, form.value.password)
    ElMessage.success('登录成功')
    router.push({ name: 'home' })
  } catch (e) {
    // request.js 已弹出错误提示，这里不重复提示
    console.error(e)
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <el-form @submit.prevent="handleLogin">
    <el-form-item>
      <el-input v-model="form.username" placeholder="用户名" />
    </el-form-item>
    <el-form-item>
      <el-input v-model="form.password" type="password" placeholder="密码" show-password />
    </el-form-item>
    <el-button type="primary" :loading="loading" style="width: 100%" @click="handleLogin">
      登录
    </el-button>
  </el-form>
  <p class="switch-tip">
    还没有账号？
    <router-link to="/register">去注册</router-link>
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
