package com.sky.meet.controller;

import com.sky.meet.annotation.RequireBinding;
import com.sky.meet.dto.wish.WishCompleteDTO;
import com.sky.meet.dto.wish.WishSaveDTO;
import com.sky.meet.security.SecurityContextHolder;
import com.sky.meet.service.WishService;
import com.sky.meet.vo.Result;
import com.sky.meet.vo.wish.WishVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/wishes")
@RequiredArgsConstructor
@RequireBinding
public class WishController {

    private final WishService wishService;

    @GetMapping
    public Result<List<WishVO>> list(@RequestParam(required = false) Integer status) {
        Long coupleId = SecurityContextHolder.getCoupleId();
        return Result.ok(wishService.listByCouple(coupleId, status));
    }

    @GetMapping("/{id}")
    public Result<WishVO> getById(@PathVariable Long id) {
        Long coupleId = SecurityContextHolder.getCoupleId();
        return Result.ok(wishService.getById(coupleId, id));
    }

    @PostMapping
    public Result<WishVO> create(@Valid @RequestBody WishSaveDTO dto) {
        Long coupleId = SecurityContextHolder.getCoupleId();
        Long userId = SecurityContextHolder.getUserId();
        return Result.ok(wishService.create(coupleId, userId, dto));
    }

    @PutMapping("/{id}")
    public Result<WishVO> update(@PathVariable Long id, @Valid @RequestBody WishSaveDTO dto) {
        dto.setId(id);
        Long coupleId = SecurityContextHolder.getCoupleId();
        return Result.ok(wishService.update(coupleId, dto));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Long coupleId = SecurityContextHolder.getCoupleId();
        wishService.delete(coupleId, id);
        return Result.ok();
    }

    @PostMapping("/{id}/complete")
    public Result<WishVO> complete(@PathVariable Long id, @RequestBody WishCompleteDTO dto) {
        Long coupleId = SecurityContextHolder.getCoupleId();
        return Result.ok(wishService.complete(coupleId, id, dto));
    }
}
