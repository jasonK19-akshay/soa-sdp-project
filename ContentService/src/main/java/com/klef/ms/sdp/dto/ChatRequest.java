package com.klef.ms.sdp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChatRequest(

    @NotBlank(message = "Please enter a question.")
    @Size(max = 4000, message = "Message is too long.")
    String message

)
{
}