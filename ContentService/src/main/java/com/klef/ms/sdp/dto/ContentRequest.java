package com.klef.ms.sdp.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

import org.hibernate.validator.constraints.URL;

import lombok.Data;

@Data
public class ContentRequest
{
    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Description is required")
    private String description;

    @NotBlank(message = "Author is required")
    private String author;

    @NotBlank(message = "Content type is required")
    private String contentType;

    @NotBlank(message = "Category is required")
    private String category;

    @NotBlank(message = "Resource URL is required")
    @URL(message = "Invalid resource URL")
    private String resourceUrl;

    @NotNull(message = "Published date is required")
    @PastOrPresent(message = "Published date cannot be in the future")
    private LocalDate publishedDate;

    @NotNull(message = "Availability status is required")
    private Boolean available;
}