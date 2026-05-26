package com.classtask.model.dto.request;

import lombok.Data;

@Data
public class NotificationQueryRequest {

    private Boolean unreadOnly;
    private int page = 1;
    private int size = 10;
}
