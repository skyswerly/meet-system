package com.sky.meet.utils;

import cn.hutool.core.util.IdUtil;
import com.aliyun.oss.HttpMethod;
import com.aliyun.oss.OSS;
import com.aliyun.oss.model.GeneratePresignedUrlRequest;
import com.aliyun.oss.model.PutObjectResult;
import com.sky.meet.enums.FileType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Date;

/**
 * 阿里云 OSS 工具类
 * <p>
 * 封装上传、签名 URL 生成、删除、路径构建等常用操作。
 */
@Component
@RequiredArgsConstructor
public class OssUtil {

    private final com.sky.meet.config.OssConfig ossConfig;
    private final OSS ossClient;

    /**
     * 上传文件到 OSS
     *
     * @param coupleId  情侣空间 ID
     * @param fileType  素材类型（决定存储路径）
     * @param file      上传文件
     * @return OSS 对象 Key
     */
    public String upload(Long coupleId, FileType fileType, MultipartFile file) throws IOException {
        String ossKey = buildOssKey(coupleId, fileType, getExtension(file.getOriginalFilename()));
        try (InputStream is = file.getInputStream()) {
            PutObjectResult result = ossClient.putObject(ossConfig.getBucketName(), ossKey, is);
        }
        return ossKey;
    }

    /**
     * 生成带签名的临时访问 URL（私有 Bucket 使用）
     *
     * @param ossKey          OSS 对象 Key
     * @param expirationSeconds 有效期（秒）
     * @return 签名 URL
     */
    public String generatePresignedUrl(String ossKey, long expirationSeconds) {
        Date expiration = new Date(System.currentTimeMillis() + expirationSeconds * 1000);
        GeneratePresignedUrlRequest request = new GeneratePresignedUrlRequest(
                ossConfig.getBucketName(), ossKey);
        request.setExpiration(expiration);
        URL url = ossClient.generatePresignedUrl(request);
        return url.toString();
    }

    /**
     * 生成公开访问 URL（公开 Bucket 使用，本项目使用私有 Bucket 请用 {@link #generatePresignedUrl}）
     */
    public String getPublicUrl(String ossKey) {
        return String.format("https://%s.%s/%s",
                ossConfig.getBucketName(), ossConfig.getEndpoint(), ossKey);
    }

    /**
     * 删除 OSS 文件
     *
     * @param ossKey OSS 对象 Key
     */
    public void delete(String ossKey) {
        ossClient.deleteObject(ossConfig.getBucketName(), ossKey);
    }

    /**
     * 生成带签名的上传 URL（前端直传 OSS 用）
     *
     * @param ossKey            OSS 对象 Key
     * @param expirationSeconds 有效期（秒）
     * @return 带 PUT 签名的上传 URL
     */
    public String generateUploadUrl(String ossKey, long expirationSeconds) {
        Date expiration = new Date(System.currentTimeMillis() + expirationSeconds * 1000);
        GeneratePresignedUrlRequest request = new GeneratePresignedUrlRequest(
                ossConfig.getBucketName(), ossKey);
        request.setExpiration(expiration);
        request.setMethod(HttpMethod.PUT);
        URL url = ossClient.generatePresignedUrl(request);
        return url.toString();
    }

    /**
     * 构建 OSS 对象 Key（供外部调用）
     *
     * @param coupleId  情侣空间 ID
     * @param fileType  素材类型
     * @param extension 文件扩展名
     * @return OSS 对象 Key
     */
    public String buildOssKey(Long coupleId, FileType fileType, String extension) {
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        String uuid = IdUtil.fastSimpleUUID();
        return String.format("%d/%s/%s/%s.%s",
                coupleId, fileType.name(), datePath, uuid, extension);
    }

    /**
     * 从文件名提取扩展名（不含点）
     */
    public String getExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "jpg";
        }
        return filename.substring(filename.lastIndexOf('.') + 1).toLowerCase();
    }

    /**
     * 获取 Bucket 名称
     */
    public String getBucketName() {
        return ossConfig.getBucketName();
    }

    /**
     * 将 OSS Key 转为可访问的签名 URL（私有 Bucket 用）。
     * <p>
     * 若传入值已是完整 HTTP URL 或为 null/空，则直接返回原值。
     * 签名有效期 24 小时。
     *
     * @param ossKeyOrUrl OSS 对象 Key 或完整 URL
     * @return 可访问的签名 URL
     */
    public String getAccessibleUrl(String ossKeyOrUrl) {
        if (ossKeyOrUrl == null || ossKeyOrUrl.isBlank()) {
            return ossKeyOrUrl;
        }
        // 已是完整 URL 则直接返回
        if (ossKeyOrUrl.startsWith("http://") || ossKeyOrUrl.startsWith("https://")) {
            return ossKeyOrUrl;
        }
        // OSS Key → 生成 24 小时签名 URL
        return generatePresignedUrl(ossKeyOrUrl, 86400);
    }

}
