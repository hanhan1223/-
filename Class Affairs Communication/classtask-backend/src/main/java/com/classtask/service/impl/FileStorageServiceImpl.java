package com.classtask.service.impl;

import com.classtask.exception.BusinessException;
import com.classtask.exception.ErrorCode;
import com.classtask.mapper.FileAttachmentMapper;
import com.classtask.model.dto.response.FileAttachmentResponse;
import com.classtask.model.entity.FileAttachment;
import com.classtask.service.FileStorageService;
import com.classtask.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileStorageServiceImpl implements FileStorageService {

    private final FileAttachmentMapper fileAttachmentMapper;

    @Value("${file.storage.path}")
    private String storagePath;

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;

    @Override
    public FileAttachmentResponse upload(MultipartFile file, Long taskId, Long recordId) {
        if (file.isEmpty()) {
            throw new BusinessException("文件不能为空");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BusinessException(ErrorCode.FILE_TOO_LARGE);
        }

        try {
            String originalName = file.getOriginalFilename();
            String storedName = UUID.randomUUID() + getExtension(originalName);
            String datePath = java.time.LocalDate.now().toString().replace("-", "/");
            Path uploadDir = Paths.get(storagePath, datePath);
            Files.createDirectories(uploadDir);
            Path filePath = uploadDir.resolve(storedName);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            FileAttachment attachment = new FileAttachment();
            attachment.setTaskId(taskId);
            attachment.setRecordId(recordId);
            attachment.setOriginalName(originalName);
            attachment.setStoredName(storedName);
            attachment.setFilePath(datePath + "/" + storedName);
            attachment.setFileSize(file.getSize());
            attachment.setContentType(file.getContentType());
            attachment.setUploadedBy(SecurityUtil.getCurrentUserId());
            fileAttachmentMapper.insert(attachment);

            return FileAttachmentResponse.fromEntity(attachment);
        } catch (IOException e) {
            throw new BusinessException(ErrorCode.FILE_UPLOAD_FAILED);
        }
    }

    @Override
    public FileAttachmentResponse getById(Long id) {
        FileAttachment attachment = fileAttachmentMapper.selectById(id);
        if (attachment == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        return FileAttachmentResponse.fromEntity(attachment);
    }

    @Override
    public Path getFilePath(Long id) {
        FileAttachment attachment = fileAttachmentMapper.selectById(id);
        if (attachment == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        return Paths.get(storagePath, attachment.getFilePath());
    }

    @Override
    public void delete(Long id) {
        FileAttachment attachment = fileAttachmentMapper.selectById(id);
        if (attachment == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        try {
            Files.deleteIfExists(Paths.get(storagePath, attachment.getFilePath()));
        } catch (IOException ignored) {}
        fileAttachmentMapper.deleteById(id);
    }

    private String getExtension(String filename) {
        if (filename == null || !filename.contains(".")) return "";
        return filename.substring(filename.lastIndexOf("."));
    }
}
