package com.oms.security;

import com.oms.config.SecurityConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests for CORS behaviour using MockMvc with a standalone setup.
 *
 * The CorsFilter is built directly from SecurityConfig.corsConfigurationSource()
 * so no full Spring context or database is required.
 *
 * Covers:
 *  1. OPTIONS preflight from https://admin.lensbox.vn → Access-Control-Allow-Origin present
 *  2. GET from https://admin.lensbox.vn → Access-Control-Allow-Origin present
 *  3. GET from http://localhost:4200 → Access-Control-Allow-Origin preserved
 *  4. GET from https://evil.com → NO Access-Control-Allow-Origin header
 *
 * Validates: Requirements 2.1, 2.2, 3.1, 3.2
 */
class CorsIntegrationTest {

    /** Minimal controller so MockMvc has an endpoint to dispatch to. */
    @RestController
    static class PingController {
        @GetMapping("/api/v1/ping")
        public String ping() {
            return "ok";
        }
    }

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        // Build CorsFilter from the real SecurityConfig (null JwtAuthFilter is safe
        // because corsConfigurationSource() does not use it).
        SecurityConfig securityConfig = new SecurityConfig(null);
        CorsConfigurationSource source = securityConfig.corsConfigurationSource();
        CorsFilter corsFilter = new CorsFilter(source);

        mockMvc = MockMvcBuilders
                .standaloneSetup(new PingController())
                .addFilter(corsFilter)
                .build();
    }

    // -------------------------------------------------------------------------
    // Test 1 — OPTIONS preflight from production origin
    // Validates: Requirements 2.1, 2.2
    // -------------------------------------------------------------------------

    @Test
    void preflight_fromProductionOrigin_returnsAllowOriginHeader() throws Exception {
        mockMvc.perform(options("/api/v1/ping")
                        .header(HttpHeaders.ORIGIN, "https://admin.lensbox.vn")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, HttpMethod.GET.name()))
                .andExpect(status().isOk())
                .andExpect(header().string(
                        HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN,
                        "https://admin.lensbox.vn"
                ));
    }

    // -------------------------------------------------------------------------
    // Test 2 — Actual GET from production origin
    // Validates: Requirements 2.1, 2.2
    // -------------------------------------------------------------------------

    @Test
    void get_fromProductionOrigin_returnsAllowOriginHeader() throws Exception {
        mockMvc.perform(get("/api/v1/ping")
                        .header(HttpHeaders.ORIGIN, "https://admin.lensbox.vn"))
                .andExpect(status().isOk())
                .andExpect(header().string(
                        HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN,
                        "https://admin.lensbox.vn"
                ));
    }

    // -------------------------------------------------------------------------
    // Test 3 — GET from localhost (preservation)
    // Validates: Requirements 3.1
    // -------------------------------------------------------------------------

    @Test
    void get_fromLocalhostOrigin_returnsAllowOriginHeader() throws Exception {
        mockMvc.perform(get("/api/v1/ping")
                        .header(HttpHeaders.ORIGIN, "http://localhost:4200"))
                .andExpect(status().isOk())
                .andExpect(header().string(
                        HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN,
                        "http://localhost:4200"
                ));
    }

    // -------------------------------------------------------------------------
    // Test 4 — GET from unknown origin (preservation — must be rejected)
    // Validates: Requirements 3.2
    // -------------------------------------------------------------------------

    @Test
    void get_fromUnknownOrigin_hasNoAllowOriginHeader() throws Exception {
        mockMvc.perform(get("/api/v1/ping")
                        .header(HttpHeaders.ORIGIN, "https://evil.com"))
                .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));
    }
}
