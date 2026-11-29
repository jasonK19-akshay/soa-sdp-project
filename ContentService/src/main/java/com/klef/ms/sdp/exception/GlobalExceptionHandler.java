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
        handleResourceNotFoundException(ResourceNotFoundException ex)
    {
        Map<String, Object> response = new HashMap<>();

        response.put("timestamp", LocalDateTime.now());
        response.put("status", HttpStatus.NOT_FOUND.value());
        response.put("message", ex.getMessage());

        return new ResponseEntity<>(
                response, HttpStatus.NOT_FOUND);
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
                "Usage Service is currently unavailable.");

        return new ResponseEntity<>(
                response, HttpStatus.SERVICE_UNAVAILABLE);
    }

    @ExceptionHandler(FeignException.class)
    public ResponseEntity<Map<String, Object>>
        handleFeignException(FeignException ex)
    {
        Map<String, Object> response = new HashMap<>();

        HttpStatus status;

        if (ex.status() == 503 || ex.status() == -1)
        {
            status = HttpStatus.SERVICE_UNAVAILABLE;
        }
        else
        {
            status = HttpStatus.BAD_GATEWAY;
        }

        response.put("timestamp", LocalDateTime.now());
        response.put("status", status.value());
        response.put("message",
                "Unable to communicate successfully with Usage Service.");

        return new ResponseEntity<>(response, status);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>>
        handleException(Exception ex)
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