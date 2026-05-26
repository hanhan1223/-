package com.classtask.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.classtask.model.entity.Assignment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

@Mapper
public interface AssignmentMapper extends BaseMapper<Assignment> {

    List<Long> selectTaskIdsByAssigneeId(@Param("userId") Long userId);

    List<Map<String, Object>> selectAssigneesByTaskId(@Param("taskId") Long taskId);
}
