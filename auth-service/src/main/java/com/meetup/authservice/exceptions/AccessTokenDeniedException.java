package com.meetup.authservice.exceptions;

public class AccessTokenDeniedException extends RuntimeException {
    public AccessTokenDeniedException(String message) {
        super(message);
    }
}
