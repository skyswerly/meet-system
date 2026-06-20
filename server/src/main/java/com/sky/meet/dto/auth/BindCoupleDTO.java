package com.sky.meet.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 绑定情侣空间请求 — 输入邀请码
 */
@Data
public class BindCoupleDTO {

    @NotBlank(message = "邀请码不能为空")
    private String inviteCode;

    /** 用户在情侣空间中的角色: 1-男生 2-女生 */
    @NotNull(message = "请选择你的角色")
    private Integer roleInCouple;
}
