package com.sky.meet.dto.album;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 相册新增/编辑请求
 */
@Data
public class AlbumSaveDTO {

    private Long id;

    @NotBlank(message = "相册名称不能为空")
    private String name;

    private String coverUrl;

    private String description;

    private Integer sortOrder;
}
