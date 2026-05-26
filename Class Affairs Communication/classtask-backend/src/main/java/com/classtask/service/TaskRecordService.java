package com.classtask.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.classtask.model.dto.response.TaskRecordResponse;
import com.classtask.model.enums.TaskStatus;

public interface TaskRecordService {

    IPage<TaskRecordResponse> getMyRecords(TaskStatus status, int page, int size);

    IPage<TaskRecordResponse> getByTaskId(Long taskId, TaskStatus status, int page, int size);

    TaskRecordResponse updateStatus(Long id, TaskStatus status);

    TaskRecordResponse updateRemark(Long id, String remark);

    TaskRecordResponse review(Long id, Long reviewedBy);
}
