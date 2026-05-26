package com.classtask.controller;

import com.classtask.model.dto.request.ChangePasswordRequest;
import com.classtask.model.dto.request.LoginRequest;
import com.classtask.model.dto.request.RefreshTokenRequest;
import com.classtask.model.dto.request.RegisterRequest;
import com.classtask.model.dto.response.ApiResponse;
import com.classtask.model.dto.response.LoginResponse;
import com.classtask.model.dto.response.UserResponse;
import com.classtask.service.AuthService;
import com.classtask.util.SecurityUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@Tag(name = "认证")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "注册")
    @PostMapping("/register")
    public ApiResponse<LoginResponse> register(@Valid @RequestBody RegisterRequest request) {
        log.info("用户注册: username={}", request.getUsername());
        return ApiResponse.success(authService.register(request));
    }

    @Operation(summary = "登录")
    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        log.info("用户登录: username={}", request.getUsername());
        return ApiResponse.success(authService.login(request));
    }

    @Operation(summary = "刷新Token")
    @PostMapping("/refresh")
    public ApiResponse<LoginResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        log.info("刷新Token");
        return ApiResponse.success(authService.refreshToken(request.getRefreshToken()));
    }

    @Operation(summary = "注销")
    @PostMapping("/logout")
    public ApiResponse<Void> logout() {
        log.info("用户注销: userId={}", SecurityUtil.getCurrentUserId());
        authService.logout();
        return ApiResponse.success();
    }

    @Operation(summary = "获取当前用户信息")
    @GetMapping("/me")
    public ApiResponse<UserResponse> me() {
        log.info("获取当前用户信息: userId={}", SecurityUtil.getCurrentUserId());
        return ApiResponse.success(UserResponse.fromEntity(SecurityUtil.getCurrentUser()));
    }

    @Operation(summary = "修改密码")
    @PostMapping("/change-password")
    public ApiResponse<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        log.info("修改密码: userId={}", SecurityUtil.getCurrentUserId());
        authService.changePassword(request);
        return ApiResponse.success();
    }
}
