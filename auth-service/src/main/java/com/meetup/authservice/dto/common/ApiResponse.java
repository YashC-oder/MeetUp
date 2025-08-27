package com.meetup.authservice.dto.common;
import lombok.Builder;

@Builder
public record ApiResponse<T>(
        boolean error,
        String message,
        T data
) {}
