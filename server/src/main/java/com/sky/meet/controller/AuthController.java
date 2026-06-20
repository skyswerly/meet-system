package com.sky.meet.controller;

import com.sky.meet.annotation.RateLimit;
import com.sky.meet.dto.auth.BindCoupleDTO;
import com.sky.meet.dto.auth.LoginDTO;
import com.sky.meet.dto.auth.RefreshTokenDTO;
import com.sky.meet.dto.auth.RegisterDTO;
import com.sky.meet.security.JwtTokenProvider;
import com.sky.meet.security.SecurityContextHolder;
import com.sky.meet.service.AuthService;
import com.sky.meet.vo.Result;
import com.sky.meet.vo.auth.LoginVO;
import com.sky.meet.vo.auth.UserInfoVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 认证控制器 — 注册 / 登录 / 刷新 Token / 登出 / 邀请码绑定
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final JwtTokenProvider jwtTokenProvider;

    /**
     * 用户注册（限流: 每分钟最多 3 次同 IP）
     */
    @RateLimit(key = "register", limit = 3, window = 60)
    @PostMapping("/register")
    public Result<UserInfoVO> register(@Valid @RequestBody RegisterDTO dto) {
        return Result.ok(authService.register(dto));
    }

    /**
     * 用户登录（限流: 每分钟最多 5 次同 IP，防暴力破解）
     */
    @RateLimit(key = "login", limit = 5, window = 60)
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return Result.ok(authService.login(dto));
    }

    /**
     * 刷新 Access Token
     */
    @PostMapping("/refresh")
    public Result<Map<String, Object>> refresh(@Valid @RequestBody RefreshTokenDTO dto) {
        String newAccessToken = authService.refreshAccessToken(dto.getRefreshToken());
        return Result.ok(Map.of(
                "accessToken", newAccessToken,
                "expiresIn", jwtTokenProvider.getAccessTokenExpiration()
        ));
    }

    /**
     * 退出登录（使当前 Token 失效）
     */
    @PostMapping("/logout")
    public Result<Void> logout() {
        authService.logout();
        return Result.ok();
    }

    /**
     * 通过邀请码绑定情侣空间
     */
    @PostMapping("/bind")
    public Result<Void> bindCouple(@Valid @RequestBody BindCoupleDTO dto) {
        Long userId = SecurityContextHolder.getUserId();
        authService.bindCouple(userId, dto);
        return Result.ok();
    }
}
