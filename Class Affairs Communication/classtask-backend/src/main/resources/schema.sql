-- 班务通 (ClassTask) 数据库初始化脚本
CREATE DATABASE IF NOT EXISTS classtask DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
USE classtask;

-- 班级信息表
CREATE TABLE IF NOT EXISTS `class_info` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT,
    `name`        VARCHAR(100) NOT NULL COMMENT '班级名称',
    `grade`       VARCHAR(20)  DEFAULT NULL COMMENT '年级',
    `department`  VARCHAR(100) DEFAULT NULL COMMENT '院系',
    `admin_id`    BIGINT       DEFAULT NULL COMMENT '班主任',
    `description` VARCHAR(500) DEFAULT NULL,
    `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '1=启用, 0=停用',
    `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`     TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_admin_id` (`admin_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT,
    `username`      VARCHAR(50)  NOT NULL COMMENT '登录用户名',
    `password`      VARCHAR(255) NOT NULL COMMENT 'BCrypt密码',
    `real_name`     VARCHAR(50)  NOT NULL COMMENT '真实姓名',
    `student_no`    VARCHAR(30)  DEFAULT NULL COMMENT '学号',
    `role`          VARCHAR(20)  NOT NULL DEFAULT 'EXECUTOR' COMMENT 'ADMIN/PUBLISHER/EXECUTOR',
    `class_id`      BIGINT       DEFAULT NULL COMMENT '班级ID',
    `phone`         VARCHAR(20)  DEFAULT NULL,
    `email`         VARCHAR(100) DEFAULT NULL,
    `avatar_url`    VARCHAR(500) DEFAULT NULL,
    `status`        TINYINT      NOT NULL DEFAULT 1 COMMENT '1=启用, 0=禁用',
    `last_login_at` DATETIME     DEFAULT NULL,
    `created_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`       TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    UNIQUE KEY `uk_student_no` (`student_no`),
    KEY `idx_class_id` (`class_id`),
    KEY `idx_role` (`role`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 小组表
CREATE TABLE IF NOT EXISTS `group_info` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT,
    `name`        VARCHAR(100) NOT NULL COMMENT '小组名称',
    `class_id`    BIGINT       NOT NULL COMMENT '班级ID',
    `leader_id`   BIGINT       DEFAULT NULL COMMENT '组长ID',
    `description` VARCHAR(500) DEFAULT NULL,
    `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`     TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_class_id` (`class_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 小组成员表
CREATE TABLE IF NOT EXISTS `group_member` (
    `id`        BIGINT   NOT NULL AUTO_INCREMENT,
    `group_id`  BIGINT   NOT NULL COMMENT '小组ID',
    `user_id`   BIGINT   NOT NULL COMMENT '用户ID',
    `joined_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_group_user` (`group_id`, `user_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 任务表
CREATE TABLE IF NOT EXISTS `task` (
    `id`           BIGINT        NOT NULL AUTO_INCREMENT,
    `title`        VARCHAR(200)  NOT NULL,
    `description`  TEXT          DEFAULT NULL,
    `category`     VARCHAR(20)   NOT NULL COMMENT 'HOMEWORK/DUTY/ACTIVITY/NOTICE',
    `priority`     VARCHAR(10)   NOT NULL DEFAULT 'MEDIUM',
    `status`       VARCHAR(20)   NOT NULL DEFAULT 'PENDING',
    `class_id`     BIGINT        NOT NULL COMMENT '班级ID',
    `publisher_id` BIGINT        NOT NULL COMMENT '发布者ID',
    `assign_mode`  VARCHAR(20)   NOT NULL DEFAULT 'WHOLE_CLASS',
    `deadline`     DATETIME      NOT NULL,
    `started_at`   DATETIME      DEFAULT NULL,
    `completed_at` DATETIME      DEFAULT NULL,
    `created_at`   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`      TINYINT       NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_class_status` (`class_id`, `status`),
    KEY `idx_deadline` (`deadline`),
    KEY `idx_class_category` (`class_id`, `category`),
    KEY `idx_publisher_id` (`publisher_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 任务指派表
CREATE TABLE IF NOT EXISTS `assignment` (
    `id`          BIGINT      NOT NULL AUTO_INCREMENT,
    `task_id`     BIGINT      NOT NULL COMMENT '任务ID',
    `assignee_id` BIGINT      DEFAULT NULL COMMENT '被指派人ID',
    `group_id`    BIGINT      DEFAULT NULL COMMENT '被指派小组ID',
    `assign_mode` VARCHAR(20) NOT NULL COMMENT 'INDIVIDUAL/GROUP/WHOLE_CLASS',
    `assigned_at` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `assigned_by` BIGINT      NOT NULL COMMENT '指派人ID',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_task_assignee` (`task_id`, `assignee_id`),
    UNIQUE KEY `uk_task_group` (`task_id`, `group_id`),
    KEY `idx_assignee_id` (`assignee_id`),
    KEY `idx_group_id` (`group_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 任务执行记录表
CREATE TABLE IF NOT EXISTS `task_record` (
    `id`           BIGINT       NOT NULL AUTO_INCREMENT,
    `task_id`      BIGINT       NOT NULL COMMENT '任务ID',
    `user_id`      BIGINT       NOT NULL COMMENT '执行者ID',
    `status`       VARCHAR(20)  NOT NULL DEFAULT 'PENDING',
    `started_at`   DATETIME     DEFAULT NULL,
    `completed_at` DATETIME     DEFAULT NULL,
    `remark`       VARCHAR(500) DEFAULT NULL,
    `reviewed`     TINYINT      NOT NULL DEFAULT 0 COMMENT '0=未审核, 1=已审核',
    `reviewed_at`  DATETIME     DEFAULT NULL,
    `reviewed_by`  BIGINT       DEFAULT NULL COMMENT '审核人ID',
    `created_at`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_task_user` (`task_id`, `user_id`),
    KEY `idx_user_status` (`user_id`, `status`),
    KEY `idx_task_status` (`task_id`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 文件附件表
CREATE TABLE IF NOT EXISTS `file_attachment` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT,
    `task_id`       BIGINT       DEFAULT NULL COMMENT '任务ID',
    `record_id`     BIGINT       DEFAULT NULL COMMENT '执行记录ID',
    `original_name` VARCHAR(255) NOT NULL COMMENT '原始文件名',
    `stored_name`   VARCHAR(255) NOT NULL COMMENT 'UUID存储名',
    `file_path`     VARCHAR(500) NOT NULL COMMENT '相对路径',
    `file_size`     BIGINT       NOT NULL COMMENT '字节数',
    `content_type`  VARCHAR(100) DEFAULT NULL,
    `uploaded_by`   BIGINT       NOT NULL COMMENT '上传者ID',
    `created_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_task_id` (`task_id`),
    KEY `idx_record_id` (`record_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 通知表
CREATE TABLE IF NOT EXISTS `notification` (
    `id`         BIGINT       NOT NULL AUTO_INCREMENT,
    `user_id`    BIGINT       NOT NULL COMMENT '接收人ID',
    `type`       VARCHAR(30)  NOT NULL COMMENT 'REMINDER/ASSIGNMENT/REVIEW',
    `title`      VARCHAR(200) NOT NULL,
    `content`    VARCHAR(500) DEFAULT NULL,
    `task_id`    BIGINT       DEFAULT NULL COMMENT '关联任务ID',
    `is_read`    TINYINT      NOT NULL DEFAULT 0 COMMENT '0=未读, 1=已读',
    `created_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_read` (`user_id`, `is_read`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
