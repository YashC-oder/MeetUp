package com.meetup.authservice.services.authentication;

import com.meetup.authservice.dto.authentication.SignInRequest;
import com.meetup.authservice.dto.authentication.SignUpRequest;
import com.meetup.authservice.dto.common.ApiResponse;
import com.meetup.authservice.entity.UserEntity;
import org.springframework.web.server.ResponseStatusException;

public interface AuthService {
    ApiResponse<Void> signup(SignUpRequest request) throws ResponseStatusException;
    ApiResponse<UserEntity> signin(SignInRequest request);
    ApiResponse<Void> validateEmail(String token);
}
