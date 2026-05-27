import request from '@/utils/request'

// ========== 类型定义 ==========

export interface ClassItem {
  id: number
  name: string
  description?: string
  grade?: string
  department?: string
  adminId?: number
  status?: number
  createdAt: string
  updatedAt?: string
}

export interface ClassQuery {
  keyword?: string
}

export interface ClassCreateData {
  name: string
  description?: string
  grade?: string
  department?: string
}

export type ClassUpdateData = Partial<ClassCreateData>

export interface ClassMember {
  id: number
  username: string
  realName: string
  studentNo?: string
  role: string
  createdAt: string
}

// ========== API 方法 ==========

/** 获取班级列表（后端不支持分页，返回完整列表） */
export function getClassList(params?: ClassQuery) {
  return request.get<any, ClassItem[]>('/api/classes', { params })
}

/** 获取班级详情 */
export function getClassById(id: number) {
  return request.get<any, ClassItem>(`/api/classes/${id}`)
}

/** 创建班级 */
export function createClass(data: ClassCreateData) {
  return request.post<any, ClassItem>('/api/classes', data)
}

/** 更新班级 */
export function updateClass(id: number, data: ClassUpdateData) {
  return request.post<any, ClassItem>(`/api/classes/${id}/update`, data)
}

/** 删除班级 */
export function deleteClass(id: number) {
  return request.post<any, void>(`/api/classes/${id}/delete`)
}

/** 获取班级成员列表 */
export function getClassMembers(id: number) {
  return request.get<any, ClassMember[]>(`/api/classes/${id}/members`)
}

/** 添加班级成员 */
export function addClassMember(classId: number, userId: number) {
  return request.post<any, void>(`/api/classes/${classId}/members`, { userId })
}

/** 移除班级成员 */
export function removeClassMember(classId: number, userId: number) {
  return request.post<any, void>(`/api/classes/${classId}/members/${userId}/remove`)
}
