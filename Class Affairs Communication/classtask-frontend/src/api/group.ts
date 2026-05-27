import request from '@/utils/request'

// ========== 类型定义 ==========

export interface GroupItem {
  id: number
  name: string
  description?: string
  classId: number
  leaderId?: number
  createdAt: string
  updatedAt?: string
}

export interface GroupQuery {
  classId?: number
}

export interface GroupCreateData {
  name: string
  description?: string
  classId: number
}

export type GroupUpdateData = Partial<GroupCreateData>

export interface GroupMember {
  id: number
  username: string
  realName: string
  studentNo?: string
  role: string
  createdAt: string
}

// ========== API 方法 ==========

/** 获取小组列表（后端不支持分页，按 classId 过滤） */
export function getGroupList(params?: GroupQuery) {
  return request.get<any, GroupItem[]>('/api/groups', { params })
}

/** 获取小组详情 */
export function getGroupById(id: number) {
  return request.get<any, GroupItem>(`/api/groups/${id}`)
}

/** 创建小组 */
export function createGroup(data: GroupCreateData) {
  return request.post<any, GroupItem>('/api/groups', data)
}

/** 更新小组 */
export function updateGroup(id: number, data: GroupUpdateData) {
  return request.post<any, GroupItem>(`/api/groups/${id}/update`, data)
}

/** 删除小组 */
export function deleteGroup(id: number) {
  return request.post<any, void>(`/api/groups/${id}/delete`)
}

/** 获取小组成员列表 */
export function getGroupMembers(id: number) {
  return request.get<any, GroupMember[]>(`/api/groups/${id}/members`)
}

/** 添加小组成员 */
export function addGroupMember(groupId: number, userId: number) {
  return request.post<any, void>(`/api/groups/${groupId}/members`, { userId })
}

/** 移除小组成员 */
export function removeGroupMember(groupId: number, userId: number) {
  return request.post<any, void>(`/api/groups/${groupId}/members/${userId}/remove`)
}
