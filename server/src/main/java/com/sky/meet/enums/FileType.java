package com.sky.meet.enums;

import lombok.Getter;

/**
 * OSS 文件素材类型（对应存储路径分段）
 */
@Getter
public enum FileType {
    AVATAR("头像"),
    DIARY("日记配图"),
    ALBUM("相册素材"),
    WISH("愿望打卡"),
    BG_IMAGE("背景图");

    private final String desc;

    FileType(String desc) {
        this.desc = desc;
    }
}
