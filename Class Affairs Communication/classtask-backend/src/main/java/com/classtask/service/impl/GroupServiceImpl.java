package com.classtask.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.classtask.exception.BusinessException;
import com.classtask.exception.ErrorCode;
import com.classtask.mapper.GroupMemberMapper;
import com.classtask.mapper.GroupMapper;
import com.classtask.mapper.UserMapper;
import com.classtask.model.dto.request.GroupCreateRequest;
import com.classtask.model.dto.response.GroupResponse;
import com.classtask.model.dto.response.UserResponse;
import com.classtask.model.entity.GroupInfo;
import com.classtask.model.entity.GroupMember;
import com.classtask.model.entity.User;
import com.classtask.service.GroupService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GroupServiceImpl implements GroupService {

    private final GroupMapper groupMapper;
    private final GroupMemberMapper groupMemberMapper;
    private final UserMapper userMapper;

    @Override
    @Transactional
    public GroupResponse create(GroupCreateRequest request) {
        GroupInfo group = new GroupInfo();
        group.setName(request.getName());
        group.setClassId(request.getClassId());
        group.setLeaderId(request.getLeaderId());
        group.setDescription(request.getDescription());
        groupMapper.insert(group);
        return GroupResponse.fromEntity(group);
    }

    @Override
    public GroupResponse getById(Long id) {
        GroupInfo group = groupMapper.selectById(id);
        if (group == null) {
            throw new BusinessException(ErrorCode.GROUP_NOT_FOUND);
        }
        return GroupResponse.fromEntity(group);
    }

    @Override
    public List<GroupResponse> list(Long classId) {
        return groupMapper.selectList(
                        new LambdaQueryWrapper<GroupInfo>()
                                .eq(classId != null, GroupInfo::getClassId, classId)
                                .orderByDesc(GroupInfo::getCreatedAt))
                .stream().map(GroupResponse::fromEntity).toList();
    }

    @Override
    @Transactional
    public GroupResponse update(Long id, GroupCreateRequest request) {
        GroupInfo group = groupMapper.selectById(id);
        if (group == null) {
            throw new BusinessException(ErrorCode.GROUP_NOT_FOUND);
        }
        if (request.getName() != null) group.setName(request.getName());
        if (request.getLeaderId() != null) group.setLeaderId(request.getLeaderId());
        if (request.getDescription() != null) group.setDescription(request.getDescription());
        groupMapper.updateById(group);
        return GroupResponse.fromEntity(group);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        GroupInfo group = groupMapper.selectById(id);
        if (group == null) {
            throw new BusinessException(ErrorCode.GROUP_NOT_FOUND);
        }
        groupMapper.deleteById(id);
        groupMemberMapper.delete(
                new LambdaQueryWrapper<GroupMember>().eq(GroupMember::getGroupId, id));
    }

    @Override
    @Transactional
    public void addMember(Long groupId, Long userId) {
        Long count = groupMemberMapper.selectCount(
                new LambdaQueryWrapper<GroupMember>()
                        .eq(GroupMember::getGroupId, groupId)
                        .eq(GroupMember::getUserId, userId));
        if (count > 0) return;

        GroupMember member = new GroupMember();
        member.setGroupId(groupId);
        member.setUserId(userId);
        member.setJoinedAt(LocalDateTime.now());
        groupMemberMapper.insert(member);
    }

    @Override
    public void removeMember(Long groupId, Long userId) {
        groupMemberMapper.delete(
                new LambdaQueryWrapper<GroupMember>()
                        .eq(GroupMember::getGroupId, groupId)
                        .eq(GroupMember::getUserId, userId));
    }

    @Override
    public List<UserResponse> getMembers(Long groupId) {
        List<GroupMember> members = groupMemberMapper.selectList(
                new LambdaQueryWrapper<GroupMember>().eq(GroupMember::getGroupId, groupId));
        List<Long> userIds = members.stream().map(GroupMember::getUserId).toList();
        if (userIds.isEmpty()) return List.of();
        return userMapper.selectBatchIds(userIds).stream().map(UserResponse::fromEntity).toList();
    }

    @Override
    public List<Long> getMemberIds(Long groupId) {
        return groupMemberMapper.selectList(
                        new LambdaQueryWrapper<GroupMember>().eq(GroupMember::getGroupId, groupId))
                .stream().map(GroupMember::getUserId).toList();
    }
}
