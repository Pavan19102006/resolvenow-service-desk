package com.resolvenow.auth.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pure Unit Test suite for JwtUtil token generation, parsing, and cryptographic verification.
 */
@DisplayName("JwtUtil Cryptographic Token Unit Tests")
class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
    }

    @Nested
    @DisplayName("Token Generation & Claims Parsing")
    class TokenGenerationAndParsing {

        @Test
        @DisplayName("Should generate signed, non-null JWT token with valid structure")
        void testGenerateToken_Valid() {
            String token = jwtUtil.generateToken("john");

            assertNotNull(token);
            assertFalse(token.isBlank());
            // JWT format: header.payload.signature
            assertEquals(3, token.split("\\.").length);
        }

        @Test
        @DisplayName("Should accurately extract username from generated token")
        void testExtractUsername_MatchesSubject() {
            String token = jwtUtil.generateToken("sarah_staff");
            String username = jwtUtil.extractUsername(token);

            assertEquals("sarah_staff", username);
        }
    }

    @Nested
    @DisplayName("Token Validation")
    class TokenValidation {

        @Test
        @DisplayName("Should return true when validating token against matching user details")
        void testValidateToken_MatchingUser_ReturnsTrue() {
            String token = jwtUtil.generateToken("admin");
            UserDetails userDetails = new User("admin", "admin123", Collections.emptyList());

            boolean isValid = jwtUtil.validateToken(token, userDetails);

            assertTrue(isValid);
        }

        @Test
        @DisplayName("Should return false when validating token against different user")
        void testValidateToken_DifferentUser_ReturnsFalse() {
            String token = jwtUtil.generateToken("john");
            UserDetails userDetails = new User("hacker", "pass", Collections.emptyList());

            boolean isValid = jwtUtil.validateToken(token, userDetails);

            assertFalse(isValid);
        }
    }
}
