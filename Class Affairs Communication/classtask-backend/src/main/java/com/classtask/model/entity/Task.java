package com.classtask.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.classtask.model.enums.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("task")
public class Task {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    private String description;

    private TaskCategory category;

    private TaskPriority priority;

    private TaskStatus status;

    private Long classId;

    private Long publisherId;

    private AssignMode assignMode;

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
