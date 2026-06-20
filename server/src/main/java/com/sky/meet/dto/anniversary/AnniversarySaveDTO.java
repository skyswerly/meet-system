package com.sky.meet.dto.anniversary;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

/**
 * 纪念日新增/编辑请求
 */
@Data
public class AnniversarySaveDTO {

    private Long id;

    @NotBlank(message = "纪念日名称不能为空")
    private String title;

    @NotNull(message = "纪念日日期不能为空")
    private LocalDate date;

    /** 类型: LOVE_DATE / BIRTHDAY / FESTIVAL / MEET_DATE / CUSTOM */
    @NotBlank(message = "纪念日类型不能为空")
    private String type;

    /** 是否每年重复提醒: 0-否 1-是 */
    private Integer repeatYearly;

    /** 提前 N 天提醒 */
    private Integer remindBeforeDays;

    /** 是否开启提醒: 0-否 1-是 */
    private Integer remindEnabled;

    /** 备注 */
    private String notes;
}
