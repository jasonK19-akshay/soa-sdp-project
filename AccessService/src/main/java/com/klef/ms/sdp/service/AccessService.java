package com.klef.ms.sdp.service;

import java.util.List;

import com.klef.ms.sdp.dto.AccessRequest;
import com.klef.ms.sdp.dto.AccessResponse;
import com.klef.ms.sdp.dto.ContentResponse;

public interface AccessService
{
    AccessResponse addAccess(
            AccessRequest request);

    List<AccessResponse> getAllAccess();

    AccessResponse getAccessById(
            Long id);

    List<AccessResponse> getAccessByUserId(
            Long userId);

    List<AccessResponse> getAccessByContentId(
            Long contentId);

    AccessResponse checkAccess(
            Long userId,
            Long contentId);

    ContentResponse accessContent(
            Long userId,
            Long contentId);

    AccessResponse updateAccess(
            Long id,
            AccessRequest request);

    void deleteAccess(
            Long id);
}