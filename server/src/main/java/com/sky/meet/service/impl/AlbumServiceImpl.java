package com.sky.meet.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sky.meet.dto.album.AlbumSaveDTO;
import com.sky.meet.entity.Album;
import com.sky.meet.entity.AlbumItem;
import com.sky.meet.exception.BusinessException;
import com.sky.meet.mapper.AlbumItemMapper;
import com.sky.meet.mapper.AlbumMapper;
import com.sky.meet.service.AlbumService;
import com.sky.meet.utils.OssUtil;
import com.sky.meet.vo.PageVO;
import com.sky.meet.vo.album.AlbumVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 相册服务实现
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AlbumServiceImpl implements AlbumService {

    private final AlbumMapper albumMapper;
    private final AlbumItemMapper albumItemMapper;
    private final OssUtil ossUtil;

    @Override
    @Transactional
    public AlbumVO create(Long userId, Long coupleId, AlbumSaveDTO dto) {
        Album album = new Album();
        BeanUtil.copyProperties(dto, album, "id");
        album.setCoupleId(coupleId);
        album.setCreatedBy(userId);
        albumMapper.insert(album);
        return toVO(album);
    }

    @Override
    @Transactional
    public AlbumVO update(Long albumId, Long userId, Long coupleId, AlbumSaveDTO dto) {
        Album album = albumMapper.selectById(albumId);
        if (album == null || !album.getCoupleId().equals(coupleId)) {
            throw BusinessException.notFound("相册");
        }
        if (!album.getCreatedBy().equals(userId)) {
            throw BusinessException.forbidden();
        }
        BeanUtil.copyProperties(dto, album, "id", "coupleId", "createdBy");
        albumMapper.updateById(album);
        return toVO(album);
    }

    @Override
    public PageVO<AlbumVO> page(Long coupleId, int pageNum, int size) {
        Page<Album> mpPage = new Page<>(pageNum, size);

        LambdaQueryWrapper<Album> wrapper = new LambdaQueryWrapper<Album>()
                .eq(Album::getCoupleId, coupleId)
                .orderByDesc(Album::getCreatedAt);

        albumMapper.selectPage(mpPage, wrapper);

        // 批量获取素材数量和最新缩略图（防 N+1）
        List<Long> albumIds = mpPage.getRecords().stream().map(Album::getId).toList();
        Map<Long, Long> countMap = getItemCountMap(albumIds);
        Map<Long, String> thumbnailMap = getLatestThumbnailMap(albumIds);

        return PageVO.from(mpPage, album -> {
            AlbumVO vo = toVO(album);
            vo.setItemCount(countMap.getOrDefault(album.getId(), 0L));
            vo.setLatestThumbnail(ossUtil.getAccessibleUrl(thumbnailMap.get(album.getId())));
            return vo;
        });
    }

    @Override
    @Transactional
    public void delete(Long albumId, Long userId) {
        Album album = albumMapper.selectById(albumId);
        if (album == null) {
            throw BusinessException.notFound("相册");
        }
        if (!album.getCreatedBy().equals(userId)) {
            throw BusinessException.forbidden();
        }
        // 级联删除素材
        albumItemMapper.delete(new LambdaQueryWrapper<AlbumItem>().eq(AlbumItem::getAlbumId, albumId));
        albumMapper.deleteById(albumId);
    }

    // ──────────────── 私有方法 ────────────────

    private AlbumVO toVO(Album album) {
        return AlbumVO.builder()
                .id(album.getId())
                .coupleId(album.getCoupleId())
                .name(album.getName())
                .coverUrl(ossUtil.getAccessibleUrl(album.getCoverUrl()))
                .description(album.getDescription())
                .sortOrder(album.getSortOrder())
                .createdBy(album.getCreatedBy())
                .createdAt(album.getCreatedAt())
                .updatedAt(album.getUpdatedAt())
                .build();
    }

    private Map<Long, Long> getItemCountMap(List<Long> albumIds) {
        if (albumIds.isEmpty()) return Map.of();
        List<Map<String, Object>> counts = albumItemMapper.selectMaps(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<AlbumItem>()
                        .select("album_id, COUNT(*) as cnt")
                        .in("album_id", albumIds)
                        .groupBy("album_id"));
        return counts.stream()
                .collect(Collectors.toMap(
                        m -> (Long) m.get("album_id"),
                        m -> (Long) m.get("cnt")
                ));
    }

    private Map<Long, String> getLatestThumbnailMap(List<Long> albumIds) {
        if (albumIds.isEmpty()) return Map.of();
        // 一次查询所有相册的最新素材，按 album_id 分组取最大 created_at 的那条
        // 使用子查询: SELECT * FROM album_item WHERE (album_id, created_at) IN
        //   (SELECT album_id, MAX(created_at) FROM album_item WHERE album_id IN (...) GROUP BY album_id)
        List<AlbumItem> latestItems = albumItemMapper.selectList(
                new LambdaQueryWrapper<AlbumItem>()
                        .in(AlbumItem::getAlbumId, albumIds)
                        .orderByDesc(AlbumItem::getCreatedAt));

        return latestItems.stream()
                .collect(Collectors.toMap(
                        AlbumItem::getAlbumId,
                        item -> item.getThumbnailUrl() != null
                                ? item.getThumbnailUrl() : item.getOssUrl(),
                        (existing, replacement) -> existing  // 保留第一条（时间最新的）
                ));
    }
}
