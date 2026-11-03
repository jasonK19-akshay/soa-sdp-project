package com.klef.ms.controller;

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

import com.klef.ms.dto.AccessRequest;
import com.klef.ms.dto.AccessResponse;
import com.klef.ms.service.AccessService;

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
        AccessResponse response = accessService.addAccess(request);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<AccessResponse>> getAllAccess()
    {
        List<AccessResponse> response = accessService.getAllAccess();

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccessResponse> getAccessById(
            @PathVariable Long id)
    {
        AccessResponse response = accessService.getAccessById(id);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<AccessResponse>> getAccessByUserId(
            @PathVariable Long userId)
    {
        List<AccessResponse> response =
                accessService.getAccessByUserId(userId);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/content/{contentId}")
    public ResponseEntity<List<AccessResponse>> getAccessByContentId(
            @PathVariable Long contentId)
    {
        List<AccessResponse> response =
                accessService.getAccessByContentId(contentId);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/check")
    public ResponseEntity<AccessResponse> checkAccess(
            @RequestParam Long userId,
            @RequestParam Long contentId)
    {
        AccessResponse response =
                accessService.checkAccess(userId, contentId);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AccessResponse> updateAccess(
            @PathVariable Long id,
            @Valid @RequestBody AccessRequest request)
    {
        AccessResponse response =
                accessService.updateAccess(id, request);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteAccess(
            @PathVariable Long id)
    {
        accessService.deleteAccess(id);

        return new ResponseEntity<>(
                "Access record deleted successfully",
                HttpStatus.OK);
    }
}