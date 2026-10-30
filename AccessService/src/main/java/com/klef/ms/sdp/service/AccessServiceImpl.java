package com.klef.ms.sdp.service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.klef.ms.sdp.client.ContentClient;
import com.klef.ms.sdp.dto.AccessRequest;
import com.klef.ms.sdp.dto.AccessResponse;
import com.klef.ms.sdp.dto.ContentResponse;
import com.klef.ms.sdp.entity.Access;
import com.klef.ms.sdp.entity.AccessStatus;
import com.klef.ms.sdp.exception.AccessDeniedException;
import com.klef.ms.sdp.exception.ResourceNotFoundException;
import com.klef.ms.sdp.repository.AccessRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AccessServiceImpl
        implements AccessService
{
    private final AccessRepository accessRepository;

    private final ContentClient contentClient;

    @Override
    public AccessResponse addAccess(
            AccessRequest request)
    {
        Access access = new Access();

        access.setUserId(
                request.getUserId());

        access.setContentId(
                request.getContentId());

        access.setSubscriptionType(
                request.getSubscriptionType());

        access.setStatus(
                request.getStatus());

        access.setStartDate(
                request.getStartDate());

        access.setEndDate(
                request.getEndDate());

        Access savedAccess =
                accessRepository.save(access);

        return mapToResponse(savedAccess);
    }

    @Override
    public List<AccessResponse> getAllAccess()
    {
        return accessRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public AccessResponse getAccessById(
            Long id)
    {
        Access access =
                accessRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Access not found with id: "
                                        + id));

        return mapToResponse(access);
    }

    @Override
    public List<AccessResponse> getAccessByUserId(
            Long userId)
    {
        return accessRepository
                .findByUserId(userId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<AccessResponse> getAccessByContentId(
            Long contentId)
    {
        return accessRepository
                .findByContentId(contentId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public AccessResponse checkAccess(
            Long userId,
            Long contentId)
    {
        Access access =
                accessRepository
                        .findByUserIdAndContentId(
                                userId,
                                contentId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Access not found for userId: "
                                        + userId
                                        + " and contentId: "
                                        + contentId));

        LocalDate today =
                LocalDate.now();

        /*
         * Only expire an ACTIVE access
         * when its END date has passed.
         */
        if (access.getStatus()
                == AccessStatus.ACTIVE
                && today.isAfter(
                        access.getEndDate()))
        {
            access.setStatus(
                    AccessStatus.EXPIRED);

            access =
                    accessRepository.save(
                            access);
        }

        return mapToResponse(access);
    }

    @Override
    public ContentResponse accessContent(
            Long userId,
            Long contentId)
    {
        Access access =
                accessRepository
                        .findByUserIdAndContentId(
                                userId,
                                contentId)
                        .orElseThrow(() ->
                                new AccessDeniedException(
                                        "User does not have access "
                                        + "to this content."));

        LocalDate today =
                LocalDate.now();

        /*
         * Access has not started yet.
         */
        if (today.isBefore(
                access.getStartDate()))
        {
            throw new AccessDeniedException(
                    "Access has not started yet.");
        }

        /*
         * Access has expired.
         */
        if (today.isAfter(
                access.getEndDate()))
        {
            if (access.getStatus()
                    == AccessStatus.ACTIVE)
            {
                access.setStatus(
                        AccessStatus.EXPIRED);

                accessRepository.save(access);
            }

            throw new AccessDeniedException(
                    "Access has expired.");
        }

        /*
         * Access must be ACTIVE.
         */
        if (access.getStatus()
                != AccessStatus.ACTIVE)
        {
            throw new AccessDeniedException(
                    "Access is not active.");
        }

        /*
         * User has valid access.
         * Now call ContentService.
         */
        return contentClient.getContentById(
                contentId,
                userId);
    }

    @Override
    public AccessResponse updateAccess(
            Long id,
            AccessRequest request)
    {
        Access access =
                accessRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Access not found with id: "
                                        + id));

        access.setUserId(
                request.getUserId());

        access.setContentId(
                request.getContentId());

        access.setSubscriptionType(
                request.getSubscriptionType());

        access.setStatus(
                request.getStatus());

        access.setStartDate(
                request.getStartDate());

        access.setEndDate(
                request.getEndDate());

        Access updatedAccess =
                accessRepository.save(access);

        return mapToResponse(updatedAccess);
    }

    @Override
    public void deleteAccess(
            Long id)
    {
        Access access =
                accessRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Access not found with id: "
                                        + id));

        accessRepository.delete(access);
    }

    private AccessResponse mapToResponse(
            Access access)
    {
        return new AccessResponse(
                access.getId(),
                access.getUserId(),
                access.getContentId(),
                access.getSubscriptionType(),
                access.getStatus(),
                access.getStartDate(),
                access.getEndDate());
    }
}