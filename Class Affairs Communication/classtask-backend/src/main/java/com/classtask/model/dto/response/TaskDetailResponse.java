package com.classtask.model.dto.response;

import lombok.Data;
import java.util.List;

@Data
public class TaskDetailResponse {

    private TaskResponse task;
    private UserResponse publisher;
    private List<AssignmentResponse> assignments;
    private TaskProgressResponse progress;
    private List<FileAttachmentResponse> attachments;
}
