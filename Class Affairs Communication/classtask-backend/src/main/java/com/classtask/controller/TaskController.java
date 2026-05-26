package com.classtask.controller;

import com.classtask.model.dto.request.TaskCreateRequest;
import com.classtask.model.dto.request.TaskUpdateRequest;
import com.classtask.model.dto.response.ApiResponse;
import com.classtask.model.dto.response.PageResponse;
import com.classtask.model.dto.response.TaskResponse;
import com.classtask.model.enums.TaskCategory;
import com.classtask.model.enums.TaskPriority;
import com.classtask.model.enums.TaskStatus;
import com.classtask.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Slf4j
@Tag(name = "任务管理")
@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @Operation(summary = "创建任务")
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PUBLISHER')")
    public ApiResponse<TaskResponse> create(@Valid @RequestBody TaskCreateRequest request) {
        log.info("创建任务: title={}, classId={}, category={}", request.getTitle(), request.getClassId(), request.getCategory());
        return ApiResponse.success(taskService.create(request));
    }

    @Operation(summary = "任务列表")
    @GetMapping
    public ApiResponse<PageResponse<TaskResponse>> list(
            @RequestParam(required = false) Long classId,
            @RequestParam(required = false) TaskCategory category,
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) TaskPriority priority,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("查询任务列表: classId={}, category={}, status={}, priority={}, keyword={}, page={}, size={}", classId, category, status, priority, keyword, page, size);
        return ApiResponse.success((PageResponse<TaskResponse>) taskService.list(classId, category, status, priority, keyword, page, size));
    }

    @Operation(summary = "任务详情")
    @GetMapping("/{id}")
    public ApiResponse<TaskResponse> getById(@PathVariable Long id) {
        log.info("查询任务详情: taskId={}", id);
        return ApiResponse.success(taskService.getById(id));
    }

    @Operation(summary = "更新任务")
    @PostMapping("/{id}/update")
    @PreAuthorize("hasAnyRole('ADMIN', 'PUBLISHER')")
    public ApiResponse<TaskResponse> update(@PathVariable Long id, @Valid @RequestBody TaskUpdateRequest request) {
        log.info("更新任务: taskId={}", id);
        return ApiResponse.success(taskService.update(id, request));
    }

    @Operation(summary = "删除任务")
    @PostMapping("/{id}/delete")
    @PreAuthorize("hasAnyRole('ADMIN', 'PUBLISHER')")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        log.info("删除任务: taskId={}", id);
        taskService.delete(id);
        return ApiResponse.success();
    }

    @Operation(summary = "更新任务状态")
    @PostMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'PUBLISHER')")
    public ApiResponse<Void> updateStatus(@PathVariable Long id, @RequestParam TaskStatus status) {
        log.info("更新任务状态: taskId={}, status={}", id, status);
        taskService.updateStatus(id, status);
        return ApiResponse.success();
    }
}
