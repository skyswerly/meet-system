package com.sky.meet.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

/**
 * 情侣空间内角色
 */
@Getter
public enum RoleInCouple {
    MALE(1, "男生"),
    FEMALE(2, "女生");

    @EnumValue
    private final int code;
    private final String desc;

    RoleInCouple(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
