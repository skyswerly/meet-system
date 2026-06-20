package com.sky.meet.service;

import com.sky.meet.dto.couple.CreateSpaceDTO;
import com.sky.meet.dto.couple.UpdateSpaceDTO;
import com.sky.meet.vo.couple.CoupleSpaceVO;
import com.sky.meet.vo.couple.InviteCodeVO;

/**
 * 情侣空间服务
 */
public interface CoupleSpaceService {

    /**
     * 创建情侣空间并生成邀请码
     */
    CoupleSpaceVO createSpace(Long userId, CreateSpaceDTO dto);

    /**
     * 获取当前用户的情侣空间信息
     */
    CoupleSpaceVO getMySpace(Long coupleId);

    /**
     * 重新生成邀请码（旧码失效）
     */
    InviteCodeVO regenerateInviteCode(Long coupleId);

    /**
     * 更新情侣空间设置（名称/背景/标语/主题色）— 部分更新
     */
    void updateSpace(Long coupleId, UpdateSpaceDTO dto);
}
