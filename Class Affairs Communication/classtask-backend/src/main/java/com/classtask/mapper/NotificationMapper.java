package com.classtask.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.classtask.model.entity.Notification;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface NotificationMapper extends BaseMapper<Notification> {

    int markAllAsReadByUserId(@Param("userId") Long userId);

    Long countUnreadByUserId(@Param("userId") Long userId);
}
