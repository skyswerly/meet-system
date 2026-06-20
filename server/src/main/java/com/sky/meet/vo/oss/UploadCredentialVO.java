package com.sky.meet.vo.oss;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * OSS 上传凭证 VO（返回给前端用于直传）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UploadCredentialVO {

    /** OSS 对象 Key（上传成功后回调确认时使用） */
    private String ossKey;

    /** 带签名的上传 URL（前端 PUT 到此地址） */
    private String uploadUrl;

    /** 凭证过期时间戳（秒） */
    private long expireAt;
}
