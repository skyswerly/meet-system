package com.sky.meet.service;

import com.sky.meet.vo.album.AlbumItemVO;

import java.util.List;

public interface AlbumItemService {
    /** 获取相册下所有素材 */
    List<AlbumItemVO> listByAlbum(Long coupleId, Long albumId);
    /** 添加素材 */
    AlbumItemVO addItem(Long coupleId, Long userId, Long albumId, String ossKey, String fileType, String description, Long fileSize);
    /** 删除素材 */
    void deleteItem(Long coupleId, Long itemId);
}
