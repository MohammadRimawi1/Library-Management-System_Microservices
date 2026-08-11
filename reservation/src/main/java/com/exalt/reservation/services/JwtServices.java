package com.exalt.reservation.services;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;

/**
 * a class responsible for validating JWTs issued by the Identity service
 * this service never issues tokens itself, only verifies them
 * @author Mohammad Rimawi
 */
@Service
public class JwtServices {

    @Value("${reservation.jwt.secret}")
    private String secret;

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    /**
     * extracts the email (subject) from a token - throws if the token is invalid/expired
     * @param token
     * @return
     */
    public String extractEmail(String token) {
        return parseClaims(token).getSubject();
    }

    /**
     * extracts the role claim from a token
     * @param token
     * @return
     */
    public String extractRole(String token) {
        return parseClaims(token).get("role", String.class);
    }

    /**
     * extracts the borrowerId claim from a token - null for accounts with no linked borrower
     * @param token
     * @return
     */
    public String extractBorrowerId(String token) {
        return parseClaims(token).get("borrowerId", String.class);
    }

    /**
     * checks whether a token is valid (correctly signed and not expired)
     * @param token
     * @return
     */
    public boolean isValid(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Parses and validates a JWT token to extract its claims
     * @param token
     * @return
     */
    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}