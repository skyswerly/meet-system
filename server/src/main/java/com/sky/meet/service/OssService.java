package com.sky.meet.service;

import com.sky.meet.vo.oss.UploadCredentialVO;

/**
 * OSS 文件上传服务
 */
public interface OssService {

    /**
     * 生成前端直传 OSS 的上传凭证（Presigned PUT URL）
     *
     * @param coupleId 情侣空间 ID
     * @param fileType 文件类型
     * @param fileName 原始文件名（用于提取扩展名）
     * @return 上传凭证（包含签名 URL 和 OSS Key）
     */
    UploadCredentialVO generateUploadCredential(Long coupleId, String fileType, String fileName);

    /**
     * 前端上传成功后回调确认，记录文件追踪信息
     *
     * @param coupleId 情侣空间 ID
     * @param userId   上传者 ID
     * @param fileType 文件类型
     * @param ossKey   OSS 对象 Key
     * @param fileSize 文件大小（字节）
     * @param relatedId 关联业务 ID（可选）
     */
    void confirmUpload(Long coupleId, Long userId, String fileType,
                       String ossKey, Long fileSize, Long relatedId);
}
