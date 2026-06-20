package com.sky.meet.vo.album;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 相册视图对象
 */
@Data
@Builder
public class AlbumVO {

    private Long id;

    /** 所属情侣空间 */
    private Long coupleId;

    /** 相册名称 */
    private String name;

    /** 封面图 OSS URL */
    private String coverUrl;

    /** 相册描述 */
    private String description;

    /** 排序序号 */
    private Integer sortOrder;

    /** 素材数量 */
    private Long itemCount;

    /** 最新素材缩略图 */
    private String latestThumbnail;

    /** 创建者 ID */
    private Long createdBy;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;
}
