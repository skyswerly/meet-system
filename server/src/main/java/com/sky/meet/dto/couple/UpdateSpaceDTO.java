package com.sky.meet.dto.couple;

import lombok.Data;

import java.time.LocalDate;

/**
 * 更新情侣空间请求 — 所有字段可选（PATCH 部分更新）
 */
@Data
public class UpdateSpaceDTO {

    /** 空间名称 */
    private String name;

    /** 恋爱起始日 */
    private LocalDate loveDate;

    /** 空间背景图 OSS URL */
    private String bgImageUrl;

    /** 自定义主题色 (#RRGGBB) */
    private String themeColor;

    /** 情侣专属标语 */
    private String slogan;
}
