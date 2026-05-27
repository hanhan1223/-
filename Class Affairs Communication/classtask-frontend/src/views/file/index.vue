<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { UploadOutlined, DownloadOutlined, DeleteOutlined } from '@ant-design/icons-vue'
import { uploadFile, deleteFile, getDownloadUrl, type FileVO } from '@/api/file'

const query = reactive({ page: 1, size: 10 })
const keyword = ref('')
const tableData = ref<FileVO[]>([])
const total = ref(0)
const loading = ref(false)

const columns = [
  { title: 'ID', dataIndex: 'id', width: 80 },
  { title: '文件名', dataIndex: 'originalName', width: 250 },
  {
    title: '文件大小',
    dataIndex: 'fileSize',
    width: 120,
    customRender: ({ text }: { text: number }) => formatFileSize(text)
  },
  { title: '上传时间', dataIndex: 'createdAt', width: 180 },
  { title: '操作', key: 'action', width: 200, fixed: 'right' as const }
]

const formatFileSize = (bytes: number): string => {
  if (!bytes) return '0 B'
  const units = ['B', 'KB', 'MB', 'GB']
  let i = 0
  let size = bytes
  while (size >= 1024 && i < units.length - 1) {
    size /= 1024
    i++
  }
  return `${size.toFixed(2)} ${units[i]}`
}

// Note: Backend does not have a file list endpoint.
// The handleQuery function needs to be updated when the backend adds a list API.
const handleQuery = async () => {
  loading.value = true
  try {
    // 注意：后端没有文件列表接口，这里需要根据实际情况调整
    // 暂时使用空数据，实际应调用文件列表API
    tableData.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

const handlePageChange = (page: number, pageSize: number) => {
  query.page = page
  query.size = pageSize
  handleQuery()
}

const customUploadRequest = async (options: any) => {
  const { file, onSuccess, onError } = options
  try {
    const res = await uploadFile(file)
    onSuccess(res, file)
    message.success('上传成功')
    handleQuery()
  } catch (error) {
    onError(error)
    message.error('上传失败')
  }
}

const handleDownload = async (record: FileVO) => {
  try {
    const url = await getDownloadUrl(record.id)
    window.open(url, '_blank')
  } catch {
    // error handled by interceptor
  }
}

const handleDelete = async (id: number) => {
  try {
    await deleteFile(id)
    message.success('删除成功')
    handleQuery()
  } catch {
    // error handled by interceptor
  }
}

onMounted(() => handleQuery())
</script>

<template>
  <div class="file-page">
    <a-card :bordered="false" class="search-card">
      <a-form layout="inline">
        <a-form-item>
          <a-input v-model:value="keyword" placeholder="搜索文件名" allow-clear />
        </a-form-item>
        <a-form-item>
          <a-button type="primary" @click="handleQuery">查询</a-button>
        </a-form-item>
        <a-form-item>
          <a-upload
            :custom-request="customUploadRequest"
            :show-upload-list="false"
          >
            <a-button type="primary">
              <template #icon><UploadOutlined /></template>
              上传文件
            </a-button>
          </a-upload>
        </a-form-item>
      </a-form>
    </a-card>

    <a-card :bordered="false" class="table-card">
      <a-table
        :loading="loading"
        :data-source="tableData"
        :columns="columns"
        :pagination="{
          current: query.page,
          pageSize: query.size,
          total,
          showTotal: (t: number) => `共 ${t} 条`,
          onChange: handlePageChange
        }"
        row-key="id"
        :scroll="{ x: 830 }"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'action'">
            <a-space>
              <a @click="handleDownload(record)">
                <DownloadOutlined /> 下载
              </a>
              <a-popconfirm title="确认删除该文件？" @confirm="handleDelete(record.id)">
                <a style="color: #ff4d4f">
                  <DeleteOutlined /> 删除
                </a>
              </a-popconfirm>
            </a-space>
          </template>
        </template>
      </a-table>
    </a-card>
  </div>
</template>

<style scoped>
.file-page { padding: 16px; }
.search-card { margin-bottom: 16px; }
</style>
