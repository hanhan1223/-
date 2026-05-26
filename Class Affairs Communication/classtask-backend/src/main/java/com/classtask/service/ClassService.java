package com.classtask.service;

import com.classtask.model.dto.request.ClassCreateRequest;
import com.classtask.model.dto.response.ClassResponse;
import com.classtask.model.dto.response.UserResponse;
import java.util.List;

public interface ClassService {

    ClassResponse create(ClassCreateRequest request);

    ClassResponse getById(Long id);

    List<ClassResponse> list();

    ClassResponse update(Long id, ClassCreateRequest request);

    void delete(Long id);

    List<UserResponse> getMembers(Long classId);

    void addMember(Long classId, Long userId);

    void removeMember(Long classId, Long userId);
}
