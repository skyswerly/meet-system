package com.sky.meet.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * OSS 文件追踪表 (oss_file_record)
 */
@Data
@TableName("oss_file_record")
public class OssFileRecord {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** OSS 对象 Key（唯一） */
    private String ossKey;

    /** 完整访问 URL */
    private String ossUrl;

    /** 所属情侣空间 */
    private Long coupleId;

    /** 素材类型: AVATAR / DIARY / ALBUM / WISH / BG_IMAGE */
    private String fileType;

    /** 文件大小（字节） */
    private Long fileSize;

    /** 关联业务记录 ID */
    private Long relatedId;

    /** 上传者 */
    private Long uploadedBy;

    /** 是否孤立文件: 0-关联 1-孤立（待清理） */
    private Integer isOrphan;

    /** 上传时间 */
    private LocalDateTime createdAt;
}
