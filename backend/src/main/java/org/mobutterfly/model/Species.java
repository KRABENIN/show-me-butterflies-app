package org.mobutterfly.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;


import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "species")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"family", "parentSpecies"})
@EqualsAndHashCode(exclude = {"family", "parentSpecies"})
public class Species {

    @Id
    @GeneratedValue
    @UuidGenerator
    private UUID id;

    @Column(name = "common_name", nullable = false)
    private String commonName;

    @Column(name = "scientific_name", nullable = false)
    private String scientificName;

    @Convert(converter = ConservationStatusConverter.class)
    @Column(name = "conservation_status")
    private ConservationStatus conservationStatus;

    @Column(name = "is_species_of_greatest_concern")
    private Boolean speciesOfGreatestConcern;

    @Column(name = "wingspan_min_mm")
    private Integer wingspanMinMm;

    @Column(name = "wingspan_max_mm")
    private Integer wingspanMaxMm;

    @Column(name = "flight_period_start")
    private Integer flightPeriodStart;

    @Column(name = "flight_period_end")
    private Integer flightPeriodEnd;

    @Column(name = "broods_per_year")
    private Integer broodsPerYear;

    @Column(name = "field_identification_notes", columnDefinition = "text")
    private String fieldIdentificationNotes;

    @Column(name = "habitat_notes", columnDefinition = "text")
    private String habitatNotes;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "family_id", nullable = false)
    private ButterflyFamily family;

    // DB default now(); we don't set it from code
    @Column(name = "created_at", updatable = false, insertable = false)
    private Instant createdAt;

    // ── Morph / variant support (V21 migration) ──────────────────────────

    /** True when this row is a placeholder parent grouping morphs but is not itself observable. */
    @Column(name = "is_placeholder", nullable = false)
    @Builder.Default
    private Boolean isPlaceholder = false;

    /** True when this row represents a named morph, seasonal form, or subspecies. */
    @Column(name = "is_morph", nullable = false)
    @Builder.Default
    private Boolean isMorph = false;

    /**
     * The canonical parent species. Null for normal species rows.
     * Self-referential FK – must use lazy fetch to avoid N+1.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_species_id")
    private Species parentSpecies;

    /**
     * One of: 'color', 'seasonal', 'sexual', 'subspecies'.
     * Null for normal (non-morph) species rows.
     */
    @Column(name = "morph_type", length = 30)
    private String morphType;
}