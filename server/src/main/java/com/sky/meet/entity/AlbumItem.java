package com.sky.meet.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 相册素材表 (album_item)
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("album_item")
public class AlbumItem extends BaseEntity {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 所属相册 */
    private Long albumId;

    /** 所属情侣空间（冗余加速查询） */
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

    /** 上传者 */
    private Long createdBy;
}
