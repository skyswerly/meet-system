package com.sky.meet.dto.oss;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * OSS 上传确认请求
 */
@Data
public class UploadConfirmDTO {

    @NotBlank(message = "OSS Key 不能为空")
    private String ossKey;

    @NotBlank(message = "文件类型不能为空")
    private String fileType;

    @NotNull(message = "文件大小不能为空")
    private Long fileSize;

    /** 关联业务 ID（如日记ID/相册ID），可选 */
    private Long relatedId;
}
