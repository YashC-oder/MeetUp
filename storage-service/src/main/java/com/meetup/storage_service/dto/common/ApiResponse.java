package com.meetup.storage_service.dto.common;

import lombok.Builder;

@Builder
public record ApiResponse<T>(
        boolean error,
        String message,
        T data
) {}
