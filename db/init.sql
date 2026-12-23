-- BoardVault — PostgreSQL 17 Schema Initialization Script
-- Автоматично се изпълнява при първоначално стартиране на PostgreSQL контейнера.

CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- 1. Заглавия на настолни игри (каталог)
CREATE TABLE IF NOT EXISTS board_games (
    id            UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    title         VARCHAR(150) NOT NULL,
    category      VARCHAR(80)  NOT NULL,
    min_players   INTEGER      NOT NULL,
    max_players   INTEGER      NOT NULL,
    deposit_cents INTEGER      NOT NULL,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_board_games_title    CHECK (char_length(trim(title)) > 0),
    CONSTRAINT chk_board_games_category CHECK (char_length(trim(category)) > 0),
    CONSTRAINT chk_board_games_players  CHECK (min_players >= 1 AND max_players >= min_players),
    CONSTRAINT chk_board_games_deposit  CHECK (deposit_cents >= 0)
);

-- 2. Членове на клуба
CREATE TABLE IF NOT EXISTS members (
    id                 UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    full_name          VARCHAR(120) NOT NULL,
    email              VARCHAR(255) NOT NULL,
    tier               VARCHAR(20)  NOT NULL,
    fine_balance_cents INTEGER      NOT NULL DEFAULT 0,
    created_at         TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_members_email        UNIQUE (email),
    CONSTRAINT chk_members_full_name   CHECK (char_length(trim(full_name)) > 0),
    CONSTRAINT chk_members_email_fmt   CHECK (position('@' IN email) > 1),
    CONSTRAINT chk_members_tier        CHECK (tier IN ('BASIC', 'STUDENT', 'PREMIUM')),
    CONSTRAINT chk_members_fine_bal    CHECK (fine_balance_cents >= 0)
);

-- 3. Физически копия на игрите
CREATE TABLE IF NOT EXISTS game_copies (
    id                     UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    game_id                UUID         NOT NULL,
    inventory_code         VARCHAR(16)  NOT NULL,
    state_type             VARCHAR(20)  NOT NULL DEFAULT 'AVAILABLE',
    reserved_for_member_id UUID         NULL,
    reserved_until         TIMESTAMPTZ  NULL,
    repair_reason          VARCHAR(255) NULL,

    CONSTRAINT fk_game_copies_game
        FOREIGN KEY (game_id) REFERENCES board_games(id) ON DELETE RESTRICT,
    CONSTRAINT fk_game_copies_reserved_member
        FOREIGN KEY (reserved_for_member_id) REFERENCES members(id) ON DELETE SET NULL,
    CONSTRAINT uq_game_copies_inventory_code UNIQUE (inventory_code),
    CONSTRAINT chk_game_copies_inv_format    CHECK (inventory_code ~ '^BV-[0-9]{4}$'),
    CONSTRAINT chk_game_copies_state_type    CHECK (state_type IN ('AVAILABLE', 'LOANED', 'RESERVED', 'UNDER_REPAIR')),
    CONSTRAINT chk_game_copies_reserved_data CHECK (
        (state_type <> 'RESERVED' AND reserved_for_member_id IS NULL AND reserved_until IS NULL)
        OR
        (state_type = 'RESERVED' AND reserved_for_member_id IS NOT NULL AND reserved_until IS NOT NULL)
    ),
    CONSTRAINT chk_game_copies_repair_data CHECK (
        (state_type <> 'UNDER_REPAIR' AND repair_reason IS NULL)
        OR
        (state_type = 'UNDER_REPAIR' AND repair_reason IS NOT NULL AND char_length(trim(repair_reason)) > 0)
    )
);

CREATE INDEX IF NOT EXISTS idx_game_copies_game  ON game_copies(game_id);
CREATE INDEX IF NOT EXISTS idx_game_copies_state ON game_copies(state_type);

-- 4. Заеми (активни и приключени)
CREATE TABLE IF NOT EXISTS loans (
    id                 UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    copy_id            UUID         NOT NULL,
    member_id          UUID         NOT NULL,
    borrowed_at        TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    due_at             TIMESTAMPTZ  NOT NULL,
    returned_at        TIMESTAMPTZ  NULL,
    fine_charged_cents INTEGER      NOT NULL DEFAULT 0,
    damaged            BOOLEAN      NOT NULL DEFAULT FALSE,
    damage_notes       VARCHAR(255) NULL,

    CONSTRAINT fk_loans_copy
        FOREIGN KEY (copy_id) REFERENCES game_copies(id) ON DELETE RESTRICT,
    CONSTRAINT fk_loans_member
        FOREIGN KEY (member_id) REFERENCES members(id) ON DELETE RESTRICT,
    CONSTRAINT chk_loans_due_after_borrow CHECK (due_at > borrowed_at),
    CONSTRAINT chk_loans_return_order     CHECK (returned_at IS NULL OR returned_at >= borrowed_at),
    CONSTRAINT chk_loans_fine_nonneg      CHECK (fine_charged_cents >= 0),
    CONSTRAINT chk_loans_damage_notes     CHECK (damaged OR damage_notes IS NULL)
);

-- Защита на ниво база: едно физическо копие не може да има два активни заема едновременно.
CREATE UNIQUE INDEX IF NOT EXISTS uq_active_loan_per_copy
    ON loans(copy_id)
    WHERE returned_at IS NULL;

CREATE INDEX IF NOT EXISTS idx_loans_member_active
    ON loans(member_id)
    WHERE returned_at IS NULL;

-- 5. Опашка за чакащи (Waitlist)
CREATE TABLE IF NOT EXISTS waitlist_entries (
    id           UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    game_id      UUID        NOT NULL,
    member_id    UUID        NOT NULL,
    requested_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    status       VARCHAR(20) NOT NULL DEFAULT 'WAITING',

    CONSTRAINT fk_waitlist_game
        FOREIGN KEY (game_id) REFERENCES board_games(id) ON DELETE RESTRICT,
    CONSTRAINT fk_waitlist_member
        FOREIGN KEY (member_id) REFERENCES members(id) ON DELETE RESTRICT,
    CONSTRAINT chk_waitlist_status
        CHECK (status IN ('WAITING', 'RESERVED', 'FULFILLED', 'EXPIRED', 'CANCELLED'))
);

-- Забранява дублирано активно чакане от един и същ член за една и съща игра.
CREATE UNIQUE INDEX IF NOT EXISTS uq_active_waitlist_member_game
    ON waitlist_entries(game_id, member_id)
    WHERE status IN ('WAITING', 'RESERVED');

-- Бързо извличане на първия чакащ в FIFO ред.
CREATE INDEX IF NOT EXISTS idx_waitlist_fifo
    ON waitlist_entries(game_id, requested_at ASC)
    WHERE status = 'WAITING';

-- 6. Одит дневник на домейн събитията (без FK, за да оцелява при архивиране)
CREATE TABLE IF NOT EXISTS audit_logs (
    id          BIGSERIAL   PRIMARY KEY,
    event_type  VARCHAR(60) NOT NULL,
    entity_id   UUID        NOT NULL,
    details     TEXT        NOT NULL,
    occurred_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_audit_event_type CHECK (char_length(trim(event_type)) > 0)
);

CREATE INDEX IF NOT EXISTS idx_audit_logs_entity_time
    ON audit_logs(entity_id, occurred_at DESC);
