-- =========================================================================
-- user feature: default root account, created on first install
-- =========================================================================
-- Password hash below is BCrypt("wimoov@root/2026"), generated with the same
-- algorithm/strength as ma.wimoov.shared.infrastructure.configuration.PasswordEncoderConfiguration.
INSERT INTO app_user (id, email, password_hash, first_name, last_name, verified, created_date, last_modified_date, version)
VALUES (
    '402888b2-2370-4c5e-aba6-985da776bb17',
    'admin@wimoov.ma',
    '$2a$10$rqFLB/dsWX8.gnbm.qzxz.1x3B0UO/udQnftvoIp61hRKvw1c018q',
    'Wimoov',
    'Root',
    TRUE,
    now(),
    now(),
    0
)
ON CONFLICT (email) DO NOTHING;

INSERT INTO user_role (user_id, role)
VALUES ('402888b2-2370-4c5e-aba6-985da776bb17', 'ROLE_MASTER'),
       ('402888b2-2370-4c5e-aba6-985da776bb17', 'ROLE_ADMIN')
ON CONFLICT DO NOTHING;
