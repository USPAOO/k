/*
 * 所属模块：课程 F02
 * 文件职责：启用课程请求。
 * 对应计划：plan.md 第8步。
 */
import http from '../utils/request'

// 获取启用中的课程列表
export function getCourses() {
  return http.get('/courses')
}
