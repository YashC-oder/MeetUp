package com.meetup.consumer.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.dockerjava.api.model.Bind;
import com.github.dockerjava.api.model.HostConfig;
import com.github.dockerjava.api.model.Volume;
import com.meetup.consumer.model.FileMetadata;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.api.command.CreateContainerResponse;


@Service
@RequiredArgsConstructor
public class RedisConsumerService {

    private static final String QUEUE_NAME = "video_jobs";

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final DockerClient dockerClient;

    @EventListener(ApplicationReadyEvent.class)
    public void startWorker() {
        new Thread(this::pollQueue, "redis-consumer-thread").start();
    }

    private void pollQueue() {
        System.out.println("[Consumer] Listening for jobs");
        while (true) {
            try {
                String job = redisTemplate.opsForList().leftPop(QUEUE_NAME);

                if (job == null) {
                    Thread.sleep(1000);
                    continue;
                }

                System.out.println("[Consumer] Got job: " + job);

                FileMetadata metadata = objectMapper.readValue(job, FileMetadata.class);

                startTranscoderContainer(metadata);

            } catch (Exception e) {
                System.out.println(e.getMessage());
            }
        }
    }

    public void startTranscoderContainer(FileMetadata metadata) {
        Volume containerVolume = new Volume("/app/output");
        Bind bind = new Bind("/host/path/output", containerVolume);

        HostConfig hostConfig = HostConfig.newHostConfig().withBinds(bind);

        CreateContainerResponse container = dockerClient.createContainerCmd("transcoder")
                .withEnv(
                        "CLOUDINARY_CLOUD_NAME=your_cloud_name",
                        "CLOUDINARY_API_KEY=your_api_key",
                        "CLOUDINARY_API_SECRET=your_api_secret",
                        "VIDEO_URL=" + metadata.getVideoUrl(),
                        "VIDEO_ID=" + metadata.getFileId().toString(),
                        "FILENAME=" + metadata.getFilename()
                )
                .withHostConfig(hostConfig)
                .exec();

        dockerClient.startContainerCmd(container.getId()).exec();
        System.out.println("[Consumer] Started transcoder container " + container.getId());
    }
}

