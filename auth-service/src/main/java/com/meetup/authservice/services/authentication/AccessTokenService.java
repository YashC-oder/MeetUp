package com.meetup.authservice.services.authentication;

import com.meetup.authservice.exceptions.AccessTokenDeniedException;
import com.meetup.authservice.exceptions.RefreshTokenDeniedException;
import org.springframework.security.core.userdetails.UserDetails;

public interface AccessTokenService {
    String generateAccessToken(String refreshToken) throws RefreshTokenDeniedException;
    void validateAccessToken(String accessToken) throws AccessTokenDeniedException;
    String getSubject(String accessToken);
}
