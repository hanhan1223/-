# 班务通 (ClassTask) 后端

## 技术栈
- Java 21 + Spring Boot 3.4.x
- MyBatis-Plus (ORM)
- MySQL 8.0 + Redis
- JWT (JJWT 0.12.x) + Spring Security
- Maven 构建

## 项目结构
```
classtask-backend/
├── pom.xml
├── src/main/java/com/classtask/
│   ├── ClassTaskApplication.java
│   ├── config/          # Redis、MyBatis、CORS、OpenAPI 配置
│   ├── security/        # JWT、SecurityConfig、过滤器
│   ├── controller/      # 8 个 Controller
│   ├── service/         # 11 个 Service + impl/
│   ├── mapper/          # 7 个 Mapper 接口
│   ├── model/
│   │   ├── entity/      # 9 个实体类
│   │   ├── dto/request/ # 请求 DTO
│   │   ├── dto/response/# 响应 DTO
│   │   └── enums/       # 5 个枚举
│   ├── exception/       # 全局异常处理
│   ├── interceptor/     # 限流拦截器
│   └── util/            # 工具类
├── src/main/resources/
│   ├── application.yml
│   └── mapper/          # MyBatis XML
└── src/test/java/com/classtask/
```

## 数据库
- 9 张表: class_info, user, group_info, group_member, task, assignment, task_record, file_attachment, notification
- 逻辑外键，不在数据库层建 FK 约束
- 外键列建普通索引加速 JOIN

## 角色模型
- ADMIN (老师): 全部权限
- PUBLISHER (班委): 创建/编辑/指派/审核任务
- EXECUTOR (同学): 查看已指派任务、更新状态

## 编码规范
- Controller 返回统一格式: `{ "code": 200, "message": "success", "data": {...} }`
- 使用 `@Valid` 校验请求参数
- Service 层处理业务逻辑，Controller 层只做参数接收和响应封装
- MyBatis XML 中必须使用 `#{}`，禁止 `${}`
- 密码必须 BCrypt 加密，禁止明文存储

## 实现阶段
Phase 1: 基础框架 (Security + JWT + Auth)
Phase 2: 核心 CRUD (Task + Class + Group + File)
Phase 3: 指派与跟踪 (Assignment + TaskRecord)
Phase 4: 统计与提醒 (Statistics + Reminder + Redis 缓存)
Phase 5: 加固 (校验、CORS、Docker、文档)
