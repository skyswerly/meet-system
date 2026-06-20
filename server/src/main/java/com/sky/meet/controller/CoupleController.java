package com.sky.meet.controller;

import com.sky.meet.annotation.RequireBinding;
import com.sky.meet.dto.couple.CreateSpaceDTO;
import com.sky.meet.dto.couple.UpdateSpaceDTO;
import com.sky.meet.security.SecurityContextHolder;
import com.sky.meet.service.CoupleSpaceService;
import com.sky.meet.vo.Result;
import com.sky.meet.vo.couple.CoupleSpaceVO;
import com.sky.meet.vo.couple.InviteCodeVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 情侣空间控制器
 */
@RestController
@RequestMapping("/api/v1/couples")
@RequiredArgsConstructor
public class CoupleController {

    private final CoupleSpaceService coupleSpaceService;

    /**
     * 创建情侣空间
     */
    @PostMapping
    public Result<CoupleSpaceVO> createSpace(@Valid @RequestBody CreateSpaceDTO dto) {
        Long userId = SecurityContextHolder.getUserId();
        return Result.ok(coupleSpaceService.createSpace(userId, dto));
    }

    /**
     * 获取我的情侣空间信息
     */
    @GetMapping("/me")
    @RequireBinding
    public Result<CoupleSpaceVO> getMySpace() {
        Long coupleId = SecurityContextHolder.getCoupleId();
        return Result.ok(coupleSpaceService.getMySpace(coupleId));
    }

    /**
     * 更新情侣空间设置（部分更新）
     */
    @PatchMapping("/me")
    @RequireBinding
    public Result<Void> updateSpace(@Valid @RequestBody UpdateSpaceDTO dto) {
        Long coupleId = SecurityContextHolder.getCoupleId();
        coupleSpaceService.updateSpace(coupleId, dto);
        return Result.ok();
    }

    /**
     * 重新生成邀请码
     */
    @PostMapping("/me/invite-code")
    @RequireBinding
    public Result<InviteCodeVO> regenerateInviteCode() {
        Long coupleId = SecurityContextHolder.getCoupleId();
        return Result.ok(coupleSpaceService.regenerateInviteCode(coupleId));
    }
}
