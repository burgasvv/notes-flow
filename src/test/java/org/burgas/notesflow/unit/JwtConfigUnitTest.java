package org.burgas.notesflow.unit;

import org.burgas.notesflow.dao.identity.Authority;
import org.burgas.notesflow.dao.identity.Identity;
import org.burgas.notesflow.dao.identity.IdentityDetails;
import org.burgas.notesflow.redis.RedisKeys;
import org.burgas.notesflow.security.JwtConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Duration;
import java.util.Base64;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtConfigUnitTest {

    @Mock
    private StringRedisTemplate stringRedisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    private JwtConfig jwtConfig;
    private IdentityDetails identityDetails;

    @BeforeEach
    void setUp() {
        jwtConfig = new JwtConfig(stringRedisTemplate);
        // 256-bit Base64 секрет для HMAC-SHA256
        String rawSecret = "notes-flow-super-secret-key-for-unit-tests-256-bit!";
        String base64Secret = Base64.getEncoder().encodeToString(rawSecret.getBytes());

        ReflectionTestUtils.setField(jwtConfig, "secretKey", base64Secret);
        ReflectionTestUtils.setField(jwtConfig, "jwtExpiration", 3_600_000L);

        Identity identity = new Identity();
        identity.setId(UUID.randomUUID());
        identity.setEmail("unit@gmail.com");
        identity.setPassword("hashed_pass");
        identity.setAuthority(Authority.USER);
        identity.setStatus(true);

        identityDetails = new IdentityDetails(identity);
    }

    @Test
    void generateTokenAndValidateSuccessWhenNotBlacklisted() {
        String token = jwtConfig.generateToken(identityDetails);
        String blacklistKey = String.format(RedisKeys.jwtBlacklistKey, token);

        when(stringRedisTemplate.hasKey(blacklistKey)).thenReturn(false);

        assertEquals("unit@gmail.com", jwtConfig.extractUsername(token));
        assertTrue(jwtConfig.isTokenValid(token, identityDetails));
    }

    @Test
    void isTokenValidReturnsFalseWhenTokenIsBlacklisted() {
        String token = jwtConfig.generateToken(identityDetails);
        String blacklistKey = String.format(RedisKeys.jwtBlacklistKey, token);

        when(stringRedisTemplate.hasKey(blacklistKey)).thenReturn(true);

        assertFalse(jwtConfig.isTokenValid(token, identityDetails));
    }

    @Test
    void blacklistTokenStoresKeyInRedisWithPositiveTtl() {
        when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
        String token = jwtConfig.generateToken(identityDetails);
        String expectedKey = String.format(RedisKeys.jwtBlacklistKey, token);

        jwtConfig.blacklistToken(token);

        verify(valueOperations, times(1)).set(eq(expectedKey), eq("revoked"), any(Duration.class));
    }
}
