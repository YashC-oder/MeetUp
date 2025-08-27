package com.meetup.storage_service.dto;

import com.meetup.storage_service.enums.VideoProcessedStatus;

import java.util.UUID;

public record FileStatusUpdateRequest(
    UUID videoId,
    VideoProcessedStatus status,
    String processedVideoUrl
) {
}