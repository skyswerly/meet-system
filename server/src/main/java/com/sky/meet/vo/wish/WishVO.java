package com.sky.meet.vo.wish;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WishVO {
    private Long id;
    private String title;
    private String description;
    private Integer status;
    private String statusDesc;
    private LocalDateTime completedAt;
    private String completedImageUrl;
    private List<String> completedImageUrls;
    private String completedNote;
    private Long createdBy;
    private LocalDateTime createdAt;
}
