package com.classtask.service;

import com.classtask.model.dto.request.UserCreateRequest;
import com.classtask.model.dto.request.UserUpdateRequest;
import com.classtask.model.dto.response.PageResponse;
import com.classtask.model.dto.response.UserResponse;
import com.classtask.model.enums.Role;

public interface UserService {

    UserResponse create(UserCreateRequest request);

    UserResponse getById(Long id);

    PageResponse<UserResponse> list(String keyword, Long classId, Role role, int page, int size);

    UserResponse updateRole(Long id, Role role);

    UserResponse updateUser(Long id, UserUpdateRequest request);

    void disable(Long id);

    void enable(Long id);
}
