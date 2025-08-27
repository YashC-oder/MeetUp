package com.meetup.storage_service.entity;

import com.meetup.storage_service.enums.VideoProcessedStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.sql.Timestamp;
import java.util.UUID;

@Entity
@Table(name = "metadata")
@Getter
@Setter
@AllArgsConstructor
@Builder
public class FileMetadata {
    @Id
    @GeneratedValue(generator="UUID")
    @Column(updatable = false,nullable = false)
    private UUID fileId;

    private String publicId;

    @Column(nullable = false)
    private String filename;

    @Column(nullable = false)
    private String filetype;

    // foreign key
    private UUID userId;

    @CreationTimestamp
    @Column(updatable = false)
    private Timestamp uploadedAt;

    @Column(nullable = false)
    private String videoUrl;

    @Column(nullable = false)
    private String thumbnailUrl;

    private String processedVideoUrl; // nullable

    @Enumerated(EnumType.STRING)
    private VideoProcessedStatus videoProcessedStatus;

}
