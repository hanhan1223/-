package com.classtask.model.dto.request;

import com.classtask.model.enums.AssignMode;
import com.classtask.model.enums.TaskCategory;
import com.classtask.model.enums.TaskPriority;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class TaskCreateRequest {

    @NotBlank(message = "任务标题不能为空")
    private String title;

    private String description;

    @NotNull(message = "任务分类不能为空")
    private TaskCategory category;

    private TaskPriority priority;

    @NotNull(message = "班级ID不能为空")
    private Long classId;

    private AssignMode assignMode;

    @NotNull(message = "截止时间不能为空")
    @Future(message = "截止时间必须是未来时间")
    private LocalDateTime deadline;
}
