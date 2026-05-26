package com.classtask.controller;

import com.classtask.model.dto.request.AssignRequest;
import com.classtask.model.dto.request.GroupAssignRequest;
import com.classtask.model.dto.response.ApiResponse;
import com.classtask.model.dto.response.AssignmentResponse;
import com.classtask.service.AssignmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Slf4j
@Tag(name = "任务指派")
@RestController
@RequestMapping("/api/tasks/{taskId}/assign")
@RequiredArgsConstructor
public class AssignmentController {

    private final AssignmentService assignmentService;

    @Operation(summary = "指派给个人")
    @PostMapping("/individual")
    @PreAuthorize("hasAnyRole('ADMIN', 'PUBLISHER')")
    public ApiResponse<List<AssignmentResponse>> assignIndividual(
            @PathVariable Long taskId, @Valid @RequestBody AssignRequest request) {
        log.info("指派任务给个人: taskId={}, userIds={}", taskId, request.getUserIds());
        return ApiResponse.success(assignmentService.assignToIndividual(taskId, request.getUserIds()));
    }

    @Operation(summary = "指派给小组")
    @PostMapping("/group")
    @PreAuthorize("hasAnyRole('ADMIN', 'PUBLISHER')")
    public ApiResponse<List<AssignmentResponse>> assignGroup(
            @PathVariable Long taskId, @Valid @RequestBody GroupAssignRequest request) {
        log.info("指派任务给小组: taskId={}, groupIds={}", taskId, request.getGroupIds());
        return ApiResponse.success(assignmentService.assignToGroup(taskId, request.getGroupIds()));
    }

    @Operation(summary = "指派给全班")
    @PostMapping("/class")
    @PreAuthorize("hasAnyRole('ADMIN', 'PUBLISHER')")
    public ApiResponse<AssignmentResponse> assignClass(@PathVariable Long taskId) {
        log.info("指派任务给全班: taskId={}", taskId);
        return ApiResponse.success(assignmentService.assignToClass(taskId));
    }

    @Operation(summary = "查看指派列表")
    @GetMapping
    public ApiResponse<List<AssignmentResponse>> list(@PathVariable Long taskId) {
        log.info("查询指派列表: taskId={}", taskId);
        return ApiResponse.success(assignmentService.getByTaskId(taskId));
    }

    @Operation(summary = "取消指派")
    @PostMapping("/{assignmentId}/cancel")
    @PreAuthorize("hasAnyRole('ADMIN', 'PUBLISHER')")
    public ApiResponse<Void> delete(@PathVariable Long taskId, @PathVariable Long assignmentId) {
        log.info("取消指派: taskId={}, assignmentId={}", taskId, assignmentId);
        assignmentService.delete(assignmentId);
        return ApiResponse.success();
    }
}
