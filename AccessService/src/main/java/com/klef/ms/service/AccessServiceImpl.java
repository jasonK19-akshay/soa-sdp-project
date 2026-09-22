package com.klef.ms.service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.klef.ms.dto.AccessRequest;
import com.klef.ms.dto.AccessResponse;
import com.klef.ms.entity.Access;
import com.klef.ms.entity.AccessStatus;
import com.klef.ms.exception.ResourceNotFoundException;
import com.klef.ms.repository.AccessRepository;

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

        Access savedAccess = accessRepository.save(access);

        return convertToResponse(savedAccess);
    }

    @Override
    public List<AccessResponse> getAllAccess()
    {
        return accessRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public AccessResponse getAccessById(Long id)
    {
        Access access = accessRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Access record not found with ID: " + id));

        return convertToResponse(access);
    }

    @Override
    public List<AccessResponse> getAccessByUserId(Long userId)
    {
        return accessRepository.findByUserId(userId)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<AccessResponse> getAccessByContentId(Long contentId)
    {
        return accessRepository.findByContentId(contentId)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public AccessResponse checkAccess(Long userId, Long contentId)
    {
        Access access = accessRepository.findByUserIdAndContentId(userId, contentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "No access found for user ID: " + userId
                                + " and content ID: " + contentId));

        LocalDate today = LocalDate.now();

        if (access.getStatus() == AccessStatus.ACTIVE
                && !today.isBefore(access.getStartDate())
                && !today.isAfter(access.getEndDate()))
        {
            return convertToResponse(access);
        }

        if (access.getEndDate() != null
                && today.isAfter(access.getEndDate())
                && access.getStatus() == AccessStatus.ACTIVE)
        {
            access.setStatus(AccessStatus.EXPIRED);
            accessRepository.save(access);
        }

        return convertToResponse(access);
    }

    @Override
    public AccessResponse updateAccess(Long id, AccessRequest request)
    {
        Access access = accessRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Access record not found with ID: " + id));

        access.setUserId(request.getUserId());
        access.setContentId(request.getContentId());
        access.setSubscriptionType(request.getSubscriptionType());
        access.setStatus(request.getStatus());
        access.setStartDate(request.getStartDate());
        access.setEndDate(request.getEndDate());

        Access updatedAccess = accessRepository.save(access);

        return convertToResponse(updatedAccess);
    }

    @Override
    public void deleteAccess(Long id)
    {
        Access access = accessRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Access record not found with ID: " + id));

        accessRepository.delete(access);
    }

    private AccessResponse convertToResponse(Access access)
    {
        AccessResponse response = new AccessResponse();

        response.setId(access.getId());
        response.setUserId(access.getUserId());
        response.setContentId(access.getContentId());
        response.setSubscriptionType(access.getSubscriptionType());
        response.setStatus(access.getStatus());
        response.setStartDate(access.getStartDate());
        response.setEndDate(access.getEndDate());

        return response;
    }
}