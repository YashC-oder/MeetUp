package com.meetup.storage_service.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.meetup.storage_service.dto.FileMetadataRequest;
import com.meetup.storage_service.dto.common.ApiResponse;
import com.meetup.storage_service.entity.FileMetadata;
import com.meetup.storage_service.repository.UserFileRepository;
import com.meetup.storage_service.services.CloudinaryStorageService;
import com.meetup.storage_service.services.RedisQueueService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/storage")
@RequiredArgsConstructor
public class ServiceController {

    private final CloudinaryStorageService cloudinaryStorageService;
    private final UserFileRepository userFileRepository;
    private final RedisQueueService redisQueueService;

    @PostMapping("/presigned")
    ResponseEntity<?> generatePresignedUrl(
            @RequestHeader("X-Auth-User") String userId
    ) {
        var response = cloudinaryStorageService.getPreSignUrl(userId);
        return ResponseEntity
                .ok()
                .body(
                        ApiResponse
                                .builder()
                                .error(false)
                                .message("presigned url is generated.")
                                .data(response)
                                .build()
                );
    }

    @PostMapping("/metadata")
    ResponseEntity<?> saveMetadata(
            @RequestBody FileMetadataRequest request,
            @RequestHeader("X-Auth-User") String userId
    ) throws JsonProcessingException {
        FileMetadata metadata = FileMetadata
                .builder()
                .filename(request.filename())
                .filetype(request.filetype())
                .videoUrl(request.videoUrl())
                .thumbnailUrl(request.thumbnailUrl())
                .userId(UUID.fromString(userId))
                .publicId(request.publicId())
                .build();

        metadata = userFileRepository.save(metadata);
        redisQueueService.enqueue(metadata);
        return ResponseEntity
                .ok()
                .body(ApiResponse
                    .builder()
                    .error(false)
                    .message("request saved successfully.")
                    .data(metadata)
                );
    }
}
