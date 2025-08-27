package com.meetup.authservice.enums.authentication;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum EmailVerificationStatus {
    PENDING("Email Verification is Pending."),
    VERIFIED("Email Verified.");

    private final String message;
}

