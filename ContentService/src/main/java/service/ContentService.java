package service;


import java.util.List;

import dto.ContentRequest;
import dto.ContentResponse;


public interface ContentService {

	ContentResponse saveContent(ContentRequest request);

	List<ContentResponse> getAllContents();

	ContentResponse getContentById(Long id);

	ContentResponse accessContent(Long id, Long userId);

	ContentResponse updateContent(Long id, ContentRequest request);

	void deleteContent(Long id);

}