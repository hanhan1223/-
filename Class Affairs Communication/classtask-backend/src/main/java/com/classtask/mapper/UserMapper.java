package com.classtask.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.classtask.model.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface UserMapper extends BaseMapper<User> {

    Long selectCountByClassId(@Param("classId") Long classId);

    int batchInsert(@Param("list") List<User> users);
}
