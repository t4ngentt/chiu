# core/id

`UuidV7` generates time-ordered UUID v7 identifiers: a 48-bit millisecond prefix plus
random bits, with the correct version and IETF variant.

- Used for account and transaction IDs so future sync/merge stays sane.
- The `Clock` is injectable for deterministic tests.
- Never use auto-increment IDs for user data.

Tests: `app/src/test/kotlin/com/chiu/finance/core/id/UuidV7Test.kt`.
