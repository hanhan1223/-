<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { listNotifications, markAsRead, markAllAsRead, type NotificationVO } from '@/api/notification'

const query = reactive({ page: 1, size: 10 })
const keyword = ref('')
const tableData = ref<NotificationVO[]>([])
const total = ref(0)
const loading = ref(false)

const columns = [
  { title: 'ID', dataIndex: 'id', width: 80 },
  { title: '标题', dataIndex: 'title', width: 200 },
  { title: '内容', dataIndex: 'content', width: 300 },
  { title: '类型', dataIndex: 'type', width: 120 },
  {
    title: '是否已读',
    dataIndex: 'isRead',
    width: 100,
    customRender: ({ text }: { text: number }) => (text === 1 ? '已读' : '未读')
  },
  { title: '创建时间', dataIndex: 'createdAt', width: 180 },
  { title: '操作', key: 'action', width: 150, fixed: 'right' as const }
]

const handleQuery = async () => {
  loading.value = true
  try {
    const res = await listNotifications({ page: query.page, size: query.size })
    tableData.value = res.records || []
    total.value = res.total || 0
  } finally {
    loading.value = false
  }
}

const handlePageChange = (page: number, pageSize: number) => {
  query.page = page
  query.size = pageSize
  handleQuery()
}

const handleMarkAsRead = async (id: number) => {
  try {
    await markAsRead(id)
    message.success('标记已读成功')
    handleQuery()
  } catch {
    // error handled by interceptor
  }
}

const handleMarkAllAsRead = async () => {
  try {
    await markAllAsRead()
    message.success('全部标记已读成功')
    handleQuery()
  } catch {
    // error handled by interceptor
  }
}

onMounted(() => handleQuery())
</script>

<template>
  <div class="notification-page">
    <a-card :bordered="false" class="search-card">
      <a-form layout="inline">
        <a-form-item>
          <a-input v-model:value="keyword" placeholder="搜索关键字" allow-clear />
        </a-form-item>
        <a-form-item>
          <a-button type="primary" @click="handleQuery">查询</a-button>
        </a-form-item>
        <a-form-item>
          <a-button @click="handleMarkAllAsRead">全部已读</a-button>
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
        :scroll="{ x: 1130 }"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'action'">
            <a-space>
              <a v-if="record.isRead === 0" @click="handleMarkAsRead(record.id)">标记已读</a>
              <span v-else style="color: #999">已读</span>
            </a-space>
          </template>
        </template>
      </a-table>
    </a-card>
  </div>
</template>

<style scoped>
.notification-page { padding: 16px; }
.search-card { margin-bottom: 16px; }
</style>
