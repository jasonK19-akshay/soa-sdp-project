package com.klef.ms.test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.klef.ms.sdp.client.UsageClient;
import com.klef.ms.sdp.dto.ContentRequest;
import com.klef.ms.sdp.dto.ContentResponse;
import com.klef.ms.sdp.dto.UsageRequest;
import com.klef.ms.sdp.entity.Content;
import com.klef.ms.sdp.exception.ResourceNotFoundException;
import com.klef.ms.sdp.repository.ContentRepository;
import com.klef.ms.sdp.service.ContentServiceImpl;

@ExtendWith(MockitoExtension.class)
class ContentServiceUnitTest {

    @Mock
    private ContentRepository repository;

    @Mock
    private UsageClient usageClient;

    @InjectMocks
    private ContentServiceImpl service;

    private Content content;

    private ContentRequest request;

    @BeforeEach
    void setUp() {

        content =
                Content.builder()
                        .id(1L)
                        .title("Spring Boot")
                        .description(
                                "Spring Boot Learning Material")
                        .author("Admin")
                        .contentType("PDF")
                        .category("Programming")
                        .resourceUrl(
                                "https://example.com/spring.pdf")
                        .publishedDate(
                                LocalDate.now())
                        .available(true)
                        .build();

        request =
                new ContentRequest();

        request.setTitle(
                "Spring Boot");

        request.setDescription(
                "Spring Boot Learning Material");

        request.setAuthor(
                "Admin");

        request.setContentType(
                "PDF");

        request.setCategory(
                "Programming");

        request.setResourceUrl(
                "https://example.com/spring.pdf");

        request.setPublishedDate(
                LocalDate.now());

        request.setAvailable(true);
    }

    // =========================================================
    // TEST CASE 1
    // ADD CONTENT
    // =========================================================

    @Test
    void testSaveContent() {

        when(repository.save(
                any(Content.class)))
                .thenReturn(content);

        ContentResponse response =
                service.saveContent(request);

        assertNotNull(response);

        assertEquals(
                "Spring Boot",
                response.getTitle());

        assertEquals(
                "Programming",
                response.getCategory());

        assertEquals(
                "https://example.com/spring.pdf",
                response.getResourceUrl());

        verify(repository)
                .save(any(Content.class));

        System.out.println(
                "TC-1 PASSED : CONTENT ADDED");
    }

    // =========================================================
    // TEST CASE 2
    // DISPLAY ALL CONTENT
    // =========================================================

    @Test
    void testGetAllContents() {

        when(repository.findAll())
                .thenReturn(
                        List.of(content));

        List<ContentResponse> contents =
                service.getAllContents();

        assertNotNull(contents);

        assertEquals(
                1,
                contents.size());

        assertEquals(
                "Spring Boot",
                contents.get(0).getTitle());

        /*
         * Normal catalog listing must
         * NOT expose resource URL.
         */
        assertNull(
                contents.get(0)
                        .getResourceUrl());

        System.out.println(
                "TC-2 PASSED : DISPLAY ALL CONTENT");
    }

    // =========================================================
    // TEST CASE 3
    // NORMAL CONTENT LOOKUP HIDES RESOURCE URL
    // =========================================================

    @Test
    void testGetContentByIdHidesResourceURL() {

        when(repository.findById(1L))
                .thenReturn(
                        Optional.of(content));

        ContentResponse response =
                service.getContentById(1L);

        assertNotNull(response);

        assertEquals(
                1L,
                response.getId());

        assertEquals(
                "Spring Boot",
                response.getTitle());

        assertNull(
                response.getResourceUrl());

        System.out.println(
                "TC-3 PASSED : RESOURCE URL PROTECTED");
    }

    // =========================================================
    // TEST CASE 4
    // AUTHORIZED CONTENT ACCESS
    // CONTENT → USAGE SERVICE
    // =========================================================

    @Test
    void testAccessContentRecordsUsage() {

        when(repository.findById(1L))
                .thenReturn(
                        Optional.of(content));

        ContentResponse response =
                service.accessContent(
                        1L,
                        10L);

        assertNotNull(response);

        /*
         * Authorized user gets actual URL.
         */
        assertEquals(
                "https://example.com/spring.pdf",
                response.getResourceUrl());

        /*
         * Verify ContentService contacted
         * UsageService.
         */
        verify(usageClient)
                .recordUsage(
                        any(UsageRequest.class));

        System.out.println(
                "TC-4 PASSED : CONTENT → USAGE SERVICE CALL");
    }

    // =========================================================
    // TEST CASE 5
    // UNAVAILABLE CONTENT
    // =========================================================

    @Test
    void testUnavailableContent() {

        content.setAvailable(false);

        when(repository.findById(1L))
                .thenReturn(
                        Optional.of(content));

        assertThrows(
                ResourceNotFoundException.class,
                () ->
                        service.accessContent(
                                1L,
                                10L));

        verify(
                usageClient,
                never())
                .recordUsage(
                        any(UsageRequest.class));

        System.out.println(
                "TC-5 PASSED : UNAVAILABLE CONTENT REJECTED");
    }

    // =========================================================
    // TEST CASE 6
    // CONTENT NOT FOUND
    // =========================================================

    @Test
    void testContentNotFound() {

        when(repository.findById(999L))
                .thenReturn(
                        Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () ->
                        service.getContentById(
                                999L));

        System.out.println(
                "TC-6 PASSED : INVALID CONTENT ID");
    }

    // =========================================================
    // TEST CASE 7
    // DELETE CONTENT
    // =========================================================

    @Test
    void testDeleteContent() {

        when(repository.findById(1L))
                .thenReturn(
                        Optional.of(content));

        service.deleteContent(1L);

        verify(repository)
                .delete(content);

        System.out.println(
                "TC-7 PASSED : CONTENT DELETED");
    }
}