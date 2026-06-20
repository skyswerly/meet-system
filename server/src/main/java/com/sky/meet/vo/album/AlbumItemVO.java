package com.sky.meet.vo.album;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 相册素材视图对象
 */
@Data
@Builder
public class AlbumItemVO {

    private Long id;

    /** 所属相册 ID */
    private Long albumId;

    /** 所属情侣空间 */
    private Long coupleId;

    /** 素材类型: 1-图片 2-短视频 */
    private Integer type;

    /** OSS 资源链接 */
    private String ossUrl;

    /** 缩略图 OSS URL（视频封面） */
    private String thumbnailUrl;

    /** 文字描述 */
    private String description;

    /** 拍摄/录制时间 */
    private LocalDateTime takenAt;

    /** 上传者 ID */
    private Long createdBy;

    /** 上传者昵称 */
    private String createdByName;

    /** 创建时间 */
    private LocalDateTime createdAt;
}
