package com.classtask.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.classtask.model.entity.FileAttachment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface FileAttachmentMapper extends BaseMapper<FileAttachment> {

    List<FileAttachment> selectByTaskId(@Param("taskId") Long taskId);

    List<FileAttachment> selectByRecordId(@Param("recordId") Long recordId);
}
