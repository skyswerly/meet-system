package com.sky.meet.dto.auth;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 刷新 Token 请求
 */
@Data
public class RefreshTokenDTO {

    @NotBlank(message = "Refresh Token 不能为空")
    private String refreshToken;
}
