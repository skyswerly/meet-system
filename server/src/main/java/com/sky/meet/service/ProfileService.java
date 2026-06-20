package com.sky.meet.service;

import com.sky.meet.dto.profile.PasswordChangeDTO;
import com.sky.meet.dto.profile.ProfileUpdateDTO;
import com.sky.meet.vo.auth.UserInfoVO;

/**
 * 个人中心服务
 */
public interface ProfileService {

    /**
     * 获取当前用户个人资料
     */
    UserInfoVO getProfile(Long userId);

    /**
     * 修改个人资料（昵称、头像、邮箱）— 部分更新
     */
    void updateProfile(Long userId, ProfileUpdateDTO dto);

    /**
     * 修改密码（需验证旧密码）
     */
    void changePassword(Long userId, PasswordChangeDTO dto);
}
