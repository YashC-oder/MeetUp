package com.meetup.storage_service.repository;

import com.meetup.storage_service.entity.FileMetadata;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface UserFileRepository extends JpaRepository<FileMetadata, UUID> {
}
