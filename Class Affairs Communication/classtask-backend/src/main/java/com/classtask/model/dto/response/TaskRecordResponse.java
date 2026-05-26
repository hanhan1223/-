package com.classtask.model.dto.response;

import com.classtask.model.entity.TaskRecord;
import com.classtask.model.enums.TaskStatus;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class TaskRecordResponse {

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
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static TaskRecordResponse fromEntity(TaskRecord record) {
        if (record == null) return null;
        TaskRecordResponse resp = new TaskRecordResponse();
        resp.setId(record.getId());
        resp.setTaskId(record.getTaskId());
        resp.setUserId(record.getUserId());
        resp.setStatus(record.getStatus());
        resp.setStartedAt(record.getStartedAt());
        resp.setCompletedAt(record.getCompletedAt());
        resp.setRemark(record.getRemark());
        resp.setReviewed(record.getReviewed());
        resp.setReviewedAt(record.getReviewedAt());
        resp.setReviewedBy(record.getReviewedBy());
        resp.setCreatedAt(record.getCreatedAt());
        resp.setUpdatedAt(record.getUpdatedAt());
        return resp;
    }
}
