package com.classtask.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.classtask.mapper.NotificationMapper;
import com.classtask.model.dto.response.NotificationResponse;
import com.classtask.model.dto.response.PageResponse;
import com.classtask.exception.BusinessException;
import com.classtask.exception.ErrorCode;
import com.classtask.model.entity.Notification;
import com.classtask.service.NotificationService;
import com.classtask.util.PageUtil;
import com.classtask.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationMapper notificationMapper;

    @Override
    public PageResponse<NotificationResponse> getMyNotifications(Boolean unreadOnly, int page, int size) {
        Long userId = SecurityUtil.getCurrentUserId();
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<Notification>()
                .eq(Notification::getUserId, userId);
        if (Boolean.TRUE.equals(unreadOnly)) {
            wrapper.eq(Notification::getIsRead, 0);
        }
        wrapper.orderByDesc(Notification::getCreatedAt);
        IPage<Notification> pageResult = notificationMapper.selectPage(PageUtil.of(page, size), wrapper);
        return PageResponse.from(pageResult, pageResult.getRecords().stream()
                .map(NotificationResponse::fromEntity).toList());
    }

    @Override
    @Transactional
    public void markAsRead(Long id) {
        Notification notification = notificationMapper.selectById(id);
        if (notification == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        Long currentUserId = SecurityUtil.getCurrentUserId();
        if (!notification.getUserId().equals(currentUserId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        notification.setIsRead(1);
        notificationMapper.updateById(notification);
    }

    @Override
    @Transactional
    public void markAllAsRead() {
        Long userId = SecurityUtil.getCurrentUserId();
        notificationMapper.markAllAsReadByUserId(userId);
    }

    @Override
    public long getUnreadCount() {
        Long userId = SecurityUtil.getCurrentUserId();
        return notificationMapper.selectCount(
                new LambdaQueryWrapper<Notification>()
                        .eq(Notification::getUserId, userId)
                        .eq(Notification::getIsRead, 0));
    }
}
