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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.klef.ms.sdp.dto.AccessRequest;
import com.klef.ms.sdp.dto.AccessResponse;
import com.klef.ms.sdp.service.AccessService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/access")
@RequiredArgsConstructor
public class AccessController
{
    private final AccessService accessService;

    @PostMapping
    public ResponseEntity<AccessResponse> addAccess(
            @Valid @RequestBody AccessRequest request)
    {
        return new ResponseEntity<>(
                accessService.addAccess(request),
                HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<AccessResponse>> getAllAccess()
    {
        return ResponseEntity.ok(accessService.getAllAccess());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccessResponse> getAccessById(
            @PathVariable Long id)
    {
        return ResponseEntity.ok(accessService.getAccessById(id));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<AccessResponse>> getAccessByUserId(
            @PathVariable Long userId)
    {
        return ResponseEntity.ok(accessService.getAccessByUserId(userId));
    }

    @GetMapping("/content/{contentId}")
    public ResponseEntity<List<AccessResponse>> getAccessByContentId(
            @PathVariable Long contentId)
    {
        return ResponseEntity.ok(accessService.getAccessByContentId(contentId));
    }

    @GetMapping("/check")
    public ResponseEntity<AccessResponse> checkAccess(
            @RequestParam Long userId,
            @RequestParam Long contentId)
    {
        return ResponseEntity.ok(
                accessService.checkAccess(userId, contentId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AccessResponse> updateAccess(
            @PathVariable Long id,
            @Valid @RequestBody AccessRequest request)
    {
        return ResponseEntity.ok(
                accessService.updateAccess(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAccess(
            @PathVariable Long id)
    {
        accessService.deleteAccess(id);
        return ResponseEntity.noContent().build();
    }
}