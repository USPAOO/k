/*
 * 所属模块：问题 F02、F03
 * 文件职责：问题列表详情、发布撤回、教师接单请求。
 * 对应计划：plan.md 第8—9步。
 */
import http from '../utils/request'

// 问题大厅：分页 + 课程/状态筛选
export function getQuestions(params) {
  return http.get('/questions', params)
}

// 我的问题
export function getMyQuestions() {
  return http.get('/questions/mine')
}

// 教师待答问题
export function getPendingQuestions() {
  return http.get('/questions/pending')
}

// 教师负责的问题
export function getTeacherQuestions() {
  return http.get('/questions/teacher')
}

// 问题详情
export function getQuestionDetail(id) {
  return http.get(`/questions/${id}`)
}

// 发布问题
export function createQuestion(data) {
  return http.post('/questions', data)
}

// 撤回问题
export function withdrawQuestion(id) {
  return http.put(`/questions/${id}/withdraw`)
}

// 教师接单并建立答疑室
export function acceptQuestion(id) {
  return http.post(`/questions/${id}/accept`)
}
