package com.meetup.api_gateway.utils;

import com.meetup.api_gateway.exceptions.AuthorisationDeniedException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class JwtUtil {
    @Value("${jwt.access-secret-key}")
    private String SECRET_KEY;
    public void validateAccessToken(String accessToken){
        Claims claims = getTokenBody(accessToken);

        if(claims.getExpiration().before(new Date())){
            throw new AuthorisationDeniedException("access token expired.");
        }
    }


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
