package com.classtask.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.classtask.model.enums.TaskStatus;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("task_record")
public class TaskRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long taskId;

    private Long userId;

    private TaskStatus status;

    private LocalDateTime startedAt;

    private LocalDateTime completedAt;

    private String remark;

    private Integer reviewed;

    private LocalDateTime reviewedAt;

    private Long reviewedBy;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
