package com.sky.meet.vo.anniversary;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * 纪念日 VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnniversaryVO {

    private Long id;
    private String title;
    private LocalDate date;
    private String type;
    private String typeDesc;
    private Integer repeatYearly;
    private Integer remindBeforeDays;
    private Integer remindEnabled;
    private String notes;
    private Long createdBy;

    /** 距离今天还有多少天（负数表示已过） */
    private Long daysUntil;

    /** 今年该纪念日的实际日期 */
    private LocalDate thisYearDate;
}
