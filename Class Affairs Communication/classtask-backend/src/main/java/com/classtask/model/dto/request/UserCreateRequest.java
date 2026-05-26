package com.classtask.model.dto.request;

import com.classtask.model.enums.Role;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserCreateRequest {

    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;

    @NotBlank(message = "真实姓名不能为空")
    private String realName;

    private String studentNo;
    private Role role;
    private Long classId;
    private String phone;
    private String email;
}
