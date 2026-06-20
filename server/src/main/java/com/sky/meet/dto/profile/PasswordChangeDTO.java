package com.sky.meet.dto.profile;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.ToString;

/**
 * 修改密码请求
 */
@Data
public class PasswordChangeDTO {

    @NotBlank(message = "原密码不能为空")
    @ToString.Exclude
    private String oldPassword;

    @NotBlank(message = "新密码不能为空")
    @Size(min = 6, max = 100, message = "密码长度 6-100 位")
    @ToString.Exclude
    private String newPassword;
}
