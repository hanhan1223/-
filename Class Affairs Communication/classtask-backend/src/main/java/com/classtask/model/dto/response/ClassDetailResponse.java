package com.classtask.model.dto.response;

import lombok.Data;
import java.util.List;

@Data
public class ClassDetailResponse {

    private ClassResponse classInfo;
    private UserResponse admin;
    private Long memberCount;
    private List<UserResponse> members;
}
