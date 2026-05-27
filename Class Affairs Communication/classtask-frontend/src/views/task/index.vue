<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { message, Modal } from 'ant-design-vue'
import dayjs, { type Dayjs } from 'dayjs'
import { getTaskList, createTask, updateTask, deleteTask, updateTaskStatus } from '@/api/task'

const query = reactive({
  page: 1,
  size: 10,
  classId: undefined as number | undefined,
  keyword: '',
  status: undefined as string | undefined,
  priority: undefined as string | undefined
})

const tableData = ref<any[]>([])
const total = ref(0)
const loading = ref(false)
const formVisible = ref(false)
const statusVisible = ref(false)
const isEdit = ref(false)
const statusRow = ref<any>(null)

const formData = reactive({
  id: undefined as number | undefined,
  title: '',
  description: '',
  category: undefined as string | undefined,
  priority: undefined as string | undefined,
  assignMode: undefined as string | undefined,
  deadline: null as Dayjs | null,
  classId: undefined as number | undefined
})

const statusForm = reactive({
  status: undefined as string | undefined
})

const columns = [
  { title: 'ID', dataIndex: 'id', width: 80 },
  { title: '标题', dataIndex: 'title', width: 180, ellipsis: true },
  { title: '类别', dataIndex: 'category', width: 100 },
  { title: '优先级', dataIndex: 'priority', width: 100 },
  { title: '状态', dataIndex: 'status', width: 120 },
  { title: '截止时间', dataIndex: 'deadline', width: 180 },
  { title: '操作', key: 'action', width: 220, fixed: 'right' as const }
]

const categoryOptions = [
  { label: '作业', value: 'HOMEWORK' },
  { label: '值班', value: 'DUTY' },
  { label: '活动', value: 'ACTIVITY' },
  { label: '通知', value: 'NOTICE' }
]

const priorityOptions = [
  { label: '低', value: 'LOW' },
  { label: '中', value: 'MEDIUM' },
  { label: '高', value: 'HIGH' },
  { label: '紧急', value: 'URGENT' }
]

const statusOptions = [
  { label: '待处理', value: 'PENDING' },
  { label: '进行中', value: 'IN_PROGRESS' },
  { label: '已完成', value: 'COMPLETED' },
  { label: '已逾期', value: 'OVERDUE' }
]

const assignModeOptions = [
  { label: '全班', value: 'WHOLE_CLASS' },
  { label: '小组', value: 'GROUP' },
  { label: '个人', value: 'INDIVIDUAL' }
]

const priorityColorMap: Record<string, string> = {
  LOW: 'default',
  MEDIUM: 'processing',
  HIGH: 'warning',
  URGENT: 'error'
}

const statusColorMap: Record<string, string> = {
  PENDING: 'default',
  IN_PROGRESS: 'processing',
  COMPLETED: 'success',
  OVERDUE: 'error'
}

const handleQuery = async () => {
  loading.value = true
  try {
    const params: any = {
      page: query.page,
      size: query.size
    }
    if (query.classId) params.classId = query.classId
    if (query.keyword) params.keyword = query.keyword
    if (query.status) params.status = query.status
    if (query.priority) params.priority = query.priority
    const res: any = await getTaskList(params)
    tableData.value = res.records || []
    total.value = res.total || 0
  } catch {
    // handled by interceptor
  } finally {
    loading.value = false
  }
}

const resetForm = () => {
  formData.id = undefined
  formData.title = ''
  formData.description = ''
  formData.category = undefined
  formData.priority = undefined
  formData.assignMode = undefined
  formData.deadline = null
  formData.classId = undefined
}

const handleAdd = () => {
  resetForm()
  isEdit.value = false
  formVisible.value = true
}

const handleEdit = (row: any) => {
  isEdit.value = true
  formData.id = row.id
  formData.title = row.title
  formData.description = row.description || ''
  formData.category = row.category
  formData.priority = row.priority
  formData.assignMode = row.assignMode
  formData.deadline = row.deadline ? dayjs(row.deadline) : null
  formData.classId = row.classId
  formVisible.value = true
}

const handleDelete = async (id: number) => {
  try {
    await deleteTask(id)
    message.success('删除成功')
    handleQuery()
  } catch {
    // handled by interceptor
  }
}

const handleSubmit = async () => {
  if (!formData.title) {
    message.warning('请输入标题')
    return
  }
  try {
    if (isEdit.value) {
      await updateTask(formData.id!, {
        title: formData.title,
        description: formData.description,
        category: formData.category as any,
        priority: formData.priority as any,
        assignMode: formData.assignMode as any,
        deadline: formData.deadline ? formData.deadline.format('YYYY-MM-DDTHH:mm:ss') : undefined
      })
      message.success('更新成功')
    } else {
      await createTask({
        title: formData.title,
        description: formData.description,
        category: formData.category as any,
        priority: formData.priority as any,
        assignMode: formData.assignMode as any,
        classId: formData.classId!,
        deadline: formData.deadline ? formData.deadline.format('YYYY-MM-DDTHH:mm:ss') : undefined
      })
      message.success('新增成功')
    }
    formVisible.value = false
    handleQuery()
  } catch {
    // handled by interceptor
  }
}

const handleUpdateStatus = (row: any) => {
  statusRow.value = row
  statusForm.status = row.status
  statusVisible.value = true
}

const handleStatusSubmit = async () => {
  if (!statusForm.status) {
    message.warning('请选择状态')
    return
  }
  try {
    await updateTaskStatus(statusRow.value.id, statusForm.status as any)
    message.success('状态更新成功')
    statusVisible.value = false
    handleQuery()
  } catch {
    // handled by interceptor
  }
}

const handlePageChange = (page: number, pageSize: number) => {
  query.page = page
  query.size = pageSize
  handleQuery()
}

onMounted(() => handleQuery())
</script>

<template>
  <div class="task-page">
    <a-card :bordered="false" class="search-card">
      <a-form layout="inline">
        <a-form-item label="班级ID">
          <a-input-number v-model:value="query.classId" placeholder="班级ID" style="width: 120px" />
        </a-form-item>
        <a-form-item label="关键字">
          <a-input v-model:value="query.keyword" placeholder="搜索标题" allow-clear style="width: 160px" />
        </a-form-item>
        <a-form-item label="状态">
          <a-select v-model:value="query.status" placeholder="全部状态" allow-clear style="width: 130px">
            <a-select-option v-for="item in statusOptions" :key="item.value" :value="item.value">
              {{ item.label }}
            </a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="优先级">
          <a-select v-model:value="query.priority" placeholder="全部优先级" allow-clear style="width: 130px">
            <a-select-option v-for="item in priorityOptions" :key="item.value" :value="item.value">
              {{ item.label }}
            </a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item>
          <a-space>
            <a-button type="primary" @click="handleQuery">查询</a-button>
            <a-button @click="handleAdd">新增</a-button>
          </a-space>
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
        :scroll="{ x: 1200 }"
        row-key="id"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.dataIndex === 'category'">
            <a-tag>{{ categoryOptions.find(c => c.value === record.category)?.label || record.category }}</a-tag>
          </template>
          <template v-if="column.dataIndex === 'priority'">
            <a-tag :color="priorityColorMap[record.priority]">
              {{ priorityOptions.find(p => p.value === record.priority)?.label || record.priority }}
            </a-tag>
          </template>
          <template v-if="column.dataIndex === 'status'">
            <a-tag :color="statusColorMap[record.status]">
              {{ statusOptions.find(s => s.value === record.status)?.label || record.status }}
            </a-tag>
          </template>
          <template v-if="column.key === 'action'">
            <a-space>
              <a @click="handleEdit(record)">编辑</a>
              <a @click="handleUpdateStatus(record)">更新状态</a>
              <a-popconfirm title="确认删除该任务？" @confirm="handleDelete(record.id)">
                <a style="color: #ff4d4f">删除</a>
              </a-popconfirm>
            </a-space>
          </template>
        </template>
      </a-table>
    </a-card>

    <!-- 新增/编辑弹窗 -->
    <a-modal v-model:open="formVisible" :title="isEdit ? '编辑任务' : '新增任务'" @ok="handleSubmit" :width="600">
      <a-form :model="formData" :label-col="{ span: 5 }">
        <a-form-item label="标题" required>
          <a-input v-model:value="formData.title" placeholder="请输入标题" />
        </a-form-item>
        <a-form-item label="描述">
          <a-textarea v-model:value="formData.description" placeholder="请输入描述" :rows="3" />
        </a-form-item>
        <a-form-item label="类别">
          <a-select v-model:value="formData.category" placeholder="请选择类别" allow-clear>
            <a-select-option v-for="item in categoryOptions" :key="item.value" :value="item.value">
              {{ item.label }}
            </a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="优先级">
          <a-select v-model:value="formData.priority" placeholder="请选择优先级" allow-clear>
            <a-select-option v-for="item in priorityOptions" :key="item.value" :value="item.value">
              {{ item.label }}
            </a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="指派模式">
          <a-select v-model:value="formData.assignMode" placeholder="请选择指派模式" allow-clear>
            <a-select-option v-for="item in assignModeOptions" :key="item.value" :value="item.value">
              {{ item.label }}
            </a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="截止时间">
          <a-date-picker v-model:value="formData.deadline" show-time format="YYYY-MM-DD HH:mm:ss" placeholder="请选择截止时间" style="width: 100%" />
        </a-form-item>
        <a-form-item label="班级ID">
          <a-input-number v-model:value="formData.classId" placeholder="请输入班级ID" style="width: 100%" />
        </a-form-item>
      </a-form>
    </a-modal>

    <!-- 更新状态弹窗 -->
    <a-modal v-model:open="statusVisible" title="更新任务状态" @ok="handleStatusSubmit">
      <a-form :model="statusForm" :label-col="{ span: 6 }">
        <a-form-item label="状态" required>
          <a-select v-model:value="statusForm.status" placeholder="请选择状态">
            <a-select-option v-for="item in statusOptions" :key="item.value" :value="item.value">
              {{ item.label }}
            </a-select-option>
          </a-select>
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<style scoped>
.task-page {
  padding: 16px;
}
.search-card {
  margin-bottom: 16px;
}
</style>
