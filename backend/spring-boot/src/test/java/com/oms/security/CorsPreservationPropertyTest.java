package com.oms.security;

import com.oms.config.SecurityConfig;
import net.jqwik.api.*;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Property-based tests for SecurityConfig.corsConfigurationSource() using jqwik.
 *
 * **Validates: Property 2 / Requirements 3.1, 3.2, 3.3**
 *
 * These tests verify preservation properties: that only the two expected origins
 * are allowed, that allowed methods remain unchanged, and that allowCredentials
 * remains true across arbitrary inputs.
 */
class CorsPreservationPropertyTest {

    /**
     * Property 1: For any arbitrary string that is NOT http://localhost:4200 and
     * NOT https://admin.lensbox.vn, it should NOT be in the allowed origins list.
     *
     * This ensures no accidental over-permissiveness or wildcard configurations.
     *
     * **Validates: Property 2 / Requirements 3.1, 3.2, 3.3**
     */
    @Property
    void onlyTwoExpectedOriginsAreAllowed(@ForAll String origin) {
        // Filter out the two allowed origins
        Assume.that(!origin.equals("http://localhost:4200"));
        Assume.that(!origin.equals("https://admin.lensbox.vn"));

        // Instantiate SecurityConfig and get CORS configuration
        SecurityConfig config = new SecurityConfig(null);
        CorsConfigurationSource source = config.corsConfigurationSource();

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/products");
        request.addHeader("Origin", origin);

        CorsConfiguration corsConfig = source.getCorsConfiguration(request);

        assertNotNull(corsConfig, "CorsConfiguration must not be null");
        List<String> allowedOrigins = corsConfig.getAllowedOrigins();
        assertNotNull(allowedOrigins, "Allowed origins must not be null");

        // Assert that the arbitrary origin is NOT in the allowed list
        assertFalse(
                allowedOrigins.contains(origin),
                "Origin '" + origin + "' must NOT be in allowed origins; actual: " + allowedOrigins
        );

        // Additionally verify that only the two expected origins are present
        assertEquals(
                2,
                allowedOrigins.size(),
                "Allowed origins must contain exactly 2 entries; actual: " + allowedOrigins
        );
        assertTrue(
                allowedOrigins.contains("http://localhost:4200"),
                "http://localhost:4200 must be in allowed origins"
        );
        assertTrue(
                allowedOrigins.contains("https://admin.lensbox.vn"),
                "https://admin.lensbox.vn must be in allowed origins"
        );
    }

    /**
     * Property 2: The allowed methods set is always exactly
     * {GET, POST, PUT, PATCH, DELETE, OPTIONS} regardless of input.
     *
     * **Validates: Property 2 / Requirements 3.1, 3.2, 3.3**
     */
    @Property
    void allowedMethodsAreAlwaysUnchanged(@ForAll String arbitraryInput) {
        SecurityConfig config = new SecurityConfig(null);
        CorsConfigurationSource source = config.corsConfigurationSource();

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/products");
        // Use arbitrary input as origin to test across different inputs
        request.addHeader("Origin", arbitraryInput);

        CorsConfiguration corsConfig = source.getCorsConfiguration(request);

        assertNotNull(corsConfig, "CorsConfiguration must not be null");
        List<String> methods = corsConfig.getAllowedMethods();
        assertNotNull(methods, "Allowed methods must not be null");

        // Verify the exact set of allowed methods
        assertEquals(
                List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"),
                methods,
                "Allowed methods must always be exactly [GET, POST, PUT, PATCH, DELETE, OPTIONS]; actual: " + methods
        );
    }

    /**
     * Property 3: allowCredentials is always true regardless of input.
     *
     * **Validates: Property 2 / Requirements 3.1, 3.2, 3.3**
     */
    @Property
    void allowCredentialsIsAlwaysTrue(@ForAll String arbitraryInput) {
        SecurityConfig config = new SecurityConfig(null);
        CorsConfigurationSource source = config.corsConfigurationSource();

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/products");
        request.addHeader("Origin", arbitraryInput);

        CorsConfiguration corsConfig = source.getCorsConfiguration(request);

        assertNotNull(corsConfig, "CorsConfiguration must not be null");
        assertTrue(
                Boolean.TRUE.equals(corsConfig.getAllowCredentials()),
                "allowCredentials must always be true; actual: " + corsConfig.getAllowCredentials()
        );
    }
}
