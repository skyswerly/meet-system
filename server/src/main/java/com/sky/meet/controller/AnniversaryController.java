package com.sky.meet.controller;

import com.sky.meet.annotation.RequireBinding;
import com.sky.meet.dto.anniversary.AnniversarySaveDTO;
import com.sky.meet.security.SecurityContextHolder;
import com.sky.meet.service.AnniversaryService;
import com.sky.meet.vo.Result;
import com.sky.meet.vo.anniversary.AnniversaryVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 纪念日控制器
 */
@RestController
@RequestMapping("/api/v1/anniversaries")
@RequiredArgsConstructor
@RequireBinding
public class AnniversaryController {

    private final AnniversaryService anniversaryService;

    /** 获取情侣空间的全部纪念日 */
    @GetMapping
    public Result<List<AnniversaryVO>> list() {
        Long coupleId = SecurityContextHolder.getCoupleId();
        return Result.ok(anniversaryService.listByCouple(coupleId));
    }

    /** 获取即将到来的纪念日（默认 30 天内） */
    @GetMapping("/upcoming")
    public Result<List<AnniversaryVO>> listUpcoming(@RequestParam(defaultValue = "30") int days) {
        Long coupleId = SecurityContextHolder.getCoupleId();
        return Result.ok(anniversaryService.listUpcoming(coupleId, days));
    }

    /** 获取单个纪念日 */
    @GetMapping("/{id}")
    public Result<AnniversaryVO> getById(@PathVariable Long id) {
        Long coupleId = SecurityContextHolder.getCoupleId();
        return Result.ok(anniversaryService.getById(coupleId, id));
    }

    /** 创建纪念日 */
    @PostMapping
    public Result<AnniversaryVO> create(@Valid @RequestBody AnniversarySaveDTO dto) {
        Long coupleId = SecurityContextHolder.getCoupleId();
        Long userId = SecurityContextHolder.getUserId();
        return Result.ok(anniversaryService.create(coupleId, userId, dto));
    }

    /** 更新纪念日 */
    @PutMapping("/{id}")
    public Result<AnniversaryVO> update(@PathVariable Long id,
                                         @Valid @RequestBody AnniversarySaveDTO dto) {
        dto.setId(id);
        Long coupleId = SecurityContextHolder.getCoupleId();
        Long userId = SecurityContextHolder.getUserId();
        return Result.ok(anniversaryService.update(coupleId, userId, dto));
    }

    /** 删除纪念日 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Long coupleId = SecurityContextHolder.getCoupleId();
        anniversaryService.delete(coupleId, id);
        return Result.ok();
    }
}
