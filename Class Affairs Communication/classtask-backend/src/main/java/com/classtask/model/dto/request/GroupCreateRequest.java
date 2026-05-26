package com.classtask.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GroupCreateRequest {

    @NotBlank(message = "小组名称不能为空")
    private String name;

    @NotNull(message = "班级ID不能为空")
    private Long classId;

    private Long leaderId;
    private String description;
}
