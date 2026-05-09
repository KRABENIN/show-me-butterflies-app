-- V14: Seed default group "Missouri Master Naturalists"
-- After running this migration, use the documented "make me admin" step to add yourself

-- Insert the default group (created_by_user_id is NULL since no user exists yet in a fresh DB)
INSERT INTO groups (id, name, description, created_at, created_by_user_id)
VALUES (
    'a0000000-0000-0000-0000-000000000001'::uuid,
    'Missouri Master Naturalists',
    'Default research group for Missouri butterfly surveys. Members can contribute to group projects and share survey data.',
    now(),
    NULL
)
ON CONFLICT (name) DO NOTHING;

-- =============================================================================
-- MAKE ME ADMIN INSTRUCTIONS
-- =============================================================================
-- After registering your user account, run this SQL to make yourself an admin:
--
--   INSERT INTO group_memberships (group_id, user_id, role)
--   SELECT 
--       'a0000000-0000-0000-0000-000000000001'::uuid,
--       id,
--       'ADMIN'
--   FROM users 
--   WHERE email = 'your-email@example.com';
--
-- Or use the API endpoint (if logged in as any user):
--   POST /api/groups/a0000000-0000-0000-0000-000000000001/join
--   (First member to join an empty group automatically becomes ADMIN)
-- =============================================================================

COMMENT ON TABLE groups IS 'Research groups - seeded with Missouri Master Naturalists (id: a0000000-0000-0000-0000-000000000001)';
