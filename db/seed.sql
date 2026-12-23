-- BoardVault — Seed Data for PostgreSQL 17
-- Идемпотентен скрипт с примерни игри, физически копия, членове, заеми и опашка за демо.

-- 1. Заглавия в каталога
INSERT INTO board_games (id, title, category, min_players, max_players, deposit_cents)
VALUES
    ('11111111-1111-1111-1111-111111111101', 'Catan',                   'Strategy',        3, 4, 2500),
    ('11111111-1111-1111-1111-111111111102', 'Ticket to Ride: Europe',  'Family',          2, 5, 2000),
    ('11111111-1111-1111-1111-111111111103', 'Terraforming Mars',       'Engine Building', 1, 5, 3500),
    ('11111111-1111-1111-1111-111111111104', 'Azul',                    'Abstract',        2, 4, 1500)
ON CONFLICT (id) DO NOTHING;

-- 2. Членове на клуба (вкл. един блокиран член с точно 1000 цента = 10.00 EUR глоба)
INSERT INTO members (id, full_name, email, tier, fine_balance_cents)
VALUES
    ('22222222-2222-2222-2222-222222222201', 'Ivan Petrov',     'ivan.petrov@club.bg',       'BASIC',   0),
    ('22222222-2222-2222-2222-222222222202', 'Elena Dimitrova', 'elena.dimitrova@school.bg', 'STUDENT', 250),
    ('22222222-2222-2222-2222-222222222203', 'Georgi Stoyanov', 'georgi.stoyanov@club.bg',   'PREMIUM', 0),
    ('22222222-2222-2222-2222-222222222204', 'Maria Nikolova',  'maria.nikolova@club.bg',    'BASIC',   1000)
ON CONFLICT (id) DO NOTHING;

-- 3. Физически копия на игрите в четирите възможни състояния
INSERT INTO game_copies (id, game_id, inventory_code, state_type, reserved_for_member_id, reserved_until, repair_reason)
VALUES
    ('33333333-3333-3333-3333-333333333301', '11111111-1111-1111-1111-111111111101', 'BV-0001', 'AVAILABLE',    NULL, NULL, NULL),
    ('33333333-3333-3333-3333-333333333302', '11111111-1111-1111-1111-111111111101', 'BV-0002', 'LOANED',       NULL, NULL, NULL),
    ('33333333-3333-3333-3333-333333333303', '11111111-1111-1111-1111-111111111102', 'BV-0003', 'RESERVED',     '22222222-2222-2222-2222-222222222202', NOW() + INTERVAL '24 hours', NULL),
    ('33333333-3333-3333-3333-333333333304', '11111111-1111-1111-1111-111111111103', 'BV-0004', 'LOANED',       NULL, NULL, NULL),
    ('33333333-3333-3333-3333-333333333305', '11111111-1111-1111-1111-111111111104', 'BV-0005', 'AVAILABLE',    NULL, NULL, NULL),
    ('33333333-3333-3333-3333-333333333306', '11111111-1111-1111-1111-111111111104', 'BV-0006', 'UNDER_REPAIR', NULL, NULL, 'Missing 3 blue tiles')
ON CONFLICT (id) DO NOTHING;

-- 4. Активни и приключени заеми
INSERT INTO loans (id, copy_id, member_id, borrowed_at, due_at, returned_at, fine_charged_cents, damaged, damage_notes)
VALUES
    -- Активен заем: Catan (BV-0002) за Ivan Petrov (BASIC, 7 дни срок)
    ('44444444-4444-4444-4444-444444444401',
     '33333333-3333-3333-3333-333333333302',
     '22222222-2222-2222-2222-222222222201',
     NOW() - INTERVAL '2 days', NOW() + INTERVAL '5 days', NULL, 0, FALSE, NULL),

    -- Активен заем: Terraforming Mars (BV-0004) за Georgi Stoyanov (PREMIUM, 14 дни срок)
    ('44444444-4444-4444-4444-444444444402',
     '33333333-3333-3333-3333-333333333304',
     '22222222-2222-2222-2222-222222222203',
     NOW() - INTERVAL '3 days', NOW() + INTERVAL '11 days', NULL, 0, FALSE, NULL),

    -- Приключен заем със закъснение 10 дни (Maria Nikolova -> 1000 цента глоба)
    ('44444444-4444-4444-4444-444444444403',
     '33333333-3333-3333-3333-333333333301',
     '22222222-2222-2222-2222-222222222204',
     NOW() - INTERVAL '20 days', NOW() - INTERVAL '13 days', NOW() - INTERVAL '3 days', 1000, FALSE, NULL),

    -- Приключен заем с повреда при връщане (Elena Dimitrova -> 500 цента такса ремонт)
    ('44444444-4444-4444-4444-444444444404',
     '33333333-3333-3333-3333-333333333306',
     '22222222-2222-2222-2222-222222222202',
     NOW() - INTERVAL '12 days', NOW() - INTERVAL '2 days', NOW() - INTERVAL '2 days', 500, TRUE, 'Missing 3 blue tiles')
ON CONFLICT (id) DO NOTHING;

-- 5. Опашка за чакащи (FIFO за Terraforming Mars + запазена резервация за Ticket to Ride)
INSERT INTO waitlist_entries (id, game_id, member_id, requested_at, status)
VALUES
    ('55555555-5555-5555-5555-555555555501', '11111111-1111-1111-1111-111111111103', '22222222-2222-2222-2222-222222222201', NOW() - INTERVAL '1 day',   'WAITING'),
    ('55555555-5555-5555-5555-555555555502', '11111111-1111-1111-1111-111111111103', '22222222-2222-2222-2222-222222222202', NOW() - INTERVAL '6 hours', 'WAITING'),
    ('55555555-5555-5555-5555-555555555503', '11111111-1111-1111-1111-111111111102', '22222222-2222-2222-2222-222222222202', NOW() - INTERVAL '2 days',  'RESERVED')
ON CONFLICT (id) DO NOTHING;

-- 6. Начални одит записи
INSERT INTO audit_logs (id, event_type, entity_id, details, occurred_at)
VALUES
    (1, 'COPY_BORROWED',     '44444444-4444-4444-4444-444444444401', 'Member ivan.petrov@club.bg borrowed BV-0002 (Catan)',            NOW() - INTERVAL '2 days'),
    (2, 'COPY_BORROWED',     '44444444-4444-4444-4444-444444444402', 'Member georgi.stoyanov@club.bg borrowed BV-0004 (Terraforming Mars)', NOW() - INTERVAL '3 days'),
    (3, 'WAITLIST_RESERVED', '33333333-3333-3333-3333-333333333303', 'Copy BV-0003 reserved for elena.dimitrova@school.bg for 24h',   NOW() - INTERVAL '1 hour'),
    (4, 'COPY_SENT_REPAIR',  '33333333-3333-3333-3333-333333333306', 'Copy BV-0006 marked UNDER_REPAIR: Missing 3 blue tiles',        NOW() - INTERVAL '2 days')
ON CONFLICT (id) DO NOTHING;

SELECT setval(pg_get_serial_sequence('audit_logs', 'id'), COALESCE((SELECT MAX(id) FROM audit_logs), 1));
