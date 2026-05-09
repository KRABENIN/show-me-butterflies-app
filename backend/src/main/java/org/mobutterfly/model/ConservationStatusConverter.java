package org.mobutterfly.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Converter(autoApply = true)
public class ConservationStatusConverter implements AttributeConverter<ConservationStatus, String> {

    private static final Logger log = LoggerFactory.getLogger(ConservationStatusConverter.class);

    @Override
    public String convertToDatabaseColumn(ConservationStatus attribute) {
        if (attribute == null) return null;
        return attribute.name().replace('_', ' '); // e.g. Very_Rare -> "Very Rare"
    }

    @Override
    public ConservationStatus convertToEntityAttribute(String dbData) {
        if (dbData == null) return null;
        String normalized = dbData.trim().replace(' ', '_');
        try {
            return ConservationStatus.valueOf(normalized);
        } catch (IllegalArgumentException e) {
            log.warn("Unknown ConservationStatus value in database: '{}' — returning null", dbData);
            return null;
        }
    }
}