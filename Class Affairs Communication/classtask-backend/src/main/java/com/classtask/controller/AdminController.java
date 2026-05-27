package com.classtask.controller;

import com.classtask.model.dto.request.UserCreateRequest;
import com.classtask.model.dto.request.UserUpdateRequest;
import com.classtask.model.dto.response.ApiResponse;
import com.classtask.model.dto.response.PageResponse;
import com.classtask.model.dto.response.UserResponse;
import com.classtask.model.enums.Role;
import com.classtask.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@Tag(name = "管理员")
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;

    @Operation(summary = "创建用户")
    @PostMapping("/users")
    public ApiResponse<UserResponse> createUser(@Valid @RequestBody UserCreateRequest request) {
        log.info("创建用户: username={}, role={}", request.getUsername(), request.getRole());
        return ApiResponse.success(userService.create(request));
    }

    @Operation(summary = "用户列表")
    @GetMapping("/users")
    public ApiResponse<PageResponse<UserResponse>> listUsers(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long classId,
            @RequestParam(required = false) Role role,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("查询用户列表: keyword={}, classId={}, role={}, page={}, size={}", keyword, classId, role, page, size);
        return ApiResponse.success((PageResponse<UserResponse>) userService.list(keyword, classId, role, page, size));
    }

    @Operation(summary = "用户详情")
    @GetMapping("/users/{id}")
    public ApiResponse<UserResponse> getUser(@PathVariable Long id) {
        log.info("查询用户详情: userId={}", id);
        return ApiResponse.success(userService.getById(id));
    }

    @Operation(summary = "更新用户")
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/users/{id}/update")
    public ApiResponse<UserResponse> updateUser(@PathVariable Long id, @Valid @RequestBody UserUpdateRequest request) {
        log.info("更新用户: userId={}", id);
        return ApiResponse.success(userService.updateUser(id, request));
    }

    @Operation(summary = "变更角色")
    @PostMapping("/users/{id}/role")
    public ApiResponse<UserResponse> changeRole(@PathVariable Long id, @RequestParam Role role) {
        log.info("变更用户角色: userId={}, newRole={}", id, role);
        return ApiResponse.success(userService.updateRole(id, role));
    }

    @Operation(summary = "禁用用户")
    @PostMapping("/users/{id}/disable")
    public ApiResponse<Void> disable(@PathVariable Long id) {
        log.info("禁用用户: userId={}", id);
        userService.disable(id);
        return ApiResponse.success();
    }

    @Operation(summary = "启用用户")
    @PostMapping("/users/{id}/enable")
    public ApiResponse<Void> enable(@PathVariable Long id) {
        log.info("启用用户: userId={}", id);
        userService.enable(id);
        return ApiResponse.success();
    }
}
