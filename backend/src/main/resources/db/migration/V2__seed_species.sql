INSERT INTO butterfly_families (family_name, common_name, description) VALUES
  ('Hesperiidae',  'Skippers',                        'Small, fast-flying butterflies with hooked antennae'),
  ('Lycaenidae',   'Blues, Coppers, and Hairstreaks', 'Small butterflies, often with metallic colors'),
  ('Nymphalidae',  'Brush-footed Butterflies',        'Large family including monarchs, fritillaries, and admirals'),
  ('Papilionidae', 'Swallowtails',                    'Large butterflies with distinctive tails on hindwings'),
  ('Pieridae',     'Whites and Sulphurs',             'Medium-sized butterflies, typically yellow or white'),
  ('Riodinidae',   'Metalmarks',                      'Small butterflies with metallic markings')
ON CONFLICT (family_name) DO NOTHING;