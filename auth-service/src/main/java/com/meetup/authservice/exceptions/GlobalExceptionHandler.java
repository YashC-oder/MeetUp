package com.meetup.authservice.exceptions;

import com.meetup.authservice.dto.common.ApiResponse;
import io.jsonwebtoken.ExpiredJwtException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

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

    @ExceptionHandler(RefreshTokenDeniedException.class)
    public ResponseEntity<ApiResponse<?>> handleRefreshTokenExceptions(RefreshTokenDeniedException ex) {
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.builder()
                        .message(ex.getMessage())
                        .error(true)
                        .data(ex.getStackTrace())
                        .build()
                );
    }

    @ExceptionHandler(AccessTokenDeniedException.class)
    public ResponseEntity<ApiResponse<?>> handleRefreshTokenExceptions(AccessTokenDeniedException ex) {
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.builder()
                        .message(ex.getMessage())
                        .error(true)
                        .data(ex.getStackTrace())
                        .build()
                );
    }


    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiResponse<String>> handleBadCredentialException(BadCredentialsException ex){
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.<String>builder()
                        .message("email or password is incorrect")
                        .error(true)
                        .data(ex.getMessage())
                        .build()
                );
    }

    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<ApiResponse<String>> handleDisabledException(DisabledException ex){
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.<String>builder()
                        .message("account is disabled.")
                        .error(true)
                        .data(ex.getMessage())
                        .build()
                );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<?>> handleValidationErrors(MethodArgumentNotValidException ex) {
        String errorMessage = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .findFirst()
                .map(FieldError::getDefaultMessage)
                .orElse("Invalid request");
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(
                        ApiResponse
                                .<String>builder()
                                .message("validation failed.")
                                .error(true)
                                .data(errorMessage)
                                .build()
                );
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiResponse<?>> handleResponseStatusException(ResponseStatusException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(
                        ApiResponse
                                .<String>builder()
                                .message("validation failed.")
                                .error(true)
                                .data(ex.getReason())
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
