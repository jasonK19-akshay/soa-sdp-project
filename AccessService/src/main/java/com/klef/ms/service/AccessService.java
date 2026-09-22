package com.klef.ms.service;

import java.util.List;

import com.klef.ms.dto.AccessRequest;
import com.klef.ms.dto.AccessResponse;

public interface AccessService
{
    AccessResponse addAccess(AccessRequest request);

    List<AccessResponse> getAllAccess();

    AccessResponse getAccessById(Long id);

    List<AccessResponse> getAccessByUserId(Long userId);

    List<AccessResponse> getAccessByContentId(Long contentId);

    AccessResponse checkAccess(Long userId, Long contentId);

    AccessResponse updateAccess(Long id, AccessRequest request);

    void deleteAccess(Long id);
}