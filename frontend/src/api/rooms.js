/*
 * 所属模块：房间与邀请 F05
 * 文件职责：房间详情、成员、邀请加入及移除请求。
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

// 教师按用户名邀请学生加入房间
export function inviteStudent(roomId, username) {
  return http.post(`/rooms/${roomId}/invitations`, { username })
}

// 教师移除受邀学生（传成员ID）
export function removeRoomMember(roomId, memberId) {
  return http.delete(`/rooms/${roomId}/members/${memberId}`)
}
