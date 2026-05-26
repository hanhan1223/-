package com.classtask.controller;

import com.classtask.exception.BusinessException;
import com.classtask.exception.ErrorCode;
import com.classtask.model.dto.response.ApiResponse;
import com.classtask.model.dto.response.CategoryStatisticsResponse;
import com.classtask.model.dto.response.ClassStatisticsResponse;
import com.classtask.model.dto.response.OverdueStatisticsResponse;
import com.classtask.model.dto.response.UserStatisticsResponse;
import com.classtask.model.entity.User;
import com.classtask.model.enums.Role;
import com.classtask.service.StatisticsService;
import com.classtask.util.SecurityUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Slf4j
@Tag(name = "统计")
@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statisticsService;

    @Operation(summary = "班级统计")
    @GetMapping("/class/{classId}")
    public ApiResponse<ClassStatisticsResponse> classStatistics(@PathVariable Long classId) {
        log.info("查询班级统计: classId={}, userId={}", classId, SecurityUtil.getCurrentUserId());
        checkClassAccess(classId);
        return ApiResponse.success(statisticsService.getClassStatistics(classId));
    }

    @Operation(summary = "按分类统计")
    @GetMapping("/class/{classId}/category")
    public ApiResponse<List<CategoryStatisticsResponse>> categoryStatistics(@PathVariable Long classId) {
        log.info("查询班级分类统计: classId={}, userId={}", classId, SecurityUtil.getCurrentUserId());
        checkClassAccess(classId);
        return ApiResponse.success(statisticsService.getCategoryStatistics(classId));
    }

    @Operation(summary = "逾期统计")
    @GetMapping("/class/{classId}/overdue")
    public ApiResponse<List<OverdueStatisticsResponse>> overdueStatistics(@PathVariable Long classId) {
        log.info("查询班级逾期统计: classId={}, userId={}", classId, SecurityUtil.getCurrentUserId());
        checkClassAccess(classId);
        return ApiResponse.success(statisticsService.getOverdueStatistics(classId));
    }

    @Operation(summary = "个人统计")
    @GetMapping("/my")
    public ApiResponse<UserStatisticsResponse> myStatistics() {
        log.info("查询个人统计: userId={}", SecurityUtil.getCurrentUserId());
        return ApiResponse.success(statisticsService.getMyStatistics());
    }

    private void checkClassAccess(Long classId) {
        User user = SecurityUtil.getCurrentUser();
        if (user.getRole() != Role.ADMIN && !classId.equals(user.getClassId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
    }
}
