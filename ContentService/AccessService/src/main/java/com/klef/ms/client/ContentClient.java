package com.klef.ms.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.klef.ms.dto.ContentResponse;

@FeignClient(name = "ContentService")
public interface ContentClient
{
    @GetMapping("/api/content/{id}")
    ContentResponse getContentById(@PathVariable Long id);
}