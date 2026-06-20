package com.sky.meet.dto.wish;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 愿望新增/编辑请求
 */
@Data
public class WishSaveDTO {

    private Long id;

    @NotBlank(message = "愿望标题不能为空")
    private String title;

    private String description;
}
