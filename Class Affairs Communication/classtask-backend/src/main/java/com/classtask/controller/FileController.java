package com.classtask.controller;

import com.classtask.model.dto.response.ApiResponse;
import com.classtask.model.dto.response.FileAttachmentResponse;
import com.classtask.model.entity.FileAttachment;
import com.classtask.service.FileStorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

@Tag(name = "文件管理")
@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {

    private final FileStorageService fileStorageService;

    @Operation(summary = "上传文件")
    @PostMapping("/upload")
    public ApiResponse<FileAttachmentResponse> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) Long taskId,
            @RequestParam(required = false) Long recordId) {
        return ApiResponse.success(fileStorageService.upload(file, taskId, recordId));
    }

    @Operation(summary = "下载文件")
    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable Long id) {
        FileAttachmentResponse attachment = fileStorageService.getById(id);
        Path filePath = fileStorageService.getFilePath(id);
        Resource resource = new FileSystemResource(filePath);

        String encodedName = URLEncoder.encode(attachment.getOriginalName(), StandardCharsets.UTF_8)
                .replace("+", "%20");

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(
                        attachment.getContentType() != null ? attachment.getContentType() : "application/octet-stream"))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename*=UTF-8''" + encodedName)
                .body(resource);
    }

    @Operation(summary = "删除文件")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        fileStorageService.delete(id);
        return ApiResponse.success();
    }
}
