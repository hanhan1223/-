<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { getClassList, createClass, updateClass, deleteClass, getClassMembers, addClassMember, removeClassMember, type ClassItem, type ClassMember } from '@/api/class'

const keyword = ref('')
const tableData = ref<ClassItem[]>([])
const loading = ref(false)
const formVisible = ref(false)
const isEdit = ref(false)
const memberVisible = ref(false)
const memberList = ref<ClassMember[]>([])
const memberLoading = ref(false)
const currentClassId = ref<number | undefined>(undefined)
const addMemberVisible = ref(false)
const newMemberUserId = ref<number | undefined>(undefined)

const formData = reactive({
  id: undefined as number | undefined,
  name: '',
  description: '',
  grade: '',
  department: ''
})

const columns = [
  { title: 'ID', dataIndex: 'id', width: 80 },
  { title: '班级名称', dataIndex: 'name', width: 200 },
  { title: '描述', dataIndex: 'description', width: 300, ellipsis: true },
  { title: '创建时间', dataIndex: 'createdAt', width: 180 },
  { title: '操作', key: 'action', width: 220, fixed: 'right' as const }
]

const memberColumns = [
  { title: 'ID', dataIndex: 'id', width: 80 },
  { title: '用户名', dataIndex: 'username', width: 120 },
  { title: '姓名', dataIndex: 'realName', width: 120 },
  { title: '学号', dataIndex: 'studentNo', width: 120 },
  { title: '角色', dataIndex: 'role', width: 100 },
  { title: '操作', key: 'action', width: 100, fixed: 'right' as const }
]

const handleQuery = async () => {
  loading.value = true
  try {
    const res = await getClassList({ keyword: keyword.value || undefined })
    tableData.value = Array.isArray(res) ? res : []
  } catch {
    // handled by interceptor
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  isEdit.value = false
  Object.assign(formData, { id: undefined, name: '', description: '', grade: '', department: '' })
  formVisible.value = true
}

const handleEdit = (row: ClassItem) => {
  isEdit.value = true
  Object.assign(formData, {
    id: row.id,
    name: row.name,
    description: row.description || '',
    grade: row.grade || '',
    department: row.department || ''
  })
  formVisible.value = true
}

const handleDelete = async (id: number) => {
  await deleteClass(id)
  message.success('删除成功')
  handleQuery()
}

const handleSubmit = async () => {
  if (!formData.name) {
    message.warning('请输入班级名称')
    return
  }
  if (isEdit.value && formData.id) {
    await updateClass(formData.id, { name: formData.name, description: formData.description, grade: formData.grade, department: formData.department })
    message.success('更新成功')
  } else {
    await createClass({ name: formData.name, description: formData.description, grade: formData.grade, department: formData.department })
    message.success('创建成功')
  }
  formVisible.value = false
  handleQuery()
}

const handleViewMembers = async (row: ClassItem) => {
  currentClassId.value = row.id
  memberVisible.value = true
  memberLoading.value = true
  try {
    const res = await getClassMembers(row.id)
    memberList.value = Array.isArray(res) ? res : []
  } catch {
    memberList.value = []
  } finally {
    memberLoading.value = false
  }
}

const handleOpenAddMember = () => {
  newMemberUserId.value = undefined
  addMemberVisible.value = true
}

const handleAddMember = async () => {
  if (!newMemberUserId.value || !currentClassId.value) {
    message.warning('请输入用户ID')
    return
  }
  try {
    await addClassMember(currentClassId.value, newMemberUserId.value)
    message.success('添加成功')
    addMemberVisible.value = false
    const res = await getClassMembers(currentClassId.value)
    memberList.value = Array.isArray(res) ? res : []
  } catch {
    // handled by interceptor
  }
}

const handleRemoveMember = async (userId: number) => {
  if (!currentClassId.value) return
  try {
    await removeClassMember(currentClassId.value, userId)
    message.success('移除成功')
    const res = await getClassMembers(currentClassId.value)
    memberList.value = Array.isArray(res) ? res : []
  } catch {
    // handled by interceptor
  }
}

onMounted(() => handleQuery())
</script>

<template>
  <div class="class-page">
    <a-card :bordered="false" class="search-card">
      <a-form layout="inline">
        <a-form-item label="关键字">
          <a-input v-model:value="keyword" placeholder="搜索班级名称" allow-clear />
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
        row-key="id"
        :scroll="{ x: 1000 }"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'action'">
            <a-space>
              <a @click="handleViewMembers(record)">成员</a>
              <a @click="handleEdit(record)">编辑</a>
              <a-popconfirm title="确认删除？" @confirm="handleDelete(record.id)">
                <a style="color: #ff4d4f">删除</a>
              </a-popconfirm>
            </a-space>
          </template>
        </template>
      </a-table>
    </a-card>

    <!-- 新增/编辑弹窗 -->
    <a-modal v-model:open="formVisible" :title="isEdit ? '编辑班级' : '新增班级'" @ok="handleSubmit">
      <a-form :model="formData" :label-col="{ span: 6 }">
        <a-form-item label="班级名称" required>
          <a-input v-model:value="formData.name" placeholder="请输入班级名称" />
        </a-form-item>
        <a-form-item label="描述">
          <a-textarea v-model:value="formData.description" placeholder="请输入描述" :rows="3" />
        </a-form-item>
        <a-form-item label="年级">
          <a-input v-model:value="formData.grade" placeholder="请输入年级" />
        </a-form-item>
        <a-form-item label="院系">
          <a-input v-model:value="formData.department" placeholder="请输入院系" />
        </a-form-item>
      </a-form>
    </a-modal>

    <!-- 成员列表弹窗 -->
    <a-modal v-model:open="memberVisible" title="班级成员" :width="700" :footer="null">
      <div style="margin-bottom: 16px; text-align: right">
        <a-button type="primary" @click="handleOpenAddMember">添加成员</a-button>
      </div>
      <a-table
        :loading="memberLoading"
        :data-source="memberList"
        :columns="memberColumns"
        row-key="id"
        :pagination="false"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'action'">
            <a-popconfirm title="确认移除该成员？" @confirm="handleRemoveMember(record.id)">
              <a style="color: #ff4d4f">移除</a>
            </a-popconfirm>
          </template>
        </template>
      </a-table>
    </a-modal>

    <!-- 添加成员弹窗 -->
    <a-modal v-model:open="addMemberVisible" title="添加成员" @ok="handleAddMember">
      <a-form :label-col="{ span: 6 }">
        <a-form-item label="用户ID" required>
          <a-input-number v-model:value="newMemberUserId" placeholder="请输入用户ID" style="width: 100%" />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<style scoped>
.class-page { padding: 16px; }
.search-card { margin-bottom: 16px; }
</style>
