package com.sky.meet.security;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 当前登录用户上下文 — 从 JWT Token 解析后存储在 ThreadLocal 中
 * <p>
 * 贯穿整个请求生命周期，供业务层和拦截器读取用户身份信息。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MeetUserContext {

    /** 用户 ID */
    private Long userId;

    /** 用户名 */
    private String username;

    /** 所属情侣空间 ID（未绑定时为 null） */
    private Long coupleId;

    /** 情侣空间内角色: 1-男生 2-女生 null-未绑定 */
    private Integer roleInCouple;

    /** 绑定状态: 0-未绑定 1-已绑定 */
    private Integer bindStatus;

    /**
     * 是否已绑定情侣空间
     */
    public boolean isBound() {
        return bindStatus != null && bindStatus == 1 && coupleId != null;
    }
}
