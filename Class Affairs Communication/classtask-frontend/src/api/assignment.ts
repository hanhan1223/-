import request from '@/utils/request'

// ========== 类型定义 ==========

export interface AssignmentItem {
  id: number
  taskId: number
  assigneeId: number
  groupId?: number
  assignMode: string
  assignedAt: string
  assignedBy: number
}

// ========== API 方法 ==========

/** 获取任务的指派列表 */
export function getAssignmentList(taskId: number) {
  return request.get<any, AssignmentItem[]>(`/api/tasks/${taskId}/assign`)
}

/** 指派给个人 */
export function assignToIndividual(taskId: number, userIds: number[]) {
  return request.post<any, AssignmentItem[]>(`/api/tasks/${taskId}/assign/individual`, { userIds })
}

/** 指派给小组 */
export function assignToGroup(taskId: number, groupIds: number[]) {
  return request.post<any, AssignmentItem[]>(`/api/tasks/${taskId}/assign/group`, { groupIds })
}

/** 指派给全班 */
export function assignToClass(taskId: number) {
  return request.post<any, AssignmentItem[]>(`/api/tasks/${taskId}/assign/class`)
}

/** 取消指派 */
export function cancelAssignment(taskId: number, assignmentId: number) {
  return request.post<any, void>(`/api/tasks/${taskId}/assign/${assignmentId}/cancel`)
}
