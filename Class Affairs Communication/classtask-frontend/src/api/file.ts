import request from '@/utils/request'

export interface FileVO {
  id: number
  taskId: number
  recordId: number
  originalName: string
  fileSize: number
  contentType: string
  uploadedBy: number
  createdAt: string
}

export interface PageResult<T> {
  records: T[]
  total: number
}

/** 上传文件 */
export function uploadFile(file: File, taskId?: number, recordId?: number) {
  const formData = new FormData()
  formData.append('file', file)
  if (taskId !== undefined) formData.append('taskId', String(taskId))
  if (recordId !== undefined) formData.append('recordId', String(recordId))
  return request.post<any, FileVO>('/api/files/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

/** 获取文件信息 */
export function getFile(id: number) {
  return request.get<any, FileVO>(`/api/files/${id}`)
}

/** 获取文件下载链接 */
export function getDownloadUrl(id: number) {
  return request.get<any, string>(`/api/files/${id}/url`)
}

/** 删除文件 */
export function deleteFile(id: number) {
  return request.post<any, void>(`/api/files/${id}/delete`)
}
