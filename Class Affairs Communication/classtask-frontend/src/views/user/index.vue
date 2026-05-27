<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { PlusOutlined } from '@ant-design/icons-vue'
import { listUsers, createUser, updateUser, disableUser, enableUser, type UserVO, type UserCreateDTO, type Role } from '@/api/user'

const query = reactive({ page: 1, size: 10 })
const keyword = ref('')
const roleFilter = ref<string | undefined>(undefined)
const tableData = ref<UserVO[]>([])
const total = ref(0)
const loading = ref(false)

// 弹窗相关
const modalVisible = ref(false)
const modalTitle = ref('新增用户')
const editingId = ref<number | null>(null)
const form = reactive<UserCreateDTO>({
  username: '',
  password: '',
  realName: '',
  studentNo: '',
  role: 'EXECUTOR',
  classId: undefined,
  phone: '',
  email: ''
})
const submitting = ref(false)

// 角色选项
const roleOptions = [
  { label: '管理员', value: 'ADMIN' },
  { label: '发布者', value: 'PUBLISHER' },
  { label: '执行者', value: 'EXECUTOR' }
]

const roleMap: Record<string, string> = { ADMIN: '管理员', PUBLISHER: '发布者', EXECUTOR: '执行者' }

const columns = [
  { title: 'ID', dataIndex: 'id', width: 80 },
  { title: '用户名', dataIndex: 'username', width: 120 },
  { title: '姓名', dataIndex: 'realName', width: 120 },
  {
    title: '角色',
    dataIndex: 'role',
    width: 100,
    customRender: ({ text }: { text: string }) => roleMap[text] || text
  },
  { title: '班级ID', dataIndex: 'classId', width: 100 },
  { title: '创建时间', dataIndex: 'createdAt', width: 180 },
  { title: '操作', key: 'action', width: 200, fixed: 'right' as const }
]

const handleQuery = async () => {
  loading.value = true
  try {
    const res = await listUsers({
      keyword: keyword.value || undefined,
      role: roleFilter.value,
      page: query.page,
      size: query.size
    })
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

const resetForm = () => {
  Object.assign(form, {
    username: '',
    password: '',
    realName: '',
    studentNo: '',
    role: 'EXECUTOR',
    classId: undefined,
    phone: '',
    email: ''
  })
}

const handleAdd = () => {
  modalTitle.value = '新增用户'
  editingId.value = null
  resetForm()
  modalVisible.value = true
}

const handleEdit = (record: UserVO) => {
  modalTitle.value = '编辑用户'
  editingId.value = record.id
  Object.assign(form, {
    username: record.username,
    password: '',
    realName: record.realName,
    studentNo: record.studentNo,
    role: record.role,
    classId: record.classId,
    phone: record.phone,
    email: record.email
  })
  modalVisible.value = true
}

const handleSubmit = async () => {
  submitting.value = true
  try {
    if (editingId.value) {
      await updateUser(editingId.value, form)
      message.success('更新成功')
    } else {
      await createUser(form)
      message.success('创建成功')
    }
    modalVisible.value = false
    handleQuery()
  } catch {
    // error handled by interceptor
  } finally {
    submitting.value = false
  }
}

const handleToggleStatus = async (record: UserVO) => {
  try {
    if (record.status === 1) {
      await disableUser(record.id)
      message.success('禁用成功')
    } else {
      await enableUser(record.id)
      message.success('启用成功')
    }
    handleQuery()
  } catch {
    // error handled by interceptor
  }
}

onMounted(() => handleQuery())
</script>

<template>
  <div class="user-page">
    <a-card :bordered="false" class="search-card">
      <a-form layout="inline">
        <a-form-item>
          <a-input v-model:value="keyword" placeholder="搜索用户名/姓名" allow-clear />
        </a-form-item>
        <a-form-item>
          <a-select
            v-model:value="roleFilter"
            :options="roleOptions"
            placeholder="选择角色"
            allow-clear
            style="width: 150px"
          />
        </a-form-item>
        <a-form-item>
          <a-button type="primary" @click="handleQuery">查询</a-button>
        </a-form-item>
        <a-form-item>
          <a-button type="primary" @click="handleAdd">
            <template #icon><PlusOutlined /></template>
            新增用户
          </a-button>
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
        :scroll="{ x: 900 }"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'action'">
            <a-space>
              <a @click="handleEdit(record)">编辑</a>
              <a-popconfirm
                :title="record.status === 1 ? '确认禁用该用户？' : '确认启用该用户？'"
                @confirm="handleToggleStatus(record)"
              >
                <a :style="{ color: record.status === 1 ? '#ff4d4f' : '#52c41a' }">
                  {{ record.status === 1 ? '禁用' : '启用' }}
                </a>
              </a-popconfirm>
            </a-space>
          </template>
        </template>
      </a-table>
    </a-card>

    <!-- 新增/编辑弹窗 -->
    <a-modal
      v-model:open="modalVisible"
      :title="modalTitle"
      :confirm-loading="submitting"
      @ok="handleSubmit"
      @cancel="modalVisible = false"
    >
      <a-form :label-col="{ span: 6 }" :wrapper-col="{ span: 16 }">
        <a-form-item label="用户名" required>
          <a-input v-model:value="form.username" placeholder="请输入用户名" :disabled="!!editingId" />
        </a-form-item>
        <a-form-item label="密码" :required="!editingId">
          <a-input-password v-model:value="form.password" :placeholder="editingId ? '不修改请留空' : '请输入密码'" />
        </a-form-item>
        <a-form-item label="姓名" required>
          <a-input v-model:value="form.realName" placeholder="请输入姓名" />
        </a-form-item>
        <a-form-item label="学号">
          <a-input v-model:value="form.studentNo" placeholder="请输入学号" />
        </a-form-item>
        <a-form-item label="角色">
          <a-select v-model:value="form.role" :options="roleOptions" placeholder="请选择角色" />
        </a-form-item>
        <a-form-item label="班级ID">
          <a-input-number v-model:value="form.classId" placeholder="请输入班级ID" style="width: 100%" />
        </a-form-item>
        <a-form-item label="手机号">
          <a-input v-model:value="form.phone" placeholder="请输入手机号" />
        </a-form-item>
        <a-form-item label="邮箱">
          <a-input v-model:value="form.email" placeholder="请输入邮箱" />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<style scoped>
.user-page { padding: 16px; }
.search-card { margin-bottom: 16px; }
</style>
