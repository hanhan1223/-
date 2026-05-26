package com.classtask.service;

import com.classtask.model.dto.request.TaskCreateRequest;
import com.classtask.model.dto.request.TaskUpdateRequest;
import com.classtask.model.dto.response.PageResponse;
import com.classtask.model.dto.response.TaskResponse;
import com.classtask.model.enums.TaskCategory;
import com.classtask.model.enums.TaskPriority;
import com.classtask.model.enums.TaskStatus;

public interface TaskService {

    TaskResponse create(TaskCreateRequest request);

    TaskResponse getById(Long id);

    PageResponse<TaskResponse> list(Long classId, TaskCategory category, TaskStatus status,
                             TaskPriority priority, String keyword, int page, int size);

    TaskResponse update(Long id, TaskUpdateRequest request);

    void delete(Long id);

    void updateStatus(Long id, TaskStatus status);
}
