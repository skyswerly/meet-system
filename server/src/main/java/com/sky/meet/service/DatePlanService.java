package com.sky.meet.service;

import com.sky.meet.dto.dateplan.DatePlanSaveDTO;
import com.sky.meet.vo.dateplan.DatePlanVO;

import java.util.List;

public interface DatePlanService {
    DatePlanVO create(Long coupleId, Long userId, DatePlanSaveDTO dto);
    DatePlanVO update(Long coupleId, DatePlanSaveDTO dto);
    void delete(Long coupleId, Long planId);
    DatePlanVO complete(Long coupleId, Long planId);
    DatePlanVO cancel(Long coupleId, Long planId);
    List<DatePlanVO> listByCouple(Long coupleId, Integer statusFilter);
    DatePlanVO getById(Long coupleId, Long planId);
}
