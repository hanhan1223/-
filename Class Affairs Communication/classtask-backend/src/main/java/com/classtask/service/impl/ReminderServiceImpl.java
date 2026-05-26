package com.classtask.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.classtask.mapper.NotificationMapper;
import com.classtask.mapper.TaskMapper;
import com.classtask.mapper.TaskRecordMapper;
import com.classtask.model.entity.Notification;
import com.classtask.model.entity.Task;
import com.classtask.model.entity.TaskRecord;
import com.classtask.model.enums.TaskStatus;
import com.classtask.service.ReminderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReminderServiceImpl implements ReminderService {

    private final TaskMapper taskMapper;
    private final TaskRecordMapper taskRecordMapper;
    private final NotificationMapper notificationMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    @Scheduled(fixedRate = 300_000)
    public void checkDeadlines() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime in24h = now.plusHours(24);
        LocalDateTime in1h = now.plusHours(1);

        List<Task> tasks24h = taskMapper.selectList(
                new LambdaQueryWrapper<Task>()
                        .between(Task::getDeadline, now, in24h)
                        .in(Task::getStatus, TaskStatus.PENDING, TaskStatus.IN_PROGRESS)
                        .eq(Task::getDeleted, 0));

        for (Task task : tasks24h) {
            sendReminder(task, "24h");
        }

        List<Task> tasks1h = taskMapper.selectList(
                new LambdaQueryWrapper<Task>()
                        .between(Task::getDeadline, now, in1h)
                        .in(Task::getStatus, TaskStatus.PENDING, TaskStatus.IN_PROGRESS)
                        .eq(Task::getDeleted, 0));

        for (Task task : tasks1h) {
            sendReminder(task, "1h");
        }

        log.info("到期提醒检查完成: 24h={}, 1h={}", tasks24h.size(), tasks1h.size());
    }

    @Override
    @Scheduled(fixedRate = 600_000)
    public void markOverdue() {
        LocalDateTime now = LocalDateTime.now();

        taskMapper.selectList(
                        new LambdaQueryWrapper<Task>()
                                .lt(Task::getDeadline, now)
                                .in(Task::getStatus, TaskStatus.PENDING, TaskStatus.IN_PROGRESS)
                                .eq(Task::getDeleted, 0))
                .forEach(task -> {
                    task.setStatus(TaskStatus.OVERDUE);
                    taskMapper.updateById(task);
                });

        // 批量查询逾期任务ID，避免 N+1 查询
        Set<Long> overdueTaskIds = taskMapper.selectList(
                        new LambdaQueryWrapper<Task>()
                                .lt(Task::getDeadline, now)
                                .eq(Task::getStatus, TaskStatus.OVERDUE)
                                .eq(Task::getDeleted, 0))
                .stream().map(Task::getId).collect(Collectors.toSet());

        if (!overdueTaskIds.isEmpty()) {
            taskRecordMapper.selectList(
                            new LambdaQueryWrapper<TaskRecord>()
                                    .in(TaskRecord::getTaskId, overdueTaskIds)
                                    .in(TaskRecord::getStatus, TaskStatus.PENDING, TaskStatus.IN_PROGRESS))
                    .forEach(record -> {
                        record.setStatus(TaskStatus.OVERDUE);
                        taskRecordMapper.updateById(record);
                    });
        }

        log.info("逾期标记完成");
    }

    private void sendReminder(Task task, String type) {
        List<TaskRecord> records = taskRecordMapper.selectList(
                new LambdaQueryWrapper<TaskRecord>()
                        .eq(TaskRecord::getTaskId, task.getId())
                        .in(TaskRecord::getStatus, TaskStatus.PENDING, TaskStatus.IN_PROGRESS));

        for (TaskRecord record : records) {
            String redisKey = "reminder:sent:" + task.getId() + ":" + record.getUserId() + ":" + type;
            if (Boolean.TRUE.equals(redisTemplate.hasKey(redisKey))) continue;

            Notification notification = new Notification();
            notification.setUserId(record.getUserId());
            notification.setType("REMINDER");
            notification.setTitle("任务即将到期提醒");
            notification.setContent("任务「" + task.getTitle() + "」将在" + ("24h".equals(type) ? "24小时" : "1小时") + "后到期");
            notification.setTaskId(task.getId());
            notification.setIsRead(0);
            notificationMapper.insert(notification);

            redisTemplate.opsForValue().set(redisKey, "1", 48, TimeUnit.HOURS);
        }
    }
}
