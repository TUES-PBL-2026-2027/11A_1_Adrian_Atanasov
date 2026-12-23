# BoardVault — Проектиране на базата данни (E/R модел и схема)

Документът описва релационната схема на **BoardVault** за **PostgreSQL 17**, проектирана преди имплементацията на Java 25 приложението съобразно плана на проекта (`BoardVault_Project_Plan.pdf`).

## 1. E/R диаграма (Mermaid)

```mermaid
erDiagram
    board_games ||--|{ game_copies : "има физически копия (1:N)"
    game_copies ||--o{ loans : "се заема в (1:N)"
    members ||--o{ loans : "прави заеми (1:N)"
    members ||--o{ game_copies : "има запазено копие (1:0..N)"
    board_games ||--o{ waitlist_entries : "има чакащи (1:N)"
    members ||--o{ waitlist_entries : "чака за (1:N)"

    board_games {
        uuid id PK
        varchar title
        varchar category
        integer min_players
        integer max_players
        integer deposit_cents
        timestamptz created_at
    }

    game_copies {
        uuid id PK
        uuid game_id FK
        varchar inventory_code UK
        varchar state_type
        uuid reserved_for_member_id FK
        timestamptz reserved_until
        varchar repair_reason
    }

    members {
        uuid id PK
        varchar full_name
        varchar email UK
        varchar tier
        integer fine_balance_cents
        timestamptz created_at
    }

    loans {
        uuid id PK
        uuid copy_id FK
        uuid member_id FK
        timestamptz borrowed_at
        timestamptz due_at
        timestamptz returned_at
        integer fine_charged_cents
        boolean damaged
        varchar damage_notes
    }

    waitlist_entries {
        uuid id PK
        uuid game_id FK
        uuid member_id FK
        timestamptz requested_at
        varchar status
    }

    audit_logs {
        bigserial id PK
        varchar event_type
        uuid entity_id
        text details
        timestamptz occurred_at
    }
```

## 2. Връзки и кардиналности

| Връзка | Кардиналност | Foreign Key и поведение | Обяснение |
| --- | :---: | --- | --- |
| `board_games` → `game_copies` | **1 : N** | `game_id` (`ON DELETE RESTRICT`) | Едно заглавие може да има много физически кутии (`BV-0001`, `BV-0002`); заглавие не се трие, докато има копия. |
| `game_copies` → `loans` | **1 : N** | `copy_id` (`ON DELETE RESTRICT`) | Всяко физическо копие натрупва история от заеми; копие с история не се изтрива физически. |
| `members` → `loans` | **1 : N** | `member_id` (`ON DELETE RESTRICT`) | Един член може да заема множество копия (до лимита за неговия `tier`). |
| `members` → `game_copies` | **1 : 0..N** | `reserved_for_member_id` (`ON DELETE SET NULL`) | Попълва се само когато копие е в статус `RESERVED` за първия чакащ от опашката. |
| `board_games` ↔ `members` (чрез `waitlist_entries`) | **N : M** | `game_id`, `member_id` (`ON DELETE RESTRICT`) | Много членове могат да чакат за много игри, като таблицата пази реда (`requested_at`) и статуса (`WAITING`, `RESERVED`, `FULFILLED`, `EXPIRED`, `CANCELLED`). |
| `audit_logs` | *(без твърд FK)* | `entity_id` (логическо UUID) | Одит дневникът умишлено не ползва `FOREIGN KEY`, за да запазва пълна проследимост на събитията независимо от архивирането. |

## 3. Нормализация (3NF) и ключови проектни решения

1. **Разделяне на `board_games` и `game_copies` (3NF):**
   Ако заглавието, категорията и броят играчи стояха директно в таблицата на кутиите, при 5 броя от *Catan* информацията за играта щеше да се дублира 5 пъти и да създава риск от несъответствие при редакция. Отделянето премахва транзитивните зависимости и пази единен каталог.
2. **Пари в центове (`INTEGER`):**
   Колоните `deposit_cents`, `fine_balance_cents` и `fine_charged_cents` са цели числа в центове (напр. `1000` = `10.00 EUR`), за да няма грешки от закръгляне при плаваща запетая (`FLOAT`/`DOUBLE`). В Java слоя стойностите се мапват към fail-fast Value Object `Money(long cents)`.
3. **Защита на инвариантите в самата база (Defense in Depth):**
   - `uq_active_loan_per_copy` (`UNIQUE (copy_id) WHERE returned_at IS NULL`) гарантира на ниво БД, че едно физическо копие не може да бъде заето едновременно от двама членове.
   - `uq_active_waitlist_member_game` (`UNIQUE (game_id, member_id) WHERE status IN ('WAITING', 'RESERVED')`) предотвратява дублирани записи в опашката.
   - `chk_game_copies_reserved_data` и `chk_game_copies_repair_data` поддържат колоните в строг синхрон със `sealed interface CopyState` от Java 25 домейна.

## 4. Файлове и визуализация в dbdiagram.io

- Схема за БД (DDL): [db/init.sql](../db/init.sql)
- Начални тестови данни: [db/seed.sql](../db/seed.sql)
- DBML модел за диаграма: [db/schema.dbml](../db/schema.dbml)

**Как да генерираш диаграмата за предаване (PNG/PDF):**
1. Отвори [dbdiagram.io](https://dbdiagram.io/d).
2. Копирай съдържанието на `db/schema.dbml` в левия панел.
3. Използвай **Export → Export to PNG / PDF**, за да запазиш готовата Crow's Foot E/R диаграма.
