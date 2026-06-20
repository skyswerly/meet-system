package com.sky.meet.vo.timeline;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TimelineVO {
    private List<MonthGroup> months;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MonthGroup {
        private String yearMonth;       // 2026-06
        private String label;           // 2026年6月
        private List<TimelineEvent> events;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TimelineEvent {
        private String type;            // diary / album / anniversary / wish
        private String typeLabel;       // 日记 / 相册 / 纪念日 / 愿望
        private String date;            // 日期字符串
        private String title;
        private String description;
        private String imageUrl;
        private Long targetId;          // 跳转目标 ID
    }
}
