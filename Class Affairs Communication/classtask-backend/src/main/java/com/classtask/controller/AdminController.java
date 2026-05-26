package com.classtask.controller;

import com.classtask.model.dto.request.UserCreateRequest;
import com.classtask.model.dto.response.ApiResponse;
import com.classtask.model.dto.response.PageResponse;
import com.classtask.model.dto.response.UserResponse;
import com.classtask.model.enums.Role;
import com.classtask.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "管理员")
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;

    @Operation(summary = "创建用户")
    @PostMapping("/users")
    public ApiResponse<UserResponse> createUser(@Valid @RequestBody UserCreateRequest request) {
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
        return ApiResponse.success((PageResponse<UserResponse>) userService.list(keyword, classId, role, page, size));
    }

    @Operation(summary = "用户详情")
    @GetMapping("/users/{id}")
    public ApiResponse<UserResponse> getUser(@PathVariable Long id) {
        return ApiResponse.success(userService.getById(id));
    }

    @Operation(summary = "变更角色")
    @PostMapping("/users/{id}/role")
    public ApiResponse<UserResponse> changeRole(@PathVariable Long id, @RequestParam Role role) {
        return ApiResponse.success(userService.updateRole(id, role));
    }

    @Operation(summary = "禁用用户")
    @PostMapping("/users/{id}/disable")
    public ApiResponse<Void> disable(@PathVariable Long id) {
        userService.disable(id);
        return ApiResponse.success();
    }

    @Operation(summary = "启用用户")
    @PostMapping("/users/{id}/enable")
    public ApiResponse<Void> enable(@PathVariable Long id) {
        userService.enable(id);
        return ApiResponse.success();
    }
}
