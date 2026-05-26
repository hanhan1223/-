package com.classtask.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.classtask.model.entity.GroupMember;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface GroupMemberMapper extends BaseMapper<GroupMember> {

    int batchInsert(@Param("list") List<GroupMember> members);

    List<Long> selectGroupIdsByUserId(@Param("userId") Long userId);
}
