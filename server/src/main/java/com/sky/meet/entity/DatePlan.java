package com.sky.meet.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 约会规划表 (date_plan)
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("date_plan")
public class DatePlan extends BaseEntity {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 所属情侣空间 */
    private Long coupleId;

    /** 约会标题 */
    private String title;

    /** 约会地点 */
    private String location;

    /** 计划约会时间 */
    private LocalDateTime planDate;

    /** 预算金额 */
    private BigDecimal budget;

    /** 状态: 0-待进行 1-已完成 2-已取消，默认待进行 */
    private Integer status = 0;

    /** 待办事项清单（JSON 数组字符串） */
    private String todoList;

    /** 备注 */
    private String notes;

    /** 创建者 */
    private Long createdBy;
}
