package com.sky.meet.service.impl;

import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sky.meet.dto.couple.CreateSpaceDTO;
import com.sky.meet.dto.couple.UpdateSpaceDTO;
import com.sky.meet.entity.CoupleSpace;
import com.sky.meet.entity.SysUser;
import com.sky.meet.enums.BindStatus;
import com.sky.meet.exception.BusinessException;
import com.sky.meet.mapper.CoupleSpaceMapper;
import com.sky.meet.mapper.SysUserMapper;
import com.sky.meet.service.CoupleSpaceService;
import com.sky.meet.utils.DateUtil;
import com.sky.meet.vo.couple.CoupleSpaceVO;
import com.sky.meet.vo.couple.InviteCodeVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 情侣空间服务实现
 */
@Service
@RequiredArgsConstructor
public class CoupleSpaceServiceImpl implements CoupleSpaceService {

    private final CoupleSpaceMapper coupleSpaceMapper;
    private final SysUserMapper sysUserMapper;

    @Value("${invite.code-expire-days:7}")
    private int inviteCodeExpireDays;

    @Override
    @Transactional
    public CoupleSpaceVO createSpace(Long userId, CreateSpaceDTO dto) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user.getBindStatus() == BindStatus.BOUND.getCode()) {
            throw BusinessException.conflict("您已绑定情侣空间，不可重复创建");
        }

        CoupleSpace space = new CoupleSpace();
        space.setName(dto.getName());
        space.setLoveDate(dto.getLoveDate());
        space.setSlogan(dto.getSlogan());
        space.setInviteCode(generateInviteCode());
        space.setInviteCodeExpire(LocalDateTime.now().plusDays(inviteCodeExpireDays));
        coupleSpaceMapper.insert(space);

        // 创建者自动绑定为该空间的男生角色
        user.setCoupleId(space.getId());
        user.setBindStatus(BindStatus.BOUND.getCode());
        user.setRoleInCouple(dto.getRoleInCouple());
        sysUserMapper.updateById(user);

        return toVO(space);
    }

    @Override
    public CoupleSpaceVO getMySpace(Long coupleId) {
        if (coupleId == null) {
            throw BusinessException.notBound();
        }
        CoupleSpace space = coupleSpaceMapper.selectById(coupleId);
        if (space == null) {
            throw BusinessException.notFound("情侣空间");
        }
        return toVO(space);
    }

    @Override
    @Transactional
    public InviteCodeVO regenerateInviteCode(Long coupleId) {
        CoupleSpace space = coupleSpaceMapper.selectById(coupleId);
        if (space == null) {
            throw BusinessException.notFound("情侣空间");
        }

        String newCode = generateInviteCode();
        space.setInviteCode(newCode);
        space.setInviteCodeExpire(LocalDateTime.now().plusDays(inviteCodeExpireDays));
        coupleSpaceMapper.updateById(space);

        return InviteCodeVO.builder()
                .inviteCode(newCode)
                .expireTime(space.getInviteCodeExpire())
                .expired(false)
                .build();
    }

    @Override
    @Transactional
    public void updateSpace(Long coupleId, UpdateSpaceDTO dto) {
        CoupleSpace space = coupleSpaceMapper.selectById(coupleId);
        if (space == null) {
            throw BusinessException.notFound("情侣空间");
        }
        if (dto.getName() != null) space.setName(dto.getName());
        if (dto.getLoveDate() != null) space.setLoveDate(dto.getLoveDate());
        if (dto.getBgImageUrl() != null) space.setBgImageUrl(dto.getBgImageUrl());
        if (dto.getThemeColor() != null) space.setThemeColor(dto.getThemeColor());
        if (dto.getSlogan() != null) space.setSlogan(dto.getSlogan());
        coupleSpaceMapper.updateById(space);
    }

    /**
     * 生成 8 位随机邀请码（字母+数字）
     */
    private String generateInviteCode() {
        String code;
        do {
            code = RandomUtil.randomString(8).toUpperCase();
        } while (coupleSpaceMapper.selectCount(
                new LambdaQueryWrapper<CoupleSpace>().eq(CoupleSpace::getInviteCode, code)) > 0);
        return code;
    }

    private CoupleSpaceVO toVO(CoupleSpace space) {
        CoupleSpaceVO vo = new CoupleSpaceVO();
        vo.setId(space.getId());
        vo.setName(space.getName());
        vo.setLoveDate(space.getLoveDate());
        vo.setLoveDays(DateUtil.daysFrom(space.getLoveDate()));
        vo.setBgImageUrl(space.getBgImageUrl());
        vo.setThemeColor(space.getThemeColor());
        vo.setSlogan(space.getSlogan());
        vo.setInviteCode(space.getInviteCode());
        vo.setInviteCodeExpire(space.getInviteCodeExpire() != null
                ? space.getInviteCodeExpire().toLocalDate() : null);
        return vo;
    }
}
