package com.klef.ms.sdp.dto;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ContentResponse {

    private Long id;

    private String title;

    private String description;

    private String author;

    private String contentType;

    private String category;

    private String resourceUrl;

    private LocalDate publishedDate;

    private Boolean available;
}