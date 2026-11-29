package com.digitalasset.user;

import com.digitalasset.user.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.*;

class JwtServiceTest {
    private JwtService jwt;

    @BeforeEach
    void setUp() {
        jwt = new JwtService();
        ReflectionTestUtils.setField(jwt, "secret", "Review2JwtTestSecretKeyMustBeAtLeastThirtyTwoBytes");
    }

    @Test
    void generatedTokenContainsSubjectAndRole() {
        String token = jwt.generateToken("alice", "ADMIN");
        assertThat(jwt.extractUsername(token)).isEqualTo("alice");
        assertThat(jwt.extractRole(token)).isEqualTo("ADMIN");
    }

    @Test
    void expiredTokenIsRejected() {
        java.util.Date past = new java.util.Date(System.currentTimeMillis() - 120000);
        String expired = io.jsonwebtoken.Jwts.builder().subject("alice").claim("role", "USER")
            .issuedAt(past).expiration(new java.util.Date(past.getTime() + 1000))
            .signWith(io.jsonwebtoken.security.Keys.hmacShaKeyFor(
                "Review2JwtTestSecretKeyMustBeAtLeastThirtyTwoBytes".getBytes(java.nio.charset.StandardCharsets.UTF_8)))
            .compact();
        assertThatThrownBy(() -> jwt.extractUsername(expired))
            .isInstanceOf(io.jsonwebtoken.ExpiredJwtException.class);
    }

    @Test
    void tamperedTokenIsRejected() {
        String token = jwt.generateToken("alice", "USER");
        String tampered = token.substring(0, token.length() - 2) + "xx";
        assertThatThrownBy(() -> jwt.extractUsername(tampered)).isInstanceOf(RuntimeException.class);
    }
}
