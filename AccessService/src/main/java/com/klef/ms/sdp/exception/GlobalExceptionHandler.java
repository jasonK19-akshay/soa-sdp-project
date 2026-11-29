package com.klef.ms.sdp.exception;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import feign.FeignException;
import feign.RetryableException;

@RestControllerAdvice
public class GlobalExceptionHandler
{
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>>
        handleResourceNotFound(ResourceNotFoundException ex)
    {
        Map<String, Object> response = new HashMap<>();

        response.put("timestamp", LocalDateTime.now());
        response.put("status", HttpStatus.NOT_FOUND.value());
        response.put("message", ex.getMessage());

        return new ResponseEntity<>(
                response, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>>
        handleAccessDenied(AccessDeniedException ex)
    {
        Map<String, Object> response = new HashMap<>();

        response.put("timestamp", LocalDateTime.now());
        response.put("status", HttpStatus.FORBIDDEN.value());
        response.put("message", ex.getMessage());

        return new ResponseEntity<>(
                response, HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>>
        handleIllegalArgument(IllegalArgumentException ex)
    {
        Map<String, Object> response = new HashMap<>();

        response.put("timestamp", LocalDateTime.now());
        response.put("status", HttpStatus.UNAUTHORIZED.value());
        response.put("message", ex.getMessage());

        return new ResponseEntity<>(
                response, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>>
        handleValidationException(MethodArgumentNotValidException ex)
    {
        Map<String, String> errors = new HashMap<>();

        for (FieldError error :
                ex.getBindingResult().getFieldErrors())
        {
            errors.put(
                    error.getField(),
                    error.getDefaultMessage());
        }

        return new ResponseEntity<>(
                errors, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(RetryableException.class)
    public ResponseEntity<Map<String, Object>>
        handleRetryableException(RetryableException ex)
    {
        Map<String, Object> response = new HashMap<>();

        response.put("timestamp", LocalDateTime.now());
        response.put("status",
                HttpStatus.SERVICE_UNAVAILABLE.value());
        response.put("message",
                "Content Service is currently unavailable.");

        return new ResponseEntity<>(
                response, HttpStatus.SERVICE_UNAVAILABLE);
    }

    @ExceptionHandler(FeignException.class)
    public ResponseEntity<Map<String, Object>>
        handleFeignException(FeignException ex)
    {
        Map<String, Object> response = new HashMap<>();

        HttpStatus status;
        String message;

        if (ex.status() == 404)
        {
            status = HttpStatus.NOT_FOUND;
            message = "Requested content is not available.";
        }
        else if (ex.status() == 403)
        {
            status = HttpStatus.FORBIDDEN;
            message = "Content access was denied.";
        }
        else if (ex.status() == 503 || ex.status() == -1)
        {
            status = HttpStatus.SERVICE_UNAVAILABLE;
            message = "A required service is currently unavailable.";
        }
        else
        {
            status = HttpStatus.BAD_GATEWAY;
            message = "Unable to communicate successfully with Content Service.";
        }

        response.put("timestamp", LocalDateTime.now());
        response.put("status", status.value());
        response.put("message", message);

        return new ResponseEntity<>(response, status);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>>
        handleGeneralException(Exception ex)
    {
        Map<String, Object> response = new HashMap<>();

        response.put("timestamp", LocalDateTime.now());
        response.put("status",
                HttpStatus.INTERNAL_SERVER_ERROR.value());
        response.put("message",
                "An unexpected error occurred.");

        return new ResponseEntity<>(
                response, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}