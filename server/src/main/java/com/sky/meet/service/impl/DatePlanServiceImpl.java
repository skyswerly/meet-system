package com.sky.meet.service.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sky.meet.dto.dateplan.DatePlanSaveDTO;
import com.sky.meet.entity.DatePlan;
import com.sky.meet.enums.DatePlanStatus;
import com.sky.meet.exception.BusinessException;
import com.sky.meet.mapper.DatePlanMapper;
import com.sky.meet.service.DatePlanService;
import com.sky.meet.vo.dateplan.DatePlanVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DatePlanServiceImpl implements DatePlanService {

    private final DatePlanMapper datePlanMapper;

    @Override
    @Transactional
    public DatePlanVO create(Long coupleId, Long userId, DatePlanSaveDTO dto) {
        DatePlan entity = new DatePlan();
        entity.setCoupleId(coupleId);
        entity.setCreatedBy(userId);
        applyDto(entity, dto);
        entity.setStatus(DatePlanStatus.PENDING.getCode());
        datePlanMapper.insert(entity);
        return toVO(entity);
    }

    @Override
    @Transactional
    public DatePlanVO update(Long coupleId, DatePlanSaveDTO dto) {
        if (dto.getId() == null) throw new BusinessException("约会 ID 不能为空");
        DatePlan entity = datePlanMapper.selectById(dto.getId());
        if (entity == null || !entity.getCoupleId().equals(coupleId))
            throw BusinessException.notFound("约会");
        if (entity.getStatus() != DatePlanStatus.PENDING.getCode())
            throw BusinessException.conflict("仅待进行的约会可编辑");
        applyDto(entity, dto);
        datePlanMapper.updateById(entity);
        return toVO(entity);
    }

    @Override
    @Transactional
    public void delete(Long coupleId, Long planId) {
        DatePlan entity = datePlanMapper.selectById(planId);
        if (entity == null || !entity.getCoupleId().equals(coupleId))
            throw BusinessException.notFound("约会");
        datePlanMapper.deleteById(planId);
    }

    @Override
    @Transactional
    public DatePlanVO complete(Long coupleId, Long planId) {
        return changeStatus(coupleId, planId, DatePlanStatus.COMPLETED);
    }

    @Override
    @Transactional
    public DatePlanVO cancel(Long coupleId, Long planId) {
        return changeStatus(coupleId, planId, DatePlanStatus.CANCELLED);
    }

    @Override
    public List<DatePlanVO> listByCouple(Long coupleId, Integer statusFilter) {
        LambdaQueryWrapper<DatePlan> qw = new LambdaQueryWrapper<DatePlan>()
                .eq(DatePlan::getCoupleId, coupleId)
                .orderByDesc(DatePlan::getCreatedAt);
        if (statusFilter != null) {
            qw.eq(DatePlan::getStatus, statusFilter);
        }
        return datePlanMapper.selectList(qw).stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    public DatePlanVO getById(Long coupleId, Long planId) {
        DatePlan entity = datePlanMapper.selectById(planId);
        if (entity == null || !entity.getCoupleId().equals(coupleId))
            throw BusinessException.notFound("约会");
        return toVO(entity);
    }

    private DatePlanVO changeStatus(Long coupleId, Long planId, DatePlanStatus target) {
        DatePlan entity = datePlanMapper.selectById(planId);
        if (entity == null || !entity.getCoupleId().equals(coupleId))
            throw BusinessException.notFound("约会");
        if (entity.getStatus() != DatePlanStatus.PENDING.getCode())
            throw BusinessException.conflict("仅待进行的约會可变更状态");
        entity.setStatus(target.getCode());
        datePlanMapper.updateById(entity);
        return toVO(entity);
    }

    private void applyDto(DatePlan entity, DatePlanSaveDTO dto) {
        entity.setTitle(dto.getTitle());
        entity.setLocation(dto.getLocation());
        entity.setPlanDate(dto.getPlanDate());
        entity.setBudget(dto.getBudget());
        entity.setTodoList(dto.getTodoList() != null ? JSONUtil.toJsonStr(dto.getTodoList()) : null);
        entity.setNotes(dto.getNotes());
    }

    private DatePlanVO toVO(DatePlan dp) {
        List<String> todoList = Collections.emptyList();
        if (dp.getTodoList() != null && !dp.getTodoList().isBlank()) {
            try { todoList = JSONUtil.toList(dp.getTodoList(), String.class); } catch (Exception ignored) {}
        }
        String statusDesc = "";
        for (DatePlanStatus s : DatePlanStatus.values()) {
            if (s.getCode() == dp.getStatus()) { statusDesc = s.getDesc(); break; }
        }
        return DatePlanVO.builder()
                .id(dp.getId()).title(dp.getTitle()).location(dp.getLocation())
                .planDate(dp.getPlanDate()).budget(dp.getBudget())
                .status(dp.getStatus()).statusDesc(statusDesc)
                .todoList(todoList).notes(dp.getNotes())
                .createdBy(dp.getCreatedBy()).createdAt(dp.getCreatedAt()).build();
    }
}
