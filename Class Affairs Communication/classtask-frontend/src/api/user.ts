import request from '@/utils/request'

export type Role = 'ADMIN' | 'PUBLISHER' | 'EXECUTOR'

export interface UserVO {
  id: number
  username: string
  realName: string
  studentNo: string
  role: Role
  classId: number
  phone: string
  email: string
  avatarUrl: string
  status: number
  lastLoginAt: string
  createdAt: string
  updatedAt: string
}

export interface UserCreateDTO {
  username: string
  password: string
  realName: string
  studentNo?: string
  role?: Role
  classId?: number
  phone?: string
  email?: string
}

export interface PageResult<T> {
  records: T[]
  total: number
}

/** 用户列表 */
export function listUsers(params: { keyword?: string; classId?: number; role?: string; page: number; size: number }) {
  return request.get<any, PageResult<UserVO>>('/api/admin/users', { params })
}

/** 用户详情 */
export function getUser(id: number) {
  return request.get<any, UserVO>(`/api/admin/users/${id}`)
}

/** 创建用户 */
export function createUser(data: UserCreateDTO) {
  return request.post<any, UserVO>('/api/admin/users', data)
}

/** 更新用户 */
export function updateUser(id: number, data: Partial<UserCreateDTO>) {
  return request.post<any, UserVO>(`/api/admin/users/${id}/update`, data)
}

/** 变更角色 */
export function changeRole(id: number, role: string) {
  return request.post<any, UserVO>(`/api/admin/users/${id}/role`, null, { params: { role } })
}

/** 禁用用户 */
export function disableUser(id: number) {
  return request.post<any, void>(`/api/admin/users/${id}/disable`)
}

/** 启用用户 */
export function enableUser(id: number) {
  return request.post<any, void>(`/api/admin/users/${id}/enable`)
}
