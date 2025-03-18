package com.s4shibam.tudu.config;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import javax.crypto.SecretKey;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

/**
 * JWT utility backed by the jjwt library.
 *
 * Token lifecycle:
 * 1. Issued on login/register with the user's email as the subject.
 * 2. Sent by the client as {@code Authorization: Bearer <token>}.
 * 3. Validated per-request by JwtAuthenticationFilter.
 * 4. On success, the principal is loaded into the security context for the duration of the request.
 */
@Service
public class JwtService {

  private final JwtProperties jwtProperties;

  public JwtService(JwtProperties jwtProperties) {
    this.jwtProperties = jwtProperties;
  }

  public String generateToken(String subject) {
    Instant now = Instant.now();
    Instant expiresAt = now.plusMillis(jwtProperties.getExpirationMs());

    return Jwts.builder()
        .subject(subject)
        .issuedAt(Date.from(now))
        .expiration(Date.from(expiresAt))
        .signWith(getSigningKey())
        .compact();
  }

  public String extractSubject(String token) {
    return parseClaims(token).getSubject();
  }

  public boolean isTokenValid(String token, String expectedSubject) {
    Claims claims = parseClaims(token);

    return expectedSubject.equalsIgnoreCase(claims.getSubject())
        && claims.getExpiration().after(new Date());
  }

  private Claims parseClaims(String token) {
    try {
      return Jwts.parser()
          .verifyWith(getSigningKey())
          .build()
          .parseSignedClaims(token)
          .getPayload();
    } catch (JwtException | IllegalArgumentException exception) {
      throw new IllegalArgumentException("Invalid JWT token", exception);
    }
  }

  private SecretKey getSigningKey() {
    return Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8));
  }
}
