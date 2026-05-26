package com.classtask.controller;

import com.classtask.model.dto.response.ApiResponse;
import com.classtask.model.dto.response.PageResponse;
import com.classtask.model.dto.response.TaskRecordResponse;
import com.classtask.model.enums.TaskStatus;
import com.classtask.service.TaskRecordService;
import com.classtask.util.SecurityUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Slf4j
@Tag(name = "执行记录")
@RestController
@RequestMapping("/api/records")
@RequiredArgsConstructor
public class TaskRecordController {

    private final TaskRecordService taskRecordService;

    @Operation(summary = "我的任务记录")
    @GetMapping("/my")
    public ApiResponse<PageResponse<TaskRecordResponse>> myRecords(
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("查询我的任务记录: userId={}, status={}, page={}, size={}", SecurityUtil.getCurrentUserId(), status, page, size);
        return ApiResponse.success((PageResponse<TaskRecordResponse>) taskRecordService.getMyRecords(status, page, size));
    }

    @Operation(summary = "某任务所有记录")
    @GetMapping("/task/{taskId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PUBLISHER')")
    public ApiResponse<PageResponse<TaskRecordResponse>> taskRecords(
            @PathVariable Long taskId,
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("查询任务记录: taskId={}, status={}, page={}, size={}", taskId, status, page, size);
        return ApiResponse.success((PageResponse<TaskRecordResponse>) taskRecordService.getByTaskId(taskId, status, page, size));
    }

    @Operation(summary = "更新自己的状态")
    @PostMapping("/{id}/status")
    public ApiResponse<TaskRecordResponse> updateStatus(@PathVariable Long id, @RequestParam TaskStatus status) {
        log.info("更新任务记录状态: recordId={}, status={}", id, status);
        return ApiResponse.success(taskRecordService.updateStatus(id, status));
    }

    @Operation(summary = "添加备注")
    @PostMapping("/{id}/remark")
    public ApiResponse<TaskRecordResponse> updateRemark(@PathVariable Long id, @RequestParam String remark) {
        log.info("添加任务记录备注: recordId={}", id);
        return ApiResponse.success(taskRecordService.updateRemark(id, remark));
    }

    @Operation(summary = "审核提交")
    @PostMapping("/{id}/review")
    @PreAuthorize("hasAnyRole('ADMIN', 'PUBLISHER')")
    public ApiResponse<TaskRecordResponse> review(@PathVariable Long id) {
        log.info("审核任务记录: recordId={}, reviewerId={}", id, SecurityUtil.getCurrentUserId());
        return ApiResponse.success(taskRecordService.review(id, SecurityUtil.getCurrentUserId()));
    }
}
