package com.classtask.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.classtask.model.dto.response.NotificationResponse;

public interface NotificationService {

    IPage<NotificationResponse> getMyNotifications(Boolean unreadOnly, int page, int size);

    void markAsRead(Long id);

    void markAllAsRead();

    long getUnreadCount();
}
