package com.sky.meet.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

/**
 * 用户绑定状态
 */
@Getter
public enum BindStatus {
    UNBOUND(0, "未绑定"),
    BOUND(1, "已绑定");

    @EnumValue
    private final int code;
    private final String desc;

    BindStatus(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
