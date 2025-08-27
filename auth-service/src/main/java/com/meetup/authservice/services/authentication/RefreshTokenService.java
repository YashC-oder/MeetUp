package com.meetup.authservice.services.authentication;

import com.meetup.authservice.entity.RefreshTokenEntity;
import com.meetup.authservice.entity.UserEntity;
import com.meetup.authservice.exceptions.RefreshTokenDeniedException;

public interface RefreshTokenService {
    RefreshTokenEntity createRefreshToken(UserEntity userEntity);
    RefreshTokenEntity refreshTokenBody(String token) throws RefreshTokenDeniedException;
    void deleteTokenEntry(String token);
}
