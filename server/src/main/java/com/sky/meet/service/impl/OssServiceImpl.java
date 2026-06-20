package com.sky.meet.service.impl;

import com.sky.meet.entity.OssFileRecord;
import com.sky.meet.enums.FileType;
import com.sky.meet.exception.BusinessException;
import com.sky.meet.mapper.OssFileRecordMapper;
import com.sky.meet.service.OssService;
import com.sky.meet.utils.OssUtil;
import com.sky.meet.vo.oss.UploadCredentialVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;

/**
 * OSS 文件上传服务实现
 */
@Service
@RequiredArgsConstructor
public class OssServiceImpl implements OssService {

    /** 上传凭证有效期（秒） */
    private static final long UPLOAD_EXPIRE_SECONDS = 900; // 15 分钟

    private final OssUtil ossUtil;
    private final OssFileRecordMapper ossFileRecordMapper;

    @Override
    public UploadCredentialVO generateUploadCredential(Long coupleId, String fileType, String fileName) {
        // 校验文件类型
        FileType type = parseFileType(fileType);

        // 构建 OSS Key + 生成签名上传 URL
        String extension = ossUtil.getExtension(fileName);
        String ossKey = ossUtil.buildOssKey(coupleId, type, extension);
        String uploadUrl = ossUtil.generateUploadUrl(ossKey, UPLOAD_EXPIRE_SECONDS);

        long expireAt = System.currentTimeMillis() / 1000 + UPLOAD_EXPIRE_SECONDS;
        return UploadCredentialVO.builder()
                .ossKey(ossKey)
                .uploadUrl(uploadUrl)
                .expireAt(expireAt)
                .build();
    }

    @Override
    @Transactional
    public void confirmUpload(Long coupleId, Long userId, String fileType,
                               String ossKey, Long fileSize, Long relatedId) {
        // 防重复提交：检查同一 OSS Key 是否已记录
        Long exists = ossFileRecordMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<OssFileRecord>()
                        .eq(OssFileRecord::getOssKey, ossKey));
        if (exists > 0) {
            throw BusinessException.conflict("该文件已确认，请勿重复提交");
        }

        OssFileRecord record = new OssFileRecord();
        record.setOssKey(ossKey);
        record.setOssUrl(ossUtil.getPublicUrl(ossKey));
        record.setCoupleId(coupleId);
        record.setFileType(fileType);
        record.setFileSize(fileSize);
        record.setRelatedId(relatedId);
        record.setUploadedBy(userId);
        record.setIsOrphan(0);
        record.setCreatedAt(LocalDateTime.now());
        ossFileRecordMapper.insert(record);
    }

    /**
     * 将字符串转为 FileType 枚举，非法值抛出业务异常
     */
    private FileType parseFileType(String fileType) {
        try {
            return FileType.valueOf(fileType.toUpperCase());
        } catch (IllegalArgumentException e) {
            String validTypes = Arrays.toString(FileType.values());
            throw new BusinessException("无效的文件类型: " + fileType + "，允许: " + validTypes);
        }
    }
}
