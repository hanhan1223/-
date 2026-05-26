package com.classtask.model.dto.request;

import com.classtask.model.enums.TaskCategory;
import com.classtask.model.enums.TaskPriority;
import jakarta.validation.constraints.Future;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class TaskUpdateRequest {

    private String title;
    private String description;
    private TaskCategory category;
    private TaskPriority priority;
    @Future(message = "截止时间必须是未来时间")
    private LocalDateTime deadline;
}
