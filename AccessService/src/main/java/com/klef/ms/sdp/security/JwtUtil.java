package com.klef.ms.sdp.security;

import java.security.Key;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil
{
    @Value("${jwt.secret}")
    private String secret;

    public Long extractUserId(String token)
    {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .setAllowedClockSkewSeconds(30)
                .build()
                .parseClaimsJws(token)
                .getBody();

        Object userId = claims.get("userId");

        if (userId == null)
        {
            throw new IllegalArgumentException(
                    "userId claim is missing from JWT");
        }

        return ((Number) userId).longValue();
    }

    private Key getSigningKey()
    {
        return Keys.hmacShaKeyFor(
                secret.getBytes());
    }
}