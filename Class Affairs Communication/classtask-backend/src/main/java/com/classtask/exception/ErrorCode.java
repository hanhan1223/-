package com.classtask.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // 通用
    SUCCESS(200, "操作成功"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或登录已过期"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),
    INTERNAL_ERROR(500, "服务器内部错误"),

    // 认证 1xxx
    USERNAME_EXISTS(1001, "用户名已存在"),
    PASSWORD_ERROR(1002, "密码错误"),
    USER_DISABLED(1003, "用户已被禁用"),
    TOKEN_EXPIRED(1004, "Token已过期"),
    TOKEN_INVALID(1005, "Token无效"),
    STUDENT_NO_EXISTS(1006, "学号已存在"),

    // 业务 2xxx
    CLASS_NOT_FOUND(2001, "班级不存在"),
    TASK_NOT_FOUND(2002, "任务不存在"),
    GROUP_NOT_FOUND(2003, "小组不存在"),
    ASSIGNMENT_DUPLICATE(2004, "已指派该任务"),
    FILE_TOO_LARGE(2005, "文件超过10MB限制"),
    FILE_UPLOAD_FAILED(2006, "文件上传失败"),
    TASK_ALREADY_COMPLETED(2007, "任务已完成，不可修改"),
    RECORD_NOT_FOUND(2008, "执行记录不存在"),
    FILE_DOWNLOAD_FAILED(2009, "文件下载失败"),
    FILE_TYPE_NOT_ALLOWED(2010, "不支持的文件类型");

    private final int code;
    private final String message;
}
