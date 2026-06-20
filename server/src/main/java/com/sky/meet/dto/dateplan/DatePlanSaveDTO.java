package com.sky.meet.dto.dateplan;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 约会新增/编辑请求
 */
@Data
public class DatePlanSaveDTO {

    private Long id;

    @NotBlank(message = "约会标题不能为空")
    private String title;

    private String location;

    private LocalDateTime planDate;

    private BigDecimal budget;

    /** 待办事项清单 */
    private List<String> todoList;

    private String notes;
}
