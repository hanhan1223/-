package com.classtask.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.classtask.exception.BusinessException;
import com.classtask.exception.ErrorCode;
import com.classtask.mapper.AssignmentMapper;
import com.classtask.mapper.GroupMemberMapper;
import com.classtask.mapper.TaskMapper;
import com.classtask.mapper.TaskRecordMapper;
import com.classtask.mapper.UserMapper;
import com.classtask.model.dto.response.AssignmentResponse;
import com.classtask.model.entity.*;
import com.classtask.model.enums.AssignMode;
import com.classtask.model.enums.TaskStatus;
import com.classtask.service.AssignmentService;
import com.classtask.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AssignmentServiceImpl implements AssignmentService {

    private final AssignmentMapper assignmentMapper;
    private final TaskRecordMapper taskRecordMapper;
    private final TaskMapper taskMapper;
    private final UserMapper userMapper;
    private final GroupMemberMapper groupMemberMapper;

    @Override
    @Transactional
    public List<AssignmentResponse> assignToIndividual(Long taskId, List<Long> userIds) {
        Long assignedBy = SecurityUtil.getCurrentUserId();
        Task task = taskMapper.selectById(taskId);
        if (task == null) throw new BusinessException(ErrorCode.TASK_NOT_FOUND);

        List<AssignmentResponse> assignments = new ArrayList<>();
        for (Long userId : userIds) {
            Long count = assignmentMapper.selectCount(
                    new LambdaQueryWrapper<Assignment>()
                            .eq(Assignment::getTaskId, taskId)
                            .eq(Assignment::getAssigneeId, userId));
            if (count > 0) continue;

            Assignment assignment = new Assignment();
            assignment.setTaskId(taskId);
            assignment.setAssigneeId(userId);
            assignment.setAssignMode(AssignMode.INDIVIDUAL);
            assignment.setAssignedBy(assignedBy);
            assignmentMapper.insert(assignment);
            assignments.add(AssignmentResponse.fromEntity(assignment));

            createTaskRecord(taskId, userId);
        }
        return assignments;
    }

    @Override
    @Transactional
    public List<AssignmentResponse> assignToGroup(Long taskId, List<Long> groupIds) {
        Long assignedBy = SecurityUtil.getCurrentUserId();
        Task task = taskMapper.selectById(taskId);
        if (task == null) throw new BusinessException(ErrorCode.TASK_NOT_FOUND);

        List<AssignmentResponse> assignments = new ArrayList<>();
        for (Long groupId : groupIds) {
            Long count = assignmentMapper.selectCount(
                    new LambdaQueryWrapper<Assignment>()
                            .eq(Assignment::getTaskId, taskId)
                            .eq(Assignment::getGroupId, groupId));
            if (count > 0) continue;

            Assignment assignment = new Assignment();
            assignment.setTaskId(taskId);
            assignment.setGroupId(groupId);
            assignment.setAssignMode(AssignMode.GROUP);
            assignment.setAssignedBy(assignedBy);
            assignmentMapper.insert(assignment);
            assignments.add(AssignmentResponse.fromEntity(assignment));

            List<Long> memberIds = groupMemberMapper.selectList(
                    new LambdaQueryWrapper<GroupMember>().eq(GroupMember::getGroupId, groupId))
                    .stream().map(GroupMember::getUserId).toList();
            for (Long userId : memberIds) {
                createTaskRecord(taskId, userId);
            }
        }
        return assignments;
    }

    @Override
    @Transactional
    public AssignmentResponse assignToClass(Long taskId) {
        Long assignedBy = SecurityUtil.getCurrentUserId();
        Task task = taskMapper.selectById(taskId);
        if (task == null) throw new BusinessException(ErrorCode.TASK_NOT_FOUND);
        if (task.getAssignMode() != AssignMode.WHOLE_CLASS) {
            throw new BusinessException(400, "该任务不是全班指派模式");
        }

        Long count = assignmentMapper.selectCount(
                new LambdaQueryWrapper<Assignment>()
                        .eq(Assignment::getTaskId, taskId)
                        .eq(Assignment::getAssignMode, AssignMode.WHOLE_CLASS));
        if (count > 0) throw new BusinessException(ErrorCode.ASSIGNMENT_DUPLICATE);

        Assignment assignment = new Assignment();
        assignment.setTaskId(taskId);
        assignment.setAssignMode(AssignMode.WHOLE_CLASS);
        assignment.setAssignedBy(assignedBy);
        assignmentMapper.insert(assignment);

        List<User> students = userMapper.selectList(
                new LambdaQueryWrapper<User>()
                        .eq(User::getClassId, task.getClassId())
                        .eq(User::getRole, com.classtask.model.enums.Role.EXECUTOR));
        for (User student : students) {
            createTaskRecord(taskId, student.getId());
        }

        return AssignmentResponse.fromEntity(assignment);
    }

    @Override
    public List<AssignmentResponse> getByTaskId(Long taskId) {
        return assignmentMapper.selectList(
                        new LambdaQueryWrapper<Assignment>().eq(Assignment::getTaskId, taskId))
                .stream().map(AssignmentResponse::fromEntity).toList();
    }

    @Override
    @Transactional
    public void delete(Long assignmentId) {
        Assignment assignment = assignmentMapper.selectById(assignmentId);
        if (assignment == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        assignmentMapper.deleteById(assignmentId);
    }

    private void createTaskRecord(Long taskId, Long userId) {
        Long count = taskRecordMapper.selectCount(
                new LambdaQueryWrapper<TaskRecord>()
                        .eq(TaskRecord::getTaskId, taskId)
                        .eq(TaskRecord::getUserId, userId));
        if (count > 0) return;

        TaskRecord record = new TaskRecord();
        record.setTaskId(taskId);
        record.setUserId(userId);
        record.setStatus(TaskStatus.PENDING);
        taskRecordMapper.insert(record);
    }
}
