package com.app.Security;

import java.util.Base64;
import java.util.Date;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;

@Component
public class JwtUtils {

    // ✅ Use a secure 512-bit Base64-encoded key
    // You can generate your own once using: 
    // Base64.getEncoder().encodeToString(Keys.secretKeyFor(SignatureAlgorithm.HS512).getEncoded());
    private static final String SECRET = "2XKqAVQprRffjz5kA2f+JkmrE4RgTixQw5At6U6MrmG+EwZgyReN1l5zZP9nYYZUR0JY1OM3Cw9jZ4z0XacvRA==";

    private static final SecretKey SECRET_KEY = Keys.hmacShaKeyFor(Base64.getDecoder().decode(SECRET));

    // Token validity: 1 day
    private static final long EXPIRATION_TIME = 86400000;

    // ✅ Generate JWT Token
    public String generateToken(UserDetails userDetails, String role) {
        String subject = role + ":" + userDetails.getUsername(); // e.g. MERCHANT:smeharunnisa2000@gmail.com
        return Jwts.builder()
            .setSubject(subject)
            .claim("role", role)
            .setIssuedAt(new Date())
            .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 24))
            .signWith(SignatureAlgorithm.HS512, SECRET_KEY)
            .compact();
    }


    // ✅ Extract Username
    public String extractUsername(String token) {
        return extractAllClaims(token).getSubject();
    }

    // ✅ Extract Claims
    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(SECRET_KEY)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String subject = extractUsername(token); // e.g. MERCHANT:smeharunnisa2000@gmail.com
        final String email = subject.contains(":") ? subject.split(":", 2)[1] : subject;
        return (email.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }


    private boolean isTokenExpired(String token) {
        return extractAllClaims(token).getExpiration().before(new Date());
    }
}
