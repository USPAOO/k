/*
 * 所属模块：前端构建配置
 * 文件职责：开发服务器、HTTP和WebSocket代理配置位置。
 * 对应计划：plan.md 第4、11.1步。
 * 编写说明：保留已有初始化内容；后续由本人逐步修改。
 */

import vue from '@vitejs/plugin-vue'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [vue()],
  server: {
    port:5173,
    proxy: {
      '/api':{
        target:'http://localhost:8080',
        changeOrigin:true,
      },
      '/ws':{
        target:'http://localhost:8080',
        ws:true,
        changeOrigin:true,
      }
    }
  }
})
