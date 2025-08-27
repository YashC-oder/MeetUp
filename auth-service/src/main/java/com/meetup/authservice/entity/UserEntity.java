package com.meetup.authservice.entity;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.meetup.authservice.enums.authentication.EmailVerificationStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.sql.Timestamp;
import java.util.UUID;

@Entity
@Table(
    name = "Users",
    indexes = {
        @Index(name = "idx_email", columnList = "email", unique = true)
    }
)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class

UserEntity {
    @Id
    @GeneratedValue(generator = "UUID")
    @Column(updatable = false, nullable = false)
    private UUID userId;

    @Column(nullable = false)
    private String name;

    @Column(unique = true,nullable = false)
    private String email;

    @JsonIgnore
    private String password;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private EmailVerificationStatus emailVerificationStatus = EmailVerificationStatus.PENDING;

    @JsonIgnore
    private String emailVerificationToken;

    @CreationTimestamp
    @Column(updatable = false)
    private Timestamp createdAt;

    private Timestamp updatedAt;
}
