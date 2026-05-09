-- V24: Seed documented morphs for Missouri butterfly species.
-- Uses ON CONFLICT (scientific_name) DO NOTHING so this is safe to run even if
-- some morphs were already inserted by a previous migration.
--
-- morph_type values:
--   'color'     – permanent genetic color variant
--   'seasonal'  – wet/dry-season or summer/winter form
--   'sexual'    – sex-limited dimorphism treated as a named form
--   'subspecies'– named geographic subspecies

-- ============================================================
-- COLOR MORPHS
-- ============================================================

-- Eastern Tiger Swallowtail – dark melanic female
INSERT INTO species (
    scientific_name, common_name, family_id,
    conservation_status, is_species_of_greatest_concern,
    wingspan_min_mm, wingspan_max_mm,
    flight_period_start, flight_period_end, broods_per_year,
    field_identification_notes, habitat_notes,
    is_morph, is_placeholder, parent_species_id, morph_type
)
SELECT
    'Papilio glaucus (dark form)',
    'Eastern Tiger Swallowtail – Dark Female Form',
    (SELECT id FROM butterfly_families WHERE family_name = 'Papilionidae'),
    'Stable', FALSE, 80, 140, 3, 10, 2,
    'Predominantly black female; blue iridescence on hindwing; mimics Pipevine Swallowtail.',
    'Deciduous forest, woodland edges, gardens, roadsides',
    TRUE, FALSE,
    (SELECT id FROM species WHERE scientific_name = 'Papilio glaucus'),
    'color'
WHERE EXISTS (SELECT 1 FROM species WHERE scientific_name = 'Papilio glaucus')
ON CONFLICT (scientific_name) DO NOTHING;

-- Clouded Sulphur – alba (white) female form
INSERT INTO species (
    scientific_name, common_name, family_id,
    conservation_status, is_species_of_greatest_concern,
    wingspan_min_mm, wingspan_max_mm,
    flight_period_start, flight_period_end, broods_per_year,
    field_identification_notes, habitat_notes,
    is_morph, is_placeholder, parent_species_id, morph_type
)
SELECT
    'Colias philodice (alba form)',
    'Clouded Sulphur – Alba (White) Female Form',
    (SELECT id FROM butterfly_families WHERE family_name = 'Pieridae'),
    'Stable', FALSE, 32, 54, 3, 11, 3,
    'White (not yellow) ground color; black border reduced; greenish-white below. Female only.',
    'Open fields, roadsides, clover and alfalfa fields',
    TRUE, FALSE,
    (SELECT id FROM species WHERE scientific_name = 'Colias philodice'),
    'color'
WHERE EXISTS (SELECT 1 FROM species WHERE scientific_name = 'Colias philodice')
ON CONFLICT (scientific_name) DO NOTHING;

-- Orange Sulphur – alba (white) female form
INSERT INTO species (
    scientific_name, common_name, family_id,
    conservation_status, is_species_of_greatest_concern,
    wingspan_min_mm, wingspan_max_mm,
    flight_period_start, flight_period_end, broods_per_year,
    field_identification_notes, habitat_notes,
    is_morph, is_placeholder, parent_species_id, morph_type
)
SELECT
    'Colias eurytheme (alba form)',
    'Orange Sulphur – Alba (White) Female Form',
    (SELECT id FROM butterfly_families WHERE family_name = 'Pieridae'),
    'Stable', FALSE, 35, 60, 3, 11, 3,
    'White female with faint orange overtone; orange spot in forewing cell; greenish-white below.',
    'Open fields, alfalfa and clover fields, roadsides',
    TRUE, FALSE,
    (SELECT id FROM species WHERE scientific_name = 'Colias eurytheme'),
    'color'
WHERE EXISTS (SELECT 1 FROM species WHERE scientific_name = 'Colias eurytheme')
ON CONFLICT (scientific_name) DO NOTHING;

-- Little Yellow – alba (white) female form
INSERT INTO species (
    scientific_name, common_name, family_id,
    conservation_status, is_species_of_greatest_concern,
    wingspan_min_mm, wingspan_max_mm,
    flight_period_start, flight_period_end, broods_per_year,
    field_identification_notes, habitat_notes,
    is_morph, is_placeholder, parent_species_id, morph_type
)
SELECT
    'Pyrisitia lisa (alba form)',
    'Little Yellow – Alba (White) Female Form',
    (SELECT id FROM butterfly_families WHERE family_name = 'Pieridae'),
    'Stable', FALSE, 25, 38, 4, 10, 3,
    'White ground color; reduced black forewing apex; pink cell spot absent. Female only.',
    'Open disturbed areas, roadsides, sandy fields',
    TRUE, FALSE,
    (SELECT id FROM species WHERE scientific_name = 'Pyrisitia lisa'),
    'color'
WHERE EXISTS (SELECT 1 FROM species WHERE scientific_name = 'Pyrisitia lisa')
ON CONFLICT (scientific_name) DO NOTHING;

-- Spicebush Swallowtail – blue-form female
INSERT INTO species (
    scientific_name, common_name, family_id,
    conservation_status, is_species_of_greatest_concern,
    wingspan_min_mm, wingspan_max_mm,
    flight_period_start, flight_period_end, broods_per_year,
    field_identification_notes, habitat_notes,
    is_morph, is_placeholder, parent_species_id, morph_type
)
SELECT
    'Papilio troilus (blue form)',
    'Spicebush Swallowtail – Blue Female Form',
    (SELECT id FROM butterfly_families WHERE family_name = 'Papilionidae'),
    'Stable', FALSE, 86, 115, 4, 9, 2,
    'Female with vivid turquoise-blue iridescence replacing green; mimics Pipevine Swallowtail.',
    'Deciduous woodland, forest edges, gardens',
    TRUE, FALSE,
    (SELECT id FROM species WHERE scientific_name = 'Papilio troilus'),
    'color'
WHERE EXISTS (SELECT 1 FROM species WHERE scientific_name = 'Papilio troilus')
ON CONFLICT (scientific_name) DO NOTHING;

-- Hackberry Emperor – pale spot variation
INSERT INTO species (
    scientific_name, common_name, family_id,
    conservation_status, is_species_of_greatest_concern,
    wingspan_min_mm, wingspan_max_mm,
    flight_period_start, flight_period_end, broods_per_year,
    field_identification_notes, habitat_notes,
    is_morph, is_placeholder, parent_species_id, morph_type
)
SELECT
    'Asterocampa celtis (pale spot form)',
    'Hackberry Emperor – Pale Spot Form',
    (SELECT id FROM butterfly_families WHERE family_name = 'Nymphalidae'),
    'Stable', FALSE, 40, 60, 5, 9, 2,
    'Reduced or absent brownish forewing eyespot; cream submarginal spots enlarged.',
    'Hackberry woodland, riparian forest, suburban areas with hackberry',
    TRUE, FALSE,
    (SELECT id FROM species WHERE scientific_name = 'Asterocampa celtis'),
    'color'
WHERE EXISTS (SELECT 1 FROM species WHERE scientific_name = 'Asterocampa celtis')
ON CONFLICT (scientific_name) DO NOTHING;

-- ============================================================
-- SEASONAL FORMS
-- ============================================================

-- Question Mark – summer form
INSERT INTO species (
    scientific_name, common_name, family_id,
    conservation_status, is_species_of_greatest_concern,
    wingspan_min_mm, wingspan_max_mm,
    flight_period_start, flight_period_end, broods_per_year,
    field_identification_notes, habitat_notes,
    is_morph, is_placeholder, parent_species_id, morph_type
)
SELECT
    'Polygonia interrogationis (summer form)',
    'Question Mark – Summer Form',
    (SELECT id FROM butterfly_families WHERE family_name = 'Nymphalidae'),
    'Stable', FALSE, 45, 67, 6, 9, 1,
    'Hindwing mostly black with violet margin; summer-brood adults.',
    'Woodland edges, orchards, streamsides',
    TRUE, FALSE,
    (SELECT id FROM species WHERE scientific_name = 'Polygonia interrogationis'),
    'seasonal'
WHERE EXISTS (SELECT 1 FROM species WHERE scientific_name = 'Polygonia interrogationis')
ON CONFLICT (scientific_name) DO NOTHING;

-- Question Mark – winter/spring form
INSERT INTO species (
    scientific_name, common_name, family_id,
    conservation_status, is_species_of_greatest_concern,
    wingspan_min_mm, wingspan_max_mm,
    flight_period_start, flight_period_end, broods_per_year,
    field_identification_notes, habitat_notes,
    is_morph, is_placeholder, parent_species_id, morph_type
)
SELECT
    'Polygonia interrogationis (winter form)',
    'Question Mark – Winter/Spring Form',
    (SELECT id FROM butterfly_families WHERE family_name = 'Nymphalidae'),
    'Stable', FALSE, 45, 67, 3, 5, 1,
    'Hindwing orange with dark margin; silver question-mark spot below. Overwinters as adult.',
    'Woodland edges, orchards, streamsides',
    TRUE, FALSE,
    (SELECT id FROM species WHERE scientific_name = 'Polygonia interrogationis'),
    'seasonal'
WHERE EXISTS (SELECT 1 FROM species WHERE scientific_name = 'Polygonia interrogationis')
ON CONFLICT (scientific_name) DO NOTHING;

-- Eastern Comma – summer form
INSERT INTO species (
    scientific_name, common_name, family_id,
    conservation_status, is_species_of_greatest_concern,
    wingspan_min_mm, wingspan_max_mm,
    flight_period_start, flight_period_end, broods_per_year,
    field_identification_notes, habitat_notes,
    is_morph, is_placeholder, parent_species_id, morph_type
)
SELECT
    'Polygonia comma (summer form)',
    'Eastern Comma – Summer Form',
    (SELECT id FROM butterfly_families WHERE family_name = 'Nymphalidae'),
    'Stable', FALSE, 38, 56, 6, 9, 1,
    'Hindwing mostly dark; smaller and darker than winter form.',
    'Woodland edges, streamsides, moist deciduous forest',
    TRUE, FALSE,
    (SELECT id FROM species WHERE scientific_name = 'Polygonia comma'),
    'seasonal'
WHERE EXISTS (SELECT 1 FROM species WHERE scientific_name = 'Polygonia comma')
ON CONFLICT (scientific_name) DO NOTHING;

-- Eastern Comma – winter/spring form
INSERT INTO species (
    scientific_name, common_name, family_id,
    conservation_status, is_species_of_greatest_concern,
    wingspan_min_mm, wingspan_max_mm,
    flight_period_start, flight_period_end, broods_per_year,
    field_identification_notes, habitat_notes,
    is_morph, is_placeholder, parent_species_id, morph_type
)
SELECT
    'Polygonia comma (winter form)',
    'Eastern Comma – Winter/Spring Form',
    (SELECT id FROM butterfly_families WHERE family_name = 'Nymphalidae'),
    'Stable', FALSE, 38, 56, 3, 5, 1,
    'Hindwing orange with dark border; silver comma mark below. Overwinters as adult.',
    'Woodland edges, streamsides, moist deciduous forest',
    TRUE, FALSE,
    (SELECT id FROM species WHERE scientific_name = 'Polygonia comma'),
    'seasonal'
WHERE EXISTS (SELECT 1 FROM species WHERE scientific_name = 'Polygonia comma')
ON CONFLICT (scientific_name) DO NOTHING;

-- Cabbage White – spring/fall (pale) form
INSERT INTO species (
    scientific_name, common_name, family_id,
    conservation_status, is_species_of_greatest_concern,
    wingspan_min_mm, wingspan_max_mm,
    flight_period_start, flight_period_end, broods_per_year,
    field_identification_notes, habitat_notes,
    is_morph, is_placeholder, parent_species_id, morph_type
)
SELECT
    'Pieris rapae (spring/fall form)',
    'Cabbage White – Spring/Fall (Pale) Form',
    (SELECT id FROM butterfly_families WHERE family_name = 'Pieridae'),
    'Stable', FALSE, 32, 47, 3, 5, 1,
    'Spring and late-fall adults paler; reduced black apical patch.',
    'Gardens, fields, roadsides, disturbed areas',
    TRUE, FALSE,
    (SELECT id FROM species WHERE scientific_name = 'Pieris rapae'),
    'seasonal'
WHERE EXISTS (SELECT 1 FROM species WHERE scientific_name = 'Pieris rapae')
ON CONFLICT (scientific_name) DO NOTHING;

-- ============================================================
-- SEXUAL DIMORPHISM
-- ============================================================

-- Cabbage White – female (two forewing spots vs male's one)
INSERT INTO species (
    scientific_name, common_name, family_id,
    conservation_status, is_species_of_greatest_concern,
    wingspan_min_mm, wingspan_max_mm,
    flight_period_start, flight_period_end, broods_per_year,
    field_identification_notes, habitat_notes,
    is_morph, is_placeholder, parent_species_id, morph_type
)
SELECT
    'Pieris rapae (female)',
    'Cabbage White – Female',
    (SELECT id FROM butterfly_families WHERE family_name = 'Pieridae'),
    'Stable', FALSE, 32, 51, 3, 11, 3,
    'Two black forewing spots (vs one in male); forewing tip darker; underside hindwing yellowish.',
    'Gardens, fields, roadsides, disturbed areas',
    TRUE, FALSE,
    (SELECT id FROM species WHERE scientific_name = 'Pieris rapae'),
    'sexual'
WHERE EXISTS (SELECT 1 FROM species WHERE scientific_name = 'Pieris rapae')
ON CONFLICT (scientific_name) DO NOTHING;

-- ============================================================
-- SUBSPECIES / POPULATIONS
-- ============================================================

-- Monarch – eastern migratory population
INSERT INTO species (
    scientific_name, common_name, family_id,
    conservation_status, is_species_of_greatest_concern,
    wingspan_min_mm, wingspan_max_mm,
    flight_period_start, flight_period_end, broods_per_year,
    field_identification_notes, habitat_notes,
    is_morph, is_placeholder, parent_species_id, morph_type
)
SELECT
    'Danaus plexippus plexippus',
    'Monarch – Eastern Migratory Population',
    (SELECT id FROM butterfly_families WHERE family_name = 'Nymphalidae'),
    'Endangered', TRUE, 86, 102, 4, 10, 3,
    'Eastern population; migrates to overwintering sites in central Mexico. Orange with black veins and white spots.',
    'Open fields, prairies, roadsides; anywhere milkweed (Asclepias) grows',
    TRUE, FALSE,
    (SELECT id FROM species WHERE scientific_name = 'Danaus plexippus'),
    'subspecies'
WHERE EXISTS (SELECT 1 FROM species WHERE scientific_name = 'Danaus plexippus')
ON CONFLICT (scientific_name) DO NOTHING;

-- Pearl Crescent – northern form
INSERT INTO species (
    scientific_name, common_name, family_id,
    conservation_status, is_species_of_greatest_concern,
    wingspan_min_mm, wingspan_max_mm,
    flight_period_start, flight_period_end, broods_per_year,
    field_identification_notes, habitat_notes,
    is_morph, is_placeholder, parent_species_id, morph_type
)
SELECT
    'Phyciodes tharos (northern form)',
    'Pearl Crescent – Northern Form',
    (SELECT id FROM butterfly_families WHERE family_name = 'Nymphalidae'),
    'Stable', FALSE, 22, 34, 3, 5, 1,
    'Spring and fall adults; hindwing patch below with pale crescent; smaller than summer adults.',
    'Open meadows, fields, roadsides, forest clearings',
    TRUE, FALSE,
    (SELECT id FROM species WHERE scientific_name = 'Phyciodes tharos'),
    'subspecies'
WHERE EXISTS (SELECT 1 FROM species WHERE scientific_name = 'Phyciodes tharos')
ON CONFLICT (scientific_name) DO NOTHING;
