package com.meetup.api_gateway.dto.common;
import lombok.Builder;

@Builder
public record ApiResponse<T>(
        boolean error,
        String message,
        T data
) {}
