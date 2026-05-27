import request from '@/utils/request'

export interface NotificationVO {
  id: number
  userId: number
  type: string
  title: string
  content: string
  taskId: number
  isRead: number
  createdAt: string
}

export interface PageResult<T> {
  records: T[]
  total: number
}

/** 查询我的通知 */
export function listNotifications(params: { unreadOnly?: boolean; page: number; size: number }) {
  return request.get<any, PageResult<NotificationVO>>('/api/notifications', { params })
}

/** 标记已读 */
export function markAsRead(id: number) {
  return request.post<any, void>(`/api/notifications/${id}/read`)
}

/** 全部已读 */
export function markAllAsRead() {
  return request.post<any, void>('/api/notifications/read-all')
}

/** 未读数量 */
export function getUnreadCount() {
  return request.get<any, number>('/api/notifications/unread-count')
}
