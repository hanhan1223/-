import request from '@/utils/request'
import type { TaskStatus } from './task'

// ========== 类型定义 ==========

export interface TaskRecordItem {
  id: number
  taskId: number
  userId: number
  remark?: string
  status: TaskStatus
  reviewed: boolean
  reviewedBy?: number
  startedAt?: string
  completedAt?: string
  createdAt: string
  updatedAt?: string
}

// ========== API 方法 ==========

/** 获取我的执行记录 */
export function getMyRecords(params: { page: number; size: number }) {
  return request.get<any, { records: TaskRecordItem[]; total: number }>('/api/records/my', { params })
}

/** 获取任务的执行记录列表 */
export function getRecordsByTask(taskId: number, params: { page: number; size: number }) {
  return request.get<any, { records: TaskRecordItem[]; total: number }>(`/api/records/task/${taskId}`, { params })
}

/** 更新记录状态 */
export function updateRecordStatus(id: number, status: TaskStatus) {
  return request.post<any, void>(`/api/records/${id}/status`, null, { params: { status } })
}

/** 添加备注 */
export function addRecordRemark(id: number, remark: string) {
  return request.post<any, void>(`/api/records/${id}/remark`, null, { params: { remark } })
}

/** 审核记录 */
export function reviewRecord(id: number) {
  return request.post<any, void>(`/api/records/${id}/review`)
}
