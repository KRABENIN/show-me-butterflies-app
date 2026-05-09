package org.mobutterfly.config;

import org.springframework.context.annotation.Configuration;

/**
 * Web MVC configuration.
 *
 * NOTE: CORS is handled entirely by SecurityConfig.corsConfigurationSource().
 * Defining addCorsMappings here would create a duplicate/conflicting configuration
 * because Spring Security's CorsConfigurationSource takes precedence for secured
 * endpoints and the two can produce inconsistent behaviour.
 */
@Configuration
public class WebConfig {
    // Intentionally empty — CORS is owned by SecurityConfig.
}
