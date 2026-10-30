package com.klef.ms.sdp.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UsageRequest {

    private Long userId;

    private Long contentId;

    private String action;

    private Integer progress;

    private Long duration;

    private LocalDateTime startTime;

    private LocalDateTime endTime;
}