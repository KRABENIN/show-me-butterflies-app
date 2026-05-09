package org.mobutterfly.web.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Wrapper for idempotent create-or-get operations.
 * Indicates whether the entity was newly created or already existed.
 */
@Getter
@AllArgsConstructor
public class CreateOrGetResult<T> {
    private final T entity;
    private final boolean created;
    
    public static <T> CreateOrGetResult<T> created(T entity) {
        return new CreateOrGetResult<>(entity, true);
    }
    
    public static <T> CreateOrGetResult<T> existing(T entity) {
        return new CreateOrGetResult<>(entity, false);
    }
}
