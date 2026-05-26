package com.classtask.model.dto.response;

import lombok.Data;

@Data
public class TaskProgressResponse {

    private Long total;
    private Long completed;
    private Long inProgress;
    private Long pending;
    private Long overdue;
}
