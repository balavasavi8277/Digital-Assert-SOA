package com.digitalasset.asset;

import com.digitalasset.asset.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.*;

class AssetJwtServiceTest {
    private JwtService jwt;

    @BeforeEach
    void setUp() {
        jwt = new JwtService();
        ReflectionTestUtils.setField(jwt, "secret", "Review2JwtTestSecretKeyMustBeAtLeastThirtyTwoBytes");
    }

    @Test
    void acceptsValidSignedTokenAndReadsRole() {
        String token = jwtTokenForTest();
        assertThat(jwt.extractUsername(token)).isEqualTo("asset-user");
        assertThat(jwt.extractRole(token)).isEqualTo("USER");
    }

    @Test
    void expiredTokenIsRejected() {
        java.util.Date past = new java.util.Date(System.currentTimeMillis() - 120000);
        String expired = io.jsonwebtoken.Jwts.builder().subject("asset-user").claim("role", "USER")
            .issuedAt(past).expiration(new java.util.Date(past.getTime() + 1000))
            .signWith(io.jsonwebtoken.security.Keys.hmacShaKeyFor(
                "Review2JwtTestSecretKeyMustBeAtLeastThirtyTwoBytes".getBytes(java.nio.charset.StandardCharsets.UTF_8)))
            .compact();
        assertThatThrownBy(() -> jwt.extractUsername(expired))
            .isInstanceOf(io.jsonwebtoken.ExpiredJwtException.class);
    }

    private String jwtTokenForTest() {
        java.util.Date now = new java.util.Date();
        return io.jsonwebtoken.Jwts.builder().subject("asset-user").claim("role", "USER")
            .issuedAt(now).expiration(new java.util.Date(now.getTime() + 60000))
            .signWith(io.jsonwebtoken.security.Keys.hmacShaKeyFor(
                "Review2JwtTestSecretKeyMustBeAtLeastThirtyTwoBytes".getBytes(java.nio.charset.StandardCharsets.UTF_8)))
            .compact();
    }
}
