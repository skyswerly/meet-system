package com.sky.meet.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

/**
 * 愿望状态
 */
@Getter
public enum WishStatus {
    PENDING(0, "待完成"),
    COMPLETED(1, "已完成");

    @EnumValue
    private final int code;
    private final String desc;

    WishStatus(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
