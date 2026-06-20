package com.sky.meet.service;

import com.sky.meet.dto.anniversary.AnniversarySaveDTO;
import com.sky.meet.vo.anniversary.AnniversaryVO;

import java.util.List;

/**
 * 纪念日服务
 */
public interface AnniversaryService {

    /** 创建纪念日 */
    AnniversaryVO create(Long coupleId, Long userId, AnniversarySaveDTO dto);

    /** 更新纪念日 */
    AnniversaryVO update(Long coupleId, Long userId, AnniversarySaveDTO dto);

    /** 删除纪念日（逻辑删除） */
    void delete(Long coupleId, Long anniversaryId);

    /** 获取情侣空间下所有纪念日（按日期排序，近期优先） */
    List<AnniversaryVO> listByCouple(Long coupleId);

    /** 获取即将到来的纪念日（未来 N 天内） */
    List<AnniversaryVO> listUpcoming(Long coupleId, int days);

    /** 获取单个纪念日详情 */
    AnniversaryVO getById(Long coupleId, Long anniversaryId);
}
