---
name: setup-dev
description: 检查并搭建班务通后端开发环境（JDK 21、Maven、MySQL、Redis）
disable-model-invocation: true
---

## 检查清单

依次检查以下环境，报告状态并给出修复建议：

### 1. Java 21
```bash
java -version 2>&1
```
- 期望: openjdk 21.x
- 如果未安装: 提示下载 Adoptium/Temurin JDK 21
- 如果版本不对: 提示切换版本

### 2. Maven
```bash
mvn -version 2>&1
```
- 期望: Apache Maven 3.9+
- 如果未安装: 提示通过包管理器安装或下载

### 3. MySQL 8.0
```bash
mysql --version 2>&1
```
- 期望: mysql Ver 8.0+
- 尝试连接: `mysql -u root -e "SELECT VERSION();" 2>&1`
- 如果连接失败: 提示启动 MySQL 服务或检查密码

### 4. Redis
```bash
redis-cli ping 2>&1
```
- 期望: PONG
- 如果失败: 提示启动 Redis 服务

### 5. 创建数据库
如果 MySQL 连接成功，执行：
```sql
CREATE DATABASE IF NOT EXISTS classtask
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;
```

### 6. 创建项目目录结构
按照后端实现计划中的结构，创建 Maven 项目骨架目录。

## 输出格式

```
## 环境检查结果

| 组件 | 状态 | 版本 |
|------|------|------|
| JDK  | ✅/❌ | 21.x |
| Maven| ✅/❌ | 3.9.x |
| MySQL| ✅/❌ | 8.0.x |
| Redis| ✅/❌ | x.x |

### 待修复项
- [ ] 具体修复步骤
```
