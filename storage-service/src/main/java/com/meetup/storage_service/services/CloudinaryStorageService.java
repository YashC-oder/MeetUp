package com.meetup.storage_service.services;

import com.meetup.storage_service.dto.PresignedUrl;

public interface CloudinaryStorageService {
    public PresignedUrl getPreSignUrl(String userSub);
}
