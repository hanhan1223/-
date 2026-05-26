package com.classtask.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ClassCreateRequest {

    @NotBlank(message = "班级名称不能为空")
    private String name;

    private String grade;
    private String department;
    private String description;
}
