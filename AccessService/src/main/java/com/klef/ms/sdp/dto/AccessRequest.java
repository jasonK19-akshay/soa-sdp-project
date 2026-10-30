package com.klef.ms.sdp.dto;

import java.time.LocalDate;

import com.klef.ms.sdp.entity.AccessStatus;

import jakarta.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccessRequest
{
    @NotNull
    private Long userId;

    @NotNull
    private Long contentId;

    @NotNull
    private String subscriptionType;

    @NotNull
    private AccessStatus status;

    @NotNull
    private LocalDate startDate;

    @NotNull
    private LocalDate endDate;
}