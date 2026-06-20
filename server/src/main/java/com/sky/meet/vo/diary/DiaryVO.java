package com.sky.meet.vo.diary;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 日记视图对象
 */
@Data
@Builder
public class DiaryVO {

    private Long id;

    /** 所属情侣空间 */
    private Long coupleId;

    /** 日记标题 */
    private String title;

    /** 富文本正文 */
    private String content;

    /** 可见性: 0-私密 1-公开 */
    private Integer visibility;

    /** 心情标签 */
    private String mood;

    /** 日记日期 */
    private LocalDate diaryDate;

    /** 创建者 ID */
    private Long createdBy;

    /** 创建者昵称 */
    private String createdByName;

    /** 创建者头像 */
    private String createdByAvatar;

    /** 配图列表 */
    private List<String> images;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;
}
