package com.classtask.service;

import com.classtask.model.dto.response.NotificationResponse;
import com.classtask.model.dto.response.PageResponse;

public interface NotificationService {

    PageResponse<NotificationResponse> getMyNotifications(Boolean unreadOnly, int page, int size);

    void markAsRead(Long id);

    void markAllAsRead();

    long getUnreadCount();
}
