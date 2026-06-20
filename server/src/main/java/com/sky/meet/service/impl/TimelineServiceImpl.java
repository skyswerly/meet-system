package com.sky.meet.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sky.meet.entity.*;
import com.sky.meet.mapper.*;
import com.sky.meet.service.TimelineService;
import com.sky.meet.utils.OssUtil;
import com.sky.meet.vo.timeline.TimelineVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TimelineServiceImpl implements TimelineService {

    private final DiaryMapper diaryMapper;
    private final AlbumItemMapper albumItemMapper;
    private final AnniversaryMapper anniversaryMapper;
    private final WishMapper wishMapper;
    private final OssUtil ossUtil;

    @Override
    public TimelineVO getTimeline(Long coupleId) {
        List<TimelineVO.TimelineEvent> all = new ArrayList<>();

        // 1. 日记
        List<Diary> diaries = diaryMapper.selectList(
                new LambdaQueryWrapper<Diary>()
                        .eq(Diary::getCoupleId, coupleId)
                        .eq(Diary::getVisibility, 1)); // 仅公开日记
        for (Diary d : diaries) {
            all.add(TimelineVO.TimelineEvent.builder()
                    .type("diary").typeLabel("日记")
                    .date(d.getDiaryDate().toString())
                    .title(d.getTitle())
                    .description(truncate(d.getContent(), 100))
                    .targetId(d.getId()).build());
        }

        // 2. 相册素材
        List<AlbumItem> items = albumItemMapper.selectList(
                new LambdaQueryWrapper<AlbumItem>()
                        .eq(AlbumItem::getCoupleId, coupleId));
        for (AlbumItem item : items) {
            all.add(TimelineVO.TimelineEvent.builder()
                    .type("album").typeLabel("相册")
                    .date(item.getCreatedAt() != null
                            ? item.getCreatedAt().toLocalDate().toString() : "")
                    .title(item.getDescription() != null ? item.getDescription() : "照片")
                    .imageUrl(ossUtil.getAccessibleUrl(
                            item.getThumbnailUrl() != null ? item.getThumbnailUrl() : item.getOssUrl()))
                    .targetId(item.getAlbumId()).build());
        }

        // 3. 纪念日
        List<Anniversary> anniversaries = anniversaryMapper.selectList(
                new LambdaQueryWrapper<Anniversary>()
                        .eq(Anniversary::getCoupleId, coupleId));
        for (Anniversary a : anniversaries) {
            all.add(TimelineVO.TimelineEvent.builder()
                    .type("anniversary").typeLabel("纪念日")
                    .date(a.getDate().toString())
                    .title(a.getTitle())
                    .description(a.getNotes())
                    .targetId(a.getId()).build());
        }

        // 4. 已完成的愿望
        List<Wish> wishes = wishMapper.selectList(
                new LambdaQueryWrapper<Wish>()
                        .eq(Wish::getCoupleId, coupleId)
                        .eq(Wish::getStatus, 1));
        for (Wish w : wishes) {
            all.add(TimelineVO.TimelineEvent.builder()
                    .type("wish").typeLabel("愿望")
                    .date(w.getCompletedAt() != null
                            ? w.getCompletedAt().toLocalDate().toString() : "")
                    .title("✅ " + w.getTitle())
                    .description(w.getCompletedNote())
                    .imageUrl(firstImageUrl(w.getCompletedImageUrl()))
                    .targetId(w.getId()).build());
        }

        // 按日期降序排序
        all.sort(Comparator.comparing(TimelineVO.TimelineEvent::getDate).reversed());

        // 按年月分组
        DateTimeFormatter ymFmt = DateTimeFormatter.ofPattern("yyyy-MM");
        DateTimeFormatter labelFmt = DateTimeFormatter.ofPattern("yyyy年M月");

        Map<String, List<TimelineVO.TimelineEvent>> grouped = all.stream()
                .filter(e -> e.getDate() != null && e.getDate().length() >= 7)
                .collect(Collectors.groupingBy(
                        e -> e.getDate().substring(0, 7),
                        LinkedHashMap::new,
                        Collectors.toList()));

        List<TimelineVO.MonthGroup> months = grouped.entrySet().stream()
                .map(entry -> {
                    YearMonth ym = YearMonth.parse(entry.getKey());
                    // 月内事件按日期降序（晚在上，早在下）
                    List<TimelineVO.TimelineEvent> sorted = entry.getValue().stream()
                            .sorted(Comparator.comparing(TimelineVO.TimelineEvent::getDate).reversed())
                            .collect(Collectors.toList());
                    return TimelineVO.MonthGroup.builder()
                            .yearMonth(entry.getKey())
                            .label(ym.format(labelFmt))
                            .events(sorted)
                            .build();
                })
                .collect(Collectors.toList());

        return TimelineVO.builder().months(months).build();
    }

    /** 从换行分隔的多图字符串中取第一张，转为签名URL */
    private String firstImageUrl(String raw) {
        if (raw == null || raw.isBlank()) return null;
        int nl = raw.indexOf('\n');
        String first = nl > 0 ? raw.substring(0, nl) : raw;
        return ossUtil.getAccessibleUrl(first);
    }

    private String truncate(String text, int maxLen) {
        if (text == null) return null;
        // 去掉 HTML 标签
        String plain = text.replaceAll("<[^>]+>", "").replaceAll("\\s+", " ").trim();
        return plain.length() > maxLen ? plain.substring(0, maxLen) + "..." : plain;
    }
}
