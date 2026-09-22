package com.klef.ms.sdp.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.klef.ms.sdp.dto.UsageRequest;
import com.klef.ms.sdp.dto.UsageResponse;
import com.klef.ms.sdp.service.UsageService;

import jakarta.validation.Valid;

@RestController
@Validated
@RequestMapping("/usage")
@CrossOrigin("*")
public class UsageController {

    @Autowired
    private UsageService service;

    @GetMapping("/")
    public String home() {
        return "Usage Service Project";
    }

    @GetMapping("/test")
    public String test() {
        return "Usage Service Test API Call";
    }

    @PostMapping("/record")
    public ResponseEntity<UsageResponse> createUsage(
            @Valid @RequestBody UsageRequest request) {

        return new ResponseEntity<>(
                service.createUsage(request),
                HttpStatus.CREATED
        );
    }

    @GetMapping("/displayall")
    public ResponseEntity<List<UsageResponse>> getAllUsage() {

        return ResponseEntity.ok(
                service.getAllUsage()
        );
    }

    @GetMapping("/display/{id}")
    public ResponseEntity<UsageResponse> getUsageById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                service.getUsageById(id)
        );
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<UsageResponse>> getUsageByUserId(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                service.getUsageByUserId(userId)
        );
    }

    @GetMapping("/content/{contentId}")
    public ResponseEntity<List<UsageResponse>> getUsageByContentId(
            @PathVariable Long contentId) {

        return ResponseEntity.ok(
                service.getUsageByContentId(contentId)
        );
    }

    @GetMapping("/user/{userId}/content/{contentId}")
    public ResponseEntity<List<UsageResponse>> getUsageByUserAndContent(
            @PathVariable Long userId,
            @PathVariable Long contentId) {

        return ResponseEntity.ok(
                service.getUsageByUserAndContent(
                        userId,
                        contentId
                )
        );
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<UsageResponse> updateUsage(
            @PathVariable Long id,
            @Valid @RequestBody UsageRequest request) {

        return ResponseEntity.ok(
                service.updateUsage(
                        id,
                        request
                )
        );
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteUsage(
            @PathVariable Long id) {

        service.deleteUsage(id);

        return ResponseEntity.ok(
                "Usage record deleted successfully."
        );
    }

}