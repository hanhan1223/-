package com.classtask.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.classtask.model.entity.TaskRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

@Mapper
public interface TaskRecordMapper extends BaseMapper<TaskRecord> {

    Map<String, Object> selectTaskProgress(@Param("taskId") Long taskId);

    List<Map<String, Object>> selectUpcomingDeadlines(@Param("hours") int hours);
}
