package com.sky.meet.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 纪念日表 (anniversary)
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("anniversary")
public class Anniversary extends BaseEntity {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 所属情侣空间 */
    private Long coupleId;

    /** 纪念日名称 */
    private String title;

    /** 纪念日日期 */
    private LocalDate date;

    /** 类型: LOVE_DATE / BIRTHDAY / FESTIVAL / MEET_DATE / CUSTOM */
    private String type;

    /** 是否每年重复提醒: 0-否 1-是 */
    private Integer repeatYearly;

    /** 提前 N 天提醒 */
    private Integer remindBeforeDays;

    /** 是否开启提醒: 0-否 1-是 */
    private Integer remindEnabled;

    /** 备注 */
    private String notes;

    /** 创建者 */
    private Long createdBy;
}
