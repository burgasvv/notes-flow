package org.burgas.notesflow.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.burgas.notesflow.dao.identity.IdentityDetails;
import org.burgas.notesflow.redis.RedisKeys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Duration;
import java.util.Date;
import java.util.Map;
import java.util.function.Function;

@Service
@RequiredArgsConstructor
public final class JwtConfig {

    @Value("${jwt.secret}")
    private String secretKey;

    @Value("${jwt.expiration}")
    private long jwtExpiration;

    public static final String SESSION_TOKEN_KEY = "JWT_TOKEN";

    private final StringRedisTemplate stringRedisTemplate;

    public String generateToken(IdentityDetails identityDetails) {
        Map<String, Object> extraClaims = Map.of(
                "identityId", identityDetails.getId().toString(),
                "authority", identityDetails.identity().getAuthority().name()
        );
        return Jwts.builder()
                .claims(extraClaims)
                .subject(identityDetails.getUsername())
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + jwtExpiration))
                .signWith(getSignInKey())
                .compact();
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return username.equals(userDetails.getUsername())
               && !isTokenExpired(token)
               && !isTokenBlacklisted(token);
    }

    public void blacklistToken(String token) {
        Date expiration = extractExpiration(token);
        long ttlMillis = expiration.getTime() - System.currentTimeMillis();
        if (ttlMillis > 0) {
            String key = String.format(RedisKeys.jwtBlacklistKey, token);
            stringRedisTemplate.opsForValue().set(key, "revoked", Duration.ofMillis(ttlMillis));
        }
    }

    private boolean isTokenBlacklisted(String token) {
        String key = String.format(RedisKeys.jwtBlacklistKey, token);
        return Boolean.TRUE.equals(stringRedisTemplate.hasKey(key));
    }

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSignInKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private SecretKey getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
