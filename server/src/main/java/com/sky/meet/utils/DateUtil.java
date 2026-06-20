package com.sky.meet.utils;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * 日期工具类
 */
public final class DateUtil {

    private DateUtil() {
    }

    /**
     * 计算两个日期之间的天数差
     *
     * @param start 开始日期（包含）
     * @param end   结束日期（包含）
     * @return 天数
     */
    public static long daysBetween(LocalDate start, LocalDate end) {
        return ChronoUnit.DAYS.between(start, end);
    }

    /**
     * 计算从指定日期到今天的天数（常用于恋爱天数）
     *
     * @param startDate 起始日期
     * @return 已过天数（含起始日）
     */
    public static long daysFrom(LocalDate startDate) {
        return daysBetween(startDate, LocalDate.now()) + 1;
    }

    /**
     * 计算距离下一个纪念日还有多少天
     * <p>
     * 将纪念日的月-日映射到今年或明年，返回距今天数。
     *
     * @param anniversaryDate 纪念日日期（只用 MM-DD 部分）
     * @return 距今天数（负数表示已过，需推到明年）
     */
    public static long daysUntilNextAnniversary(LocalDate anniversaryDate) {
        LocalDate today = LocalDate.now();
        LocalDate next = LocalDate.of(today.getYear(), anniversaryDate.getMonth(), anniversaryDate.getDayOfMonth());
        if (!next.isAfter(today)) {
            // 今年的已过，推到明年
            next = next.plusYears(1);
        }
        return daysBetween(today, next);
    }
}
