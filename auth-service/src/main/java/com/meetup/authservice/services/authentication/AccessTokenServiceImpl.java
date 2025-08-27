package com.meetup.authservice.services.authentication;

import com.meetup.authservice.entity.RefreshTokenEntity;
import com.meetup.authservice.exceptions.AccessTokenDeniedException;
import com.meetup.authservice.exceptions.RefreshTokenDeniedException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AccessTokenServiceImpl implements AccessTokenService{
    @Value("${jwt.access-secret-key}")
    private String SECRET_KEY;

    @Value("${jwt.access-token-expiration-minutes}")
    private long ACCESS_TOKEN_EXPIRATION_MINUTES;

    private final RefreshTokenService refreshTokenService;

    @Override
    public String generateAccessToken(String refreshToken)throws RefreshTokenDeniedException{
        RefreshTokenEntity refreshTokenEntity = refreshTokenService.refreshTokenBody(refreshToken);
        Map<String, Object> claims = new HashMap<>();
        Date now = Date.from(Instant.now());
        Date expiration = new Date(System.currentTimeMillis() + ACCESS_TOKEN_EXPIRATION_MINUTES * 60 * 1000);

        return Jwts.builder()
                .setClaims(claims)
                .setIssuedAt(now)
                .setSubject(refreshTokenEntity.getUser().getUserId().toString())
                .setExpiration(expiration)
                .signWith(SignatureAlgorithm.HS256, SECRET_KEY)
                .compact();
    }

    @Override
    public void validateAccessToken(String accessToken) throws AccessTokenDeniedException {
        Claims claims = getTokenBody(accessToken);

        if(claims.getExpiration().before(new Date())){
            throw new AccessTokenDeniedException("access token expired.");
        }
    }

    @Override
    public String getSubject(String accessToken) {
        return getTokenBody(accessToken).getSubject();
    }

    private Claims getTokenBody(String token) {
        return Jwts.parser()
                .setSigningKey(SECRET_KEY)
                .parseClaimsJws(token)
                .getBody();
    }
}
