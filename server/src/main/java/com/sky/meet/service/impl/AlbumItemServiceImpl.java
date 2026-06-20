package com.sky.meet.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sky.meet.entity.Album;
import com.sky.meet.entity.AlbumItem;
import com.sky.meet.exception.BusinessException;
import com.sky.meet.mapper.AlbumItemMapper;
import com.sky.meet.mapper.AlbumMapper;
import com.sky.meet.mapper.SysUserMapper;
import com.sky.meet.service.AlbumItemService;
import com.sky.meet.utils.OssUtil;
import com.sky.meet.vo.album.AlbumItemVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AlbumItemServiceImpl implements AlbumItemService {

    private final AlbumItemMapper albumItemMapper;
    private final AlbumMapper albumMapper;
    private final SysUserMapper sysUserMapper;
    private final OssUtil ossUtil;

    @Override
    public List<AlbumItemVO> listByAlbum(Long coupleId, Long albumId) {
        Album album = albumMapper.selectById(albumId);
        if (album == null || !album.getCoupleId().equals(coupleId))
            throw BusinessException.notFound("相册");

        List<AlbumItem> items = albumItemMapper.selectList(
                new LambdaQueryWrapper<AlbumItem>()
                        .eq(AlbumItem::getAlbumId, albumId)
                        .orderByDesc(AlbumItem::getCreatedAt));
        return items.stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public AlbumItemVO addItem(Long coupleId, Long userId, Long albumId,
                                String ossKey, String fileType, String description, Long fileSize) {
        Album album = albumMapper.selectById(albumId);
        if (album == null || !album.getCoupleId().equals(coupleId))
            throw BusinessException.notFound("相册");

        int type = fileType != null && fileType.toLowerCase().contains("video") ? 2 : 1;

        AlbumItem item = new AlbumItem();
        item.setAlbumId(albumId);
        item.setCoupleId(coupleId);
        item.setType(type);
        item.setOssUrl(ossKey);
        item.setThumbnailUrl(ossKey); // 先用原图，后续可异步生成缩略图
        item.setDescription(description);
        item.setCreatedBy(userId);
        albumItemMapper.insert(item);

        // 更新相册封面（首张图片）
        if (album.getCoverUrl() == null) {
            album.setCoverUrl(ossKey);
            albumMapper.updateById(album);
        }

        return toVO(item);
    }

    @Override
    @Transactional
    public void deleteItem(Long coupleId, Long itemId) {
        AlbumItem item = albumItemMapper.selectById(itemId);
        if (item == null || !item.getCoupleId().equals(coupleId))
            throw BusinessException.notFound("素材");
        albumItemMapper.deleteById(itemId);
    }

    private AlbumItemVO toVO(AlbumItem item) {
        String createdByName = null;
        if (item.getCreatedBy() != null) {
            var user = sysUserMapper.selectById(item.getCreatedBy());
            if (user != null) createdByName = user.getNickname() != null ? user.getNickname() : user.getUsername();
        }
        return AlbumItemVO.builder()
                .id(item.getId()).albumId(item.getAlbumId()).coupleId(item.getCoupleId())
                .type(item.getType())
                .ossUrl(ossUtil.getAccessibleUrl(item.getOssUrl()))
                .thumbnailUrl(ossUtil.getAccessibleUrl(item.getThumbnailUrl() != null ? item.getThumbnailUrl() : item.getOssUrl()))
                .description(item.getDescription()).takenAt(item.getTakenAt())
                .createdBy(item.getCreatedBy()).createdByName(createdByName)
                .createdAt(item.getCreatedAt()).build();
    }
}
