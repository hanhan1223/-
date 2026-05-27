---
name: gen-vue-page
description: 为班务通前端生成 Vue 3 + TypeScript + Ant Design Vue 标准页面组件（列表+表单+详情）
disable-model-invocation: true
---

## 用法

用户通过 `/gen-vue-page <模块名> [选项]` 调用，例如：
- `/gen-vue-page task` — 生成任务管理页面（列表+新增/编辑弹窗）
- `/gen-vue-page class --detail` — 生成班级管理页面（含详情页）
- `/gen-vue-page notification --no-form` — 只生成列表页，不需要表单

## 后端地址

API 基础地址: `http://14.103.124.109:8085`

## 支持的模块

| 模块 | 对应后端 API | 页面类型 |
|------|-------------|---------|
| task | /api/tasks | 列表 + 表单 + 详情 |
| class | /api/classes | 列表 + 表单 + 详情 |
| group | /api/groups | 列表 + 表单 + 详情 |
| assignment | /api/assignments | 列表 + 表单 |
| notification | /api/notifications | 列表 |
| file | /api/files | 列表 + 上传 |
| statistics | /api/statistics | 图表展示 |
| user | /api/users | 列表 + 表单 |

## 生成文件

```
src/views/<module>/
├── index.vue            # 列表页（主入口）
├── components/
│   ├── <Module>Form.vue # 新增/编辑表单弹窗
│   └── <Module>Detail.vue # 详情弹窗/页面（可选）
└── types.ts             # 模块类型定义
```

同时生成对应的 API 文件：
```
src/api/<module>.ts      # 接口请求封装
```

## 技术栈

- **框架**: Vue 3 + Composition API + `<script setup lang="ts">`
- **UI 库**: Ant Design Vue 4.x
- **HTTP**: Axios（统一封装）
- **状态**: Pinia
- **路由**: Vue Router 4
- **构建**: Vite 5

## 代码规范

### Vue 组件模板
```vue
<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { message, Modal } from 'ant-design-vue'
import { get<Xxx>List, create<Xxx>, update<Xxx>, delete<Xxx> } from '@/api/<module>'
import type { <Xxx>Item, <Xxx>Query } from './types'

// 查询条件
const query = reactive<<Xxx>Query>({
  classId: undefined,
  page: 1,
  size: 10
})

// 表格数据
const tableData = ref<<Xxx>Item[]>([])
const total = ref(0)
const loading = ref(false)

// 表单相关
const formVisible = ref(false)
const formData = reactive<Partial<<Xxx>Item>>({})
const isEdit = ref(false)

// 表格列定义
const columns = [
  { title: 'ID', dataIndex: 'id', width: 80 },
  // TODO: 添加业务字段列
  { title: '操作', key: 'action', width: 200, fixed: 'right' as const }
]

// 查询列表
const handleQuery = async () => {
  loading.value = true
  try {
    const { data } = await get<Xxx>List(query)
    tableData.value = data.records
    total.value = data.total
  } finally {
    loading.value = false
  }
}

// 新增
const handleAdd = () => {
  isEdit.value = false
  Object.assign(formData, {})
  formVisible.value = true
}

// 编辑
const handleEdit = (row: <Xxx>Item) => {
  isEdit.value = true
  Object.assign(formData, row)
  formVisible.value = true
}

// 删除
const handleDelete = (id: number) => {
  Modal.confirm({
    title: '确认删除？',
    async onOk() {
      await delete<Xxx>(id)
      message.success('删除成功')
      handleQuery()
    }
  })
}

// 提交表单
const handleSubmit = async () => {
  if (isEdit.value) {
    await update<Xxx>(formData.id!, formData)
    message.success('更新成功')
  } else {
    await create<Xxx>(formData)
    message.success('创建成功')
  }
  formVisible.value = false
  handleQuery()
}

// 分页变化
const handlePageChange = (page: number, pageSize: number) => {
  query.page = page
  query.size = pageSize
  handleQuery()
}

onMounted(() => handleQuery())
</script>

<template>
  <div class="<module>-page">
    <!-- 搜索栏 -->
    <a-card :bordered="false" class="search-card">
      <a-form layout="inline">
        <a-form-item label="关键字">
          <a-input v-model:value="query.keyword" placeholder="请输入" allow-clear />
        </a-form-item>
        <a-form-item>
          <a-space>
            <a-button type="primary" @click="handleQuery">查询</a-button>
            <a-button @click="handleAdd">新增</a-button>
          </a-space>
        </a-form-item>
      </a-form>
    </a-card>

    <!-- 表格 -->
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
          <template v-if="column.key === 'action'">
            <a-space>
              <a @click="handleEdit(record)">编辑</a>
              <a-popconfirm title="确认删除？" @confirm="handleDelete(record.id)">
                <a style="color: #ff4d4f">删除</a>
              </a-popconfirm>
            </a-space>
          </template>
        </template>
      </a-table>
    </a-card>

    <!-- 表单弹窗 -->
    <<Xxx>Form v-model:open="formVisible" :data="formData" :is-edit="isEdit" @success="handleQuery" />
  </div>
</template>

<style scoped>
.<module>-page {
  padding: 16px;
}
.search-card {
  margin-bottom: 16px;
}
</style>
```

### API 封装模板
```ts
import request from '@/utils/request'
import type { <Xxx>Item, <Xxx>Query } from '@/views/<module>/types'

export function get<Xxx>List(params: <Xxx>Query) {
  return request.get<{ records: <Xxx>Item[]; total: number }>('/api/<module>', { params })
}

export function get<Xxx>ById(id: number) {
  return request.get<<Xxx>Item>(`/api/<module>/${id}`)
}

export function create<Xxx>(data: Partial<<Xxx>Item>) {
  return request.post<<Xxx>Item>('/api/<module>', data)
}

export function update<Xxx>(id: number, data: Partial<<Xxx>Item>) {
  return request.post<<Xxx>Item>(`/api/<module>/${id}/update`, data)
}

export function delete<Xxx>(id: number) {
  return request.post(`/api/<module>/${id}/delete`)
}
```

### 类型定义模板
```ts
export interface <Xxx>Item {
  id: number
  // TODO: 业务字段
  createdAt: string
  updatedAt: string
}

export interface <Xxx>Query {
  classId?: number
  keyword?: string
  page: number
  size: number
}
```

## 注意事项

- 使用 `<script setup lang="ts">` 语法，不用 Options API
- UI 组件使用 Ant Design Vue 4.x（`a-` 前缀）
- 列表查询和删除使用 `async/await`
- 表单校验使用 Ant Design Vue 的 `a-form` rules
- 分页参数与后端 `PageResponse` 对齐（page 从 1 开始）
- 操作列固定在右侧 `fixed: 'right'`
- 所有 API 路径与后端 Controller 映射一致
- 删除确认使用 `a-popconfirm`，二次确认使用 `Modal.confirm`
- 后端 API 地址: `http://14.103.124.109:8085`
