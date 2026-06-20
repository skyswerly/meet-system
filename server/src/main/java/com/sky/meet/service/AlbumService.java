package com.sky.meet.service;

import com.sky.meet.dto.album.AlbumSaveDTO;
import com.sky.meet.vo.PageVO;
import com.sky.meet.vo.album.AlbumVO;

/**
 * 相册服务
 */
public interface AlbumService {

    /**
     * 新增相册
     */
    AlbumVO create(Long userId, Long coupleId, AlbumSaveDTO dto);

    /**
     * 编辑相册
     */
    AlbumVO update(Long albumId, Long userId, Long coupleId, AlbumSaveDTO dto);

    /**
     * 分页查询相册
     */
    PageVO<AlbumVO> page(Long coupleId, int page, int size);

    /**
     * 删除相册（仅创建者可删，级联删除素材）
     */
    void delete(Long albumId, Long userId);
}
