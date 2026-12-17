package com.jobportalapplication.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    @Test
    void generatesAndValidatesJwtToken() {
        JwtService jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secret", "0123456789abcdef0123456789abcdef");
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", 3600000L);

        UserDetails user = User.withUsername("alice@example.com")
                .password("encoded")
                .roles("APPLICANT")
                .build();

        String token = jwtService.generateToken(user);

        assertNotNull(token);
        assertEquals("alice@example.com", jwtService.extractUsername(token));
        assertTrue(jwtService.isTokenValid(token, user));
    }

    @Test
    void throwsWhenSecretMissingOrTooShort() {
        JwtService jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secret", "short-secret");
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", 3600000L);

        UserDetails user = User.withUsername("alice@example.com")
                .password("encoded")
                .roles("APPLICANT")
                .build();

        assertThrows(IllegalStateException.class, () -> jwtService.generateToken(user));
    }
}
