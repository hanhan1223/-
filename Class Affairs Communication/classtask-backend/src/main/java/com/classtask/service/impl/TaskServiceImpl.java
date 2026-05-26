package com.classtask.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.classtask.exception.BusinessException;
import com.classtask.exception.ErrorCode;
import com.classtask.mapper.TaskMapper;
import com.classtask.model.dto.request.TaskCreateRequest;
import com.classtask.model.dto.request.TaskUpdateRequest;
import com.classtask.model.dto.response.PageResponse;
import com.classtask.model.dto.response.TaskResponse;
import com.classtask.model.entity.Task;
import com.classtask.model.entity.User;
import com.classtask.model.enums.*;
import com.classtask.service.TaskService;
import com.classtask.util.PageUtil;
import com.classtask.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {

    private final TaskMapper taskMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    @Transactional
    public TaskResponse create(TaskCreateRequest request) {
        User currentUser = SecurityUtil.getCurrentUser();
        // 非管理员只能在自己班级创建任务
        if (currentUser.getRole() != Role.ADMIN
                && !request.getClassId().equals(currentUser.getClassId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        Task task = new Task();
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setCategory(request.getCategory());
        task.setPriority(request.getPriority() != null ? request.getPriority() : TaskPriority.MEDIUM);
        task.setStatus(TaskStatus.PENDING);
        task.setClassId(request.getClassId());
        task.setPublisherId(currentUser.getId());
        task.setAssignMode(request.getAssignMode() != null ? request.getAssignMode() : AssignMode.WHOLE_CLASS);
        task.setDeadline(request.getDeadline());
        taskMapper.insert(task);
        return TaskResponse.fromEntity(task);
    }

    @Override
    public TaskResponse getById(Long id) {
        Task task = taskMapper.selectById(id);
        if (task == null) {
            throw new BusinessException(ErrorCode.TASK_NOT_FOUND);
        }
        return TaskResponse.fromEntity(task);
    }

    @Override
    public PageResponse<TaskResponse> list(Long classId, TaskCategory category, TaskStatus status,
                                    TaskPriority priority, String keyword, int page, int size) {
        LambdaQueryWrapper<Task> wrapper = new LambdaQueryWrapper<>();
        if (classId != null) wrapper.eq(Task::getClassId, classId);
        if (category != null) wrapper.eq(Task::getCategory, category);
        if (status != null) wrapper.eq(Task::getStatus, status);
        if (priority != null) wrapper.eq(Task::getPriority, priority);
        if (keyword != null && !keyword.isBlank()) {
            wrapper.and(w -> w.like(Task::getTitle, keyword).or().like(Task::getDescription, keyword));
        }
        wrapper.orderByDesc(Task::getCreatedAt);
        IPage<Task> pageResult = taskMapper.selectPage(PageUtil.of(page, size), wrapper);
        return PageResponse.from(pageResult, pageResult.getRecords().stream()
                .map(TaskResponse::fromEntity).toList());
    }

    @Override
    @Transactional
    public TaskResponse update(Long id, TaskUpdateRequest request) {
        Task task = taskMapper.selectById(id);
        if (task == null) {
            throw new BusinessException(ErrorCode.TASK_NOT_FOUND);
        }
        if (task.getStatus() == TaskStatus.COMPLETED) {
            throw new BusinessException(ErrorCode.TASK_ALREADY_COMPLETED);
        }
        if (request.getTitle() != null) task.setTitle(request.getTitle());
        if (request.getDescription() != null) task.setDescription(request.getDescription());
        if (request.getCategory() != null) task.setCategory(request.getCategory());
        if (request.getPriority() != null) task.setPriority(request.getPriority());
        if (request.getDeadline() != null) task.setDeadline(request.getDeadline());
        taskMapper.updateById(task);
        clearTaskCache(id);
        return TaskResponse.fromEntity(task);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Task task = taskMapper.selectById(id);
        if (task == null) {
            throw new BusinessException(ErrorCode.TASK_NOT_FOUND);
        }
        taskMapper.deleteById(id);
        clearTaskCache(id);
    }

    @Override
    @Transactional
    public void updateStatus(Long id, TaskStatus status) {
        Task task = taskMapper.selectById(id);
        if (task == null) {
            throw new BusinessException(ErrorCode.TASK_NOT_FOUND);
        }
        task.setStatus(status);
        if (status == TaskStatus.COMPLETED) {
            task.setCompletedAt(LocalDateTime.now());
        }
        taskMapper.updateById(task);
        clearTaskCache(id);
    }

    private void clearTaskCache(Long taskId) {
        redisTemplate.delete("task:detail:" + taskId);
    }
}
