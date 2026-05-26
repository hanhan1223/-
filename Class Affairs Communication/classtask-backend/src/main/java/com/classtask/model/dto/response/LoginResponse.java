package com.classtask.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginResponse {

    private String token;
    private String refreshToken;
    private Long userId;
    private String username;
    private String realName;
    private String role;
    private Long classId;
}
