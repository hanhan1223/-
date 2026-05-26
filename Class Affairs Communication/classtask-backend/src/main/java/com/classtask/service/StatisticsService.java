package com.classtask.service;

import com.classtask.model.dto.response.CategoryStatisticsResponse;
import com.classtask.model.dto.response.ClassStatisticsResponse;
import com.classtask.model.dto.response.OverdueStatisticsResponse;
import com.classtask.model.dto.response.UserStatisticsResponse;
import java.util.List;

public interface StatisticsService {

    ClassStatisticsResponse getClassStatistics(Long classId);

    List<CategoryStatisticsResponse> getCategoryStatistics(Long classId);

    List<OverdueStatisticsResponse> getOverdueStatistics(Long classId);

    UserStatisticsResponse getMyStatistics();
}
