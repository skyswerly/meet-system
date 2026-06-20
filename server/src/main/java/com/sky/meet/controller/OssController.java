package com.sky.meet.controller;

import com.sky.meet.annotation.RequireBinding;
import com.sky.meet.dto.oss.UploadConfirmDTO;
import com.sky.meet.enums.FileType;
import com.sky.meet.exception.BusinessException;
import com.sky.meet.security.SecurityContextHolder;
import com.sky.meet.service.OssService;
import com.sky.meet.utils.OssUtil;
import com.sky.meet.vo.Result;
import com.sky.meet.vo.oss.UploadCredentialVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

/**
 * OSS 上传控制器
 */
@RestController
@RequestMapping("/api/v1/oss")
@RequiredArgsConstructor
public class OssController {

    private final OssService ossService;
    private final OssUtil ossUtil;

    /**
     * 后端中转上传（避免浏览器跨域问题）
     * 前端用 FormData 提交文件，后端转存 OSS
     */
    @PostMapping("/upload")
    @RequireBinding
    public Result<Map<String, String>> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam("fileType") String fileType) {
        Long coupleId = SecurityContextHolder.getCoupleId();
        Long userId = SecurityContextHolder.getUserId();
        try {
            FileType type = parseFileType(fileType);
            String ossKey = ossUtil.upload(coupleId, type, file);
            // 记录文件追踪
            ossService.confirmUpload(coupleId, userId, fileType, ossKey, file.getSize(), null);
            String url = ossUtil.getAccessibleUrl(ossKey);
            return Result.ok(Map.of("ossKey", ossKey, "url", url));
        } catch (IOException e) {
            throw new BusinessException("文件上传失败: " + e.getMessage());
        }
    }

    private FileType parseFileType(String fileType) {
        try { return FileType.valueOf(fileType.toUpperCase()); }
        catch (IllegalArgumentException e) {
            throw new BusinessException("无效文件类型: " + fileType);
        }
    }

    /**
     * 获取 OSS 上传凭证（Presigned PUT URL，前端直传 OSS 用）
     */
    @PostMapping("/upload-credential")
    @RequireBinding
    public Result<UploadCredentialVO> getUploadCredential(@RequestBody Map<String, String> body) {
        Long coupleId = SecurityContextHolder.getCoupleId();
        String fileType = body.get("fileType");
        String fileName = body.get("fileName");
        return Result.ok(ossService.generateUploadCredential(coupleId, fileType, fileName));
    }

    /**
     * 前端直传成功后回调确认，记录 oss_file_record
     */
    @PostMapping("/confirm")
    @RequireBinding
    public Result<Void> confirmUpload(@Valid @RequestBody UploadConfirmDTO dto) {
        Long coupleId = SecurityContextHolder.getCoupleId();
        Long userId = SecurityContextHolder.getUserId();
        ossService.confirmUpload(coupleId, userId, dto.getFileType(),
                dto.getOssKey(), dto.getFileSize(), dto.getRelatedId());
        return Result.ok();
    }
}
