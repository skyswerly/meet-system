package com.sky.meet.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 日记配图表 (diary_image)
 */
@Data
@TableName("diary_image")
public class DiaryImage {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 关联日记 */
    private Long diaryId;

    /** OSS 图片链接 */
    private String ossUrl;

    /** 排序序号 */
    private Integer sortOrder;

    /** 创建时间 */
    private LocalDateTime createdAt;
}
