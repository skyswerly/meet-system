package com.sky.meet.vo.dateplan;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DatePlanVO {
    private Long id;
    private String title;
    private String location;
    private LocalDateTime planDate;
    private BigDecimal budget;
    private Integer status;
    private String statusDesc;
    private List<String> todoList;
    private String notes;
    private Long createdBy;
    private LocalDateTime createdAt;
}
