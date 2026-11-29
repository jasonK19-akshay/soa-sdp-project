package com.klef.ms.sdp.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.klef.ms.sdp.dto.ChatRequest;
import com.klef.ms.sdp.dto.ChatResponse;
import com.klef.ms.sdp.service.AIService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/content/ai")
@CrossOrigin("*")
public class AIController
{
    @Autowired
    private AIService service;

    @GetMapping("/")
    public String home()
    {
        return "ScholarSphere AI Academic Assistant";
    }

    @PostMapping("/chat")
    public ResponseEntity<ChatResponse> chat(
            @Valid @RequestBody ChatRequest request)
    {
        return ResponseEntity.ok(
                service.chat(request));
    }

    @PostMapping("/summarize/{id}")
    public ResponseEntity<ChatResponse> summarize(
            @PathVariable Long id)
    {
        return ResponseEntity.ok(
                service.summarize(id));
    }

    @PostMapping("/quiz/{id}")
    public ResponseEntity<ChatResponse> generateQuiz(
            @PathVariable Long id)
    {
        return ResponseEntity.ok(
                service.generateQuiz(id));
    }

    @PostMapping("/recommend")
    public ResponseEntity<ChatResponse> recommend(
            @Valid @RequestBody ChatRequest request)
    {
        return ResponseEntity.ok(
                service.recommend(request));
    }
}