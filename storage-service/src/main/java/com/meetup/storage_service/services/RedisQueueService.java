package com.meetup.storage_service.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.meetup.storage_service.entity.FileMetadata;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RedisQueueService {
    private static final String QUEUE_NAME = "video_jobs";
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();
    public void enqueue(FileMetadata metadata) throws JsonProcessingException {
        String payload = objectMapper.writeValueAsString(metadata);
        redisTemplate.opsForList().rightPush(QUEUE_NAME, payload);
    }
}
