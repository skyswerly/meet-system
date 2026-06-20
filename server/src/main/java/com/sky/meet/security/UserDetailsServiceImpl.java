package com.sky.meet.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sky.meet.entity.SysUser;
import com.sky.meet.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

/**
 * Spring Security 用户加载服务
 * <p>
 * 从数据库加载用户信息，供 {@code AuthenticationManager} 认证使用。
 */
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final SysUserMapper sysUserMapper;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        SysUser user = sysUserMapper.selectOne(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getEmail, email)
        );

        if (user == null) {
            throw new UsernameNotFoundException("邮箱未注册: " + email);
        }

        return new User(
                user.getUsername(),
                user.getPassword(),
                true, true, true, true,
                Collections.emptyList()
        );
    }
}
