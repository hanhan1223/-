package com.classtask.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.classtask.mapper.AssignmentMapper;
import com.classtask.mapper.GroupMemberMapper;
import com.classtask.mapper.TaskMapper;
import com.classtask.mapper.TaskRecordMapper;
import com.classtask.mapper.UserMapper;
import com.classtask.model.dto.response.AssignmentResponse;
import com.classtask.model.entity.*;
import com.classtask.model.enums.AssignMode;
import com.classtask.model.enums.Role;
import com.classtask.model.enums.TaskStatus;
import com.classtask.service.impl.AssignmentServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import com.classtask.util.SecurityUtil;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AssignmentServiceTest {

    @InjectMocks
    private AssignmentServiceImpl assignmentService;

    @Mock
    private AssignmentMapper assignmentMapper;
    @Mock
    private TaskRecordMapper taskRecordMapper;
    @Mock
    private TaskMapper taskMapper;
    @Mock
    private UserMapper userMapper;
    @Mock
    private GroupMemberMapper groupMemberMapper;

    @Test
    void assignToClass_success() {
        Task task = new Task();
        task.setId(1L);
        task.setClassId(1L);
        task.setAssignMode(AssignMode.WHOLE_CLASS);

        User student1 = new User();
        student1.setId(10L);
        User student2 = new User();
        student2.setId(11L);

        try (MockedStatic<SecurityUtil> mocked = mockStatic(SecurityUtil.class)) {
            mocked.when(SecurityUtil::getCurrentUserId).thenReturn(1L);
            when(taskMapper.selectById(1L)).thenReturn(task);
            when(assignmentMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
            when(userMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(student1, student2));
            when(taskRecordMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);

            AssignmentResponse result = assignmentService.assignToClass(1L);

            assertNotNull(result);
            assertEquals(AssignMode.WHOLE_CLASS, result.getAssignMode());
            verify(assignmentMapper).insert(any(Assignment.class));
            verify(taskRecordMapper, times(2)).insert(any(TaskRecord.class));
        }
    }

    @Test
    void assignToClass_alreadyAssigned() {
        Task task = new Task();
        task.setId(1L);
        task.setAssignMode(AssignMode.WHOLE_CLASS);

        try (MockedStatic<SecurityUtil> mocked = mockStatic(SecurityUtil.class)) {
            mocked.when(SecurityUtil::getCurrentUserId).thenReturn(1L);
            when(taskMapper.selectById(1L)).thenReturn(task);
            when(assignmentMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);

            assertThrows(com.classtask.exception.BusinessException.class,
                    () -> assignmentService.assignToClass(1L));
        }
    }
}
