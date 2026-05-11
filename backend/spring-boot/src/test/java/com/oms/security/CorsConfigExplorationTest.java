package com.oms.security;

import com.oms.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Bug Condition Exploration Test for CORS Production Origin
 *
 * Validates: Requirements 1.1, 1.2 (bugfix.md)
 *
 * EXPECTED OUTCOME ON UNFIXED CODE: Tests FAIL
 * This failure confirms the bug exists — SecurityConfig only allows http://localhost:4200,
 * so https://admin.lensbox.vn is not in the allowed origins list.
 *
 * EXPECTED OUTCOME ON FIXED CODE: Tests PASS
 * This success confirms the bug is fixed — https://admin.lensbox.vn is now allowed.
 */
class CorsConfigExplorationTest {

    /**
     * Instantiate SecurityConfig directly (no Spring context needed) and verify
     * that corsConfigurationSource() includes https://admin.lensbox.vn in its
     * allowed origins.
     *
     * On unfixed code: allowed origins = ["http://localhost:4200"] only → assertion FAILS.
     * On fixed code:   allowed origins includes "https://admin.lensbox.vn" → assertion PASSES.
     */
    @Test
    void productionOriginShouldBeInAllowedOrigins() {
        // Arrange — build SecurityConfig without a real JwtAuthFilter (null is fine for unit test)
        SecurityConfig config = new SecurityConfig(null);
        CorsConfigurationSource source = config.corsConfigurationSource();

        // Act — resolve CORS config for a request from the production origin
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/v1/products");
        request.addHeader("Origin", "https://admin.lensbox.vn");

        CorsConfiguration corsConfig = source.getCorsConfiguration(request);

        // Assert — the production origin must be present in the allowed origins list
        assertNotNull(corsConfig, "CorsConfiguration should not be null for /api/v1/products");
        assertNotNull(corsConfig.getAllowedOrigins(),
                "Allowed origins list should not be null");
        assertTrue(
                corsConfig.getAllowedOrigins().contains("https://admin.lensbox.vn"),
                "Expected https://admin.lensbox.vn to be in allowed origins, but it was not. " +
                "Actual allowed origins: " + corsConfig.getAllowedOrigins()
        );
    }

    /**
     * Verify that the CORS configuration resolves a non-null config for a preflight
     * OPTIONS request from the production origin, and that the origin is allowed.
     *
     * On unfixed code: https://admin.lensbox.vn is absent → assertion FAILS.
     */
    @Test
    void productionOriginPreflightShouldBeAllowed() {
        SecurityConfig config = new SecurityConfig(null);
        CorsConfigurationSource source = config.corsConfigurationSource();

        MockHttpServletRequest request = new MockHttpServletRequest("OPTIONS", "/api/v1/auth/login");
        request.addHeader("Origin", "https://admin.lensbox.vn");
        request.addHeader("Access-Control-Request-Method", "POST");

        CorsConfiguration corsConfig = source.getCorsConfiguration(request);

        assertNotNull(corsConfig, "CorsConfiguration should not be null for OPTIONS preflight");
        assertNotNull(corsConfig.getAllowedOrigins(), "Allowed origins list should not be null");
        assertTrue(
                corsConfig.getAllowedOrigins().contains("https://admin.lensbox.vn"),
                "Expected https://admin.lensbox.vn to be allowed for preflight, but it was not. " +
                "Actual allowed origins: " + corsConfig.getAllowedOrigins()
        );
    }
}
