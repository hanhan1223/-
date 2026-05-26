---
name: gen-mapper
description: 为班务通项目生成 MyBatis-Plus Mapper 接口和 XML 文件
disable-model-invocation: true
---

## 用法

用户通过 `/gen-mapper <表名>` 调用，例如：
- `/gen-mapper user`
- `/gen-mapper task`
- `/gen-mapper all` （生成全部 7 个 Mapper）

## 支持的表

根据项目数据库设计，支持以下表：

| 表名 | 实体类 | Mapper 接口 | XML 文件 |
|------|--------|-------------|----------|
| user | User.java | UserMapper.java | UserMapper.xml |
| class_info | ClassInfo.java | ClassMapper.java | ClassMapper.xml |
| group_info | GroupInfo.java | GroupMapper.java | GroupMapper.xml |
| group_member | GroupMember.java | GroupMemberMapper.java | GroupMemberMapper.xml |
| task | Task.java | TaskMapper.java | TaskMapper.xml |
| assignment | Assignment.java | AssignmentMapper.java | AssignmentMapper.xml |
| task_record | TaskRecord.java | TaskRecordMapper.java | TaskRecordMapper.xml |
| file_attachment | FileAttachment.java | FileAttachmentMapper.java | FileAttachmentMapper.xml |
| notification | Notification.java | NotificationMapper.java | NotificationMapper.xml |

## 生成规则

### 实体类 (Entity)
- 路径: `src/main/java/com/classtask/model/entity/`
- 使用 `@TableName` 注解
- 使用 `@TableId(type = IdType.AUTO)` 主键
- 使用 `@TableLogic` 标记 `deleted` 字段
- 使用 `@TableField(fill = FieldFill.INSERT)` 标记 `created_at`
- 使用 `@TableField(fill = FieldFill.INSERT_UPDATE)` 标记 `updated_at`
- 枚举字段使用 `@EnumValue` 注解

### Mapper 接口
- 路径: `src/main/java/com/classtask/mapper/`
- 继承 `BaseMapper<Entity>`
- 使用 `@Mapper` 注解
- 复杂查询方法声明为接口方法，对应 XML 实现

### Mapper XML
- 路径: `src/main/resources/mapper/`
- 包含基础 CRUD（由 MyBatis-Plus 自动生成，XML 中只写复杂查询）
- 根据后端实现计划中的索引设计，生成对应的查询方法

## 示例输出

### Entity 示例
```java
package com.classtask.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("task")
public class Task {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String description;
    private String category;
    private String priority;
    private String status;
    private Long classId;
    private Long publisherId;
    private String assignMode;
    private LocalDateTime deadline;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    @TableLogic
    private Integer deleted;
}
```

### Mapper 接口示例
```java
package com.classtask.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.classtask.model.entity.Task;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface TaskMapper extends BaseMapper<Task> {
    List<Task> selectByClassAndStatus(@Param("classId") Long classId,
                                       @Param("status") String status);
}
```
