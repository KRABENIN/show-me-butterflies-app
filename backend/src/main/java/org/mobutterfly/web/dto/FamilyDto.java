package org.mobutterfly.web.dto;

public record FamilyDto(
        Long id,
        String familyName,
        String commonName,
        String description
) {}