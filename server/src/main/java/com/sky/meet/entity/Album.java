package com.sky.meet.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 相册分类表 (album)
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("album")
public class Album extends BaseEntity {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 所属情侣空间 */
    private Long coupleId;

    /** 相册名称 */
    private String name;

    /** 封面图 OSS URL */
    private String coverUrl;

    /** 相册描述 */
    private String description;

    /** 排序 */
    private Integer sortOrder;

    /** 创建者 */
    private Long createdBy;
}
