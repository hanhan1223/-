package com.classtask.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {

    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 50, message = "用户名长度3-50")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 50, message = "密码长度6-50")
    private String password;

    @NotBlank(message = "真实姓名不能为空")
    private String realName;

    @Size(max = 30, message = "学号长度不能超过30")
    private String studentNo;

    private Long classId;
}
