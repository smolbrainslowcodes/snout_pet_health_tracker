package com.pethealthtracker.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.List;

@Configuration
public class CorsConfig {

    @Bean
    public CorsFilter corsFilter() {

        CorsConfiguration config = new CorsConfiguration();

        // ── Allowed Origins ────────────────────────────────────
        // JavaFX apps don't have a true "origin" header like browsers,
        // but we allow both localhost variants for HTTP client calls
        config.setAllowedOrigins(List.of(
                "http://localhost",
                "http://localhost:8080",
                "http://127.0.0.1"
        ));

        // ── Allowed Methods ────────────────────────────────────
        config.setAllowedMethods(List.of(
                "GET",
                "POST",
                "PUT",
                "DELETE",
                "OPTIONS"
        ));

        // ── Allowed Headers ────────────────────────────────────
        config.setAllowedHeaders(List.of(
                "Origin",
                "Content-Type",
                "Accept",
                "Authorization",
                "X-Requested-With"
        ));

        // ── Exposed Headers ────────────────────────────────────
        config.setExposedHeaders(List.of(
                "Content-Type",
                "Authorization"
        ));

        // ── Other Settings ─────────────────────────────────────
        config.setAllowCredentials(true);
        config.setMaxAge(3600L); // Cache preflight for 1 hour

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", config);

        return new CorsFilter(source);
    }
}
