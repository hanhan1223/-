package com.classtask.service;

import com.classtask.model.dto.request.GroupCreateRequest;
import com.classtask.model.dto.response.GroupResponse;
import com.classtask.model.dto.response.UserResponse;
import java.util.List;

public interface GroupService {

    GroupResponse create(GroupCreateRequest request);

    GroupResponse getById(Long id);

    List<GroupResponse> list(Long classId);

    GroupResponse update(Long id, GroupCreateRequest request);

    void delete(Long id);

    void addMember(Long groupId, Long userId);

    void removeMember(Long groupId, Long userId);

    List<UserResponse> getMembers(Long groupId);

    List<Long> getMemberIds(Long groupId);
}
