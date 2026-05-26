package com.classtask.model.dto.response;

import com.classtask.model.entity.GroupInfo;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class GroupResponse {

    private Long id;
    private String name;
    private Long classId;
    private Long leaderId;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static GroupResponse fromEntity(GroupInfo group) {
        if (group == null) return null;
        GroupResponse resp = new GroupResponse();
        resp.setId(group.getId());
        resp.setName(group.getName());
        resp.setClassId(group.getClassId());
        resp.setLeaderId(group.getLeaderId());
        resp.setDescription(group.getDescription());
        resp.setCreatedAt(group.getCreatedAt());
        resp.setUpdatedAt(group.getUpdatedAt());
        return resp;
    }
}
