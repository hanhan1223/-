package com.classtask.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.classtask.model.entity.Task;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

@Mapper
public interface TaskMapper extends BaseMapper<Task> {

    List<Map<String, Object>> selectClassStatistics(@Param("classId") Long classId);

    List<Map<String, Object>> selectCategoryStatistics(@Param("classId") Long classId);

    List<Map<String, Object>> selectOverdueStatistics(@Param("classId") Long classId);

    List<Map<String, Object>> selectUserStatistics(@Param("userId") Long userId);

    List<Map<String, Object>> selectUserCategoryStatistics(@Param("userId") Long userId);
}
