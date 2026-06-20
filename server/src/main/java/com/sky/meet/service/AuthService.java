package com.sky.meet.service;

import com.sky.meet.dto.auth.BindCoupleDTO;
import com.sky.meet.dto.auth.LoginDTO;
import com.sky.meet.dto.auth.RegisterDTO;
import com.sky.meet.vo.auth.LoginVO;
import com.sky.meet.vo.auth.UserInfoVO;

/**
 * 认证服务
 */
public interface AuthService {

    /**
     * 用户注册
     *
     * @return 注册成功后的用户信息
     */
    UserInfoVO register(RegisterDTO dto);

    /**
     * 用户登录
     *
     * @return 包含 JWT Token 的登录响应
     */
    LoginVO login(LoginDTO dto);

    /**
     * 通过邀请码绑定情侣空间
     */
    void bindCouple(Long userId, BindCoupleDTO dto);

    /**
     * 刷新 Access Token
     *
     * @param refreshToken 有效的 Refresh Token
     * @return 新的 Access Token
     */
    String refreshAccessToken(String refreshToken);

    /**
     * 退出登录（将当前 Token 加入黑名单或由客户端丢弃）
     */
    void logout();
}
