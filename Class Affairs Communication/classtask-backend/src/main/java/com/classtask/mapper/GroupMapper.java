package com.classtask.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.classtask.model.entity.GroupInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

@Mapper
public interface GroupMapper extends BaseMapper<GroupInfo> {

    List<Map<String, Object>> selectWithMemberCount(@Param("classId") Long classId);
}
