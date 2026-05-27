---
name: api-test
description: 根据 Controller 生成 curl 测试命令，验证 API 接口是否正常工作
disable-model-invocation: true
---

## 用法

用户通过 `/api-test <controller名>` 调用，例如：
- `/api-test task`
- `/api-test auth`
- `/api-test all` （生成全部 Controller 的测试命令）

## 工作流程

1. 读取指定 Controller 的源码
2. 解析所有 `@RequestMapping` / `@GetMapping` / `@PostMapping` 映射
3. 根据方法参数和 DTO 生成 curl 命令
4. 输出可直接复制执行的测试脚本

## 输出格式

```bash
#!/bin/bash
# API 测试脚本 - <模块名>
# 基础 URL: http://localhost:8080

# 先登录获取 Token
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}' | grep -o '"token":"[^"]*"' | cut -d'"' -f4)

echo "Token: $TOKEN"

# === <模块名> ===

# 1. <操作描述>
echo ">>> <操作描述>"
curl -s -X <METHOD> http://localhost:8080<路径> \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  <如果有请求体: -d '{...}'>
echo ""

# 2. ...
```

## 生成规则

- GET 请求不生成 `-d` 请求体
- POST 请求根据 Request DTO 生成示例 JSON
- 分页接口添加 `?page=1&size=10` 参数
- 路径变量 `{id}` 替换为 `1`（示例 ID）
- 需要权限的接口自动添加 `Authorization: Bearer $TOKEN` 头
- 每个请求前打印操作说明
- 生成的脚本保存到 `classtask-backend/api-test-<模块名>.sh`

## 示例

对于 `TaskController`，生成：
```bash
# 1. 创建任务
echo ">>> 创建任务"
curl -s -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"title":"测试任务","description":"测试描述","classId":1,"category":"HOMEWORK","priority":"MEDIUM"}'
echo ""

# 2. 查询任务列表
echo ">>> 查询任务列表"
curl -s "http://localhost:8080/api/tasks?page=1&size=10" \
  -H "Authorization: Bearer $TOKEN"
echo ""

# 3. 查询任务详情
echo ">>> 查询任务详情"
curl -s http://localhost:8080/api/tasks/1 \
  -H "Authorization: Bearer $TOKEN"
echo ""
```
