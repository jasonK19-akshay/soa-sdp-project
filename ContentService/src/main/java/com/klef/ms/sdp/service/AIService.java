package com.klef.ms.sdp.service;

import com.klef.ms.sdp.dto.ChatRequest;
import com.klef.ms.sdp.dto.ChatResponse;

public interface AIService
{
    public ChatResponse chat(ChatRequest request);

    public ChatResponse summarize(Long id);

    public ChatResponse generateQuiz(Long id);

    public ChatResponse recommend(ChatRequest request);
}