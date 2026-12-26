/*
 * 所属模块：前端路由
 * 文件职责：路由定义、角色入口和登录守卫。
 * 对应计划：plan.md 第5、7.10步。
 */
import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const routes = [
  // 认证相关页面（登录、注册），使用 AuthLayout
  {
    path: '/',
    component: () => import('../layouts/AuthLayout.vue'),
    children: [
      { path: '', redirect: '/login' },
      { path: 'login', name: 'login', component: () => import('../views/auth/LoginView.vue') },
      { path: 'register', name: 'register', component: () => import('../views/auth/RegisterView.vue') },
    ],
  },
  // 登录后的页面，使用 AppLayout
  {
    path: '/app',
    component: () => import('../layouts/AppLayout.vue'),
    meta: { requiresAuth: true },
    children: [
      { path: '', redirect: '/app/home' },
      // 问题大厅（所有人）
      { path: 'home', name: 'home', component: () => import('../views/questions/QuestionHallView.vue') },
      // 发布问题（学生）
      { path: 'questions/create', name: 'question-create', component: () => import('../views/questions/QuestionCreateView.vue') },
      // 我的问题（学生）
      { path: 'questions/mine', name: 'my-questions', component: () => import('../views/questions/MyQuestionsView.vue') },
      // 问题详情（有权限的用户）
      { path: 'questions/:id', name: 'question-detail', component: () => import('../views/questions/QuestionDetailView.vue') },
      // 教师待答
      { path: 'teacher/pending', name: 'teacher-pending', component: () => import('../views/teacher/PendingQuestionsView.vue') },
      // 我的答疑室与房间详情
      { path: 'rooms/mine', name: 'my-rooms', component: () => import('../views/rooms/MyRoomsView.vue') },
      { path: 'rooms/:id', name: 'chat-room', component: () => import('../views/rooms/ChatRoomView.vue') },
    ],
  },
  // 403 与 404
  { path: '/403', name: 'forbidden', component: () => import('../views/error/ForbiddenView.vue') },
  { path: '/:pathMatch(.*)*', name: 'not-found', component: () => import('../views/error/NotFoundView.vue') },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

// 全局守卫：进入需要登录的页面前，先确认登录状态
router.beforeEach(async (to) => {
  const auth = useAuthStore()
  // 首次进入时向后端确认一次（刷新页面后 Session 仍在，可恢复登录）
  if (!auth.initialized) {
    await auth.fetchMe()
  }
  // 需要登录但未登录 → 去登录页
  if (to.meta.requiresAuth && !auth.isLoggedIn) {
    return { name: 'login' }
  }
  // 已登录还去登录页 → 回首页
  if (to.name === 'login' && auth.isLoggedIn) {
    return { name: 'home' }
  }
  return true
})

export default router
