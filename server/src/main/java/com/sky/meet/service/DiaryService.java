package com.sky.meet.service;

import com.sky.meet.dto.diary.DiarySaveDTO;
import com.sky.meet.vo.PageVO;
import com.sky.meet.vo.diary.DiaryVO;

/**
 * 回忆日记服务
 */
public interface DiaryService {

    /**
     * 新增日记
     */
    DiaryVO create(Long userId, Long coupleId, DiarySaveDTO dto);

    /**
     * 编辑日记
     */
    DiaryVO update(Long diaryId, Long userId, Long coupleId, DiarySaveDTO dto);

    /**
     * 分页查询日记（自动按可见性过滤）
     */
    PageVO<DiaryVO> page(Long coupleId, Long userId, int page, int size, String mood);

    /**
     * 日记详情（校验可见性）
     */
    DiaryVO getById(Long diaryId, Long coupleId, Long userId);

    /**
     * 删除日记（仅创建者可删）
     */
    void delete(Long diaryId, Long userId);
}
