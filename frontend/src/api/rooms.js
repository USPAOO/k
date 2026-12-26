/*
 * 所属模块：房间与邀请 F05
 * 文件职责：房间详情、成员、邀请创建使用及移除请求。
 * 对应计划：plan.md 第9—10步。
 */
import http from '../utils/request'

// 本人可进入的房间列表
export function getMyRooms() {
  return http.get('/rooms/mine')
}

// 房间详情
export function getRoomDetail(id) {
  return http.get(`/rooms/${id}`)
}
