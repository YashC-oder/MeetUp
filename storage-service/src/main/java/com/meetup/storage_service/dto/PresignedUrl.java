package com.meetup.storage_service.dto;

import lombok.Builder;
import java.security.Timestamp;

@Builder
public record PresignedUrl(
        String signature,
        long timestamp,
        String apiKey,
        String cloudName
) { }
