import request from '@/utils/request'

// ========== 类型定义 ==========

export interface LoginData {
  username: string
  password: string
}

export interface RegisterData {
  username: string
  password: string
  realName: string
  studentNo?: string
}

export interface LoginResult {
  token: string
  refreshToken: string
  userId: number
  username: string
  realName: string
  role: string
  classId: number
}

export interface ChangePasswordData {
  oldPassword: string
  newPassword: string
}

// ========== API 方法 ==========

/** 登录 */
export function login(data: LoginData) {
  return request.post<any, LoginResult>('/api/auth/login', data)
}

/** 注册 */
export function register(data: RegisterData) {
  return request.post<any, any>('/api/auth/register', data)
}

/** 刷新 Token */
export function refreshToken(data: { refreshToken: string }) {
  return request.post<any, LoginResult>('/api/auth/refresh', data)
}

/** 修改密码 */
export function changePassword(data: ChangePasswordData) {
  return request.post<any, void>('/api/auth/change-password', data)
}

/** 退出登录 */
export function logout() {
  return request.post<any, void>('/api/auth/logout')
}

/** 获取当前用户信息 */
export function getCurrentUser() {
  return request.get<any, LoginResult>('/api/auth/me')
}
