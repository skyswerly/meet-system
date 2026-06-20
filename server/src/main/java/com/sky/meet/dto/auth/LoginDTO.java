package com.sky.meet.dto.auth;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.ToString;

/**
 * 登录请求
 */
@Data
public class LoginDTO {

    private String email;

    private String username;

    @NotBlank(message = "密码不能为空")
    @ToString.Exclude
    private String password;
}
