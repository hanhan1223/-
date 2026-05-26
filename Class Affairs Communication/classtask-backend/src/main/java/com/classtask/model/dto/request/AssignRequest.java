package com.classtask.model.dto.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import java.util.List;

@Data
public class AssignRequest {

    @NotEmpty(message = "指派对象不能为空")
    private List<Long> userIds;
}
