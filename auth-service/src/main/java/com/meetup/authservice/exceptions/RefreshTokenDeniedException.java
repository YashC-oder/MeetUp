package com.meetup.authservice.exceptions;

public class RefreshTokenDeniedException extends RuntimeException {
    public RefreshTokenDeniedException(String message) {
        super(message);
    }
}
