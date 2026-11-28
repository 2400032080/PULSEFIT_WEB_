
package com.pulsefit.auth.util;

import java.security.MessageDigest;

import java.util.HexFormat;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {

    private final SecretKey key;

    public JwtUtil(
            @Value("${jwt.secret}") String secret) {

        this.key = Keys.hmacShaKeyFor(
                secret.getBytes(StandardCharsets.UTF_8)
        );
        try {
            String fingerprint = HexFormat.of().formatHex(
                MessageDigest.getInstance("SHA-256")
                    .digest(key.getEncoded())
            );
            System.out.println("AUTH JWT fingerprint: " + fingerprint);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
        
        System.out.println(
        	    "AUTH JWT key loaded. Key length: "
        	    + key.getEncoded().length + " bytes"
        	);
        
    }

    public String generateToken(
            Long userId, String email, String role) {

        return Jwts.builder()
                .subject(email)
                .claim("userId", userId)
                .claim("role", role)
                .issuedAt(new Date())
                .expiration(new Date(
                        System.currentTimeMillis() + 1000 * 60 * 60
                ))
                .signWith(key)
                .compact();
    }

    public SecretKey getKey() {
        return key;
    }
}
