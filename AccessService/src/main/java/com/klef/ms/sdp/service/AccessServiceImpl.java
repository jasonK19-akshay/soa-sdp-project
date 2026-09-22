package com.klef.ms.sdp.service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.klef.ms.sdp.dto.AccessRequest;
import com.klef.ms.sdp.dto.AccessResponse;
import com.klef.ms.sdp.entity.Access;
import com.klef.ms.sdp.entity.AccessStatus;
import com.klef.ms.sdp.exception.ResourceNotFoundException;
import com.klef.ms.sdp.repository.AccessRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AccessServiceImpl implements AccessService
{
    private final AccessRepository accessRepository;

    @Override
    public AccessResponse addAccess(AccessRequest request)
    {
        Access access = new Access();

        access.setUserId(request.getUserId());
        access.setContentId(request.getContentId());
        access.setSubscriptionType(request.getSubscriptionType());
        access.setStatus(request.getStatus());
        access.setStartDate(request.getStartDate());
        access.setEndDate(request.getEndDate());

        return mapToResponse(accessRepository.save(access));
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
    public AccessResponse getAccessById(Long id)
    {
        Access access = accessRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Access not found with id: " + id));

        return mapToResponse(access);
    }

    @Override
    public List<AccessResponse> getAccessByUserId(Long userId)
    {
        return accessRepository.findByUserId(userId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<AccessResponse> getAccessByContentId(Long contentId)
    {
        return accessRepository.findByContentId(contentId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public AccessResponse checkAccess(Long userId, Long contentId)
    {
        Access access = accessRepository.findByUserIdAndContentId(userId, contentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Access not found for userId: " + userId
                        + " and contentId: " + contentId));

        LocalDate today = LocalDate.now();

        if (access.getStatus() == AccessStatus.ACTIVE
                && (today.isBefore(access.getStartDate())
                || today.isAfter(access.getEndDate())))
        {
            access.setStatus(AccessStatus.EXPIRED);
            accessRepository.save(access);
        }

        return mapToResponse(access);
    }

    @Override
    public AccessResponse updateAccess(Long id, AccessRequest request)
    {
        Access access = accessRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Access not found with id: " + id));

        access.setUserId(request.getUserId());
        access.setContentId(request.getContentId());
        access.setSubscriptionType(request.getSubscriptionType());
        access.setStatus(request.getStatus());
        access.setStartDate(request.getStartDate());
        access.setEndDate(request.getEndDate());

        return mapToResponse(accessRepository.save(access));
    }

    @Override
    public void deleteAccess(Long id)
    {
        Access access = accessRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Access not found with id: " + id));

        accessRepository.delete(access);
    }

    private AccessResponse mapToResponse(Access access)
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