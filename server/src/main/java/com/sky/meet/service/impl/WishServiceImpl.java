package com.sky.meet.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sky.meet.dto.wish.WishCompleteDTO;
import com.sky.meet.dto.wish.WishSaveDTO;
import com.sky.meet.entity.Wish;
import com.sky.meet.enums.WishStatus;
import com.sky.meet.exception.BusinessException;
import com.sky.meet.mapper.WishMapper;
import com.sky.meet.service.WishService;
import com.sky.meet.utils.OssUtil;
import com.sky.meet.vo.wish.WishVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WishServiceImpl implements WishService {

    private final WishMapper wishMapper;
    private final OssUtil ossUtil;

    @Override
    @Transactional
    public WishVO create(Long coupleId, Long userId, WishSaveDTO dto) {
        Wish entity = new Wish();
        entity.setCoupleId(coupleId);
        entity.setCreatedBy(userId);
        entity.setTitle(dto.getTitle());
        entity.setDescription(dto.getDescription());
        entity.setStatus(WishStatus.PENDING.getCode());
        wishMapper.insert(entity);
        return toVO(entity);
    }

    @Override
    @Transactional
    public WishVO update(Long coupleId, WishSaveDTO dto) {
        if (dto.getId() == null) throw new BusinessException("愿望 ID 不能为空");
        Wish entity = wishMapper.selectById(dto.getId());
        if (entity == null || !entity.getCoupleId().equals(coupleId))
            throw BusinessException.notFound("愿望");
        if (entity.getStatus() == WishStatus.COMPLETED.getCode())
            throw BusinessException.conflict("已完成的愿望不可编辑");
        entity.setTitle(dto.getTitle());
        entity.setDescription(dto.getDescription());
        wishMapper.updateById(entity);
        return toVO(entity);
    }

    @Override
    @Transactional
    public void delete(Long coupleId, Long wishId) {
        Wish entity = wishMapper.selectById(wishId);
        if (entity == null || !entity.getCoupleId().equals(coupleId))
            throw BusinessException.notFound("愿望");
        wishMapper.deleteById(wishId);
    }

    @Override
    @Transactional
    public WishVO complete(Long coupleId, Long wishId, WishCompleteDTO dto) {
        Wish entity = wishMapper.selectById(wishId);
        if (entity == null || !entity.getCoupleId().equals(coupleId))
            throw BusinessException.notFound("愿望");
        if (entity.getStatus() == WishStatus.COMPLETED.getCode())
            throw BusinessException.conflict("该愿望已完成，不可重复打卡");
        entity.setStatus(WishStatus.COMPLETED.getCode());
        entity.setCompletedAt(LocalDateTime.now());
        entity.setCompletedImageUrl(joinKeys(dto));
        entity.setCompletedNote(dto.getCompletedNote());
        wishMapper.updateById(entity);
        return toVO(entity);
    }

    @Override
    public List<WishVO> listByCouple(Long coupleId, Integer statusFilter) {
        LambdaQueryWrapper<Wish> qw = new LambdaQueryWrapper<Wish>()
                .eq(Wish::getCoupleId, coupleId)
                .orderByDesc(Wish::getCreatedAt);
        if (statusFilter != null) {
            qw.eq(Wish::getStatus, statusFilter);
        }
        return wishMapper.selectList(qw).stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    public WishVO getById(Long coupleId, Long wishId) {
        Wish entity = wishMapper.selectById(wishId);
        if (entity == null || !entity.getCoupleId().equals(coupleId))
            throw BusinessException.notFound("愿望");
        return toVO(entity);
    }

    /** 合并单图key和多图keys为一行字符串 */
    private String joinKeys(WishCompleteDTO dto) {
        List<String> all = new ArrayList<>();
        if (dto.getCompletedImageKey() != null && !dto.getCompletedImageKey().isBlank())
            all.add(dto.getCompletedImageKey());
        if (dto.getCompletedImageKeys() != null)
            all.addAll(dto.getCompletedImageKeys().stream().filter(k -> k != null && !k.isBlank()).toList());
        return all.isEmpty() ? null : String.join("\n", all);
    }

    /** 拆分行字符串并转为签名URL列表 */
    private List<String> splitAndConvertUrls(String raw) {
        if (raw == null || raw.isBlank()) return Collections.emptyList();
        return Arrays.stream(raw.split("\n"))
                .filter(k -> !k.isBlank())
                .map(ossUtil::getAccessibleUrl)
                .collect(Collectors.toList());
    }

    private WishVO toVO(Wish w) {
        String statusDesc = w.getStatus() == WishStatus.COMPLETED.getCode()
                ? WishStatus.COMPLETED.getDesc() : WishStatus.PENDING.getDesc();
        return WishVO.builder()
                .id(w.getId()).title(w.getTitle()).description(w.getDescription())
                .status(w.getStatus()).statusDesc(statusDesc)
                .completedAt(w.getCompletedAt()).completedImageUrl(ossUtil.getAccessibleUrl(w.getCompletedImageUrl()))
                .completedImageUrls(splitAndConvertUrls(w.getCompletedImageUrl()))
                .completedNote(w.getCompletedNote()).createdBy(w.getCreatedBy())
                .createdAt(w.getCreatedAt()).build();
    }
}
