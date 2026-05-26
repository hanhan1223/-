package com.classtask.service.impl;

import com.classtask.mapper.TaskMapper;
import com.classtask.model.dto.response.CategoryStatisticsResponse;
import com.classtask.model.dto.response.ClassStatisticsResponse;
import com.classtask.model.dto.response.OverdueStatisticsResponse;
import com.classtask.model.dto.response.UserStatisticsResponse;
import com.classtask.service.StatisticsService;
import com.classtask.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {

    private final TaskMapper taskMapper;

    @Override
    public ClassStatisticsResponse getClassStatistics(Long classId) {
        List<Map<String, Object>> classStats = taskMapper.selectClassStatistics(classId);
        Map<String, Object> overviewMap = classStats.isEmpty() ? new HashMap<>() : classStats.get(0);

        return ClassStatisticsResponse.fromMaps(
                overviewMap,
                taskMapper.selectCategoryStatistics(classId),
                taskMapper.selectOverdueStatistics(classId));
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
        List<Map<String, Object>> userStats = taskMapper.selectUserStatistics(userId);
        Map<String, Object> overviewMap = userStats.isEmpty() ? new HashMap<>() : userStats.get(0);

        return UserStatisticsResponse.fromMaps(
                overviewMap,
                taskMapper.selectUserCategoryStatistics(userId));
    }
}
