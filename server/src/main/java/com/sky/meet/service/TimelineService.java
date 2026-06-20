package com.sky.meet.service;

import com.sky.meet.vo.timeline.TimelineVO;

public interface TimelineService {
    TimelineVO getTimeline(Long coupleId);
}
