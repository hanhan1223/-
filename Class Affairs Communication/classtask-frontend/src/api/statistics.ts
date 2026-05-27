import request from '@/utils/request'

/** 班级概览 */
export interface ClassOverview {
  total: number
  pending: number
  inProgress: number
  completed: number
  overdue: number
  completionRate: number
}

/** 分类统计 */
export interface CategoryStat {
  category: string
  total: number
  completed: number
  overdue: number
}

/** 逾期统计 */
export interface OverdueStat {
  category: string
  overdueCount: number
}

/** 班级统计 */
export interface ClassStatistics {
  overview: ClassOverview
  byCategory: CategoryStat[]
  overdue: OverdueStat[]
}

/** 用户统计概览 */
export interface UserOverview {
  total: number
  pending: number
  inProgress: number
  completed: number
  overdue: number
}

/** 用户统计 */
export interface UserStatistics {
  overview: UserOverview
  byCategory: CategoryStat[]
}

/** 班级统计（含分类和逾期） */
export function getClassStatistics(classId: number) {
  return request.get<any, ClassStatistics>(`/api/statistics/class/${classId}`)
}

/** 按分类统计 */
export function getCategoryStatistics(classId: number) {
  return request.get<any, CategoryStat[]>(`/api/statistics/class/${classId}/category`)
}

/** 逾期统计 */
export function getOverdueStatistics(classId: number) {
  return request.get<any, OverdueStat[]>(`/api/statistics/class/${classId}/overdue`)
}

/** 个人统计 */
export function getMyStatistics() {
  return request.get<any, UserStatistics>('/api/statistics/my')
}
