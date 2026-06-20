package com.sky.meet.dto.couple;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

/**
 * 创建情侣空间请求
 */
@Data
public class CreateSpaceDTO {

    @NotBlank(message = "空间名称不能为空")
    private String name;

    @NotNull(message = "恋爱起始日不能为空")
    private LocalDate loveDate;

    private String slogan;

    @NotNull(message = "请选择您的角色")
    private Integer roleInCouple;
}
