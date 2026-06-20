package com.sky.meet.vo.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 登录响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginVO {

    /** JWT Access Token */
    private String accessToken;

    /** JWT Refresh Token */
    private String refreshToken;

    /** Token 过期时间（秒） */
    private long expiresIn;

    /** 用户基本信息 */
    private UserInfoVO userInfo;
}
