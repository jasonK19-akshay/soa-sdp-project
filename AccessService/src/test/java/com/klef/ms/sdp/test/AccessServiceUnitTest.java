package com.klef.ms.sdp.test;

import static org.junit.jupiter.api.Assertions.*;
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

import com.klef.ms.sdp.client.ContentClient;
import com.klef.ms.sdp.dto.AccessRequest;
import com.klef.ms.sdp.dto.AccessResponse;
import com.klef.ms.sdp.dto.ContentResponse;
import com.klef.ms.sdp.entity.Access;
import com.klef.ms.sdp.entity.AccessStatus;
import com.klef.ms.sdp.exception.AccessDeniedException;
import com.klef.ms.sdp.exception.ResourceNotFoundException;
import com.klef.ms.sdp.repository.AccessRepository;
import com.klef.ms.sdp.service.AccessServiceImpl;

@ExtendWith(MockitoExtension.class)
class AccessServiceUnitTest {

    @Mock
    private AccessRepository repository;

    @Mock
    private ContentClient contentClient;

    @InjectMocks
    private AccessServiceImpl service;

    private Access access;

    private AccessRequest request;

    @BeforeEach
    void setUp() {

        access =
                Access.builder()
                        .id(1L)
                        .userId(10L)
                        .contentId(100L)
                        .subscriptionType(
                                "PREMIUM")
                        .status(
                                AccessStatus.ACTIVE)
                        .startDate(
                                LocalDate.now()
                                        .minusDays(5))
                        .endDate(
                                LocalDate.now()
                                        .plusDays(30))
                        .build();

        request =
                new AccessRequest(
                        10L,
                        100L,
                        "PREMIUM",
                        AccessStatus.ACTIVE,
                        LocalDate.now()
                                .minusDays(5),
                        LocalDate.now()
                                .plusDays(30)
                );
    }

    // =========================================================
    // TEST CASE 1
    // ADD ACCESS
    // =========================================================

    @Test
    void testAddAccess() {

        when(repository.save(
                any(Access.class)))
                .thenReturn(access);

        AccessResponse response =
                service.addAccess(request);

        assertNotNull(response);

        assertEquals(
                10L,
                response.getUserId());

        assertEquals(
                100L,
                response.getContentId());

        assertEquals(
                AccessStatus.ACTIVE,
                response.getStatus());

        System.out.println(
                "TC-1 PASSED : ACCESS ADDED");
    }

    // =========================================================
    // TEST CASE 2
    // DISPLAY ALL ACCESS
    // =========================================================

    @Test
    void testGetAllAccess() {

        when(repository.findAll())
                .thenReturn(
                        List.of(access));

        List<AccessResponse> result =
                service.getAllAccess();

        assertNotNull(result);

        assertEquals(
                1,
                result.size());

        assertEquals(
                AccessStatus.ACTIVE,
                result.get(0).getStatus());

        System.out.println(
                "TC-2 PASSED : DISPLAY ALL ACCESS");
    }

    // =========================================================
    // TEST CASE 3
    // VALID ACCESS
    // ACCESS SERVICE → CONTENT SERVICE
    // =========================================================

    @Test
    void testValidContentAccess() {

        when(repository
                .findByUserIdAndContentId(
                        10L,
                        100L))
                .thenReturn(
                        Optional.of(access));

        ContentResponse content =
                new ContentResponse(
                        100L,
                        "Spring Boot",
                        "Learning Material",
                        "Programming",
                        "PDF",
                        "https://example.com/spring.pdf"
                );

        when(contentClient.getContentById(
                100L,
                10L))
                .thenReturn(content);

        ContentResponse response =
                service.accessContent(
                        10L,
                        100L);

        assertNotNull(response);

        assertEquals(
                "Spring Boot",
                response.getTitle());

        assertEquals(
                "https://example.com/spring.pdf",
                response.getResourceUrl());

        /*
         * Verifies microservice communication.
         */
        verify(contentClient)
                .getContentById(
                        100L,
                        10L);

        System.out.println(
                "TC-3 PASSED : ACCESS SERVICE → CONTENT SERVICE");
    }

    // =========================================================
    // TEST CASE 4
    // NO ACCESS RECORD
    // =========================================================

    @Test
    void testUserHasNoAccess() {

        when(repository
                .findByUserIdAndContentId(
                        10L,
                        999L))
                .thenReturn(
                        Optional.empty());

        assertThrows(
                AccessDeniedException.class,
                () ->
                        service.accessContent(
                                10L,
                                999L));

        verifyNoInteractions(
                contentClient);

        System.out.println(
                "TC-4 PASSED : ACCESS DENIED");
    }

    // =========================================================
    // TEST CASE 5
    // ACCESS NOT STARTED
    // =========================================================

    @Test
    void testAccessNotStarted() {

        access.setStartDate(
                LocalDate.now()
                        .plusDays(5));

        when(repository
                .findByUserIdAndContentId(
                        10L,
                        100L))
                .thenReturn(
                        Optional.of(access));

        assertThrows(
                AccessDeniedException.class,
                () ->
                        service.accessContent(
                                10L,
                                100L));

        verifyNoInteractions(
                contentClient);

        System.out.println(
                "TC-5 PASSED : FUTURE ACCESS REJECTED");
    }

    // =========================================================
    // TEST CASE 6
    // EXPIRED ACCESS
    // =========================================================

    @Test
    void testExpiredAccess() {

        access.setEndDate(
                LocalDate.now()
                        .minusDays(1));

        when(repository
                .findByUserIdAndContentId(
                        10L,
                        100L))
                .thenReturn(
                        Optional.of(access));

        assertThrows(
                AccessDeniedException.class,
                () ->
                        service.accessContent(
                                10L,
                                100L));

        assertEquals(
                AccessStatus.EXPIRED,
                access.getStatus());

        verify(repository)
                .save(access);

        verifyNoInteractions(
                contentClient);

        System.out.println(
                "TC-6 PASSED : EXPIRED ACCESS REJECTED");
    }

    // =========================================================
    // TEST CASE 7
    // REVOKED ACCESS
    // =========================================================

    @Test
    void testRevokedAccess() {

        access.setStatus(
                AccessStatus.REVOKED);

        when(repository
                .findByUserIdAndContentId(
                        10L,
                        100L))
                .thenReturn(
                        Optional.of(access));

        assertThrows(
                AccessDeniedException.class,
                () ->
                        service.accessContent(
                                10L,
                                100L));

        verifyNoInteractions(
                contentClient);

        System.out.println(
                "TC-7 PASSED : REVOKED ACCESS REJECTED");
    }

    // =========================================================
    // TEST CASE 8
    // ACCESS ID NOT FOUND
    // =========================================================

    @Test
    void testAccessNotFound() {

        when(repository.findById(999L))
                .thenReturn(
                        Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () ->
                        service.getAccessById(
                                999L));

        System.out.println(
                "TC-8 PASSED : INVALID ACCESS ID");
    }

    // =========================================================
    // TEST CASE 9
    // DELETE ACCESS
    // =========================================================

    @Test
    void testDeleteAccess() {

        when(repository.findById(1L))
                .thenReturn(
                        Optional.of(access));

        service.deleteAccess(1L);

        verify(repository)
                .delete(access);

        System.out.println(
                "TC-9 PASSED : ACCESS DELETED");
    }
}