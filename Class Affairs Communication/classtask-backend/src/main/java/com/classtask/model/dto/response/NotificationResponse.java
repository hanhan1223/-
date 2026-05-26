package com.classtask.model.dto.response;

import com.classtask.model.entity.Notification;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class NotificationResponse {

    private Long id;
    private Long userId;
    private String type;
    private String title;
    private String content;
    private Long taskId;
    private Integer isRead;
    private LocalDateTime createdAt;

    public static NotificationResponse fromEntity(Notification notification) {
        if (notification == null) return null;
        NotificationResponse resp = new NotificationResponse();
        resp.setId(notification.getId());
        resp.setUserId(notification.getUserId());
        resp.setType(notification.getType());
        resp.setTitle(notification.getTitle());
        resp.setContent(notification.getContent());
        resp.setTaskId(notification.getTaskId());
        resp.setIsRead(notification.getIsRead());
        resp.setCreatedAt(notification.getCreatedAt());
        return resp;
    }
}
