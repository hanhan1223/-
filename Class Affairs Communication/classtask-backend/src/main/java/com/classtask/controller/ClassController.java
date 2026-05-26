package com.classtask.controller;

import com.classtask.model.dto.request.ClassCreateRequest;
import com.classtask.model.dto.response.ApiResponse;
import com.classtask.model.dto.response.ClassResponse;
import com.classtask.model.dto.response.UserResponse;
import com.classtask.service.ClassService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Slf4j
@Tag(name = "班级管理")
@RestController
@RequestMapping("/api/classes")
@RequiredArgsConstructor
public class ClassController {

    private final ClassService classService;

    @Operation(summary = "创建班级")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<ClassResponse> create(@Valid @RequestBody ClassCreateRequest request) {
        log.info("创建班级: name={}", request.getName());
        return ApiResponse.success(classService.create(request));
    }

    @Operation(summary = "班级列表")
    @GetMapping
    public ApiResponse<List<ClassResponse>> list() {
        log.info("查询班级列表");
        return ApiResponse.success(classService.list());
    }

    @Operation(summary = "班级详情")
    @GetMapping("/{id}")
    public ApiResponse<ClassResponse> getById(@PathVariable Long id) {
        log.info("查询班级详情: classId={}", id);
        return ApiResponse.success(classService.getById(id));
    }

    @Operation(summary = "更新班级")
    @PostMapping("/{id}/update")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<ClassResponse> update(@PathVariable Long id, @Valid @RequestBody ClassCreateRequest request) {
        log.info("更新班级: classId={}", id);
        return ApiResponse.success(classService.update(id, request));
    }

    @Operation(summary = "删除班级")
    @PostMapping("/{id}/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        log.info("删除班级: classId={}", id);
        classService.delete(id);
        return ApiResponse.success();
    }

    @Operation(summary = "班级成员列表")
    @GetMapping("/{id}/members")
    public ApiResponse<List<UserResponse>> getMembers(@PathVariable Long id) {
        log.info("查询班级成员: classId={}", id);
        return ApiResponse.success(classService.getMembers(id));
    }

    @Operation(summary = "添加班级成员")
    @PostMapping("/{id}/members")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> addMember(@PathVariable Long id, @RequestParam Long userId) {
        log.info("添加班级成员: classId={}, userId={}", id, userId);
        classService.addMember(id, userId);
        return ApiResponse.success();
    }

    @Operation(summary = "移除班级成员")
    @PostMapping("/{id}/members/{userId}/remove")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> removeMember(@PathVariable Long id, @PathVariable Long userId) {
        log.info("移除班级成员: classId={}, userId={}", id, userId);
        classService.removeMember(id, userId);
        return ApiResponse.success();
    }
}
