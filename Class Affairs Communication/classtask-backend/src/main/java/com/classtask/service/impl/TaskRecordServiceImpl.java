package com.classtask.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.classtask.exception.BusinessException;
import com.classtask.exception.ErrorCode;
import com.classtask.mapper.TaskRecordMapper;
import com.classtask.model.dto.response.PageResponse;
import com.classtask.model.dto.response.TaskRecordResponse;
import com.classtask.model.entity.TaskRecord;
import com.classtask.model.enums.TaskStatus;
import com.classtask.service.TaskRecordService;
import com.classtask.util.PageUtil;
import com.classtask.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TaskRecordServiceImpl implements TaskRecordService {

    private final TaskRecordMapper taskRecordMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    public PageResponse<TaskRecordResponse> getMyRecords(TaskStatus status, int page, int size) {
        Long userId = SecurityUtil.getCurrentUserId();
        LambdaQueryWrapper<TaskRecord> wrapper = new LambdaQueryWrapper<TaskRecord>()
                .eq(TaskRecord::getUserId, userId);
        if (status != null) wrapper.eq(TaskRecord::getStatus, status);
        wrapper.orderByDesc(TaskRecord::getCreatedAt);
        IPage<TaskRecord> pageResult = taskRecordMapper.selectPage(PageUtil.of(page, size), wrapper);
        return PageResponse.from(pageResult, pageResult.getRecords().stream()
                .map(TaskRecordResponse::fromEntity).toList());
    }

    @Override
    public PageResponse<TaskRecordResponse> getByTaskId(Long taskId, TaskStatus status, int page, int size) {
        LambdaQueryWrapper<TaskRecord> wrapper = new LambdaQueryWrapper<TaskRecord>()
                .eq(TaskRecord::getTaskId, taskId);
        if (status != null) wrapper.eq(TaskRecord::getStatus, status);
        IPage<TaskRecord> pageResult = taskRecordMapper.selectPage(PageUtil.of(page, size), wrapper);
        return PageResponse.from(pageResult, pageResult.getRecords().stream()
                .map(TaskRecordResponse::fromEntity).toList());
    }

    @Override
    @Transactional
    public TaskRecordResponse updateStatus(Long id, TaskStatus status) {
        TaskRecord record = getAndCheckOwner(id);
        if (record.getStatus() == TaskStatus.COMPLETED) {
            throw new BusinessException(ErrorCode.TASK_ALREADY_COMPLETED);
        }
        record.setStatus(status);
        if (status == TaskStatus.IN_PROGRESS && record.getStartedAt() == null) {
            record.setStartedAt(LocalDateTime.now());
        }
        if (status == TaskStatus.COMPLETED) {
            record.setCompletedAt(LocalDateTime.now());
        }
        taskRecordMapper.updateById(record);
        clearStatsCache(record.getUserId(), record.getTaskId());
        return TaskRecordResponse.fromEntity(record);
    }

    @Override
    @Transactional
    public TaskRecordResponse updateRemark(Long id, String remark) {
        TaskRecord record = getAndCheckOwner(id);
        record.setRemark(remark);
        taskRecordMapper.updateById(record);
        return TaskRecordResponse.fromEntity(record);
    }

    @Override
    @Transactional
    public TaskRecordResponse review(Long id, Long reviewedBy) {
        TaskRecord record = taskRecordMapper.selectById(id);
        if (record == null) throw new BusinessException(ErrorCode.RECORD_NOT_FOUND);
        record.setReviewed(1);
        record.setReviewedAt(LocalDateTime.now());
        record.setReviewedBy(reviewedBy);
        taskRecordMapper.updateById(record);
        return TaskRecordResponse.fromEntity(record);
    }

    private TaskRecord getAndCheckOwner(Long id) {
        TaskRecord record = taskRecordMapper.selectById(id);
        if (record == null) throw new BusinessException(ErrorCode.RECORD_NOT_FOUND);
        Long currentUserId = SecurityUtil.getCurrentUserId();
        if (!record.getUserId().equals(currentUserId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        return record;
    }

    private void clearStatsCache(Long userId, Long taskId) {
        redisTemplate.delete("stats:user:" + userId);
        redisTemplate.delete("task:detail:" + taskId);
    }
}
