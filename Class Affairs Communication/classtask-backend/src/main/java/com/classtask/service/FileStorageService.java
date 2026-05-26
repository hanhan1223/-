package com.classtask.service;

import com.classtask.model.dto.response.FileAttachmentResponse;
import org.springframework.web.multipart.MultipartFile;
import java.nio.file.Path;

public interface FileStorageService {

    FileAttachmentResponse upload(MultipartFile file, Long taskId, Long recordId);

    FileAttachmentResponse getById(Long id);

    Path getFilePath(Long id);

    void delete(Long id);
}
