package com.example.trainerworkloadservice.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil("mySuperSecretKeyForJwtGenerationThatShouldBeLongEnough12345", 3600000);
    }

    @Test
    void generateAndValidateToken() {
        String token = jwtUtil.generateToken("service-user");

        assertThat(jwtUtil.validateToken(token)).isTrue();
        assertThat(jwtUtil.extractUsername(token)).isEqualTo("service-user");
    }

    @Test
    void invalidTokenIsRejected() {
        assertThat(jwtUtil.validateToken("invalid.token.value")).isFalse();
    }
}
