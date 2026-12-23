/*
 * 所属模块：前端启动
 * 文件职责：创建Vue应用并注册路由、状态和UI组件库。
 * 对应计划：plan.md 第7步。
 */

import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import './style.css'
import App from './App.vue'
import router from './router'

const app = createApp(App)

// 注册 Pinia 状态管理
app.use(createPinia())
// 注册路由
app.use(router)
// 注册 Element Plus 组件库
app.use(ElementPlus)

app.mount('#app')
