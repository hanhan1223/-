package com.classtask.controller;

import com.classtask.model.dto.response.ApiResponse;
import com.classtask.model.dto.response.FileAttachmentResponse;
import com.classtask.service.FileStorageService;
import com.classtask.util.SecurityUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.view.RedirectView;

@Slf4j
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
        log.info("上传文件: fileName={}, size={}, taskId={}, recordId={}, userId={}",
                file.getOriginalFilename(), file.getSize(), taskId, recordId, SecurityUtil.getCurrentUserId());
        return ApiResponse.success(fileStorageService.upload(file, taskId, recordId));
    }

    @Operation(summary = "获取文件信息")
    @GetMapping("/{id}")
    public ApiResponse<FileAttachmentResponse> getById(@PathVariable Long id) {
        log.info("查询文件信息: fileId={}", id);
        return ApiResponse.success(fileStorageService.getById(id));
    }

    @Operation(summary = "下载文件（302重定向到MinIO预签名URL）")
    @GetMapping("/{id}/download")
    public RedirectView download(@PathVariable Long id) {
        log.info("下载文件: fileId={}", id);
        String presignedUrl = fileStorageService.getPresignedDownloadUrl(id);
        return new RedirectView(presignedUrl);
    }

    @Operation(summary = "获取文件下载链接")
    @GetMapping("/{id}/url")
    public ApiResponse<String> getDownloadUrl(@PathVariable Long id) {
        log.info("获取文件下载链接: fileId={}", id);
        return ApiResponse.success(fileStorageService.getPresignedDownloadUrl(id));
    }

    @Operation(summary = "删除文件")
    @PostMapping("/{id}/delete")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        log.info("删除文件: fileId={}", id);
        fileStorageService.delete(id);
        return ApiResponse.success();
    }
}
