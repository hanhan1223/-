package com.classtask.model.dto.request;

import lombok.Data;

@Data
public class UserUpdateRequest {

    private String username;
    private String realName;
    private String studentNo;
    private String phone;
    private String email;
    private Long classId;
}
