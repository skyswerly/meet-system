package com.sky.meet.dto.diary;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

/**
 * 日记新增/编辑请求
 */
@Data
public class DiarySaveDTO {

    private Long id;

    @NotBlank(message = "标题不能为空")
    private String title;

    private String content;

    /** 可见性: 0-私密 1-公开 */
    @NotNull(message = "可见性不能为空")
    private Integer visibility;

    private String mood;

    private LocalDate diaryDate;

    /** 配图 OSS Key 列表 */
    private List<String> imageKeys;
}
