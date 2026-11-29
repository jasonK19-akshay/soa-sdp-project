package com.klef.ms.sdp.dto;

import java.time.LocalDate;

import com.klef.ms.sdp.entity.AccessStatus;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccessRequest
{
    @NotNull(message = "User ID is required")
    @Positive(message = "User ID must be positive")
    private Long userId;

    @NotNull(message = "Content ID is required")
    @Positive(message = "Content ID must be positive")
    private Long contentId;

    @NotBlank(message = "Subscription type is required")
    private String subscriptionType;

    @NotNull(message = "Access status is required")
    private AccessStatus status;

    @NotNull(message = "Start date is required")
    private LocalDate startDate;

    @NotNull(message = "End date is required")
    private LocalDate endDate;

    @JsonIgnore
    @AssertTrue(message = "End date must not be before start date")
    public boolean isValidDateRange()
    {
        if (startDate == null || endDate == null)
        {
            return true;
        }

        return !endDate.isBefore(startDate);
    }
}