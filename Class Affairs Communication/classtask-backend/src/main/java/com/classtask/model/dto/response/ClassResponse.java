package com.classtask.model.dto.response;

import com.classtask.model.entity.ClassInfo;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ClassResponse {

    private Long id;
    private String name;
    private String grade;
    private String department;
    private Long adminId;
    private String description;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static ClassResponse fromEntity(ClassInfo classInfo) {
        if (classInfo == null) return null;
        ClassResponse resp = new ClassResponse();
        resp.setId(classInfo.getId());
        resp.setName(classInfo.getName());
        resp.setGrade(classInfo.getGrade());
        resp.setDepartment(classInfo.getDepartment());
        resp.setAdminId(classInfo.getAdminId());
        resp.setDescription(classInfo.getDescription());
        resp.setStatus(classInfo.getStatus());
        resp.setCreatedAt(classInfo.getCreatedAt());
        resp.setUpdatedAt(classInfo.getUpdatedAt());
        return resp;
    }
}
