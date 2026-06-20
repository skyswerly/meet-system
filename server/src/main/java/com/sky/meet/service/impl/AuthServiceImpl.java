package com.sky.meet.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sky.meet.dto.auth.BindCoupleDTO;
import com.sky.meet.dto.auth.LoginDTO;
import com.sky.meet.dto.auth.RegisterDTO;
import com.sky.meet.entity.CoupleSpace;
import com.sky.meet.entity.SysUser;
import com.sky.meet.enums.BindStatus;
import com.sky.meet.exception.BusinessException;
import com.sky.meet.mapper.CoupleSpaceMapper;
import com.sky.meet.mapper.SysUserMapper;
import com.sky.meet.security.JwtTokenProvider;
import com.sky.meet.security.MeetUserContext;
import com.sky.meet.service.AuthService;
import com.sky.meet.utils.OssUtil;
import com.sky.meet.vo.auth.LoginVO;
import com.sky.meet.vo.auth.UserInfoVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 认证服务实现
 */
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper sysUserMapper;
    private final CoupleSpaceMapper coupleSpaceMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final OssUtil ossUtil;

    @Override
    @Transactional
    public UserInfoVO register(RegisterDTO dto) {
        // 检查用户名唯一性
        Long nameExists = sysUserMapper.selectCount(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, dto.getUsername()));
        if (nameExists > 0) {
            throw BusinessException.conflict("用户名已被占用");
        }
        // 检查邮箱唯一性
        if (dto.getEmail() != null && !dto.getEmail().isBlank()) {
            Long emailExists = sysUserMapper.selectCount(
                    new LambdaQueryWrapper<SysUser>().eq(SysUser::getEmail, dto.getEmail()));
            if (emailExists > 0) {
                throw BusinessException.conflict("该邮箱已被注册");
            }
        }

        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setNickname(dto.getNickname());
        user.setEmail(dto.getEmail());
        user.setGender(0);
        user.setBindStatus(BindStatus.UNBOUND.getCode());
        sysUserMapper.insert(user);

        return toUserInfoVO(user);
    }

    @Override
    public LoginVO login(LoginDTO dto) {
        String loginEmail = dto.getEmail() != null && !dto.getEmail().isBlank()
                ? dto.getEmail() : dto.getUsername();
        if (loginEmail == null || loginEmail.isBlank()) {
            throw new BusinessException("请输入邮箱");
        }
        // Spring Security 认证（以邮箱作为登录标识）
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginEmail, dto.getPassword()));

        SysUser user = sysUserMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getEmail, loginEmail));

        String accessToken = jwtTokenProvider.generateAccessToken(
                user.getId(), user.getUsername(), user.getCoupleId(),
                user.getRoleInCouple(), user.getBindStatus());
        String refreshToken = jwtTokenProvider.generateRefreshToken(user.getId(), user.getUsername());

        return LoginVO.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .expiresIn(jwtTokenProvider.getAccessTokenExpiration())
                .userInfo(toUserInfoVO(user))
                .build();
    }

    @Override
    @Transactional
    public void bindCouple(Long userId, BindCoupleDTO dto) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user.getBindStatus() == BindStatus.BOUND.getCode()) {
            throw BusinessException.conflict("您已绑定情侣空间，不可重复绑定");
        }

        // 查找邀请码对应的情侣空间
        CoupleSpace space = coupleSpaceMapper.selectOne(
                new LambdaQueryWrapper<CoupleSpace>()
                        .eq(CoupleSpace::getInviteCode, dto.getInviteCode()));
        if (space == null) {
            throw BusinessException.notFound("邀请码");
        }
        if (space.getInviteCodeExpire().isBefore(LocalDateTime.now())) {
            throw BusinessException.gone("邀请码已过期，请联系另一半重新生成");
        }

        // 检查空间是否满员（最多 2 人）
        Long memberCount = sysUserMapper.selectCount(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getCoupleId, space.getId())
                        .eq(SysUser::getBindStatus, BindStatus.BOUND.getCode()));
        if (memberCount >= 2) {
            throw BusinessException.conflict("该情侣空间已满员");
        }

        // 绑定
        user.setCoupleId(space.getId());
        user.setBindStatus(BindStatus.BOUND.getCode());
        user.setRoleInCouple(dto.getRoleInCouple());
        sysUserMapper.updateById(user);
    }

    @Override
    public String refreshAccessToken(String refreshToken) {
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            throw BusinessException.unauthorized();
        }
        MeetUserContext context = jwtTokenProvider.parseToken(refreshToken);
        if (!jwtTokenProvider.isRefreshToken(refreshToken)) {
            throw BusinessException.unauthorized();
        }
        // 从数据库读取最新用户状态（而非使用旧 Token 中的过期数据）
        SysUser user = sysUserMapper.selectById(context.getUserId());
        if (user == null) {
            throw BusinessException.notFound("用户");
        }
        return jwtTokenProvider.generateAccessToken(
                user.getId(), user.getUsername(),
                user.getCoupleId(), user.getRoleInCouple(),
                user.getBindStatus());
    }

    @Override
    public void logout() {
        // JWT 无状态: 客户端丢弃 Token 即登出
        // 若启用 Redis 黑名单, 此处将当前 Token 加入黑名单
        // 当前由 SecurityContextHolder 的 clear() 在 Filter 的 finally 中处理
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
