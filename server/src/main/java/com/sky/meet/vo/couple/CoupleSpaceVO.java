package com.sky.meet.vo.couple;

import lombok.Data;

import java.time.LocalDate;

/**
 * 情侣空间信息 VO
 */
@Data
public class CoupleSpaceVO {

    private Long id;

    private String name;

    private LocalDate loveDate;

    /** 恋爱天数 */
    private long loveDays;

    private String bgImageUrl;

    private String themeColor;

    private String slogan;

    private String inviteCode;

    private LocalDate inviteCodeExpire;
}
