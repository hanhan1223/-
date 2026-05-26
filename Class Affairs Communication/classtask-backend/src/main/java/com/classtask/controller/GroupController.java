package com.classtask.controller;

import com.classtask.model.dto.request.GroupCreateRequest;
import com.classtask.model.dto.response.ApiResponse;
import com.classtask.model.dto.response.GroupResponse;
import com.classtask.model.dto.response.UserResponse;
import com.classtask.service.GroupService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Slf4j
@Tag(name = "小组管理")
@RestController
@RequestMapping("/api/groups")
@RequiredArgsConstructor
public class GroupController {

    private final GroupService groupService;

    @Operation(summary = "创建小组")
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PUBLISHER')")
    public ApiResponse<GroupResponse> create(@Valid @RequestBody GroupCreateRequest request) {
        log.info("创建小组: name={}, classId={}", request.getName(), request.getClassId());
        return ApiResponse.success(groupService.create(request));
    }

    @Operation(summary = "小组列表")
    @GetMapping
    public ApiResponse<List<GroupResponse>> list(@RequestParam(required = false) Long classId) {
        log.info("查询小组列表: classId={}", classId);
        return ApiResponse.success(groupService.list(classId));
    }

    @Operation(summary = "小组详情")
    @GetMapping("/{id}")
    public ApiResponse<GroupResponse> getById(@PathVariable Long id) {
        log.info("查询小组详情: groupId={}", id);
        return ApiResponse.success(groupService.getById(id));
    }

    @Operation(summary = "更新小组")
    @PostMapping("/{id}/update")
    @PreAuthorize("hasAnyRole('ADMIN', 'PUBLISHER')")
    public ApiResponse<GroupResponse> update(@PathVariable Long id, @Valid @RequestBody GroupCreateRequest request) {
        log.info("更新小组: groupId={}", id);
        return ApiResponse.success(groupService.update(id, request));
    }

    @Operation(summary = "删除小组")
    @PostMapping("/{id}/delete")
    @PreAuthorize("hasAnyRole('ADMIN', 'PUBLISHER')")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        log.info("删除小组: groupId={}", id);
        groupService.delete(id);
        return ApiResponse.success();
    }

    @Operation(summary = "小组成员列表")
    @GetMapping("/{id}/members")
    public ApiResponse<List<UserResponse>> getMembers(@PathVariable Long id) {
        log.info("查询小组成员: groupId={}", id);
        return ApiResponse.success(groupService.getMembers(id));
    }

    @Operation(summary = "添加小组成员")
    @PostMapping("/{id}/members")
    @PreAuthorize("hasAnyRole('ADMIN', 'PUBLISHER')")
    public ApiResponse<Void> addMember(@PathVariable Long id, @RequestParam Long userId) {
        log.info("添加小组成员: groupId={}, userId={}", id, userId);
        groupService.addMember(id, userId);
        return ApiResponse.success();
    }

    @Operation(summary = "移除小组成员")
    @PostMapping("/{id}/members/{userId}/remove")
    @PreAuthorize("hasAnyRole('ADMIN', 'PUBLISHER')")
    public ApiResponse<Void> removeMember(@PathVariable Long id, @PathVariable Long userId) {
        log.info("移除小组成员: groupId={}, userId={}", id, userId);
        groupService.removeMember(id, userId);
        return ApiResponse.success();
    }
}
