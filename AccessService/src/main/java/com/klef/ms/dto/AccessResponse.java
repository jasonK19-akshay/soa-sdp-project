package com.klef.ms.dto;

import java.time.LocalDate;

import com.klef.ms.entity.AccessStatus;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccessResponse
{
    private Long id;
    private Long userId;
    private Long contentId;
    private String subscriptionType;
    private AccessStatus status;
    private LocalDate startDate;
    private LocalDate endDate;
}