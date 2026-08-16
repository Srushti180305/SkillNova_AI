package com.skillnova.config;

import java.security.Key;
import java.util.Date;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

@Component  // makes this a Spring bean
public class JwtUtil {

    // reads jwt.secret from application.properties
    @Value("${jwt.secret}")
    private String secret;

    // reads jwt.expiration from application.properties
    @Value("${jwt.expiration}")
    private long expiration;

    // converts your secret string into a secure Key object
    // JWT library needs Key object, not plain String
    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    // JOB 1 — Create token
    // email goes IN → token string comes OUT
    public String generateToken(String email) {
        return Jwts.builder()
            .setSubject(email)          // store email inside token
            .setIssuedAt(new Date())    // current time = created time
            .setExpiration(new Date(    // current time + 24 hours = expiry
                System.currentTimeMillis() + expiration
            ))
            .signWith(                  // sign with secret key
                getSigningKey(), 
                SignatureAlgorithm.HS256
            )
            .compact();                 // build and return token string
    }

    // JOB 2 — Read email from token
    // token goes IN → email comes OUT
    public String extractEmail(String token) {
        return Jwts.parserBuilder()
            .setSigningKey(getSigningKey())  // use same key to open token
            .build()
            .parseClaimsJws(token)           // parse the token
            .getBody()                       // get payload
            .getSubject();                   // get email (subject)
    }

    // JOB 3 — Check if token is valid
    // token goes IN → true/false comes OUT
    public boolean validateToken(String token) {
        try {
            extractEmail(token);  // if this works → token is valid
            return true;
        } catch (Exception e) {
            return false;         // if any error → token is invalid
        }
    }
}