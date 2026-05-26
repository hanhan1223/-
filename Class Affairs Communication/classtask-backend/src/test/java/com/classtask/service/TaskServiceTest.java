package com.classtask.service;

import com.classtask.exception.BusinessException;
import com.classtask.mapper.TaskMapper;
import com.classtask.model.dto.request.TaskCreateRequest;
import com.classtask.model.dto.request.TaskUpdateRequest;
import com.classtask.model.dto.response.TaskResponse;
import com.classtask.model.entity.Task;
import com.classtask.model.entity.User;
import com.classtask.model.enums.Role;
import com.classtask.model.enums.TaskCategory;
import com.classtask.model.enums.TaskPriority;
import com.classtask.model.enums.TaskStatus;
import com.classtask.service.impl.TaskServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import com.classtask.util.SecurityUtil;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @InjectMocks
    private TaskServiceImpl taskService;

    @Mock
    private TaskMapper taskMapper;
    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Test
    void createTask_success() {
        TaskCreateRequest request = new TaskCreateRequest();
        request.setTitle("测试任务");
        request.setCategory(TaskCategory.HOMEWORK);
        request.setClassId(1L);
        request.setDeadline(LocalDateTime.now().plusDays(3));

        User currentUser = new User();
        currentUser.setId(1L);
        currentUser.setRole(Role.ADMIN);

        try (MockedStatic<SecurityUtil> mocked = mockStatic(SecurityUtil.class)) {
            mocked.when(SecurityUtil::getCurrentUser).thenReturn(currentUser);
            when(taskMapper.insert(any(Task.class))).thenAnswer(invocation -> {
                Task t = invocation.getArgument(0);
                t.setId(1L);
                return 1;
            });

            TaskResponse result = taskService.create(request);

            assertNotNull(result);
            assertEquals("测试任务", result.getTitle());
            assertEquals(TaskStatus.PENDING, result.getStatus());
            assertEquals(TaskPriority.MEDIUM, result.getPriority());
        }
    }

    @Test
    void getById_notFound() {
        when(taskMapper.selectById(999L)).thenReturn(null);
        assertThrows(BusinessException.class, () -> taskService.getById(999L));
    }

    @Test
    void update_completedTask() {
        Task task = new Task();
        task.setId(1L);
        task.setStatus(TaskStatus.COMPLETED);

        TaskUpdateRequest request = new TaskUpdateRequest();
        request.setTitle("新标题");

        when(taskMapper.selectById(1L)).thenReturn(task);

        assertThrows(BusinessException.class,
                () -> taskService.update(1L, request));
    }
}
