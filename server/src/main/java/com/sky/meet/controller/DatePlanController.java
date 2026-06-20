package com.sky.meet.controller;

import com.sky.meet.annotation.RequireBinding;
import com.sky.meet.dto.dateplan.DatePlanSaveDTO;
import com.sky.meet.security.SecurityContextHolder;
import com.sky.meet.service.DatePlanService;
import com.sky.meet.vo.Result;
import com.sky.meet.vo.dateplan.DatePlanVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/date-plans")
@RequiredArgsConstructor
@RequireBinding
public class DatePlanController {

    private final DatePlanService datePlanService;

    @GetMapping
    public Result<List<DatePlanVO>> list(@RequestParam(required = false) Integer status) {
        Long coupleId = SecurityContextHolder.getCoupleId();
        return Result.ok(datePlanService.listByCouple(coupleId, status));
    }

    @GetMapping("/{id}")
    public Result<DatePlanVO> getById(@PathVariable Long id) {
        Long coupleId = SecurityContextHolder.getCoupleId();
        return Result.ok(datePlanService.getById(coupleId, id));
    }

    @PostMapping
    public Result<DatePlanVO> create(@Valid @RequestBody DatePlanSaveDTO dto) {
        Long coupleId = SecurityContextHolder.getCoupleId();
        Long userId = SecurityContextHolder.getUserId();
        return Result.ok(datePlanService.create(coupleId, userId, dto));
    }

    @PutMapping("/{id}")
    public Result<DatePlanVO> update(@PathVariable Long id, @Valid @RequestBody DatePlanSaveDTO dto) {
        dto.setId(id);
        Long coupleId = SecurityContextHolder.getCoupleId();
        return Result.ok(datePlanService.update(coupleId, dto));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Long coupleId = SecurityContextHolder.getCoupleId();
        datePlanService.delete(coupleId, id);
        return Result.ok();
    }

    @PostMapping("/{id}/complete")
    public Result<DatePlanVO> complete(@PathVariable Long id) {
        Long coupleId = SecurityContextHolder.getCoupleId();
        return Result.ok(datePlanService.complete(coupleId, id));
    }

    @PostMapping("/{id}/cancel")
    public Result<DatePlanVO> cancel(@PathVariable Long id) {
        Long coupleId = SecurityContextHolder.getCoupleId();
        return Result.ok(datePlanService.cancel(coupleId, id));
    }
}
