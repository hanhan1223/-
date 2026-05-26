package com.classtask.model.dto.request;

import com.classtask.model.enums.TaskCategory;
import com.classtask.model.enums.TaskPriority;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class TaskUpdateRequest {

    private String title;
    private String description;
    private TaskCategory category;
    private TaskPriority priority;
    private LocalDateTime deadline;
}
