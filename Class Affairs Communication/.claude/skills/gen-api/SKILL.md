---
name: gen-api
description: 根据后端 Controller 生成前端 API 请求文件（TypeScript + Axios）
disable-model-invocation: true
---

## 用法

用户通过 `/gen-api <controller名>` 调用，例如：
- `/gen-api task` — 根据 TaskController 生成 `src/api/task.ts`
- `/gen-api all` — 生成全部 Controller 对应的 API 文件

## 工作流程

1. 读取 `classtask-backend/src/main/java/com/classtask/controller/` 下的目标 Controller
2. 解析 `@RequestMapping`、`@GetMapping`、`@PostMapping` 映射路径
3. 解析方法参数（`@RequestBody`、`@PathVariable`、`@RequestParam`）
4. 读取对应的 Request/Response DTO 生成 TypeScript 类型
5. 输出到前端 `src/api/<module>.ts`

## 生成规则

### 路径映射
- 后端 `/api/tasks` → 前端 `/api/task`（去掉复数，保持简洁）
- `@PathVariable {id}` → 模板字符串 `` `/api/task/${id}` ``
- `@RequestParam` → `params` 对象

### HTTP 方法映射
- `@GetMapping` → `request.get()`
- `@PostMapping`（创建）→ `request.post()`
- `@PostMapping("/{id}/update")` → `request.post()` with path param
- `@PostMapping("/{id}/delete")` → `request.post()` with path param

### 类型生成
- 读取后端 Response DTO → 生成 TS `interface`
- 读取后端 Request DTO → 生成 TS `interface`
- Java `Long` → `number`
- Java `String` → `string`
- Java `LocalDateTime` → `string`
- Java `List<T>` → `T[]`
- Java `PageResponse<T>` → `{ records: T[]; total: number }`

## 输出模板

```ts
import request from '@/utils/request'

// === 类型定义 ===

export interface XxxItem {
  id: number
  title: string
  // ... 从 Response DTO 映射
  createdAt: string
}

export interface XxxQuery {
  classId?: number
  keyword?: string
  page: number
  size: number
}

export interface XxxCreateRequest {
  title: string
  // ... 从 Request DTO 映射
}

// === API 方法 ===

export function getXxxList(params: XxxQuery) {
  return request.get<{ records: XxxItem[]; total: number }>('/api/xxx', { params })
}

export function getXxxById(id: number) {
  return request.get<XxxItem>(`/api/xxx/${id}`)
}

export function createXxx(data: XxxCreateRequest) {
  return request.post<XxxItem>('/api/xxx', data)
}

export function updateXxx(id: number, data: Partial<XxxCreateRequest>) {
  return request.post<XxxItem>(`/api/xxx/${id}/update`, data)
}

export function deleteXxx(id: number) {
  return request.post(`/api/xxx/${id}/delete`)
}
```

## 注意事项

- 使用项目已有的 `request` 实例（`@/utils/request`），不要创建新的 Axios 实例
- 所有接口返回类型与后端 `ApiResponse<T>` 对齐，`request` 封装应自动解包 `data`
- TypeScript 接口字段名使用 camelCase，与后端 JSON 序列化一致
- 如果后端有枚举字段（如 `TaskStatus`），生成对应的 TS 联合类型
- 后端 API 地址: `http://14.103.124.109:8085`
