package com.meetup.storage_service.dto;

import jakarta.validation.constraints.NotBlank;

public record FileMetadataRequest(
        @NotBlank(message = "filename should not be empty.")
        String filename,
        @NotBlank(message = "filetype is required.")
        String filetype,
        @NotBlank(message = "video url is required.")
        String videoUrl,
        @NotBlank(message = "video thumbnail url is required.")
        String thumbnailUrl,
        String publicId
) {
}
