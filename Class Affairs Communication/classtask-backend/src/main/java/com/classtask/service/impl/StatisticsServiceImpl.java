package com.classtask.service.impl;

import com.classtask.mapper.TaskMapper;
import com.classtask.model.dto.response.CategoryStatisticsResponse;
import com.classtask.model.dto.response.ClassStatisticsResponse;
import com.classtask.model.dto.response.OverdueStatisticsResponse;
import com.classtask.model.dto.response.UserStatisticsResponse;
import com.classtask.service.StatisticsService;
import com.classtask.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {

    private final TaskMapper taskMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    public ClassStatisticsResponse getClassStatistics(Long classId) {
        String cacheKey = "stats:class:" + classId;
        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached instanceof ClassStatisticsResponse) {
            return (ClassStatisticsResponse) cached;
        }

        List<Map<String, Object>> classStats = taskMapper.selectClassStatistics(classId);
        Map<String, Object> overviewMap = classStats.isEmpty() ? new HashMap<>() : classStats.get(0);

        ClassStatisticsResponse resp = ClassStatisticsResponse.fromMaps(
                overviewMap,
                taskMapper.selectCategoryStatistics(classId),
                taskMapper.selectOverdueStatistics(classId));

        redisTemplate.opsForValue().set(cacheKey, resp, 5, TimeUnit.MINUTES);
        return resp;
    }

    @Override
    public List<CategoryStatisticsResponse> getCategoryStatistics(Long classId) {
        return CategoryStatisticsResponse.fromMaps(taskMapper.selectCategoryStatistics(classId));
    }

    @Override
    public List<OverdueStatisticsResponse> getOverdueStatistics(Long classId) {
        return OverdueStatisticsResponse.fromMaps(taskMapper.selectOverdueStatistics(classId));
    }

    @Override
    public UserStatisticsResponse getMyStatistics() {
        Long userId = SecurityUtil.getCurrentUserId();
        String cacheKey = "stats:user:" + userId;
        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached instanceof UserStatisticsResponse) {
            return (UserStatisticsResponse) cached;
        }

        List<Map<String, Object>> userStats = taskMapper.selectUserStatistics(userId);
        Map<String, Object> overviewMap = userStats.isEmpty() ? new HashMap<>() : userStats.get(0);

        UserStatisticsResponse resp = UserStatisticsResponse.fromMaps(
                overviewMap,
                taskMapper.selectUserCategoryStatistics(userId));

        redisTemplate.opsForValue().set(cacheKey, resp, 5, TimeUnit.MINUTES);
        return resp;
    }
}
