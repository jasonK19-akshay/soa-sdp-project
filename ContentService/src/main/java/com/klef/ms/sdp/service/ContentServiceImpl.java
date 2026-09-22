package com.klef.ms.sdp.service;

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
	public ContentResponse saveContent(ContentRequest request) {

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

		Content savedContent = repository.save(content);

		return mapToResponse(savedContent);
	}

	@Override
	public List<ContentResponse> getAllContents() {

		return repository.findAll()
				.stream()
				.map(this::mapToResponse)
				.collect(Collectors.toList());
	}

	@Override
	public ContentResponse getContentById(Long id) {

		Content content = repository.findById(id)
				.orElseThrow(() ->
						new ResourceNotFoundException(
								"Content not found with id : " + id));

		return mapToResponse(content);
	}

	@Override
	public ContentResponse accessContent(Long id, Long userId) {

		Content content = repository.findById(id)
				.orElseThrow(() ->
						new ResourceNotFoundException(
								"Content not found with id : " + id));

		if (!Boolean.TRUE.equals(content.getAvailable())) {
			throw new ResourceNotFoundException(
					"Content is currently unavailable with id : " + id);
		}

		try {

			UsageRequest usageRequest = UsageRequest.builder()
					.userId(userId)
					.contentId(content.getId())
					.action("READ")
					.progress(0)
					.durationMinutes(0L)
					.build();

			usageClient.recordUsage(usageRequest);

		} catch (Exception ex) {

			System.out.println(
					"Usage Service is currently unavailable. "
					+ "Content access will continue.");
		}

		return mapToResponse(content);
	}

	@Override
	public ContentResponse updateContent(
			Long id,
			ContentRequest request) {

		Content content = repository.findById(id)
				.orElseThrow(() ->
						new ResourceNotFoundException(
								"Content not found with id : " + id));

		content.setTitle(request.getTitle());
		content.setDescription(request.getDescription());
		content.setAuthor(request.getAuthor());
		content.setContentType(request.getContentType());
		content.setCategory(request.getCategory());
		content.setResourceUrl(request.getResourceUrl());
		content.setPublishedDate(request.getPublishedDate());
		content.setAvailable(request.getAvailable());

		Content updatedContent = repository.save(content);

		return mapToResponse(updatedContent);
	}

	@Override
	public void deleteContent(Long id) {

		Content content = repository.findById(id)
				.orElseThrow(() ->
						new ResourceNotFoundException(
								"Content not found with id : " + id));

		repository.delete(content);
	}

	private ContentResponse mapToResponse(Content content) {

		return ContentResponse.builder()
				.id(content.getId())
				.title(content.getTitle())
				.description(content.getDescription())
				.author(content.getAuthor())
				.contentType(content.getContentType())
				.category(content.getCategory())
				.resourceUrl(content.getResourceUrl())
				.publishedDate(content.getPublishedDate())
				.available(content.getAvailable())
				.build();
	}
}