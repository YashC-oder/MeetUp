package com.meetup.consumer.model;

import com.meetup.consumer.enums.VideoProcessedStatus;
import jakarta.persistence.*;
import lombok.*;

import java.sql.Timestamp;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FileMetadata {
    private UUID fileId;
    private String publicId;
    private String filename;
    private String filetype;
    // foreign key
    private UUID userId;
    private Timestamp uploadedAt;
    private String videoUrl;
    private String thumbnailUrl;
    @Enumerated(EnumType.STRING)
    private VideoProcessedStatus videoProcessedStatus = VideoProcessedStatus.PENDING;

}
