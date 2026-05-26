package com.classtask.model.dto.response;

import com.classtask.model.entity.Task;
import com.classtask.model.enums.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class TaskResponse {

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
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static TaskResponse fromEntity(Task task) {
        if (task == null) return null;
        TaskResponse resp = new TaskResponse();
        resp.setId(task.getId());
        resp.setTitle(task.getTitle());
        resp.setDescription(task.getDescription());
        resp.setCategory(task.getCategory());
        resp.setPriority(task.getPriority());
        resp.setStatus(task.getStatus());
        resp.setClassId(task.getClassId());
        resp.setPublisherId(task.getPublisherId());
        resp.setAssignMode(task.getAssignMode());
        resp.setDeadline(task.getDeadline());
        resp.setStartedAt(task.getStartedAt());
        resp.setCompletedAt(task.getCompletedAt());
        resp.setCreatedAt(task.getCreatedAt());
        resp.setUpdatedAt(task.getUpdatedAt());
        return resp;
    }
}
