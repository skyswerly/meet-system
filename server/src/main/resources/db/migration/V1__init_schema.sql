-- ============================================================
-- 遇见系统 (Meet System) — 数据库初始化脚本
-- MySQL 8.0+ / InnoDB / utf8mb4
-- ============================================================

CREATE DATABASE IF NOT EXISTS meet_system_dev
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE meet_system_dev;

-- ────────────────────────────────────────────
-- 1. 系统用户表
-- ────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS sys_user (
    id              BIGINT          NOT NULL COMMENT '雪花ID',
    username        VARCHAR(50)     NOT NULL COMMENT '用户名，唯一不可重复',
    password        VARCHAR(255)    NOT NULL COMMENT 'BCrypt 加密密文',
    nickname        VARCHAR(50)     DEFAULT NULL COMMENT '展示昵称',
    avatar_url      VARCHAR(500)    DEFAULT NULL COMMENT '头像 OSS URL',
    gender          TINYINT         DEFAULT 0 COMMENT '性别: 0-未知 1-男 2-女',
    bind_status     TINYINT         DEFAULT 0 COMMENT '绑定状态: 0-未绑定 1-已绑定',
    couple_id       BIGINT          DEFAULT NULL COMMENT '所属情侣空间ID',
    role_in_couple  TINYINT         DEFAULT NULL COMMENT '空间内角色: 1-男生 2-女生',
    email           VARCHAR(100)    DEFAULT NULL COMMENT '邮箱（纪念日提醒用）',
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    updated_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
    deleted         TINYINT         NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0-正常 1-删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username),
    KEY idx_couple_id (couple_id),
    KEY idx_bind_status (bind_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统用户表';

-- ────────────────────────────────────────────
-- 2. 情侣空间表
-- ────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS couple_space (
    id                  BIGINT          NOT NULL COMMENT '雪花ID',
    name                VARCHAR(100)    NOT NULL COMMENT '空间名称',
    love_date           DATE            NOT NULL COMMENT '恋爱起始日',
    bg_image_url        VARCHAR(500)    DEFAULT NULL COMMENT '背景图 OSS URL',
    theme_color         VARCHAR(20)     DEFAULT NULL COMMENT '自定义主题色',
    slogan              VARCHAR(200)    DEFAULT NULL COMMENT '情侣专属标语',
    invite_code         VARCHAR(32)     DEFAULT NULL COMMENT '邀请码',
    invite_code_expire  DATETIME        DEFAULT NULL COMMENT '邀请码过期时间',
    created_at          DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at          DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
    deleted             TINYINT         NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0-正常 1-删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_invite_code (invite_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='情侣空间表';

-- ────────────────────────────────────────────
-- 3. 纪念日表
-- ────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS anniversary (
    id                  BIGINT          NOT NULL COMMENT '雪花ID',
    couple_id           BIGINT          NOT NULL COMMENT '所属情侣空间',
    title               VARCHAR(100)    NOT NULL COMMENT '纪念日名称',
    date                DATE            NOT NULL COMMENT '纪念日日期',
    type                VARCHAR(20)     NOT NULL DEFAULT 'CUSTOM' COMMENT '类型: LOVE_DATE/BIRTHDAY/FESTIVAL/MEET_DATE/CUSTOM',
    repeat_yearly       TINYINT         DEFAULT 1 COMMENT '是否每年重复: 0-否 1-是',
    remind_before_days  INT             DEFAULT 0 COMMENT '提前N天提醒',
    remind_enabled      TINYINT         DEFAULT 0 COMMENT '是否开启提醒: 0-否 1-是',
    notes               VARCHAR(500)    DEFAULT NULL COMMENT '备注',
    created_by          BIGINT          NOT NULL COMMENT '创建者',
    created_at          DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at          DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted             TINYINT         NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_couple_id (couple_id),
    KEY idx_date (date),
    KEY idx_couple_type (couple_id, type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='纪念日表';

-- ────────────────────────────────────────────
-- 4. 回忆日记表
-- ────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS diary (
    id              BIGINT          NOT NULL COMMENT '雪花ID',
    couple_id       BIGINT          NOT NULL COMMENT '所属情侣空间',
    title           VARCHAR(200)    NOT NULL COMMENT '日记标题',
    content         LONGTEXT        DEFAULT NULL COMMENT '富文本正文',
    visibility      TINYINT         DEFAULT 1 COMMENT '可见性: 0-私密 1-公开',
    mood            VARCHAR(20)     DEFAULT NULL COMMENT '心情标签',
    diary_date      DATE            NOT NULL COMMENT '日记日期',
    created_by      BIGINT          NOT NULL COMMENT '创建者',
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT         NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_couple_id (couple_id),
    KEY idx_diary_date (diary_date),
    KEY idx_couple_visibility (couple_id, visibility),
    KEY idx_couple_created_by (couple_id, created_by)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='回忆日记表';

-- ────────────────────────────────────────────
-- 5. 日记配图表
-- ────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS diary_image (
    id              BIGINT          NOT NULL COMMENT '雪花ID',
    diary_id        BIGINT          NOT NULL COMMENT '关联日记',
    oss_url         VARCHAR(500)    NOT NULL COMMENT 'OSS图片链接',
    sort_order      INT             DEFAULT 0 COMMENT '排序序号',
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_diary_id (diary_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='日记配图表';

-- ────────────────────────────────────────────
-- 6. 相册分类表
-- ────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS album (
    id              BIGINT          NOT NULL COMMENT '雪花ID',
    couple_id       BIGINT          NOT NULL COMMENT '所属情侣空间',
    name            VARCHAR(100)    NOT NULL COMMENT '相册名称',
    cover_url       VARCHAR(500)    DEFAULT NULL COMMENT '封面图OSS URL',
    description     VARCHAR(500)    DEFAULT NULL COMMENT '相册描述',
    sort_order      INT             DEFAULT 0 COMMENT '排序',
    created_by      BIGINT          NOT NULL COMMENT '创建者',
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT         NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_couple_id (couple_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='相册分类表';

-- ────────────────────────────────────────────
-- 7. 相册素材表
-- ────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS album_item (
    id              BIGINT          NOT NULL COMMENT '雪花ID',
    album_id        BIGINT          NOT NULL COMMENT '所属相册',
    couple_id       BIGINT          NOT NULL COMMENT '所属情侣空间（冗余加速）',
    type            TINYINT         NOT NULL COMMENT '1-图片 2-短视频',
    oss_url         VARCHAR(500)    NOT NULL COMMENT 'OSS资源链接',
    thumbnail_url   VARCHAR(500)    DEFAULT NULL COMMENT '缩略图OSS URL',
    description     VARCHAR(500)    DEFAULT NULL COMMENT '文字描述',
    taken_at        DATETIME        DEFAULT NULL COMMENT '拍摄/录制时间',
    created_by      BIGINT          NOT NULL COMMENT '上传者',
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT         NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_album_id (album_id),
    KEY idx_couple_id (couple_id),
    KEY idx_album_couple (album_id, couple_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='相册素材表';

-- ────────────────────────────────────────────
-- 8. 愿望清单表
-- ────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS wish (
    id                  BIGINT          NOT NULL COMMENT '雪花ID',
    couple_id           BIGINT          NOT NULL COMMENT '所属情侣空间',
    title               VARCHAR(200)    NOT NULL COMMENT '愿望标题',
    description         VARCHAR(1000)   DEFAULT NULL COMMENT '详细描述',
    status              TINYINT         DEFAULT 0 COMMENT '0-待完成 1-已完成',
    completed_at        DATETIME        DEFAULT NULL COMMENT '完成时间',
    completed_image_url VARCHAR(500)    DEFAULT NULL COMMENT '完成打卡OSS图片',
    completed_note      VARCHAR(500)    DEFAULT NULL COMMENT '完成感言',
    created_by          BIGINT          NOT NULL COMMENT '创建者',
    created_at          DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at          DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted             TINYINT         NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_couple_id (couple_id),
    KEY idx_couple_status (couple_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='愿望清单表';

-- ────────────────────────────────────────────
-- 9. 约会规划表
-- ────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS date_plan (
    id              BIGINT              NOT NULL COMMENT '雪花ID',
    couple_id       BIGINT              NOT NULL COMMENT '所属情侣空间',
    title           VARCHAR(200)        NOT NULL COMMENT '约会标题',
    location        VARCHAR(300)        DEFAULT NULL COMMENT '约会地点',
    plan_date       DATETIME            DEFAULT NULL COMMENT '计划约会时间',
    budget          DECIMAL(10,2)       DEFAULT NULL COMMENT '预算金额',
    status          TINYINT             DEFAULT 0 COMMENT '0-待进行 1-已完成 2-已取消',
    todo_list       JSON                DEFAULT NULL COMMENT '待办事项清单',
    notes           VARCHAR(500)        DEFAULT NULL COMMENT '备注',
    created_by      BIGINT              NOT NULL COMMENT '创建者',
    created_at      DATETIME            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at      DATETIME            NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT             NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_couple_id (couple_id),
    KEY idx_couple_status (couple_id, status),
    KEY idx_plan_date (plan_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='约会规划表';

-- ────────────────────────────────────────────
-- 10. OSS 文件追踪表
-- ────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS oss_file_record (
    id              BIGINT          NOT NULL COMMENT '雪花ID',
    oss_key         VARCHAR(500)    NOT NULL COMMENT 'OSS对象Key',
    oss_url         VARCHAR(500)    NOT NULL COMMENT '完整访问URL',
    couple_id       BIGINT          NOT NULL COMMENT '所属情侣空间',
    file_type       VARCHAR(20)     NOT NULL COMMENT '素材类型: AVATAR/DIARY/ALBUM/WISH/BG_IMAGE',
    file_size       BIGINT          DEFAULT 0 COMMENT '文件大小（字节）',
    related_id      BIGINT          DEFAULT NULL COMMENT '关联业务记录ID',
    uploaded_by     BIGINT          NOT NULL COMMENT '上传者',
    is_orphan       TINYINT         DEFAULT 0 COMMENT '是否孤立文件: 0-关联 1-孤立',
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_oss_key (oss_key),
    KEY idx_couple_id (couple_id),
    KEY idx_is_orphan (is_orphan)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='OSS文件追踪表';
