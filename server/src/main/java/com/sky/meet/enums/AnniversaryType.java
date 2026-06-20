package com.sky.meet.enums;

import lombok.Getter;

/**
 * 纪念日类型
 */
@Getter
public enum AnniversaryType {
    LOVE_DATE("恋爱日"),
    BIRTHDAY("生日"),
    FESTIVAL("节日"),
    MEET_DATE("见面日"),
    CUSTOM("自定义");

    private final String desc;

    AnniversaryType(String desc) {
        this.desc = desc;
    }
}
