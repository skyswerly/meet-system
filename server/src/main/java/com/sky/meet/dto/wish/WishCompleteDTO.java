package com.sky.meet.dto.wish;

import lombok.Data;

import java.util.List;

/**
 * 愿望完成打卡请求
 */
@Data
public class WishCompleteDTO {

    /** 完成打卡 OSS 图片 Key（单图，向后兼容） */
    private String completedImageKey;

    /** 完成打卡 OSS 图片 Key 列表（多图） */
    private List<String> completedImageKeys;

    /** 完成感言 */
    private String completedNote;
}
