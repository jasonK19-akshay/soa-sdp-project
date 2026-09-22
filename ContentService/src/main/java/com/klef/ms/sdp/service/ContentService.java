package com.klef.ms.sdp.service;


import java.util.List;

import com.klef.ms.sdp.dto.ContentRequest;
import com.klef.ms.sdp.dto.ContentResponse;


public interface ContentService {

	ContentResponse saveContent(ContentRequest request);

	List<ContentResponse> getAllContents();

	ContentResponse getContentById(Long id);

	ContentResponse accessContent(Long id, Long userId);

	ContentResponse updateContent(Long id, ContentRequest request);

	void deleteContent(Long id);

}