package com.klef.ms.sdp.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.klef.ms.sdp.client.UsageClient;
import com.klef.ms.sdp.dto.ContentRequest;
import com.klef.ms.sdp.dto.ContentResponse;
import com.klef.ms.sdp.dto.UsageRequest;
import com.klef.ms.sdp.entity.Content;
import com.klef.ms.sdp.exception.ResourceNotFoundException;
import com.klef.ms.sdp.repository.ContentRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ContentServiceImpl implements ContentService {

    private final ContentRepository repository;

    private final UsageClient usageClient;

    @Override
    public ContentResponse saveContent(
            ContentRequest request) {

        Content content = Content.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .author(request.getAuthor())
                .contentType(request.getContentType())
                .category(request.getCategory())
                .resourceUrl(request.getResourceUrl())
                .publishedDate(request.getPublishedDate())
                .available(request.getAvailable())
                .build();

        Content savedContent =
                repository.save(content);

        return mapToResponse(savedContent, true);
    }

    @Override
    public List<ContentResponse> getAllContents() {

        return repository.findAll()
                .stream()
                .map(content ->
                        mapToResponse(content, false))
                .collect(Collectors.toList());
    }

    @Override
    public ContentResponse getContentById(
            Long id) {

        Content content =
                repository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Content not found with id : "
                                        + id));

        /*
         * Normal content lookup does NOT expose
         * the actual resource URL.
         */
        return mapToResponse(content, false);
    }

    @Override
    public ContentResponse accessContent(
            Long id,
            Long userId) {

        Content content =
                repository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Content not found with id : "
                                        + id));

        /*
         * Content must be available.
         */
        if (!Boolean.TRUE.equals(
                content.getAvailable())) {

            throw new ResourceNotFoundException(
                    "Content is currently unavailable "
                    + "with id : " + id);
        }

        /*
         * User has already been authorized
         * by AccessService.
         *
         * Now record the reading activity.
         */
        UsageRequest usageRequest =
                UsageRequest.builder()
                        .userId(userId)
                        .contentId(content.getId())
                        .action("READ")
                        .progress(0)
                        .duration(0L)
                        .startTime(
                                LocalDateTime.now())
                        .endTime(null)
                        .build();

        /*
         * Record usage.
         *
         * Do NOT silently swallow the exception.
         * For PS029, this communication must actually work.
         */
        usageClient.recordUsage(
                usageRequest);

        /*
         * Only protected access receives
         * the actual resource URL.
         */
        return mapToResponse(content, true);
    }

    @Override
    public ContentResponse updateContent(
            Long id,
            ContentRequest request) {

        Content content =
                repository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Content not found with id : "
                                        + id));

        content.setTitle(
                request.getTitle());

        content.setDescription(
                request.getDescription());

        content.setAuthor(
                request.getAuthor());

        content.setContentType(
                request.getContentType());

        content.setCategory(
                request.getCategory());

        content.setResourceUrl(
                request.getResourceUrl());

        content.setPublishedDate(
                request.getPublishedDate());

        content.setAvailable(
                request.getAvailable());

        Content updatedContent =
                repository.save(content);

        return mapToResponse(
                updatedContent,
                true);
    }

    @Override
    public void deleteContent(
            Long id) {

        Content content =
                repository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Content not found with id : "
                                        + id));

        repository.delete(content);
    }

    /*
     * Converts Content entity into response.
     *
     * includeResourceUrl = false
     * → normal/catalog response
     *
     * includeResourceUrl = true
     * → authorized content response
     */
    private ContentResponse mapToResponse(
            Content content,
            boolean includeResourceUrl) {

        return ContentResponse.builder()
                .id(content.getId())
                .title(content.getTitle())
                .description(content.getDescription())
                .author(content.getAuthor())
                .contentType(content.getContentType())
                .category(content.getCategory())
                .resourceUrl(
                        includeResourceUrl
                                ? content.getResourceUrl()
                                : null)
                .publishedDate(
                        content.getPublishedDate())
                .available(
                        content.getAvailable())
                .build();
    }
}