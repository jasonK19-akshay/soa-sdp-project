package com.klef.ms.sdp.service;

import java.util.List;

import com.klef.ms.sdp.dto.UsageRequest;
import com.klef.ms.sdp.dto.UsageResponse;

public interface UsageService {

    UsageResponse createUsage(UsageRequest request);

    List<UsageResponse> getAllUsage();

    UsageResponse getUsageById(Long id);

    List<UsageResponse> getUsageByUserId(Long userId);

    List<UsageResponse> getUsageByContentId(Long contentId);

    List<UsageResponse> getUsageByUserAndContent(
            Long userId,
            Long contentId
    );

    UsageResponse updateUsage(
            Long id,
            UsageRequest request
    );

    void deleteUsage(Long id);

}