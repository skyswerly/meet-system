package com.sky.meet.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

/**
 * 内容可见性
 */
@Getter
public enum Visibility {
    PRIVATE(0, "私密 — 仅创建者可见"),
    PUBLIC(1, "公开 — 双人可见");

    @EnumValue
    private final int code;
    private final String desc;

    Visibility(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
