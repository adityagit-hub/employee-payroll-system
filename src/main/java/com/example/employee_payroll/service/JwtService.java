package com.example.employee_payroll.service;

import com.example.employee_payroll.model.User;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;

import java.util.Date;

@Service
public class JwtService {

    @Value("${app.jwt.secret}")
    private String secret;

    @Value("${app.jwt.expiration}")
    private long expiration;

    // Generate JWT token

    public String generateToken(User user) {

        return Jwts.builder()
                .subject(user.getEmail())
                .claim("role", user.getRole().name())
                .issuedAt(new Date())
                .expiration(
                        new Date(
                                System.currentTimeMillis()
                                        + expiration
                        )
                )
                .signWith(getSigningKey(), Jwts.SIG.HS256)
                .compact();
    }

    // Extract email from token

    public String extractUsername(String token) {

        return extractAllClaims(token).getSubject();
    }

    // Extract expiration date

    public Date extractExpiration(String token) {

        return extractAllClaims(token).getExpiration();
    }

    // Validate token

    public boolean isTokenValid(
            String token,
            UserDetails userDetails) {

        try {

            Claims claims = extractAllClaims(token);

            String username = claims.getSubject();

            return userDetails.getUsername().equals(username)
                    && claims.getExpiration().after(new Date())
                    && userDetails.isEnabled();

        } catch (JwtException | IllegalArgumentException ex) {

            return false;
        }
    }

    // Extract all claims

    private Claims extractAllClaims(String token) {

        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    // Convert Base64 secret into signing key

    private SecretKey getSigningKey() {

        byte[] keyBytes = Decoders.BASE64.decode(secret);

        return Keys.hmacShaKeyFor(keyBytes);
    }
}