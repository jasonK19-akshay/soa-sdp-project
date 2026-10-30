package com.klef.ms.sdp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContentResponse
{
    private Long id;
    private String title;
    private String description;
    private String category;
    private String contentType;
    private String resourceUrl;
    }