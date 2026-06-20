package com.sky.meet.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 情侣空间表 (couple_space)
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("couple_space")
public class CoupleSpace extends BaseEntity {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 空间名称（如"小明&小红的窝"） */
    private String name;

    /** 恋爱起始日（计算天数用） */
    private LocalDate loveDate;

    /** 空间背景图 OSS URL */
    private String bgImageUrl;

    /** 自定义主题色 */
    private String themeColor;

    /** 情侣专属标语 */
    private String slogan;

    /** 当前有效邀请码 */
    private String inviteCode;

    /** 邀请码过期时间（创建时 +7 天） */
    private LocalDateTime inviteCodeExpire;
}
