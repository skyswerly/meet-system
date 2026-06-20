package com.sky.meet.controller;

import com.sky.meet.dto.profile.PasswordChangeDTO;
import com.sky.meet.dto.profile.ProfileUpdateDTO;
import com.sky.meet.security.SecurityContextHolder;
import com.sky.meet.service.ProfileService;
import com.sky.meet.vo.Result;
import com.sky.meet.vo.auth.UserInfoVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 个人中心控制器
 */
@RestController
@RequestMapping("/api/v1/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    /**
     * 获取个人资料
     */
    @GetMapping
    public Result<UserInfoVO> getProfile() {
        Long userId = SecurityContextHolder.getUserId();
        return Result.ok(profileService.getProfile(userId));
    }

    /**
     * 修改个人资料（昵称、头像、邮箱）— 部分更新
     */
    @PatchMapping
    public Result<Void> updateProfile(@Valid @RequestBody ProfileUpdateDTO dto) {
        Long userId = SecurityContextHolder.getUserId();
        profileService.updateProfile(userId, dto);
        return Result.ok();
    }

    /**
     * 修改密码
     */
    @PutMapping("/password")
    public Result<Void> changePassword(@Valid @RequestBody PasswordChangeDTO dto) {
        Long userId = SecurityContextHolder.getUserId();
        profileService.changePassword(userId, dto);
        return Result.ok();
    }
}
