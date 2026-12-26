# BoardVault — Клуб за настолни игри и умна библиотека

**BoardVault** е приложение за управление на клубна библиотека за настолни игри с физически копия, диференцирани членски нива (`BASIC`, `STUDENT`, `PREMIUM`), автоматични политики за глоби, FIFO опашка за чакащи (Waitlist) и сервизен режим за повредени игри.

Приложението е проектирано за **Java 25 LTS** (с автоматична съвместимост за локална разработка на JDK 21 чрез Maven профил `jdk21-local`), **PostgreSQL 17** и **Docker Compose**.

## Структура на проекта

```text
Tues_project/
├── .env.example                 # Примерни env променливи (без истински тайни)
├── .gitignore
├── pom.xml                      # Maven конфигурация (с -Xlint:all -Werror)
├── mvnw / mvnw.cmd              # Maven Wrapper (не изисква глобален Maven)
├── db/                          # База данни (Фаза 1)
│   ├── init.sql                 # PostgreSQL 17 DDL схема, CHECK и индекси
│   ├── seed.sql                 # Идемпотентни начални данни за демо
│   └── schema.dbml              # DBML модел за dbdiagram.io
├── docs/
│   └── DATABASE_DESIGN.md       # E/R диаграма (Mermaid), 3NF и релации
└── src/
    ├── main/java/com/boardvault/
    │   └── domain/              # Чиста Java бизнес логика (0 SQL/HTTP импорти)
    │       ├── constants/       # Именувани константи (без magic numbers)
    │       ├── exception/       # Домейн изключения
    │       ├── model/
    │       │   ├── value/       # Immutable Value Objects (records) и enum-и
    │       │   └── entity/      # Домейн същности и техните инварианти
    │       ├── policy/          # Design Patterns
    │       │   ├── fine/        # Strategy (политики за глоби)
    │       │   ├── state/       # State (жизнен цикъл на физическото копие)
    │       │   └── event/       # Observer (домейн събития и слушатели)
    │       └── repository/      # Репозитори интерфейси (Dependency Inversion)
    └── test/java/com/boardvault/
        └── domain/
            ├── model/           # Unit тестове за модели и стойностни обекти
            └── policy/          # Unit тестове за Strategy, State и Observer
```

## Design Patterns

| Шаблон | Проблем | Решение | Къде е в кода |
| --- | --- | --- | --- |
| **Strategy** | Различните членски нива (`BASIC`, `STUDENT`, `PREMIUM`) начисляват глоби по различни формули. | `FineCalculationStrategy` + `FlatFineStrategy`, `StudentGraceFineStrategy`, `ProgressiveFineStrategy` и `FinePolicySelector`. | `domain/policy/fine/` |
| **State** | Едно физическо копие има 4 състояния със специфични данни и забранени преходи. | `sealed interface CopyState` с `AvailableState`, `LoanedState`, `ReservedState` и `UnderRepairState`; `GameCopy` делегира преходите. | `domain/policy/state/`, `GameCopy.java` |
| **Observer** | При връщане/ремонт трябва да реагират опашката и одит дневникът без силна свързаност. | `sealed interface DomainEvent`, `DomainEventListener` и типобезопасен `DomainEventPublisher`. | `domain/policy/event/` |

## Етапи на разработка (Фаза 2 — Backend)

- [x] **Етап 2.1:** Maven Wrapper, Git конфигурация, база данни от Фаза 1, домейн константи, Value Objects, Entities, Exceptions и unit тестове.
- [x] **Етап 2.2:** Design Patterns (`Strategy`, `State`, `Observer`) и Repository интерфейси.
- [ ] **Етап 2.3:** Use-Case услуги (`LoanService`, `WaitlistService`, `MemberService`, `CatalogService`), `InMemory*` хранилища и пълни unit тестове.
- [ ] **Етап 2.4:** PostgreSQL JDBC репозиторита с HikariCP и конфигурация.

## Стартиране на unit тестовете

На Windows (PowerShell):
```powershell
.\mvnw.cmd test
```

На Linux / macOS:
```bash
./mvnw test
```
