/*
 * 所属模块：认证状态 F01
 * 文件职责：当前用户、登录状态与退出清理。
 * 对应计划：plan.md 第7步。
 */
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import * as authApi from '../api/auth'
import { ensureCsrfToken } from '../utils/request'

// 用 Setup Store 写法：ref 是状态，computed 是派生值，函数是动作
export const useAuthStore = defineStore('auth', () => {
  // 当前登录用户，未登录时为 null
  const user = ref(null)
  // 是否已经向后端确认过登录状态（防止路由守卫重复请求）
  const initialized = ref(false)

  // 是否已登录
  const isLoggedIn = computed(() => user.value !== null)
  // 当前角色，未登录时为空字符串
  const role = computed(() => user.value?.role || '')

  // 从后端获取当前用户；401 表示未登录，不算错误
  async function fetchMe() {
    try {
      user.value = await authApi.getUser()
    } catch {
      user.value = null
    } finally {
      initialized.value = true
    }
    return user.value
  }

  // 登录：成功后重新获取用户信息与新的 CSRF 令牌
  async function login(username, password) {
    await authApi.login({ username, password })
    // 登录成功后 CSRF 令牌会更换，必须强制重新获取
    await ensureCsrfToken(true)
    await fetchMe()
  }

  // 注册：成功后直接跳登录页由页面处理
  async function register(form) {
    await authApi.register(form)
  }

  // 退出：无论接口是否成功，都清空本地状态
  async function logout() {
    try {
      await authApi.logout()
    } catch (e) {
      // 退出接口失败不影响本地清理
      console.error(e)
    } finally {
      user.value = null
      initialized.value = false
    }
  }

  return { user, initialized, isLoggedIn, role, fetchMe, login, register, logout }
})
