package com.meetup.authservice.repository;

import com.meetup.authservice.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<UserEntity, UUID> {
    Optional<UserEntity> findByEmail(String email);
    Optional<UserEntity> findByUserId(UUID userId);
    Boolean existsByEmail(String email);
    Optional<UserEntity> findByEmailVerificationToken(String emailVerificationToken);
}
