package com.gateway.utils;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtils {

	private final Key signingKey;
	private final long expirationMs;

	public JwtUtils(
			@Value("${jwt.secret:food_delivery_backend_with_spring_boot_microservices}") String secretKey,
			@Value("${jwt.expiration-ms:3600000}") long expirationMs) {
		this.signingKey = Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
		this.expirationMs = expirationMs;
	}

	public String generateJwtToken(String username, String role) {
		long now = System.currentTimeMillis();
		return Jwts.builder()
				.setSubject(username)
				.claim("role", role)
				.setIssuedAt(new Date(now))
				.setExpiration(new Date(now + expirationMs))
				.signWith(signingKey, SignatureAlgorithm.HS256)
				.compact();
	}
}
