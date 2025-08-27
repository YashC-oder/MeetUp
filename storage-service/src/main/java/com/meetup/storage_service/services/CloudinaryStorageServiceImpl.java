package com.meetup.storage_service.services;

import com.cloudinary.Cloudinary;
import com.meetup.storage_service.dto.PresignedUrl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CloudinaryStorageServiceImpl implements CloudinaryStorageService {

    private final Cloudinary cloudinary;

    @Override
    public PresignedUrl getPreSignUrl(String userId) {
        long timestamp = System.currentTimeMillis() / 1000;

        Map<String, Object> params = new HashMap<>();
        params.put("timestamp", timestamp);
        params.put("folder", "raw_videos/" + userId);


        String signature = cloudinary.apiSignRequest(params, cloudinary.config.apiSecret);

        return PresignedUrl.builder()
                .signature(signature)
                .timestamp(timestamp)
                .apiKey(cloudinary.config.apiKey)
                .cloudName(cloudinary.config.cloudName)
                .build();
    }
}
