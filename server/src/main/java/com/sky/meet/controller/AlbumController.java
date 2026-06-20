package com.sky.meet.controller;

import com.sky.meet.annotation.RequireBinding;
import com.sky.meet.dto.album.AlbumSaveDTO;
import com.sky.meet.security.SecurityContextHolder;
import com.sky.meet.service.AlbumItemService;
import com.sky.meet.service.AlbumService;
import com.sky.meet.vo.PageVO;
import com.sky.meet.vo.Result;
import com.sky.meet.vo.album.AlbumItemVO;
import com.sky.meet.vo.album.AlbumVO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 相册控制器
 */
@RestController
@RequestMapping("/api/v1/albums")
@RequiredArgsConstructor
@RequireBinding
@Validated
public class AlbumController {

    private final AlbumService albumService;
    private final AlbumItemService albumItemService;

    /**
     * 新增相册
     */
    @PostMapping
    public Result<AlbumVO> create(@Valid @RequestBody AlbumSaveDTO dto) {
        Long userId = SecurityContextHolder.getUserId();
        Long coupleId = SecurityContextHolder.getCoupleId();
        return Result.ok(albumService.create(userId, coupleId, dto));
    }

    /**
     * 编辑相册
     */
    @PatchMapping("/{id}")
    public Result<AlbumVO> update(@PathVariable Long id, @Valid @RequestBody AlbumSaveDTO dto) {
        Long userId = SecurityContextHolder.getUserId();
        Long coupleId = SecurityContextHolder.getCoupleId();
        return Result.ok(albumService.update(id, userId, coupleId, dto));
    }

    /**
     * 分页查询相册列表
     */
    @GetMapping
    public Result<PageVO<AlbumVO>> page(
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int size) {
        Long coupleId = SecurityContextHolder.getCoupleId();
        return Result.ok(albumService.page(coupleId, page, size));
    }

    /**
     * 删除相册（仅创建者可删，级联删除素材）
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Long userId = SecurityContextHolder.getUserId();
        albumService.delete(id, userId);
        return Result.ok();
    }

    // ──────────────── 相册素材 ────────────────

    /** 获取相册内所有素材 */
    @GetMapping("/{albumId}/items")
    public Result<List<AlbumItemVO>> listItems(@PathVariable Long albumId) {
        Long coupleId = SecurityContextHolder.getCoupleId();
        return Result.ok(albumItemService.listByAlbum(coupleId, albumId));
    }

    /** 添加素材到相册（OSS 上传确认后调用） */
    @PostMapping("/{albumId}/items")
    public Result<AlbumItemVO> addItem(@PathVariable Long albumId, @RequestBody Map<String, Object> body) {
        Long coupleId = SecurityContextHolder.getCoupleId();
        Long userId = SecurityContextHolder.getUserId();
        String ossKey = (String) body.get("ossKey");
        String fileType = (String) body.get("fileType");
        String description = (String) body.getOrDefault("description", null);
        Number fileSize = (Number) body.getOrDefault("fileSize", 0);
        return Result.ok(albumItemService.addItem(
                coupleId, userId, albumId, ossKey, fileType, description, fileSize.longValue()));
    }

    /** 删除素材 */
    @DeleteMapping("/items/{itemId}")
    public Result<Void> deleteItem(@PathVariable Long itemId) {
        Long coupleId = SecurityContextHolder.getCoupleId();
        albumItemService.deleteItem(coupleId, itemId);
        return Result.ok();
    }
}
