package com.classtask.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.classtask.model.entity.ClassInfo;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;
import java.util.Map;

@Mapper
public interface ClassMapper extends BaseMapper<ClassInfo> {

    List<Map<String, Object>> selectWithMemberCount();
}
