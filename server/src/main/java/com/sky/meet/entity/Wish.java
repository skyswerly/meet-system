package com.sky.meet.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 愿望清单表 (wish)
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wish")
public class Wish extends BaseEntity {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 所属情侣空间 */
    private Long coupleId;

    /** 愿望标题 */
    private String title;

    /** 详细描述 */
    private String description;

    /** 状态: 0-待完成 1-已完成，默认待完成 */
    private Integer status = 0;

    /** 完成时间 */
    private LocalDateTime completedAt;

    /** 完成打卡 OSS 图片 */
    private String completedImageUrl;

    /** 完成感言 */
    private String completedNote;

    /** 创建者 */
    private Long createdBy;
}
