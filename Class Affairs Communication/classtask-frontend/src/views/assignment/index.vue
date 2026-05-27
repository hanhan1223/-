<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { getAssignmentList, cancelAssignment, type AssignmentItem } from '@/api/assignment'

const taskId = ref<number | undefined>(undefined)
const tableData = ref<AssignmentItem[]>([])
const loading = ref(false)

const columns = [
  { title: 'ID', dataIndex: 'id', width: 80 },
  { title: '任务ID', dataIndex: 'taskId', width: 120 },
  { title: '被指派人ID', dataIndex: 'assigneeId', width: 140 },
  { title: '小组ID', dataIndex: 'groupId', width: 120 },
  { title: '指派模式', dataIndex: 'assignMode', width: 120 },
  { title: '指派时间', dataIndex: 'assignedAt', width: 180 },
  { title: '操作', key: 'action', width: 120, fixed: 'right' as const }
]

const handleQuery = async () => {
  if (!taskId.value) {
    message.warning('请输入任务ID')
    return
  }
  loading.value = true
  try {
    const res = await getAssignmentList(taskId.value)
    tableData.value = Array.isArray(res) ? res : []
  } catch {
    // handled by interceptor
  } finally {
    loading.value = false
  }
}

const handleCancel = async (record: AssignmentItem) => {
  try {
    await cancelAssignment(record.taskId, record.id)
    message.success('取消指派成功')
    handleQuery()
  } catch {
    // handled by interceptor
  }
}

onMounted(() => {})
</script>

<template>
  <div class="assignment-page">
    <a-card :bordered="false" class="search-card">
      <a-form layout="inline">
        <a-form-item label="任务ID" required>
          <a-input-number v-model:value="taskId" placeholder="输入任务ID查询" style="width: 160px" />
        </a-form-item>
        <a-form-item>
          <a-button type="primary" @click="handleQuery">查询</a-button>
        </a-form-item>
      </a-form>
    </a-card>

    <a-card :bordered="false" class="table-card">
      <a-table
        :loading="loading"
        :data-source="tableData"
        :columns="columns"
        :scroll="{ x: 900 }"
        row-key="id"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'action'">
            <a-popconfirm title="确认取消该指派？" @confirm="handleCancel(record)">
              <a style="color: #ff4d4f">取消指派</a>
            </a-popconfirm>
          </template>
        </template>
      </a-table>
    </a-card>
  </div>
</template>

<style scoped>
.assignment-page { padding: 16px; }
.search-card { margin-bottom: 16px; }
</style>
