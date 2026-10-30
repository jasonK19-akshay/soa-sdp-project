package com.klef.ms.sdp.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.klef.ms.sdp.dto.AccessRequest;
import com.klef.ms.sdp.dto.AccessResponse;
import com.klef.ms.sdp.dto.ContentResponse;
import com.klef.ms.sdp.security.JwtUtil;
import com.klef.ms.sdp.service.AccessService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/access")
@RequiredArgsConstructor
public class AccessController
{
    private final AccessService accessService;

    private final JwtUtil jwtUtil;

    @GetMapping("/")
    public String home()
    {
        return "Access Service Project";
    }

    @PostMapping("/add")
    public ResponseEntity<AccessResponse> addAccess(
            @Valid @RequestBody AccessRequest request)
    {
        return new ResponseEntity<>(
                accessService.addAccess(request),
                HttpStatus.CREATED);
    }

    @GetMapping("/displayall")
    public ResponseEntity<List<AccessResponse>> getAllAccess()
    {
        return ResponseEntity.ok(
                accessService.getAllAccess());
    }

    @GetMapping("/display/{id}")
    public ResponseEntity<AccessResponse> getAccessById(
            @PathVariable Long id)
    {
        return ResponseEntity.ok(
                accessService.getAccessById(id));
    }

    @GetMapping("/displaybyuserid")
    public ResponseEntity<List<AccessResponse>> getAccessByUserId(
            @RequestParam Long userId)
    {
        return ResponseEntity.ok(
                accessService.getAccessByUserId(userId));
    }

    @GetMapping("/displaybycontentid")
    public ResponseEntity<List<AccessResponse>> getAccessByContentId(
            @RequestParam Long contentId)
    {
        return ResponseEntity.ok(
                accessService.getAccessByContentId(contentId));
    }

    @GetMapping("/check")
    public ResponseEntity<AccessResponse> checkAccess(
            @RequestParam Long userId,
            @RequestParam Long contentId)
    {
        return ResponseEntity.ok(
                accessService.checkAccess(
                        userId,
                        contentId));
    }

    /*
     * Protected content access.
     *
     * Frontend calls:
     *
     * GET /access/content/{contentId}
     *
     * The frontend does NOT send userId.
     * userId is extracted from JWT.
     */
    @GetMapping("/content/{contentId}")
    public ResponseEntity<ContentResponse> accessContent(
            @PathVariable Long contentId,
            @RequestHeader("Authorization")
            String authorizationHeader)
    {
        if (authorizationHeader == null
                || !authorizationHeader.startsWith(
                        "Bearer "))
        {
            return ResponseEntity
                    .status(
                            HttpStatus.UNAUTHORIZED)
                    .build();
        }

        String token =
                authorizationHeader
                        .substring(7)
                        .trim();

        Long userId =
                jwtUtil.extractUserId(token);

        return ResponseEntity.ok(
                accessService.accessContent(
                        userId,
                        contentId));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<AccessResponse> updateAccess(
            @PathVariable Long id,
            @Valid @RequestBody AccessRequest request)
    {
        return ResponseEntity.ok(
                accessService.updateAccess(
                        id,
                        request));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteAccess(
            @PathVariable Long id)
    {
        accessService.deleteAccess(id);

        return ResponseEntity.ok(
                "Access deleted successfully.");
    }
}