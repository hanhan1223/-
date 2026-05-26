package com.classtask.service;

import com.classtask.model.dto.response.PageResponse;
import com.classtask.model.dto.response.TaskRecordResponse;
import com.classtask.model.enums.TaskStatus;

public interface TaskRecordService {

    PageResponse<TaskRecordResponse> getMyRecords(TaskStatus status, int page, int size);

    PageResponse<TaskRecordResponse> getByTaskId(Long taskId, TaskStatus status, int page, int size);

    TaskRecordResponse updateStatus(Long id, TaskStatus status);

    TaskRecordResponse updateRemark(Long id, String remark);

    TaskRecordResponse review(Long id, Long reviewedBy);
}
