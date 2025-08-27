package com.meetup.api_gateway.exceptions;

import com.meetup.api_gateway.dto.common.ApiResponse;
import io.jsonwebtoken.ExpiredJwtException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.security.SignatureException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({SignatureException.class, ExpiredJwtException.class})
    public ResponseEntity<ApiResponse<?>> handleJwtExceptions(RuntimeException ex) {
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.builder()
                        .message("invalid access token.")
                        .error(true)
                        .data(ex.getStackTrace())
                        .build()
                );
    }

    @ExceptionHandler(AuthorisationDeniedException.class)
    public ResponseEntity<ApiResponse<?>> handleRefreshTokenExceptions(AuthorisationDeniedException ex) {
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.builder()
                        .message(ex.getMessage())
                        .error(true)
                        .data(ex.getStackTrace())
                        .build()
                );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<String>> handleGenericException(Exception ex) {
        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(ApiResponse.<String>builder()
                    .message("something went wrong")
                    .error(true)
                    .data(ex.getMessage())
                    .build()
            );
    }

}
