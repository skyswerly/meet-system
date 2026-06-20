package com.sky.meet.service.impl;

import com.sky.meet.dto.profile.PasswordChangeDTO;
import com.sky.meet.dto.profile.ProfileUpdateDTO;
import com.sky.meet.entity.SysUser;
import com.sky.meet.exception.BusinessException;
import com.sky.meet.mapper.SysUserMapper;
import com.sky.meet.service.ProfileService;
import com.sky.meet.utils.OssUtil;
import com.sky.meet.vo.auth.UserInfoVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 个人中心服务实现
 */
@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {

    private final SysUserMapper sysUserMapper;
    private final PasswordEncoder passwordEncoder;
    private final OssUtil ossUtil;

    @Override
    public UserInfoVO getProfile(Long userId) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw BusinessException.notFound("用户");
        }
        return toUserInfoVO(user);
    }

    @Override
    @Transactional
    public void updateProfile(Long userId, ProfileUpdateDTO dto) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw BusinessException.notFound("用户");
        }
        // 部分更新：仅更新非 null 字段
        if (dto.getNickname() != null) {
            user.setNickname(dto.getNickname());
        }
        if (dto.getAvatarUrl() != null) {
            user.setAvatarUrl(dto.getAvatarUrl());
        }
        if (dto.getEmail() != null) {
            user.setEmail(dto.getEmail());
        }
        sysUserMapper.updateById(user);
    }

    @Override
    @Transactional
    public void changePassword(Long userId, PasswordChangeDTO dto) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw BusinessException.notFound("用户");
        }
        // 验证旧密码
        if (!passwordEncoder.matches(dto.getOldPassword(), user.getPassword())) {
            throw BusinessException.conflict("原密码错误");
        }
        // 更新为新密码
        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        sysUserMapper.updateById(user);
    }

    private UserInfoVO toUserInfoVO(SysUser user) {
        return UserInfoVO.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatarUrl(ossUtil.getAccessibleUrl(user.getAvatarUrl()))
                .gender(user.getGender())
                .bindStatus(user.getBindStatus())
                .coupleId(user.getCoupleId())
                .roleInCouple(user.getRoleInCouple())
                .email(user.getEmail())
                .build();
    }
}
