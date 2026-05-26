---
name: commit
description: 基于当前 git diff 自动生成规范的 commit message
---

## 流程

1. 运行 `git status` 查看变更文件
2. 运行 `git diff --staged` 查看已暂存的变更（如果没有暂存内容，运行 `git diff` 查看未暂存变更，提示用户先 `git add`）
3. 分析变更内容，生成 commit message

## Commit Message 规范

使用 Conventional Commits 格式：

```
<type>(<scope>): <subject>

[body]
```

**Type 类型**:
- `feat`: 新功能
- `fix`: 修复 bug
- `refactor`: 重构（不改变行为）
- `style`: 格式调整（不影响代码逻辑）
- `docs`: 文档
- `test`: 测试
- `chore`: 构建、工具、依赖等

**Scope 范围** (根据项目模块):
- `auth`: 认证模块
- `task`: 任务模块
- `assign`: 指派模块
- `record`: 执行记录模块
- `file`: 文件模块
- `stats`: 统计模块
- `class`: 班级管理
- `group`: 小组管理
- `admin`: 管理员模块
- `config`: 配置相关
- `security`: 安全相关

**规则**:
- subject 不超过 50 个字符，中文或英文均可
- body 说明「为什么」而非「做了什么」
- 如果只有一个文件的小改动，省略 body

## 输出

直接生成 commit 命令供用户确认：
```bash
git commit -m "feat(auth): 实现 JWT 认证过滤器"
```

如果有多个不相关的变更，建议拆分为多次 commit。
