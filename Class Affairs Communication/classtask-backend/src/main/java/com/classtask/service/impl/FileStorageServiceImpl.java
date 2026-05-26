package com.classtask.service.impl;

import com.classtask.config.MinioConfig;
import com.classtask.exception.BusinessException;
import com.classtask.exception.ErrorCode;
import com.classtask.mapper.FileAttachmentMapper;
import com.classtask.model.dto.response.FileAttachmentResponse;
import com.classtask.model.entity.FileAttachment;
import com.classtask.service.FileStorageService;
import com.classtask.util.SecurityUtil;
import io.minio.*;
import io.minio.http.Method;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileStorageServiceImpl implements FileStorageService {

    private final FileAttachmentMapper fileAttachmentMapper;
    private final MinioClient minioClient;
    private final MinioConfig minioConfig;

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;
    private static final int PRESIGNED_URL_EXPIRY_DAYS = 7;

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            ".jpg", ".jpeg", ".png", ".gif", ".bmp", ".webp",
            ".pdf", ".doc", ".docx", ".xls", ".xlsx", ".ppt", ".pptx",
            ".txt", ".csv", ".zip", ".rar", ".7z",
            ".mp3", ".mp4", ".wav", ".avi"
    );

    @PostConstruct
    public void initBucket() {
        try {
            boolean exists = minioClient.bucketExists(
                    BucketExistsArgs.builder().bucket(minioConfig.getBucketName()).build());
            if (!exists) {
                minioClient.makeBucket(
                        MakeBucketArgs.builder().bucket(minioConfig.getBucketName()).build());
                log.info("MinIO bucket '{}' created successfully", minioConfig.getBucketName());
            } else {
                log.info("MinIO bucket '{}' already exists", minioConfig.getBucketName());
            }
        } catch (Exception e) {
            log.error("Failed to initialize MinIO bucket '{}': {}", minioConfig.getBucketName(), e.getMessage(), e);
        }
    }

    @Override
    public FileAttachmentResponse upload(MultipartFile file, Long taskId, Long recordId) {
        if (file.isEmpty()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST);
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BusinessException(ErrorCode.FILE_TOO_LARGE);
        }

        try {
            String originalName = sanitizeFilename(file.getOriginalFilename());
            String ext = getExtension(originalName).toLowerCase();
            if (!ALLOWED_EXTENSIONS.contains(ext)) {
                throw new BusinessException(ErrorCode.FILE_TYPE_NOT_ALLOWED);
            }
            String storedName = UUID.randomUUID() + ext;
            String datePath = LocalDate.now().toString().replace("-", "/");
            String objectKey = "attachments/" + datePath + "/" + storedName;

            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(minioConfig.getBucketName())
                            .object(objectKey)
                            .stream(file.getInputStream(), file.getSize(), -1)
                            .contentType(file.getContentType())
                            .build());

            FileAttachment attachment = new FileAttachment();
            attachment.setTaskId(taskId);
            attachment.setRecordId(recordId);
            attachment.setOriginalName(originalName);
            attachment.setStoredName(storedName);
            attachment.setFilePath(objectKey);
            attachment.setFileSize(file.getSize());
            attachment.setContentType(file.getContentType());
            attachment.setUploadedBy(SecurityUtil.getCurrentUserId());
            fileAttachmentMapper.insert(attachment);

            return FileAttachmentResponse.fromEntity(attachment);
        } catch (Exception e) {
            log.error("Failed to upload file to MinIO: {}", e.getMessage(), e);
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
    public String getPresignedDownloadUrl(Long id) {
        FileAttachment attachment = fileAttachmentMapper.selectById(id);
        if (attachment == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        try {
            return minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.GET)
                            .bucket(minioConfig.getBucketName())
                            .object(attachment.getFilePath())
                            .expiry(PRESIGNED_URL_EXPIRY_DAYS, TimeUnit.DAYS)
                            .build());
        } catch (Exception e) {
            log.error("Failed to generate presigned URL for file {}: {}", id, e.getMessage(), e);
            throw new BusinessException(ErrorCode.FILE_DOWNLOAD_FAILED);
        }
    }

    @Override
    public InputStream getFileInputStream(Long id) {
        FileAttachment attachment = fileAttachmentMapper.selectById(id);
        if (attachment == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        try {
            return minioClient.getObject(
                    GetObjectArgs.builder()
                            .bucket(minioConfig.getBucketName())
                            .object(attachment.getFilePath())
                            .build());
        } catch (Exception e) {
            log.error("Failed to get file input stream for file {}: {}", id, e.getMessage(), e);
            throw new BusinessException(ErrorCode.FILE_DOWNLOAD_FAILED);
        }
    }

    @Override
    public Path getFilePath(Long id) {
        throw new UnsupportedOperationException("getFilePath is not supported with MinIO storage");
    }

    @Override
    public void delete(Long id) {
        FileAttachment attachment = fileAttachmentMapper.selectById(id);
        if (attachment == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        try {
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(minioConfig.getBucketName())
                            .object(attachment.getFilePath())
                            .build());
        } catch (Exception e) {
            log.warn("Failed to delete file from MinIO (id={}): {}", id, e.getMessage());
        }
        fileAttachmentMapper.deleteById(id);
    }

    private String getExtension(String filename) {
        if (filename == null || !filename.contains(".")) return "";
        return filename.substring(filename.lastIndexOf("."));
    }

    private String sanitizeFilename(String filename) {
        if (filename == null) return "unknown";
        // 移除路径分隔符，防止路径遍历攻击
        filename = filename.replace("/", "").replace("\\", "");
        // 移除空字节
        filename = filename.replace("\0", "");
        // 只保留文件名部分
        int lastSep = Math.max(filename.lastIndexOf('/'), filename.lastIndexOf('\\'));
        if (lastSep >= 0) {
            filename = filename.substring(lastSep + 1);
        }
        return filename.isEmpty() ? "unknown" : filename;
    }
}
