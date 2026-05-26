package com.classtask.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.classtask.model.enums.AssignMode;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("assignment")
public class Assignment {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long taskId;

    private Long assigneeId;

    private Long groupId;

    private AssignMode assignMode;

    private LocalDateTime assignedAt;

    private Long assignedBy;
}
