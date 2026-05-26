package com.classtask.controller;

import com.classtask.model.dto.response.ApiResponse;
import com.classtask.model.dto.response.NotificationResponse;
import com.classtask.model.dto.response.PageResponse;
import com.classtask.service.NotificationService;
import com.classtask.util.SecurityUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@Tag(name = "通知")
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @Operation(summary = "我的通知")
    @GetMapping
    public ApiResponse<PageResponse<NotificationResponse>> list(
            @RequestParam(required = false) Boolean unreadOnly,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("查询我的通知: userId={}, unreadOnly={}, page={}, size={}", SecurityUtil.getCurrentUserId(), unreadOnly, page, size);
        return ApiResponse.success((PageResponse<NotificationResponse>) notificationService.getMyNotifications(unreadOnly, page, size));
    }

    @Operation(summary = "标记已读")
    @PostMapping("/{id}/read")
    public ApiResponse<Void> markAsRead(@PathVariable Long id) {
        log.info("标记通知已读: notificationId={}, userId={}", id, SecurityUtil.getCurrentUserId());
        notificationService.markAsRead(id);
        return ApiResponse.success();
    }

    @Operation(summary = "全部已读")
    @PostMapping("/read-all")
    public ApiResponse<Void> markAllAsRead() {
        log.info("标记全部通知已读: userId={}", SecurityUtil.getCurrentUserId());
        notificationService.markAllAsRead();
        return ApiResponse.success();
    }

    @Operation(summary = "未读数量")
    @GetMapping("/unread-count")
    public ApiResponse<Long> unreadCount() {
        log.info("查询未读通知数量: userId={}", SecurityUtil.getCurrentUserId());
        return ApiResponse.success(notificationService.getUnreadCount());
    }
}
