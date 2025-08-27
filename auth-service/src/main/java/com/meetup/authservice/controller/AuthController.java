package com.meetup.authservice.controller;

import com.meetup.authservice.dto.authentication.SignInRequest;
import com.meetup.authservice.dto.authentication.SignUpRequest;
import com.meetup.authservice.dto.common.ApiResponse;
import com.meetup.authservice.entity.RefreshTokenEntity;
import com.meetup.authservice.services.authentication.AccessTokenService;
import com.meetup.authservice.services.authentication.AuthService;
import com.meetup.authservice.services.authentication.RefreshTokenService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    private final RefreshTokenService refreshTokenService;
    private final AccessTokenService accessTokenService;

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@Valid @RequestBody SignUpRequest request){
        var response = authService.signup(request);
        // TODO: send email Verification mail

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/signin")
    public ResponseEntity<?> signin(
            @Valid @RequestBody SignInRequest request
    ) {
        var response = authService.signin(request);
        if (response.error()) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(response);
        }
        // Create tokens
        RefreshTokenEntity refreshTokenEntity =
                refreshTokenService.createRefreshToken(response.data());
        String accessToken = accessTokenService.generateAccessToken(refreshTokenEntity.getTokenHash());

        // Create cookies
        ResponseCookie accessTokenCookie = ResponseCookie.from("access_token", accessToken)
                .httpOnly(true)
                .secure(true)
                .path("/")
                .sameSite("Strict")
                .build();
        ResponseCookie refreshTokenCookie = ResponseCookie.from("refresh_token", refreshTokenEntity.getTokenHash())
                .httpOnly(true)
                .secure(true)
                .path("/")
                .sameSite("Strict")
                .build();

        return ResponseEntity
                .ok()
                .header(HttpHeaders.SET_COOKIE, accessTokenCookie.toString())
                .header(HttpHeaders.SET_COOKIE, refreshTokenCookie.toString())
                .body(response);
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verifyEmail(@RequestParam("verification_token") String token){
        var response = authService.validateEmail(token);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refreshAccessToken(
            @CookieValue(value = "refresh_token", required = false) String refreshToken
    ) {

        if (refreshToken == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.builder()
                            .error(true)
                            .message("Refresh token not found.")
                            .build());
        }

        String accessToken = accessTokenService.generateAccessToken(refreshToken);
        ResponseCookie accessTokenCookie = ResponseCookie.from("access_token", accessToken)
                .httpOnly(true)
                .secure(true)
                .path("/")
                .sameSite("Strict")
                .build();

        return ResponseEntity
                .status(HttpStatus.ACCEPTED)
                .header(HttpHeaders.SET_COOKIE, accessTokenCookie.toString())
                .body(ApiResponse.builder()
                        .error(false)
                        .message("access token refreshed.")
                        .build());
    }

}
