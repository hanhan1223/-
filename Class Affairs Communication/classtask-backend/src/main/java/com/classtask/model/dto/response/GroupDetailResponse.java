package com.classtask.model.dto.response;

import lombok.Data;
import java.util.List;

@Data
public class GroupDetailResponse {

    private GroupResponse group;
    private UserResponse leader;
    private Long memberCount;
    private List<UserResponse> members;
}
