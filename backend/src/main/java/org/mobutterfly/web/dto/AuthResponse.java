package org.mobutterfly.web.dto;

import lombok.Builder;
import lombok.Value;

import java.util.UUID;

/**
 * Response DTO for authentication (login/register).
 */
@Value
@Builder
public class AuthResponse {
    UUID userId;
    String email;
    String token;
    String tokenType;
}
