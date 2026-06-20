package com.sky.meet.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sky.meet.dto.diary.DiarySaveDTO;
import com.sky.meet.entity.Diary;
import com.sky.meet.entity.DiaryImage;
import com.sky.meet.entity.SysUser;
import com.sky.meet.enums.Visibility;
import com.sky.meet.exception.BusinessException;
import com.sky.meet.mapper.DiaryImageMapper;
import com.sky.meet.mapper.DiaryMapper;
import com.sky.meet.mapper.SysUserMapper;
import com.sky.meet.service.DiaryService;
import com.sky.meet.utils.OssUtil;
import com.sky.meet.vo.PageVO;
import com.sky.meet.vo.diary.DiaryVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 回忆日记服务实现
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DiaryServiceImpl implements DiaryService {

    private final DiaryMapper diaryMapper;
    private final DiaryImageMapper diaryImageMapper;
    private final SysUserMapper sysUserMapper;
    private final OssUtil ossUtil;

    @Override
    @Transactional
    public DiaryVO create(Long userId, Long coupleId, DiarySaveDTO dto) {
        Diary diary = new Diary();
        BeanUtil.copyProperties(dto, diary, "id", "imageKeys");
        diary.setCoupleId(coupleId);
        diary.setCreatedBy(userId);
        if (dto.getDiaryDate() == null) {
            diary.setDiaryDate(java.time.LocalDate.now());
        }
        diaryMapper.insert(diary);

        // 保存配图
        saveImages(diary.getId(), dto.getImageKeys());

        return toVO(diary, userId);
    }

    @Override
    @Transactional
    public DiaryVO update(Long diaryId, Long userId, Long coupleId, DiarySaveDTO dto) {
        Diary diary = diaryMapper.selectById(diaryId);
        if (diary == null) {
            throw BusinessException.notFound("日记");
        }
        if (!diary.getCreatedBy().equals(userId)) {
            throw BusinessException.forbidden();
        }

        BeanUtil.copyProperties(dto, diary, "id", "coupleId", "createdBy", "imageKeys");
        diaryMapper.updateById(diary);

        // 更新配图：先删后增
        diaryImageMapper.delete(new LambdaQueryWrapper<DiaryImage>().eq(DiaryImage::getDiaryId, diaryId));
        saveImages(diaryId, dto.getImageKeys());

        return toVO(diary, userId);
    }

    @Override
    public PageVO<DiaryVO> page(Long coupleId, Long userId, int pageNum, int size, String mood) {
        Page<Diary> mpPage = new Page<>(pageNum, size);

        LambdaQueryWrapper<Diary> wrapper = new LambdaQueryWrapper<Diary>()
                .eq(Diary::getCoupleId, coupleId)
                // 私密日记仅创建者可见
                .and(w -> w.eq(Diary::getVisibility, Visibility.PUBLIC.getCode())
                        .or(w2 -> w2.eq(Diary::getVisibility, Visibility.PRIVATE.getCode())
                                .eq(Diary::getCreatedBy, userId)))
                .orderByDesc(Diary::getDiaryDate);

        if (mood != null && !mood.isEmpty()) {
            wrapper.eq(Diary::getMood, mood);
        }

        diaryMapper.selectPage(mpPage, wrapper);

        // 批量获取配图和创建者信息（防 N+1）
        List<Long> diaryIds = mpPage.getRecords().stream().map(Diary::getId).toList();
        Map<Long, List<String>> imageMap = getImageMap(diaryIds);
        Map<Long, SysUser> creatorMap = getCreatorMap(
                mpPage.getRecords().stream().map(Diary::getCreatedBy).distinct().toList());

        return PageVO.from(mpPage, diary -> toVO(diary, imageMap, creatorMap));
    }

    @Override
    public DiaryVO getById(Long diaryId, Long coupleId, Long userId) {
        Diary diary = diaryMapper.selectById(diaryId);
        if (diary == null || !diary.getCoupleId().equals(coupleId)) {
            throw BusinessException.notFound("日记");
        }
        // 校验私密日记可见性
        if (Integer.valueOf(Visibility.PRIVATE.getCode()).equals(diary.getVisibility())
                && !diary.getCreatedBy().equals(userId)) {
            throw BusinessException.forbidden();
        }
        return toVO(diary, userId);
    }

    @Override
    @Transactional
    public void delete(Long diaryId, Long userId) {
        Diary diary = diaryMapper.selectById(diaryId);
        if (diary == null) {
            throw BusinessException.notFound("日记");
        }
        if (!diary.getCreatedBy().equals(userId)) {
            throw BusinessException.forbidden();
        }
        // 级联删除配图
        diaryImageMapper.delete(new LambdaQueryWrapper<DiaryImage>().eq(DiaryImage::getDiaryId, diaryId));
        diaryMapper.deleteById(diaryId);
    }

    // ──────────────── 私有方法 ────────────────

    private List<String> convertUrls(List<String> ossKeys) {
        if (ossKeys == null || ossKeys.isEmpty()) return Collections.emptyList();
        return ossKeys.stream().map(ossUtil::getAccessibleUrl).collect(Collectors.toList());
    }

    private void saveImages(Long diaryId, List<String> imageKeys) {
        if (imageKeys == null || imageKeys.isEmpty()) return;
        int[] order = {0};
        imageKeys.forEach(raw -> {
            DiaryImage img = new DiaryImage();
            img.setDiaryId(diaryId);
            img.setOssUrl(extractOssKey(raw));
            img.setSortOrder(order[0]++);
            diaryImageMapper.insert(img);
        });
    }

    /** 从输入中提取纯 OSS Key：若是完整签名URL则解析路径，若是纯Key则原样返回 */
    private String extractOssKey(String raw) {
        if (raw == null) return null;
        if (!raw.startsWith("http")) return raw;
        int thirdSlash = raw.indexOf('/', raw.indexOf("//") + 2);
        if (thirdSlash > 0) {
            int q = raw.indexOf('?', thirdSlash);
            return q > 0 ? raw.substring(thirdSlash + 1, q) : raw.substring(thirdSlash + 1);
        }
        return raw;
    }

    private Map<Long, List<String>> getImageMap(List<Long> diaryIds) {
        if (diaryIds.isEmpty()) return Collections.emptyMap();
        List<DiaryImage> allImages = diaryImageMapper.selectList(
                new LambdaQueryWrapper<DiaryImage>().in(DiaryImage::getDiaryId, diaryIds)
                        .orderByAsc(DiaryImage::getSortOrder));
        return allImages.stream()
                .collect(Collectors.groupingBy(
                        DiaryImage::getDiaryId,
                        Collectors.mapping(DiaryImage::getOssUrl, Collectors.toList())
                ));
    }

    /**
     * 批量获取创建者信息（防 N+1）
     */
    private Map<Long, SysUser> getCreatorMap(List<Long> userIds) {
        if (userIds.isEmpty()) return Collections.emptyMap();
        return sysUserMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(SysUser::getId, u -> u));
    }

    private DiaryVO toVO(Diary diary, Long userId) {
        Map<Long, SysUser> creatorMap = diary.getCreatedBy() != null
                ? getCreatorMap(List.of(diary.getCreatedBy()))
                : Collections.emptyMap();
        return toVO(diary, getImageMap(List.of(diary.getId())), creatorMap);
    }

    private DiaryVO toVO(Diary diary, Map<Long, List<String>> imageMap, Map<Long, SysUser> creatorMap) {
        SysUser creator = creatorMap.get(diary.getCreatedBy());

        return DiaryVO.builder()
                .id(diary.getId())
                .coupleId(diary.getCoupleId())
                .title(diary.getTitle())
                .content(diary.getContent())
                .visibility(diary.getVisibility())
                .mood(diary.getMood())
                .diaryDate(diary.getDiaryDate())
                .createdBy(diary.getCreatedBy())
                .createdByName(creator != null ? creator.getNickname() : null)
                .createdByAvatar(creator != null ? creator.getAvatarUrl() : null)
                .images(convertUrls(imageMap.getOrDefault(diary.getId(), Collections.emptyList())))
                .createdAt(diary.getCreatedAt())
                .updatedAt(diary.getUpdatedAt())
                .build();
    }
}
