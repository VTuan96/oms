package com.oms.security;

import com.oms.config.SecurityConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for SecurityConfig.corsConfigurationSource().
 *
 * Property 1 (fix check)   — Validates: Requirements 2.1, 2.2
 * Property 2 (preservation) — Validates: Requirements 3.1, 3.2, 3.3
 *
 * No Spring context is needed; SecurityConfig is instantiated directly with null
 * for JwtAuthFilter because corsConfigurationSource() does not use it.
 */
class CorsConfigTest {

    private CorsConfigurationSource source;

    @BeforeEach
    void setUp() {
        SecurityConfig config = new SecurityConfig(null);
        source = config.corsConfigurationSource();
    }

    // -------------------------------------------------------------------------
    // Property 1 — Bug Condition: production origin must be allowed
    // Validates: Requirements 2.1, 2.2
    // -------------------------------------------------------------------------

    /**
     * Test 1 — https://admin.lensbox.vn is present in the allowed origins list.
     */
    @Test
    void productionOriginIsInAllowedOrigins() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/products");
        request.addHeader("Origin", "https://admin.lensbox.vn");

        CorsConfiguration corsConfig = source.getCorsConfiguration(request);

        assertNotNull(corsConfig, "CorsConfiguration must not be null");
        assertNotNull(corsConfig.getAllowedOrigins(), "Allowed origins must not be null");
        assertTrue(
                corsConfig.getAllowedOrigins().contains("https://admin.lensbox.vn"),
                "https://admin.lensbox.vn must be in allowed origins; actual: "
                        + corsConfig.getAllowedOrigins()
        );
    }

    /**
     * Test 2 — A preflight OPTIONS request from https://admin.lensbox.vn resolves
     * a CorsConfiguration that includes the production origin.
     */
    @Test
    void productionOriginPreflightResolvesAllowedConfig() {
        MockHttpServletRequest request = new MockHttpServletRequest("OPTIONS", "/api/v1/auth/login");
        request.addHeader("Origin", "https://admin.lensbox.vn");
        request.addHeader("Access-Control-Request-Method", "POST");

        CorsConfiguration corsConfig = source.getCorsConfiguration(request);

        assertNotNull(corsConfig, "CorsConfiguration must not be null for OPTIONS preflight");
        assertNotNull(corsConfig.getAllowedOrigins(), "Allowed origins must not be null");
        assertTrue(
                corsConfig.getAllowedOrigins().contains("https://admin.lensbox.vn"),
                "https://admin.lensbox.vn must be allowed for preflight; actual: "
                        + corsConfig.getAllowedOrigins()
        );
    }

    // -------------------------------------------------------------------------
    // Property 2 — Preservation: existing behaviour must be unchanged
    // Validates: Requirements 3.1, 3.2, 3.3
    // -------------------------------------------------------------------------

    /**
     * Test 3 — http://localhost:4200 is still present in the allowed origins list.
     */
    @Test
    void localhostOriginIsStillAllowed() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/products");
        request.addHeader("Origin", "http://localhost:4200");

        CorsConfiguration corsConfig = source.getCorsConfiguration(request);

        assertNotNull(corsConfig, "CorsConfiguration must not be null");
        assertNotNull(corsConfig.getAllowedOrigins(), "Allowed origins must not be null");
        assertTrue(
                corsConfig.getAllowedOrigins().contains("http://localhost:4200"),
                "http://localhost:4200 must still be in allowed origins; actual: "
                        + corsConfig.getAllowedOrigins()
        );
    }

    /**
     * Test 4 — An unknown origin (https://evil.com) is NOT in the allowed origins list.
     */
    @Test
    void unknownOriginIsNotAllowed() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/products");
        request.addHeader("Origin", "https://evil.com");

        CorsConfiguration corsConfig = source.getCorsConfiguration(request);

        assertNotNull(corsConfig, "CorsConfiguration must not be null");
        List<String> allowedOrigins = corsConfig.getAllowedOrigins();
        assertNotNull(allowedOrigins, "Allowed origins must not be null");
        assertFalse(
                allowedOrigins.contains("https://evil.com"),
                "https://evil.com must NOT be in allowed origins; actual: " + allowedOrigins
        );
    }

    /**
     * Test 5 — Allowed HTTP methods are exactly [GET, POST, PUT, PATCH, DELETE, OPTIONS].
     */
    @Test
    void allowedMethodsAreUnchanged() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/products");

        CorsConfiguration corsConfig = source.getCorsConfiguration(request);

        assertNotNull(corsConfig, "CorsConfiguration must not be null");
        List<String> methods = corsConfig.getAllowedMethods();
        assertNotNull(methods, "Allowed methods must not be null");
        assertEquals(
                List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"),
                methods,
                "Allowed methods must be exactly [GET, POST, PUT, PATCH, DELETE, OPTIONS]; actual: " + methods
        );
    }

    /**
     * Test 6 — allowCredentials is true.
     */
    @Test
    void allowCredentialsIsTrue() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/products");

        CorsConfiguration corsConfig = source.getCorsConfiguration(request);

        assertNotNull(corsConfig, "CorsConfiguration must not be null");
        assertTrue(
                Boolean.TRUE.equals(corsConfig.getAllowCredentials()),
                "allowCredentials must be true; actual: " + corsConfig.getAllowCredentials()
        );
    }
}
