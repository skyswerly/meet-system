package com.sky.meet.controller;

import com.sky.meet.annotation.RequireBinding;
import com.sky.meet.dto.diary.DiarySaveDTO;
import com.sky.meet.security.SecurityContextHolder;
import com.sky.meet.service.DiaryService;
import com.sky.meet.vo.PageVO;
import com.sky.meet.vo.Result;
import com.sky.meet.vo.diary.DiaryVO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 回忆日记控制器
 */
@RestController
@RequestMapping("/api/v1/diaries")
@RequiredArgsConstructor
@RequireBinding
@Validated
public class DiaryController {

    private final DiaryService diaryService;

    /**
     * 新增日记
     */
    @PostMapping
    public Result<DiaryVO> create(@Valid @RequestBody DiarySaveDTO dto) {
        Long userId = SecurityContextHolder.getUserId();
        Long coupleId = SecurityContextHolder.getCoupleId();
        return Result.ok(diaryService.create(userId, coupleId, dto));
    }

    /**
     * 编辑日记
     */
    @PatchMapping("/{id}")
    public Result<DiaryVO> update(@PathVariable Long id, @Valid @RequestBody DiarySaveDTO dto) {
        Long userId = SecurityContextHolder.getUserId();
        Long coupleId = SecurityContextHolder.getCoupleId();
        return Result.ok(diaryService.update(id, userId, coupleId, dto));
    }

    /**
     * 分页查询日记（自动按可见性过滤）
     */
    @GetMapping
    public Result<PageVO<DiaryVO>> page(
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int size,
            @RequestParam(required = false) String mood) {
        Long coupleId = SecurityContextHolder.getCoupleId();
        Long userId = SecurityContextHolder.getUserId();
        return Result.ok(diaryService.page(coupleId, userId, page, size, mood));
    }

    /**
     * 日记详情
     */
    @GetMapping("/{id}")
    public Result<DiaryVO> getById(@PathVariable Long id) {
        Long coupleId = SecurityContextHolder.getCoupleId();
        Long userId = SecurityContextHolder.getUserId();
        return Result.ok(diaryService.getById(id, coupleId, userId));
    }

    /**
     * 删除日记（仅创建者可删）
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Long userId = SecurityContextHolder.getUserId();
        diaryService.delete(id, userId);
        return Result.ok();
    }
}
