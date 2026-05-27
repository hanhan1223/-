import request from '@/utils/request'

// ========== 枚举 ==========

/** 任务分类 */
export type TaskCategory = 'HOMEWORK' | 'DUTY' | 'ACTIVITY' | 'NOTICE'

/** 任务优先级 */
export type TaskPriority = 'LOW' | 'MEDIUM' | 'HIGH' | 'URGENT'

/** 任务状态 */
export type TaskStatus = 'PENDING' | 'IN_PROGRESS' | 'COMPLETED' | 'OVERDUE'

/** 分配模式 */
export type AssignMode = 'WHOLE_CLASS' | 'GROUP' | 'INDIVIDUAL'

// ========== 类型定义 ==========

export interface TaskItem {
  id: number
  title: string
  description?: string
  category: TaskCategory
  priority: TaskPriority
  status: TaskStatus
  assignMode: AssignMode
  classId: number
  publisherId: number
  deadline?: string
  startedAt?: string
  completedAt?: string
  createdAt: string
  updatedAt?: string
}

export interface TaskQuery {
  classId?: number
  category?: TaskCategory
  status?: TaskStatus
  priority?: TaskPriority
  keyword?: string
  page: number
  size: number
}

export interface TaskCreateData {
  title: string
  description?: string
  category: TaskCategory
  priority?: TaskPriority
  assignMode?: AssignMode
  classId: number
  deadline?: string
}

export type TaskUpdateData = Partial<Omit<TaskCreateData, 'classId'>>

// ========== API 方法 ==========

/** 获取任务列表 */
export function getTaskList(params: TaskQuery) {
  return request.get<any, { records: TaskItem[]; total: number }>('/api/tasks', { params })
}

/** 获取任务详情 */
export function getTaskById(id: number) {
  return request.get<any, TaskItem>(`/api/tasks/${id}`)
}

/** 创建任务 */
export function createTask(data: TaskCreateData) {
  return request.post<any, TaskItem>('/api/tasks', data)
}

/** 更新任务 */
export function updateTask(id: number, data: TaskUpdateData) {
  return request.post<any, TaskItem>(`/api/tasks/${id}/update`, data)
}

/** 删除任务 */
export function deleteTask(id: number) {
  return request.post<any, void>(`/api/tasks/${id}/delete`)
}

/** 更新任务状态 */
export function updateTaskStatus(id: number, status: TaskStatus) {
  return request.post<any, void>(`/api/tasks/${id}/status`, null, { params: { status } })
}
