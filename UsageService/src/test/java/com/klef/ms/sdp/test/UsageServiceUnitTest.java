package com.klef.ms.sdp.test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.klef.ms.sdp.dto.UsageRequest;
import com.klef.ms.sdp.dto.UsageResponse;
import com.klef.ms.sdp.entity.Usage;
import com.klef.ms.sdp.exception.ResourceNotFoundException;
import com.klef.ms.sdp.repository.UsageRepository;
import com.klef.ms.sdp.service.UsageServiceImpl;

@ExtendWith(MockitoExtension.class)
class UsageServiceUnitTest {

    @Mock
    private UsageRepository repository;

    @InjectMocks
    private UsageServiceImpl service;

    private Usage usage;

    private UsageRequest request;

    @BeforeEach
    void setUp() {

        LocalDateTime startTime =
                LocalDateTime.now();

        usage =
                Usage.builder()
                        .id(1L)
                        .userId(10L)
                        .contentId(100L)
                        .action("READ")
                        .progress(50)
                        .duration(300L)
                        .startTime(startTime)
                        .endTime(
                                startTime.plusMinutes(5))
                        .createdAt(
                                LocalDateTime.now())
                        .build();

        request =
                UsageRequest.builder()
                        .userId(10L)
                        .contentId(100L)
                        .action("READ")
                        .progress(50)
                        .duration(300L)
                        .startTime(startTime)
                        .endTime(
                                startTime.plusMinutes(5))
                        .build();
    }

    // =========================================================
    // TEST CASE 1
    // RECORD USAGE
    // =========================================================

    @Test
    void testCreateUsage() {

        when(repository.save(
                any(Usage.class)))
                .thenReturn(usage);

        UsageResponse response =
                service.createUsage(request);

        assertNotNull(response);

        assertEquals(
                10L,
                response.getUserId());

        assertEquals(
                100L,
                response.getContentId());

        assertEquals(
                "READ",
                response.getAction());

        assertEquals(
                50,
                response.getProgress());

        verify(repository)
                .save(any(Usage.class));

        System.out.println(
                "TC-1 PASSED : USAGE RECORDED");
    }

    // =========================================================
    // TEST CASE 2
    // DISPLAY ALL USAGE
    // =========================================================

    @Test
    void testGetAllUsage() {

        when(repository.findAll())
                .thenReturn(
                        List.of(usage));

        List<UsageResponse> result =
                service.getAllUsage();

        assertNotNull(result);

        assertEquals(
                1,
                result.size());

        assertEquals(
                "READ",
                result.get(0)
                        .getAction());

        System.out.println(
                "TC-2 PASSED : DISPLAY ALL USAGE");
    }

    // =========================================================
    // TEST CASE 3
    // GET USAGE BY ID
    // =========================================================

    @Test
    void testGetUsageById() {

        when(repository.findById(1L))
                .thenReturn(
                        Optional.of(usage));

        UsageResponse response =
                service.getUsageById(1L);

        assertNotNull(response);

        assertEquals(
                1L,
                response.getId());

        assertEquals(
                50,
                response.getProgress());

        System.out.println(
                "TC-3 PASSED : USAGE FOUND");
    }

    // =========================================================
    // TEST CASE 4
    // INVALID USAGE ID
    // =========================================================

    @Test
    void testInvalidUsageId() {

        when(repository.findById(999L))
                .thenReturn(
                        Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () ->
                        service.getUsageById(
                                999L));

        System.out.println(
                "TC-4 PASSED : INVALID USAGE ID");
    }

    // =========================================================
    // TEST CASE 5
    // FIND BY USER ID
    // =========================================================

    @Test
    void testGetUsageByUserId() {

        when(repository
                .findByUserIdOrderByStartTimeDesc(
                        10L))
                .thenReturn(
                        List.of(usage));

        List<UsageResponse> result =
                service.getUsageByUserId(
                        10L);

        assertNotNull(result);

        assertEquals(
                1,
                result.size());

        assertEquals(
                10L,
                result.get(0)
                        .getUserId());

        System.out.println(
                "TC-5 PASSED : USAGE FOUND BY USER");
    }

    // =========================================================
    // TEST CASE 6
    // FIND BY CONTENT ID
    // =========================================================

    @Test
    void testGetUsageByContentId() {

        when(repository
                .findByContentIdOrderByStartTimeDesc(
                        100L))
                .thenReturn(
                        List.of(usage));

        List<UsageResponse> result =
                service.getUsageByContentId(
                        100L);

        assertEquals(
                1,
                result.size());

        assertEquals(
                100L,
                result.get(0)
                        .getContentId());

        System.out.println(
                "TC-6 PASSED : USAGE FOUND BY CONTENT");
    }

    // =========================================================
    // TEST CASE 7
    // FIND BY USER AND CONTENT
    // =========================================================

    @Test
    void testGetUsageByUserAndContent() {

        when(repository
                .findByUserIdAndContentIdOrderByStartTimeDesc(
                        10L,
                        100L))
                .thenReturn(
                        List.of(usage));

        List<UsageResponse> result =
                service.getUsageByUserAndContent(
                        10L,
                        100L);

        assertEquals(
                1,
                result.size());

        assertEquals(
                10L,
                result.get(0)
                        .getUserId());

        assertEquals(
                100L,
                result.get(0)
                        .getContentId());

        System.out.println(
                "TC-7 PASSED : USER + CONTENT USAGE FOUND");
    }

    // =========================================================
    // TEST CASE 8
    // UPDATE USAGE
    // =========================================================

    @Test
    void testUpdateUsage() {

        when(repository.findById(1L))
                .thenReturn(
                        Optional.of(usage));

        when(repository.save(
                any(Usage.class)))
                .thenAnswer(
                        invocation ->
                                invocation.getArgument(0));

        request.setProgress(100);

        request.setDuration(600L);

        UsageResponse response =
                service.updateUsage(
                        1L,
                        request);

        assertEquals(
                100,
                response.getProgress());

        assertEquals(
                600L,
                response.getDuration());

        verify(repository)
                .save(usage);

        System.out.println(
                "TC-8 PASSED : USAGE UPDATED");
    }

    // =========================================================
    // TEST CASE 9
    // DELETE USAGE
    // =========================================================

    @Test
    void testDeleteUsage() {

        when(repository.findById(1L))
                .thenReturn(
                        Optional.of(usage));

        service.deleteUsage(1L);

        verify(repository)
                .delete(usage);

        System.out.println(
                "TC-9 PASSED : USAGE DELETED");
    }
}