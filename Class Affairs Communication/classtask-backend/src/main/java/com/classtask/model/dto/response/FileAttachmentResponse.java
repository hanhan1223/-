package com.classtask.model.dto.response;

import com.classtask.model.entity.FileAttachment;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class FileAttachmentResponse {

    private Long id;
    private Long taskId;
    private Long recordId;
    private String originalName;
    private Long fileSize;
    private String contentType;
    private Long uploadedBy;
    private LocalDateTime createdAt;

    public static FileAttachmentResponse fromEntity(FileAttachment attachment) {
        if (attachment == null) return null;
        FileAttachmentResponse resp = new FileAttachmentResponse();
        resp.setId(attachment.getId());
        resp.setTaskId(attachment.getTaskId());
        resp.setRecordId(attachment.getRecordId());
        resp.setOriginalName(attachment.getOriginalName());
        resp.setFileSize(attachment.getFileSize());
        resp.setContentType(attachment.getContentType());
        resp.setUploadedBy(attachment.getUploadedBy());
        resp.setCreatedAt(attachment.getCreatedAt());
        return resp;
    }
}
