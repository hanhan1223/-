package com.classtask.model.dto.response;

import com.classtask.model.entity.Assignment;
import com.classtask.model.enums.AssignMode;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AssignmentResponse {

    private Long id;
    private Long taskId;
    private Long assigneeId;
    private Long groupId;
    private AssignMode assignMode;
    private LocalDateTime assignedAt;
    private Long assignedBy;

    public static AssignmentResponse fromEntity(Assignment assignment) {
        if (assignment == null) return null;
        AssignmentResponse resp = new AssignmentResponse();
        resp.setId(assignment.getId());
        resp.setTaskId(assignment.getTaskId());
        resp.setAssigneeId(assignment.getAssigneeId());
        resp.setGroupId(assignment.getGroupId());
        resp.setAssignMode(assignment.getAssignMode());
        resp.setAssignedAt(assignment.getAssignedAt());
        resp.setAssignedBy(assignment.getAssignedBy());
        return resp;
    }
}
