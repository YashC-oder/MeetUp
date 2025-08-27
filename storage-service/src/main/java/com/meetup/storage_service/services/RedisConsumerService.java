package com.meetup.storage_service.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.meetup.storage_service.dto.FileStatusUpdateRequest;
import com.meetup.storage_service.entity.FileMetadata;
import com.meetup.storage_service.repository.UserFileRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@EnableAsync
@SpringBootApplication
public class RedisConsumerService {

    private final UserFileRepository userFileRepository;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Async
    @EventListener(ApplicationReadyEvent.class)
    public void startWorker() {
        System.out.println("[Consumer] Listening for jobs");
        while (true) {
            try {
                List<byte[]> result = redisTemplate.getRequiredConnectionFactory()
                        .getConnection()
                        .listCommands()
                        .bLPop(0, "video_results".getBytes());

                if (result != null && result.size() > 1) {
                    String job = new String(result.get(1));
                    System.out.println("[Consumer] Got job: " + job);

                    FileStatusUpdateRequest request =
                            objectMapper.readValue(job, FileStatusUpdateRequest.class);

                    FileMetadata metadata = userFileRepository.findById(request.videoId())
                            .orElseThrow(() -> new EntityNotFoundException("video data not found."));
                    metadata.setProcessedVideoUrl(request.processedVideoUrl());
                    metadata.setVideoProcessedStatus(request.status());
                    userFileRepository.save(metadata);
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
