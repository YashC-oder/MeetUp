package com.meetup.api_gateway.exceptions;

public class AuthorisationDeniedException extends RuntimeException {
    public AuthorisationDeniedException(String message) {
        super(message);
    }
}
