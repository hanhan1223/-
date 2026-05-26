package com.classtask.model.dto.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import java.util.List;

@Data
public class GroupAssignRequest {

    @NotEmpty(message = "指派小组不能为空")
    private List<Long> groupIds;
}
