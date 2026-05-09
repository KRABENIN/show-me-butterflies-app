package org.mobutterfly.model;

public enum ConservationStatus {
    Stable,
    Uncommon,
    Rare,
    Very_Rare,        // maps "Very Rare"
    Extirpated,
    Immigrant,
    Special_Concern,  // maps "Special Concern"
    Threatened,
    Endangered;

    public static ConservationStatus fromDb(String raw) {
        if (raw == null) return null;
        return ConservationStatus.valueOf(raw.trim().replace(' ', '_'));
    }

    public String toDb() {
        return this.name().replace('_', ' ');
    }
}