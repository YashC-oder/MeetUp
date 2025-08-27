package com.meetup.authservice.services.authentication;

import com.meetup.authservice.entity.RefreshTokenEntity;
import com.meetup.authservice.entity.UserEntity;
import com.meetup.authservice.exceptions.RefreshTokenDeniedException;
import com.meetup.authservice.repository.RefreshTokenRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {

    @Value("${jwt.refresh-secret-key}")
    private String SECRET_KEY;

    @Value("${jwt.refresh-token-expiration-days}")
    private long REFRESH_TOKEN_EXPIRATION_DAYS;

    private final RefreshTokenRepository refreshTokenRepository;

    @Override
    public RefreshTokenEntity createRefreshToken(UserEntity userEntity) {
        Instant now = Instant.now();
        Instant expiry = now.plus(Duration.ofDays(REFRESH_TOKEN_EXPIRATION_DAYS));

        // Create JWT refresh token
        String refreshToken = Jwts.builder()
                .setSubject(userEntity.getUserId().toString())
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(expiry))
                .signWith(SignatureAlgorithm.HS256, SECRET_KEY)
                .compact();

        RefreshTokenEntity refreshTokenEntity = RefreshTokenEntity.builder()
                .tokenHash(refreshToken)
                .expiryDate(expiry)
                .user(userEntity)
                .build();

        refreshTokenRepository.save(refreshTokenEntity);

        return refreshTokenEntity;
    }

    @Override
    public RefreshTokenEntity refreshTokenBody(String refreshToken) throws RefreshTokenDeniedException {
        // Validate JWT
        Claims claims = Jwts.parser()
                .setSigningKey(SECRET_KEY)
                .parseClaimsJws(refreshToken)
                .getBody();

        RefreshTokenEntity storedToken = refreshTokenRepository
                .findByTokenHash(refreshToken)
                .orElseThrow(() -> new RefreshTokenDeniedException("Refresh token not found."));

        if(!storedToken.getUser().getUserId().toString().equals(claims.getSubject())){
            throw new RefreshTokenDeniedException("Refresh token is invalid for this user.");
        }

        if (storedToken.getExpiryDate().isBefore(Instant.now())) {
            throw new RefreshTokenDeniedException("Refresh token expired.");
        }

        return storedToken;
    }

    public void deleteTokenEntry(String token) {
        refreshTokenRepository.deleteByTokenHash(token);
    }
}
