package com.sky.meet.controller;

import com.sky.meet.annotation.RequireBinding;
import com.sky.meet.security.SecurityContextHolder;
import com.sky.meet.service.TimelineService;
import com.sky.meet.vo.Result;
import com.sky.meet.vo.timeline.TimelineVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/timeline")
@RequiredArgsConstructor
@RequireBinding
public class TimelineController {

    private final TimelineService timelineService;

    @GetMapping
    public Result<TimelineVO> getTimeline() {
        Long coupleId = SecurityContextHolder.getCoupleId();
        return Result.ok(timelineService.getTimeline(coupleId));
    }
}
