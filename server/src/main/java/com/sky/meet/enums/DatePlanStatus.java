package com.sky.meet.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

/**
 * 约会状态
 */
@Getter
public enum DatePlanStatus {
    PENDING(0, "待进行"),
    COMPLETED(1, "已完成"),
    CANCELLED(2, "已取消");

    @EnumValue
    private final int code;
    private final String desc;

    DatePlanStatus(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
