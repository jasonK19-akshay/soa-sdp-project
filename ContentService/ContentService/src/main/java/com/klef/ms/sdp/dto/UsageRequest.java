package com.klef.ms.sdp.dto;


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
	private Long durationMinutes;

}