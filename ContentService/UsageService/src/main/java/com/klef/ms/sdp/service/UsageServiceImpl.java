package com.klef.ms.sdp.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.klef.ms.sdp.dto.UsageRequest;
import com.klef.ms.sdp.dto.UsageResponse;
import com.klef.ms.sdp.entity.Usage;
import com.klef.ms.sdp.exception.ResourceNotFoundException;
import com.klef.ms.sdp.repository.UsageRepository;

@Service
@Transactional
public class UsageServiceImpl implements UsageService {

    @Autowired
    private UsageRepository repository;

    @Override
    public UsageResponse createUsage(UsageRequest request) {

        Usage usage = Usage.builder()
                .userId(request.getUserId())
                .contentId(request.getContentId())
                .action(request.getAction())
                .progress(request.getProgress())
                .duration(request.getDuration())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .build();

        Usage savedUsage = repository.save(usage);

        return mapToResponse(savedUsage);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UsageResponse> getAllUsage() {

        return repository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public UsageResponse getUsageById(Long id) {

        Usage usage = repository.findById(id)
                .orElseThrow(
                        () -> new ResourceNotFoundException(
                                "Usage record not found with id : " + id
                        )
                );

        return mapToResponse(usage);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UsageResponse> getUsageByUserId(Long userId) {

        return repository
                .findByUserIdOrderByStartTimeDesc(userId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<UsageResponse> getUsageByContentId(Long contentId) {

        return repository
                .findByContentIdOrderByStartTimeDesc(contentId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<UsageResponse> getUsageByUserAndContent(
            Long userId,
            Long contentId) {

        return repository
                .findByUserIdAndContentIdOrderByStartTimeDesc(
                        userId,
                        contentId
                )
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public UsageResponse updateUsage(
            Long id,
            UsageRequest request) {

        Usage usage = repository.findById(id)
                .orElseThrow(
                        () -> new ResourceNotFoundException(
                                "Usage record not found with id : " + id
                        )
                );

        usage.setUserId(request.getUserId());
        usage.setContentId(request.getContentId());
        usage.setAction(request.getAction());
        usage.setProgress(request.getProgress());
        usage.setDuration(request.getDuration());
        usage.setStartTime(request.getStartTime());
        usage.setEndTime(request.getEndTime());

        Usage updatedUsage = repository.save(usage);

        return mapToResponse(updatedUsage);
    }

    @Override
    public void deleteUsage(Long id) {

        Usage usage = repository.findById(id)
                .orElseThrow(
                        () -> new ResourceNotFoundException(
                                "Usage record not found with id : " + id
                        )
                );

        repository.delete(usage);
    }

    private UsageResponse mapToResponse(Usage usage) {

        return UsageResponse.builder()
                .id(usage.getId())
                .userId(usage.getUserId())
                .contentId(usage.getContentId())
                .action(usage.getAction())
                .progress(usage.getProgress())
                .duration(usage.getDuration())
                .startTime(usage.getStartTime())
                .endTime(usage.getEndTime())
                .createdAt(usage.getCreatedAt())
                .build();
    }

}