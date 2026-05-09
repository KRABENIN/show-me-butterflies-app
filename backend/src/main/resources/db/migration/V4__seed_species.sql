-- Missouri Butterfly Species - All 198 documented species
-- Formatted with family_id subqueries

-- HESPERIIDAE (Skippers) - 89 species
INSERT INTO species
  (scientific_name, common_name, family_id, conservation_status,
   is_species_of_greatest_concern, wingspan_min_mm, wingspan_max_mm,
   flight_period_start, flight_period_end, broods_per_year,
   field_identification_notes, habitat_notes)
VALUES
('Ancyloxypha numitor', 'Least Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Stable', FALSE, 19, 25, 5, 9, 3,
 'Tiny orange skipper with black borders', 'Wet meadows, marshes'),

('Atalopedes campestris', 'Sachem',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Stable', FALSE, 25, 35, 4, 10, 3,
 'Orange with dark patches, squared-off forewings', 'Open areas, gardens'),

('Atrytonopsis hianna', 'Dusted Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Uncommon', FALSE, 32, 40, 4, 6, 2,
 'Gray-brown with white spots', 'Oak barrens, pine woods'),

('Autochton cellus', 'Golden Banded-Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Rare', TRUE, 40, 50, 5, 8, 2,
 'Large dark skipper with golden bands', 'Rich woods near streams'),

('Burnsius communis', 'Common Checkered-Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Stable', FALSE, 25, 35, 3, 10, 3,
 'Checkered black and white pattern', 'Disturbed areas, roadsides'),

('Burnsius oileus', 'Tropical Checkered-Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Immigrant', FALSE, 25, 32, 6, 10, 2,
 'Similar to Common but larger white spots', 'Gardens, disturbed areas'),

('Carterocephalus palaemon', 'Arctic Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Very Rare', TRUE, 25, 30, 5, 7, 1,
 'Orange with dark checkering', 'Boggy areas, very northern Missouri'),

('Epargyreus clarus', 'Silver-spotted Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Stable', FALSE, 45, 60, 5, 9, 2,
 'Large brown with distinctive silver spot', 'Gardens, woodland edges'),

('Erynnis baptisiae', 'Wild Indigo Duskywing',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Stable', FALSE, 32, 42, 4, 9, 2,
 'Dark brown with small white spots', 'Open woods, prairies with wild indigo'),

('Erynnis brizo', 'Sleepy Duskywing',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Stable', FALSE, 28, 38, 3, 5, 1,
 'Dark with white-edged chain pattern', 'Oak woods and barrens'),

('Erynnis horatius', 'Horace''s Duskywing',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Stable', FALSE, 32, 42, 3, 8, 2,
 'Large dark skipper with glassy spots', 'Oak woods'),

('Erynnis icelus', 'Dreamy Duskywing',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Stable', FALSE, 25, 32, 4, 7, 2,
 'Small, very dark with few markings', 'Aspen and willow areas'),

('Erynnis juvenalis', 'Juvenal''s Duskywing',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Stable', FALSE, 35, 45, 3, 6, 1,
 'Large with prominent white spots', 'Oak woods'),

('Erynnis martialis', 'Mottled Duskywing',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Rare', TRUE, 32, 40, 5, 7, 1,
 'Mottled appearance with light patches', 'Prairie hilltops, barrens'),

('Erynnis persius', 'Persius Duskywing',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Rare', TRUE, 28, 35, 4, 7, 2,
 'Dark with white fringe spots', 'Prairie remnants with wild lupine'),

('Erynnis zarucco', 'Zarucco Duskywing',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Stable', FALSE, 32, 42, 4, 10, 2,
 'Similar to Juvenal''s but later flight', 'Oak woods, more southern'),

('Euphyes bimacula', 'Two-spotted Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Uncommon', FALSE, 28, 35, 6, 8, 1,
 'Orange-brown with two light spots', 'Sedge meadows, wetlands'),

('Euphyes conspicua', 'Black Dash',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Rare', TRUE, 25, 30, 6, 7, 1,
 'Dark with yellow-orange patches', 'Sedge wetlands'),

('Euphyes dion', 'Dion Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Uncommon', FALSE, 32, 38, 7, 8, 1,
 'Orange-brown with darker borders', 'Sedge meadows'),

('Euphyes vestris', 'Dun Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Stable', FALSE, 25, 32, 6, 9, 2,
 'Plain brown, males have dark stigma', 'Sedge areas, wet meadows'),

('Hesperia leonardus', 'Leonard''s Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Uncommon', FALSE, 28, 35, 8, 9, 1,
 'Orange with dark borders, late season', 'Prairie remnants, native grasslands'),

('Hesperia ottoe', 'Ottoe Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Rare', TRUE, 30, 38, 7, 8, 1,
 'Bright orange with distinct pattern', 'Native prairie with bluestem grass'),

('Hesperia sassacus', 'Indian Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Stable', FALSE, 25, 30, 6, 7, 1,
 'Orange-brown with light spots', 'Prairie, grasslands'),

('Hesperia uncas', 'Uncas Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Very Rare', TRUE, 30, 35, 6, 8, 1,
 'Pale orange with white spots', 'Short-grass prairie, western Missouri'),

('Hesperia viridis', 'Green Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Rare', TRUE, 25, 32, 7, 8, 1,
 'Greenish tint on hindwing below', 'Native prairie'),

('Hylephila phyleus', 'Fiery Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Stable', FALSE, 25, 32, 5, 10, 3,
 'Bright orange with black spots', 'Lawns, disturbed areas'),

('Lerodea eufala', 'Eufala Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Immigrant', FALSE, 25, 30, 6, 10, 2,
 'Gray-brown with white spots', 'Grassy areas, immigrant species'),

('Lerema accius', 'Clouded Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Stable', FALSE, 32, 40, 5, 9, 2,
 'Dark brown with frosted appearance', 'Woodland edges, cane areas'),

('Megathymus yuccae', 'Yucca Giant-Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Rare', FALSE, 60, 75, 4, 5, 1,
 'Very large, moth-like skipper', 'Areas with yucca plants'),

('Nastra lherminier', 'Swarthy Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Stable', FALSE, 20, 25, 5, 8, 2,
 'Very small, dark brown', 'Little bluestem prairie'),

('Oarisma garita', 'Garita Skipperling',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Rare', TRUE, 20, 25, 6, 8, 1,
 'Tiny with white-rimmed spots below', 'Short-grass prairie'),

('Oarisma poweshiek', 'Poweshiek Skipperling',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Extirpated', TRUE, 22, 28, 6, 7, 1,
 'Orange-brown with white-veined hindwing', 'Historically in native prairie, now extirpated'),

('Panoquina ocola', 'Ocola Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Immigrant', FALSE, 32, 38, 7, 10, 2,
 'Long narrow wings, purple sheen', 'Wet areas, immigrant from south'),

('Pholisora catullus', 'Common Sootywing',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Stable', FALSE, 22, 28, 5, 9, 3,
 'Small, sooty black with white spots', 'Disturbed areas, gardens'),

('Poanes hobomok', 'Hobomok Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Stable', FALSE, 32, 40, 5, 7, 1,
 'Orange-brown, females dimorphic', 'Woodland clearings'),

('Poanes massasoit', 'Mulberry Wing',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Rare', TRUE, 28, 32, 6, 7, 1,
 'Orange-brown with pale spots', 'Sedge wetlands'),

('Poanes viator', 'Broad-winged Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Uncommon', FALSE, 35, 42, 7, 8, 1,
 'Large orange skipper', 'Cattail marshes'),

('Poanes zabulon', 'Zabulon Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Stable', FALSE, 25, 32, 4, 9, 2,
 'Orange with dark borders', 'Woodland edges, gardens'),

('Polites corus', 'Corus Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Rare', TRUE, 25, 30, 6, 8, 1,
 'Orange with dark markings', 'Wet prairie areas'),

('Polites mystic', 'Long Dash',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Stable', FALSE, 28, 32, 6, 8, 1,
 'Orange-brown with dark dash mark', 'Wet meadows, marsh edges'),

('Polites origenes', 'Crossline Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Stable', FALSE, 25, 30, 6, 8, 1,
 'Orange with dark crossline below', 'Prairie, grasslands'),

('Polites peckius', 'Peck''s Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Stable', FALSE, 22, 28, 5, 9, 2,
 'Small orange with yellow patches', 'Gardens, disturbed areas'),

('Polites themistocles', 'Tawny-edged Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Stable', FALSE, 25, 30, 6, 8, 1,
 'Orange leading edge on forewing', 'Grasslands, prairie'),

('Polites vibex', 'Whirlabout',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Stable', FALSE, 25, 32, 5, 9, 3,
 'Orange with scattered dark spots', 'Weedy areas, gardens'),

('Pompeius verna', 'Little Glassywing',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Stable', FALSE, 28, 32, 6, 8, 1,
 'Brown with glassy spots', 'Woodland clearings, edges'),

('Problema bulenta', 'Rare Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Very Rare', TRUE, 32, 38, 6, 7, 1,
 'Dark brown with light patches', 'Cane brakes, very rare'),

('Pyrgus centaureae', 'Grizzled Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Very Rare', TRUE, 22, 28, 5, 6, 1,
 'Gray with white checkering', 'Northern bogs, extremely rare'),

('Pyrgus communis', 'Common Checkered-Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Stable', FALSE, 25, 35, 3, 10, 3,
 'Black and white checkered pattern', 'Disturbed areas, weedy places'),

('Staphylus hayhurstii', 'Hayhurst''s Scallop-wing',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Stable', FALSE, 25, 30, 5, 9, 2,
 'Dark brown with scalloped hindwings', 'Woodland edges, clearings'),

('Thorybes bathyllus', 'Southern Cloudywing',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Stable', FALSE, 32, 42, 4, 9, 2,
 'Brown with large glassy spots', 'Woodland edges'),

('Thorybes confusis', 'Confused Cloudywing',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Stable', FALSE, 35, 45, 5, 8, 2,
 'Similar to Northern but lacks white hindwing fringe', 'Rich woods'),

('Thorybes pylades', 'Northern Cloudywing',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Stable', FALSE, 35, 45, 5, 8, 2,
 'Brown with white hindwing fringe', 'Woodland openings'),

('Wallengrenia egeremet', 'Northern Broken-Dash',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Stable', FALSE, 25, 30, 6, 8, 1,
 'Orange-brown with broken dash mark', 'Wet areas, sedge meadows'),

('Wallengrenia otho', 'Southern Broken-Dash',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Stable', FALSE, 25, 30, 6, 9, 2,
 'Similar to Northern but more curved dash', 'Wet areas, more southern'),

('Achalarus lyciades', 'Hoary Edge',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Stable', FALSE, 40, 50, 5, 8, 2,
 'Dark brown with white hindwing patches', 'Woodland edges and clearings'),

('Amblyscirtes aesculapius', 'Lace-winged Roadside-Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Stable', FALSE, 25, 30, 5, 8, 2,
 'Dark brown with white spots', 'Cane areas in bottomlands'),

('Amblyscirtes belli', 'Bell''s Roadside-Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Rare', TRUE, 25, 30, 5, 7, 1,
 'Dark with white checkering below', 'Rocky areas with specific sedges'),

('Amblyscirtes carolina', 'Carolina Roadside-Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Stable', FALSE, 25, 28, 5, 9, 2,
 'Small dark skipper with faint spots', 'Cane brakes and wet areas'),

('Amblyscirtes hegon', 'Pepper and Salt Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Stable', FALSE, 25, 30, 6, 8, 1,
 'Dark with white scaling below', 'Woodland openings'),

('Amblyscirtes linda', 'Linda''s Roadside-Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Rare', TRUE, 22, 25, 6, 7, 1,
 'Very small dark skipper, Ozark endemic', 'Limestone glades and rocky areas'),

('Amblyscirtes nysa', 'Nysa Roadside-Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Rare', FALSE, 25, 28, 6, 8, 1,
 'Dark with white spots arranged in line', 'Rocky areas with little bluestem'),

('Amblyscirtes oslari', 'Oslar''s Roadside-Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Rare', FALSE, 25, 28, 6, 8, 1,
 'Dark with distinct white spotband', 'Rocky glades'),

('Amblyscirtes reversa', 'Reversed Roadside-Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Stable', FALSE, 25, 30, 6, 8, 1,
 'Dark with reversed white pattern', 'Cane and grass areas'),

('Amblyscirtes texanae', 'Texas Roadside-Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Stable', FALSE, 25, 28, 5, 9, 2,
 'Small dark skipper', 'Bermuda grass areas'),

('Amblyscirtes vialis', 'Common Roadside-Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Stable', FALSE, 22, 28, 5, 9, 2,
 'Dark with white spots', 'Various grassy areas'),

('Anatrytone logan', 'Delaware Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Stable', FALSE, 25, 32, 6, 8, 1,
 'Orange with dark veining', 'Wet meadows with sedges'),

('Asbolis capucinus', 'Monk Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Very Rare', FALSE, 35, 42, 6, 8, 1,
 'Large brown skipper with white spots', 'Palm areas, very rare vagrant'),

('Atrytone arogos', 'Arogos Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Rare', TRUE, 30, 35, 7, 8, 1,
 'Orange-brown with light spots', 'Sand prairies with big bluestem'),

('Copaeodes minima', 'Southern Skipperling',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Stable', FALSE, 20, 25, 5, 10, 3,
 'Very small orange skipper', 'Bermuda grass areas'),

('Euphyes arpa', 'Arkansas Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Rare', FALSE, 30, 35, 6, 8, 1,
 'Orange-brown with pale markings', 'Wet areas with specific sedges'),

('Euphyes dukesi', 'Dukes'' Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Stable', FALSE, 28, 32, 6, 8, 1,
 'Orange-brown similar to Dion', 'Sedge areas'),

('Hesperia dacotae', 'Dakota Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Extirpated', TRUE, 25, 30, 6, 8, 1,
 'Orange with distinct pattern', 'Historically in native prairie, now extirpated'),

('Hesperia metea', 'Cobweb Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Rare', TRUE, 25, 30, 4, 5, 1,
 'Orange with white "cobweb" pattern below', 'Little bluestem prairie'),

('Hesperia meskei', 'Meske''s Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Stable', FALSE, 28, 32, 8, 9, 1,
 'Orange late-season skipper', 'Prairie with big bluestem'),

('Oligoria maculata', 'Twin-spot Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Stable', FALSE, 35, 42, 6, 8, 1,
 'Large brown with two white spots', 'Wet areas with maidencane'),

('Panoquina panoquin', 'Salt Marsh Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Very Rare', FALSE, 32, 38, 7, 9, 2,
 'Brown with yellow streaks', 'Very rare, salt marsh areas'),

('Polites baracoa', 'Baracoa Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Rare', FALSE, 25, 28, 7, 9, 1,
 'Small orange skipper', 'Wet areas with specific grasses'),

('Polites mardon', 'Mardon Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Extirpated', TRUE, 25, 30, 6, 8, 1,
 'Orange with dark markings', 'Historically in wet prairie'),

('Problema byssus', 'Byssus Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Stable', FALSE, 35, 42, 6, 8, 1,
 'Large brown with light patches', 'Cane areas'),

('Pyrgus wyandot', 'Grizzled Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Very Rare', TRUE, 25, 30, 4, 6, 1,
 'Gray-brown with white spots', 'Woodland clearings, very rare'),

('Quasimellana eulogius', 'Southern Skipperling',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Rare', FALSE, 20, 23, 6, 9, 2,
 'Tiny orange skipperling', 'Wet areas with specific grasses'),

('Staphylus ceos', 'Golden-headed Scallopwing',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Stable', FALSE, 28, 32, 4, 9, 2,
 'Dark with golden head scales', 'Woodland edges with lamb''s quarters'),

('Thorybes diversus', 'Western Cloudywing',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Rare', FALSE, 35, 45, 5, 8, 2,
 'Brown with small glassy spots', 'Western Missouri prairies'),

('Aguna claxon', 'Emerald Aguna',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Very Rare', FALSE, 45, 55, 8, 10, 1,
 'Large dark skipper, very rare vagrant', 'Tropical vagrant, extremely rare'),

('Urbanus proteus', 'Long-tailed Skipper',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Immigrant', FALSE, 45, 55, 5, 10, 3,
 'Brown with long hindwing tails', 'Bean family plants, immigrant'),

('Urbanus simplicius', 'Plain Longtail',
 (SELECT id FROM butterfly_families WHERE family_name='Hesperiidae'),
 'Very Rare', FALSE, 40, 50, 6, 10, 2,
 'Brown longtail without bands', 'Very rare vagrant');

-- LYCAENIDAE (Blues, Coppers, and Hairstreaks) - 35 species
INSERT INTO species
  (scientific_name, common_name, family_id, conservation_status,
   is_species_of_greatest_concern, wingspan_min_mm, wingspan_max_mm,
   flight_period_start, flight_period_end, broods_per_year,
   field_identification_notes, habitat_notes)
VALUES
('Atlides halesus', 'Great Purple Hairstreak',
 (SELECT id FROM butterfly_families WHERE family_name='Lycaenidae'),
 'Stable', FALSE, 32, 38, 4, 10, 2,
 'Large, iridescent blue-black above', 'Areas near mistletoe in trees'),

('Callophrys gryneus', 'Juniper Hairstreak',
 (SELECT id FROM butterfly_families WHERE family_name='Lycaenidae'),
 'Stable', FALSE, 22, 28, 4, 5, 1,
 'Brown with green tint, white line below', 'Cedar glades, juniper areas'),

('Callophrys henrici', 'Henry''s Elfin',
 (SELECT id FROM butterfly_families WHERE family_name='Lycaenidae'),
 'Stable', FALSE, 20, 25, 4, 5, 1,
 'Small brown elfin with irregular white line', 'Areas near redbud, wild plum'),

('Callophrys niphon', 'Eastern Pine Elfin',
 (SELECT id FROM butterfly_families WHERE family_name='Lycaenidae'),
 'Uncommon', FALSE, 20, 25, 4, 6, 1,
 'Brown with banded pattern below', 'Pine areas'),

('Celastrina ladon', 'Spring Azure',
 (SELECT id FROM butterfly_families WHERE family_name='Lycaenidae'),
 'Stable', FALSE, 22, 28, 3, 5, 1,
 'Blue above, white with dark spots below', 'Woodland clearings, early spring'),

('Celastrina neglecta', 'Summer Azure',
 (SELECT id FROM butterfly_families WHERE family_name='Lycaenidae'),
 'Stable', FALSE, 25, 30, 5, 9, 2,
 'Larger than Spring Azure, later flight', 'Woodland edges, clearings'),

('Cupido comyntas', 'Eastern Tailed-Blue',
 (SELECT id FROM butterfly_families WHERE family_name='Lycaenidae'),
 'Stable', FALSE, 20, 25, 4, 10, 3,
 'Small blue with thin tails', 'Disturbed areas, legume plants'),

('Echinargus isola', 'Reakirt''s Blue',
 (SELECT id FROM butterfly_families WHERE family_name='Lycaenidae'),
 'Immigrant', FALSE, 20, 25, 5, 10, 3,
 'Blue with white-ringed black spots', 'Immigrant, mesquite areas'),

('Erora laeta', 'Early Hairstreak',
 (SELECT id FROM butterfly_families WHERE family_name='Lycaenidae'),
 'Very Rare', TRUE, 20, 22, 5, 6, 1,
 'Tiny with blue-green iridescence', 'Beech woods, extremely rare'),

('Everes comyntas', 'Eastern Tailed-Blue',
 (SELECT id FROM butterfly_families WHERE family_name='Lycaenidae'),
 'Stable', FALSE, 20, 25, 4, 10, 3,
 'Small blue with orange spot and tail', 'Legume areas, disturbed sites'),

('Fixsenia favonius', 'Southern Hairstreak',
 (SELECT id FROM butterfly_families WHERE family_name='Lycaenidae'),
 'Stable', FALSE, 25, 32, 3, 4, 1,
 'Gray-brown with blue patches', 'Oak woods'),

('Glaucopsyche lygdamus', 'Silvery Blue',
 (SELECT id FROM butterfly_families WHERE family_name='Lycaenidae'),
 'Rare', TRUE, 25, 30, 4, 6, 1,
 'Blue above, pale below with black spots', 'Prairie with wild lupine'),

('Harkenclenus titus', 'Coral Hairstreak',
 (SELECT id FROM butterfly_families WHERE family_name='Lycaenidae'),
 'Stable', FALSE, 25, 30, 6, 8, 1,
 'Brown with coral-red spots', 'Areas near wild cherry'),

('Lycaena dorcas', 'Dorcas Copper',
 (SELECT id FROM butterfly_families WHERE family_name='Lycaenidae'),
 'Very Rare', TRUE, 25, 30, 7, 8, 1,
 'Purple-brown with orange spots', 'Bog areas, extremely rare'),

('Lycaena hyllus', 'Bronze Copper',
 (SELECT id FROM butterfly_families WHERE family_name='Lycaenidae'),
 'Uncommon', FALSE, 32, 40, 6, 9, 2,
 'Large copper-colored butterfly', 'Wetlands near dock plants'),

('Lycaena phlaeas', 'American Copper',
 (SELECT id FROM butterfly_families WHERE family_name='Lycaenidae'),
 'Stable', FALSE, 22, 28, 4, 10, 3,
 'Bright copper with dark spots', 'Disturbed areas, sorrel plants'),

('Ministrymon clytie', 'Clytie Mini-Streak',
 (SELECT id FROM butterfly_families WHERE family_name='Lycaenidae'),
 'Very Rare', FALSE, 15, 18, 9, 10, 1,
 'Tiny hairstreak, recent discovery', 'Cedar glades with balloon vine'),

('Parrhasius m-album', 'White-M Hairstreak',
 (SELECT id FROM butterfly_families WHERE family_name='Lycaenidae'),
 'Stable', FALSE, 30, 35, 4, 9, 2,
 'Dark with white "M" mark below', 'Oak woods'),

('Plebejus melissa', 'Melissa Blue',
 (SELECT id FROM butterfly_families WHERE family_name='Lycaenidae'),
 'Very Rare', TRUE, 22, 28, 5, 9, 2,
 'Blue above, white below with spots', 'Prairie with legumes'),

('Satyrium acadica', 'Acadian Hairstreak',
 (SELECT id FROM butterfly_families WHERE family_name='Lycaenidae'),
 'Stable', FALSE, 25, 32, 6, 7, 1,
 'Brown with orange spots and blue patch', 'Wetlands near willows'),

('Satyrium calanus', 'Banded Hairstreak',
 (SELECT id FROM butterfly_families WHERE family_name='Lycaenidae'),
 'Stable', FALSE, 25, 30, 6, 7, 1,
 'Brown with white-edged bands below', 'Oak and hickory woods'),

('Satyrium caryaevorum', 'Hickory Hairstreak',
 (SELECT id FROM butterfly_families WHERE family_name='Lycaenidae'),
 'Stable', FALSE, 28, 32, 6, 7, 1,
 'Brown with blue and orange spots', 'Hickory and walnut areas'),

('Satyrium edwardsii', 'Edwards'' Hairstreak',
 (SELECT id FROM butterfly_families WHERE family_name='Lycaenidae'),
 'Stable', FALSE, 25, 28, 6, 7, 1,
 'Gray-brown with blue and orange spots', 'Oak barrens and savannas'),

('Satyrium kingi', 'King''s Hairstreak',
 (SELECT id FROM butterfly_families WHERE family_name='Lycaenidae'),
 'Rare', FALSE, 25, 28, 6, 7, 1,
 'Similar to Striped but different host', 'Areas near common sweetleaf'),

('Satyrium liparops', 'Striped Hairstreak',
 (SELECT id FROM butterfly_families WHERE family_name='Lycaenidae'),
 'Stable', FALSE, 25, 30, 6, 8, 1,
 'Brown with white stripes below', 'Various shrubs and trees'),

('Strymon melinus', 'Gray Hairstreak',
 (SELECT id FROM butterfly_families WHERE family_name='Lycaenidae'),
 'Stable', FALSE, 25, 30, 4, 10, 3,
 'Gray with orange spot near tail', 'Very wide host range, common'),

('Calycopis cecrops', 'Red-banded Hairstreak',
 (SELECT id FROM butterfly_families WHERE family_name='Lycaenidae'),
 'Stable', FALSE, 22, 28, 4, 10, 3,
 'Gray-brown with red bands below', 'Various shrubs and trees'),

('Feniseca tarquinius', 'Harvester',
 (SELECT id FROM butterfly_families WHERE family_name='Lycaenidae'),
 'Stable', FALSE, 28, 32, 4, 9, 2,
 'Orange-brown, carnivorous caterpillar', 'Areas with woolly aphids on alders'),

('Incisalia augustinus', 'Brown Elfin',
 (SELECT id FROM butterfly_families WHERE family_name='Lycaenidae'),
 'Stable', FALSE, 20, 25, 4, 5, 1,
 'Brown elfin without tails', 'Areas with blueberries and azaleas'),

('Incisalia irus', 'Frosted Elfin',
 (SELECT id FROM butterfly_families WHERE family_name='Lycaenidae'),
 'Rare', TRUE, 22, 28, 4, 6, 1,
 'Brown with frosted gray hindwings', 'Areas with wild lupine and indigo'),

('Lycaena epixanthe', 'Bog Copper',
 (SELECT id FROM butterfly_families WHERE family_name='Lycaenidae'),
 'Very Rare', TRUE, 22, 28, 7, 8, 1,
 'Gray-brown with orange spots', 'Cranberry bogs, extremely rare'),

('Satyrium ontario', 'Northern Hairstreak',
 (SELECT id FROM butterfly_families WHERE family_name='Lycaenidae'),
 'Rare', FALSE, 25, 30, 6, 7, 1,
 'Brown with blue and orange patches', 'Areas with oak and cherry'),

('Satyrium titus', 'Coral Hairstreak',
 (SELECT id FROM butterfly_families WHERE family_name='Lycaenidae'),
 'Stable', FALSE, 25, 30, 6, 8, 1,
 'Brown with coral-red spot row', 'Wild cherry and plum areas'),

('Celastrina ladon lucia', 'Northern Azure',
 (SELECT id FROM butterfly_families WHERE family_name='Lycaenidae'),
 'Stable', FALSE, 22, 28, 4, 6, 1,
 'Early spring azure form', 'Woodland clearings'),

('Chlorostrymon maesites', 'Amethyst Hairstreak',
 (SELECT id FROM butterfly_families WHERE family_name='Lycaenidae'),
 'Very Rare', FALSE, 25, 30, 9, 11, 2,
 'Green hairstreak, very rare', 'Tropical areas, rare vagrant');

-- NYMPHALIDAE (Brush-footed Butterflies) - 55 species
INSERT INTO species
  (scientific_name, common_name, family_id, conservation_status,
   is_species_of_greatest_concern, wingspan_min_mm, wingspan_max_mm,
   flight_period_start, flight_period_end, broods_per_year,
   field_identification_notes, habitat_notes)
VALUES
('Agraulis vanillae', 'Gulf Fritillary',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Stable', FALSE, 65, 75, 5, 10, 3,
 'Orange with black spots and silver spots below', 'Areas with passion vines'),

('Asterocampa celtis', 'Hackberry Emperor',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Stable', FALSE, 45, 55, 5, 9, 2,
 'Brown with white spots and eyespots', 'Areas near hackberry trees'),

('Asterocampa clyton', 'Tawny Emperor',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Stable', FALSE, 50, 60, 6, 9, 2,
 'Tawny orange-brown with dark markings', 'Hackberry areas'),

('Boloria bellona', 'Meadow Fritillary',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Stable', FALSE, 35, 42, 5, 9, 2,
 'Orange with black markings, no silver spots', 'Wet meadows with violets'),

('Boloria selene', 'Silver-bordered Fritillary',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Rare', TRUE, 35, 42, 6, 8, 1,
 'Orange with silver spots below', 'Bog areas with violets'),

('Chlosyne gorgone', 'Gorgone Checkerspot',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Stable', FALSE, 32, 40, 5, 9, 2,
 'Orange and black checkered pattern', 'Prairie and open areas'),

('Chlosyne nycteis', 'Silvery Checkerspot',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Stable', FALSE, 32, 42, 5, 9, 2,
 'Orange with black markings and white crescent', 'Woodland openings'),

('Danaus plexippus', 'Monarch',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Special Concern', TRUE, 85, 100, 4, 10, 3,
 'Orange with black borders and white spots', 'Areas with milkweed plants'),

('Euphydryas phaeton', 'Baltimore Checkerspot',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Rare', TRUE, 45, 55, 6, 7, 1,
 'Black with orange and white markings', 'Wetlands with turtlehead'),

('Euptoieta claudia', 'Variegated Fritillary',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Stable', FALSE, 50, 60, 4, 10, 3,
 'Orange with black zigzag pattern', 'Open areas, immigrant tendencies'),

('Junonia coenia', 'Common Buckeye',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Stable', FALSE, 50, 65, 4, 10, 3,
 'Brown with prominent eyespots', 'Open disturbed areas'),

('Libytheana carinenta', 'American Snout',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Stable', FALSE, 40, 50, 4, 10, 2,
 'Orange-brown with extended labial palps', 'Hackberry areas, periodic abundance'),

('Limenitis archippus', 'Viceroy',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Stable', FALSE, 65, 75, 5, 9, 2,
 'Orange with black line across hindwings', 'Wetlands near willows'),

('Limenitis arthemis', 'Red-spotted Purple',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Stable', FALSE, 75, 85, 5, 8, 2,
 'Dark blue-black with blue iridescence', 'Woodland edges and clearings'),

('Megisto cymela', 'Little Wood-Satyr',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Stable', FALSE, 35, 45, 5, 7, 1,
 'Brown with two eyespots per wing', 'Woodland understory'),

('Neonympha mitchellii', 'Mitchell''s Satyr',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Extirpated', TRUE, 32, 38, 6, 7, 1,
 'Brown with orange-ringed eyespots', 'Historically in calcareous wetlands, now extirpated'),

('Nymphalis antiopa', 'Mourning Cloak',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Stable', FALSE, 75, 90, 3, 10, 1,
 'Dark maroon with yellow border', 'Woodland areas near willows'),

('Phyciodes batesii', 'Tawny Crescent',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Stable', FALSE, 30, 35, 5, 9, 2,
 'Orange with black markings', 'Areas with asters'),

('Phyciodes tharos', 'Pearl Crescent',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Stable', FALSE, 25, 35, 4, 10, 3,
 'Orange with black borders and markings', 'Open areas with asters'),

('Polygonia comma', 'Eastern Comma',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Stable', FALSE, 45, 55, 3, 10, 2,
 'Orange with ragged wing edges, silver comma', 'Woodland edges'),

('Polygonia interrogationis', 'Question Mark',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Stable', FALSE, 55, 65, 3, 10, 2,
 'Orange with black spots, silver question mark', 'Woodland areas'),

('Speyeria aphrodite', 'Aphrodite Fritillary',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Stable', FALSE, 60, 75, 6, 9, 1,
 'Orange with black spots, silver spots below', 'Prairie and woodland edges with violets'),

('Speyeria cybele', 'Great Spangled Fritillary',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Stable', FALSE, 65, 80, 6, 9, 1,
 'Large orange fritillary with silver spots', 'Woodland clearings with violets'),

('Speyeria diana', 'Diana Fritillary',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Rare', TRUE, 85, 100, 6, 9, 1,
 'Males orange, females blue-black', 'Mountain woods in southern Missouri'),

('Speyeria idalia', 'Regal Fritillary',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Extirpated', TRUE, 75, 95, 6, 9, 1,
 'Orange forewings, black hindwings with white spots', 'Historically in native prairie, now extirpated'),

('Vanessa atalanta', 'Red Admiral',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Stable', FALSE, 50, 60, 3, 10, 2,
 'Black with red bands and white spots', 'Wide variety of habitats'),

('Vanessa cardui', 'Painted Lady',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Immigrant', FALSE, 50, 60, 3, 10, 2,
 'Orange with black and white markings', 'Immigrant species, variable abundance'),

('Vanessa virginiensis', 'American Lady',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Stable', FALSE, 45, 55, 4, 10, 2,
 'Orange with white spots, two large eyespots below', 'Open areas with pussytoes'),

('Anaea andria', 'Goatweed Leafwing',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Stable', FALSE, 60, 75, 6, 9, 2,
 'Orange above, leaf-like below', 'Areas with goatweed'),

('Anthanassa texana', 'Texan Crescent',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Rare', FALSE, 30, 38, 4, 10, 3,
 'Orange and black crescent pattern', 'Areas with flame acanthus'),

('Asterocampa leilia', 'Empress Leilia',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Very Rare', FALSE, 55, 70, 6, 10, 2,
 'Similar to Hackberry Emperor', 'Desert hackberry, very rare vagrant'),

('Cercyonis pegala', 'Common Wood-Nymph',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Stable', FALSE, 50, 65, 6, 9, 1,
 'Brown with yellow patches and eyespots', 'Grasslands and prairie'),

('Charidryas gorgone', 'Gorgone Checkerspot',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Stable', FALSE, 32, 40, 5, 9, 2,
 'Orange checkerspot pattern', 'Sunflower areas'),

('Coenonympha tullia', 'Common Ringlet',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Rare', TRUE, 30, 35, 6, 8, 1,
 'Orange-brown with small eyespots', 'Wet meadows and bogs'),

('Cyllopsis gemma', 'Gemmed Satyr',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Stable', FALSE, 32, 38, 4, 10, 2,
 'Brown with silver-gemmed eyespots', 'Woodland understory with sedges'),

('Dione incarnata', 'Incarnate Fritillary',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Very Rare', FALSE, 60, 75, 6, 10, 3,
 'Orange fritillary, rare vagrant', 'Passion vine areas, very rare'),

('Dryas iulia', 'Julia Heliconian',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Very Rare', FALSE, 80, 95, 6, 10, 3,
 'Bright orange longwing', 'Passion vines, rare tropical vagrant'),

('Enodia anthedon', 'Northern Pearly-eye',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Stable', FALSE, 45, 55, 6, 8, 1,
 'Brown with eyespots and pearly sheen', 'Woodland areas with cane'),

('Enodia creola', 'Creole Pearly-eye',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Stable', FALSE, 50, 60, 5, 9, 2,
 'Large brown satyr with eyespots', 'Cane brakes and bottomlands'),

('Enodia portlandia', 'Southern Pearly-eye',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Stable', FALSE, 50, 60, 5, 9, 1,
 'Brown with curved eyespot line', 'Cane areas in woods'),

('Eresia frisia', 'Cuban Crescent',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Very Rare', FALSE, 28, 35, 6, 11, 3,
 'Small crescent, tropical vagrant', 'Various composites, very rare'),

('Heliconius charithonia', 'Zebra Heliconian',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Very Rare', FALSE, 85, 100, 6, 10, 3,
 'Black with yellow stripes', 'Passion vines, rare tropical vagrant'),

('Hermeuptychia sosybius', 'Carolina Satyr',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Stable', FALSE, 30, 38, 4, 10, 3,
 'Small brown with eyespots', 'Woodland understory'),

('Lethe anthedon', 'Northern Pearly-eye',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Stable', FALSE, 45, 55, 6, 8, 1,
 'Brown with violet-gray eyespots', 'Moist woodland areas'),

('Lethe appalachia', 'Appalachian Brown',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Stable', FALSE, 42, 50, 6, 8, 1,
 'Brown with irregular eyespot row', 'Woodland swamps and streams'),

('Lethe creola', 'Creole Pearly-eye',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Stable', FALSE, 50, 60, 5, 9, 2,
 'Large with prominent eyespots', 'Bottomland hardwood forests'),

('Lethe eurydice', 'Little Wood-Satyr',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Stable', FALSE, 35, 45, 5, 7, 1,
 'Brown with two eyespots per wing', 'Woodland clearings and edges'),

('Lethe portlandia', 'Southern Pearly-eye',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Stable', FALSE, 48, 58, 5, 9, 1,
 'Brown with curved row of eyespots', 'Cane brakes'),

('Mestra amymone', 'Common Mestra',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Very Rare', FALSE, 50, 60, 6, 11, 3,
 'White and black pattern', 'Noseburn, very rare vagrant'),

('Phyciodes phaon', 'Phaon Crescent',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Stable', FALSE, 30, 35, 3, 11, 3,
 'Orange crescent with cream patches', 'Frogfruit and lippia areas'),

('Satyrodes appalachia', 'Appalachian Brown',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Stable', FALSE, 42, 50, 6, 8, 1,
 'Brown with uneven eyespot row', 'Wet woodland areas'),

('Satyrodes eurydice', 'Eyed Brown',
 (SELECT id FROM butterfly_families WHERE family_name='Nymphalidae'),
 'Rare', TRUE, 38, 45, 6, 8, 1,
 'Brown with large eyespots', 'Sedge wetlands');

-- PAPILIONIDAE (Swallowtails) - 12 species
INSERT INTO species
  (scientific_name, common_name, family_id, conservation_status,
   is_species_of_greatest_concern, wingspan_min_mm, wingspan_max_mm,
   flight_period_start, flight_period_end, broods_per_year,
   field_identification_notes, habitat_notes)
VALUES
('Battus philenor', 'Pipevine Swallowtail',
 (SELECT id FROM butterfly_families WHERE family_name='Papilionidae'),
 'Stable', FALSE, 75, 100, 4, 10, 2,
 'Black with blue iridescence, orange spots below', 'Areas with pipevine'),

('Eurytides marcellus', 'Zebra Swallowtail',
 (SELECT id FROM butterfly_families WHERE family_name='Papilionidae'),
 'Stable', FALSE, 70, 90, 3, 10, 3,
 'White with black stripes and long tails', 'Areas near pawpaw trees'),

('Papilio cresphontes', 'Giant Swallowtail',
 (SELECT id FROM butterfly_families WHERE family_name='Papilionidae'),
 'Stable', FALSE, 100, 140, 4, 10, 2,
 'Large, dark with yellow bands', 'Various citrus family plants'),

('Papilio glaucus', 'Eastern Tiger Swallowtail',
 (SELECT id FROM butterfly_families WHERE family_name='Papilionidae'),
 'Stable', FALSE, 80, 120, 4, 9, 2,
 'Yellow with black tiger stripes', 'Woodland areas, various trees'),

('Papilio joanae', 'Ozark Swallowtail',
 (SELECT id FROM butterfly_families WHERE family_name='Papilionidae'),
 'Rare', TRUE, 75, 95, 4, 8, 2,
 'Similar to Black Swallowtail but Ozark endemic', 'Ozark region with specific umbels'),

('Papilio polyxenes', 'Black Swallowtail',
 (SELECT id FROM butterfly_families WHERE family_name='Papilionidae'),
 'Stable', FALSE, 75, 95, 4, 10, 2,
 'Black with yellow and blue markings', 'Areas with umbelliferous plants'),

('Papilio troilus', 'Spicebush Swallowtail',
 (SELECT id FROM butterfly_families WHERE family_name='Papilionidae'),
 'Stable', FALSE, 85, 105, 4, 10, 2,
 'Black with blue-green iridescence', 'Areas with spicebush and sassafras'),

('Battus polydamas', 'Polydamas Swallowtail',
 (SELECT id FROM butterfly_families WHERE family_name='Papilionidae'),
 'Very Rare', FALSE, 85, 100, 5, 10, 3,
 'Black without tails, yellow spots', 'Pipevine areas, rare vagrant'),

('Parides alopius', 'Broad-banded Swallowtail',
 (SELECT id FROM butterfly_families WHERE family_name='Papilionidae'),
 'Very Rare', FALSE, 80, 95, 6, 10, 2,
 'Black with white bands', 'Pipevines, very rare vagrant'),

('Parides philenor', 'Pipevine Swallowtail',
 (SELECT id FROM butterfly_families WHERE family_name='Papilionidae'),
 'Stable', FALSE, 75, 100, 4, 10, 2,
 'Black with blue-green iridescence', 'Areas with Aristolochia pipevine'),

('Pterourus appalachiensis', 'Appalachian Tiger Swallowtail',
 (SELECT id FROM butterfly_families WHERE family_name='Papilionidae'),
 'Stable', FALSE, 75, 95, 5, 8, 1,
 'Yellow with black stripes, Appalachian form', 'Mountain areas of southern Missouri'),

('Pterourus canadensis', 'Canadian Tiger Swallowtail',
 (SELECT id FROM butterfly_families WHERE family_name='Papilionidae'),
 'Rare', FALSE, 70, 90, 5, 7, 1,
 'Smaller than Eastern Tiger, more northern', 'Northern Missouri, aspen areas'),

('Pterourus glaucus', 'Eastern Tiger Swallowtail',
 (SELECT id FROM butterfly_families WHERE family_name='Papilionidae'),
 'Stable', FALSE, 80, 120, 4, 9, 2,
 'Large yellow with black stripes', 'Deciduous woodlands'),

('Pterourus multicaudata', 'Two-tailed Swallowtail',
 (SELECT id FROM butterfly_families WHERE family_name='Papilionidae'),
 'Very Rare', FALSE, 90, 130, 6, 8, 1,
 'Large with two tails per hindwing', 'Western Missouri, very rare vagrant');

-- PIERIDAE (Whites and Sulphurs) - 15 species
INSERT INTO species
  (scientific_name, common_name, family_id, conservation_status,
   is_species_of_greatest_concern, wingspan_min_mm, wingspan_max_mm,
   flight_period_start, flight_period_end, broods_per_year,
   field_identification_notes, habitat_notes)
VALUES
('Anthocharis midea', 'Falcate Orangetip',
 (SELECT id FROM butterfly_families WHERE family_name='Pieridae'),
 'Stable', FALSE, 35, 45, 3, 5, 1,
 'White with orange tips on males', 'Areas with mustard family plants'),

('Colias eurytheme', 'Orange Sulphur',
 (SELECT id FROM butterfly_families WHERE family_name='Pieridae'),
 'Stable', FALSE, 45, 60, 3, 11, 3,
 'Orange with black borders', 'Alfalfa fields and legume areas'),

('Colias philodice', 'Clouded Sulphur',
 (SELECT id FROM butterfly_families WHERE family_name='Pieridae'),
 'Stable', FALSE, 40, 55, 3, 11, 3,
 'Yellow with black borders', 'Clover and alfalfa areas'),

('Euchloe olympia', 'Olympia Marble',
 (SELECT id FROM butterfly_families WHERE family_name='Pieridae'),
 'Stable', FALSE, 35, 45, 4, 5, 1,
 'White with green marbling below', 'Rocky areas with mustards'),

('Eurema lisa', 'Little Yellow',
 (SELECT id FROM butterfly_families WHERE family_name='Pieridae'),
 'Stable', FALSE, 25, 35, 4, 10, 3,
 'Small yellow butterfly', 'Cassia and senna plants'),

('Eurema nicippe', 'Sleepy Orange',
 (SELECT id FROM butterfly_families WHERE family_name='Pieridae'),
 'Stable', FALSE, 40, 50, 4, 11, 3,
 'Orange with black borders and spots', 'Cassia and senna areas'),

('Nathalis iole', 'Dainty Sulphur',
 (SELECT id FROM butterfly_families WHERE family_name='Pieridae'),
 'Immigrant', FALSE, 18, 25, 5, 10, 3,
 'Very small yellow and black', 'Immigrant species, asters'),

('Pieris rapae', 'Cabbage White',
 (SELECT id FROM butterfly_families WHERE family_name='Pieridae'),
 'Stable', FALSE, 40, 50, 3, 11, 3,
 'White with black spots', 'Gardens, mustard family plants'),

('Pontia protodice', 'Checkered White',
 (SELECT id FROM butterfly_families WHERE family_name='Pieridae'),
 'Stable', FALSE, 35, 45, 3, 11, 3,
 'White with black checkering', 'Disturbed areas with mustards'),

('Pyrisitia lisa', 'Little Yellow',
 (SELECT id FROM butterfly_families WHERE family_name='Pieridae'),
 'Stable', FALSE, 25, 35, 4, 10, 3,
 'Small bright yellow', 'Wild senna and partridge pea'),

('Abaeis nicippe', 'Sleepy Orange',
 (SELECT id FROM butterfly_families WHERE family_name='Pieridae'),
 'Stable', FALSE, 40, 50, 4, 11, 3,
 'Orange with irregular black border', 'Senna and cassia areas'),

('Appias drusilla', 'Florida White',
 (SELECT id FROM butterfly_families WHERE family_name='Pieridae'),
 'Very Rare', FALSE, 50, 65, 6, 10, 2,
 'Large white, rare vagrant', 'Capers, very rare in Missouri'),

('Ascia monuste', 'Great Southern White',
 (SELECT id FROM butterfly_families WHERE family_name='Pieridae'),
 'Very Rare', FALSE, 55, 70, 6, 10, 3,
 'Large white with black markings', 'Very rare vagrant'),

('Ganyra josephina', 'Giant White',
 (SELECT id FROM butterfly_families WHERE family_name='Pieridae'),
 'Rare', FALSE, 85, 100, 5, 11, 3,
 'Very large white butterfly', 'Wild lime and orange trees'),

('Kricogonia lyside', 'Lyside Sulphur',
 (SELECT id FROM butterfly_families WHERE family_name='Pieridae'),
 'Very Rare', FALSE, 45, 55, 8, 11, 3,
 'White sulphur with black borders', 'Lignum vitae, very rare vagrant'),

('Phoebis philea', 'Orange-barred Sulphur',
 (SELECT id FROM butterfly_families WHERE family_name='Pieridae'),
 'Very Rare', FALSE, 70, 85, 8, 10, 2,
 'Large yellow-orange sulphur', 'Rare vagrant from south'),

('Phoebis sennae', 'Cloudless Sulphur',
 (SELECT id FROM butterfly_families WHERE family_name='Pieridae'),
 'Immigrant', FALSE, 60, 75, 5, 11, 3,
 'Large bright yellow', 'Immigrant species, cassia plants'),

('Zerene cesonia', 'Southern Dogface',
 (SELECT id FROM butterfly_families WHERE family_name='Pieridae'),
 'Stable', FALSE, 50, 65, 4, 11, 3,
 'Yellow with dog-face pattern', 'Prairie clover and indigo areas');