package com.klef.ms.sdp.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.klef.ms.sdp.dto.ContentResponse;

@FeignClient(name = "ContentService")
public interface ContentClient {

    @GetMapping("/content/access/{id}")
    ContentResponse getContentById(
            @PathVariable Long id,
            @RequestParam("userId") Long userId);
}