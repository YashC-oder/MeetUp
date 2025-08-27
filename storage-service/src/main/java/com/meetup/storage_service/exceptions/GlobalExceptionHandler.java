package com.meetup.storage_service.exceptions;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.meetup.storage_service.dto.common.ApiResponse;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(JsonProcessingException.class)
    ResponseEntity<?> handleIOException(JsonProcessingException ex){
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(
                        ApiResponse
                                .builder()
                                .error(true)
                                .message("Failed to serialize job metadata: " + ex.getMessage())
                                .data(ex.getStackTrace())
                                .build()
                );
    }

    @ExceptionHandler(EntityNotFoundException.class)
    ResponseEntity<?> handleEntityNotFoundException(EntityNotFoundException ex){
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(
                        ApiResponse
                                .builder()
                                .error(true)
                                .message(ex.getMessage())
                                .data(ex.getStackTrace())
                                .build()
                );
    }
}
