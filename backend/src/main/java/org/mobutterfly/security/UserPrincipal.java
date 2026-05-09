package org.mobutterfly.security;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.security.Principal;
import java.util.UUID;

/**
 * Holds authenticated user information extracted from JWT.
 */
@Getter
@AllArgsConstructor
public class UserPrincipal implements Principal {

    private final UUID userId;
    private final String email;

    @Override
    public String getName() {
        return email;
    }
}
