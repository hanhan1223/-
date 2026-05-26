package com.classtask.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("file_attachment")
public class FileAttachment {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long taskId;

    private Long recordId;

    private String originalName;

    private String storedName;

    private String filePath;

    private Long fileSize;

    private String contentType;

    private Long uploadedBy;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
