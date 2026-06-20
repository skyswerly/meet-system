package com.sky.meet.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 回忆日记表 (diary)
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("diary")
public class Diary extends BaseEntity {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 所属情侣空间 */
    private Long coupleId;

    /** 日记标题 */
    private String title;

    /** 富文本正文 */
    private String content;

    /** 可见性: 0-私密（仅创建者） 1-公开（双人），默认公开 */
    private Integer visibility = 1;

    /** 心情标签 */
    private String mood;

    /** 日记日期（可补记） */
    private LocalDate diaryDate;

    /** 创建者 */
    private Long createdBy;
}
