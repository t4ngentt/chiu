# Handoff — resume here

Snapshot taken **2026-12-08**. Branch `main`, commit `3e3bef0`. Working tree clean; local
and `origin/main` matched at the time of writing.

Read in this order:

1. **This file** — where we stopped and what to do next.
2. [`progress.md`](progress.md) — phase status, evidence, blockers, session log.
3. [`docs/Chiu.md`](docs/Chiu.md) — the plan, rules, phases, TDD strategy.
4. [`docs/DESIGN.md`](docs/DESIGN.md) + [`docs/DESIGN_RESEARCH.md`](docs/DESIGN_RESEARCH.md)
   before touching UI.

---

## Where the project is

| Phase | Status |
|---|---|
| 0 — Foundations | **Blocked** on GitHub `workflow` scope. Core done; ktlint/detekt deferred to Phase 10. |
| 1 — Data core & accounts | **Done (code)**. Physical-device smoke run pending. |
| 2 — Manual entry engine | **In progress**. Ledger, quick-add, list/search/filter, edit/delete/undo done. Remaining: **account ledger + basic transfer**. |
| 3–11 | Not started. |

**Tests:** 111 JVM tests. **Build:** debug APK (~14 MB), lint green.

---

## Set up on the local PC

1. `git clone https://github.com/t4ngentt/chiu.git` and open the folder in Android Studio.
2. **Gradle JDK: 21** (full JDK). Android Studio's bundled JBR is usually 21; if not,
   install a JDK 21 and point *Settings → Build Tools → Gradle → Gradle JDK* at it.
3. SDK: **platform 36** + **build-tools 36.0.0**. Android Studio will offer to install them.
4. Let Android Studio create `local.properties`; it is gitignored and must not be committed.
5. Verify:

   ```bash
   ./gradlew testDebugUnitTest
   ./gradlew lint
   ./gradlew assembleDebug
   ```

**Do not source `scripts/dev-env.sh` on the local PC.** It exists for the Codespace and
points `ANDROID_HOME` at `/tmp/android-sdk` and `GRADLE_USER_HOME` at `/tmp/gradle`.

### Version guardrails

- AGP **9.0.1**, Gradle **9.1.0**, Kotlin **2.3.20**, JDK **21**.
- `compileSdk`/`targetSdk` **36**. AGP 9.0.1 does not support 37; do not bump until a stable
  AGP supports it (see `docs/adr/0001-stack.md`).
- Robolectric tests are pinned to **SDK 35**; 4.18.1 does not support 36.
- `gradle.properties` is tuned for an 8 GB/no-swap machine: 2 GB heap, one worker, Kotlin
  in-process, configuration cache off. On a stronger PC you may raise the heap, but change
  it deliberately and commit the change.

---

## What to do next (Phase 2 close-out)

### 1. Account ledger (recommended first)

A per-account screen showing that account's transactions and a **running balance**.

- Entry: tap an account card (currently opens edit; add a "View ledger" action, or open the
  ledger on card tap and move edit/archive elsewhere).
- Content: account header (name, type, currency, current balance), then day-grouped
  transactions with a running balance after each row.
- Empty state: "No transactions in this account" + Add transaction (prefilled with the
  account).
- Archived accounts: read-only history, no add.
- Tests first: running balance order (oldest → newest), opening + transactions, empty ledger,
  archived account read-only, single-currency only.

### 2. Basic transfer

Two linked legs, source → destination, atomic.

- `TransactionType.TRANSFER` is currently **ignored** by `BalanceCalculator`; do not reuse it
  for both legs.
- Add `TRANSFER_OUT` and `TRANSFER_IN` (or a `transferGroupId` with direction), and make the
  calculator apply `-amount` / `+amount` respectively.
- Repository needs an atomic `saveTransfer(source, destination)` using Room `@Transaction`.
- UI: a Transfer mode in the quick-add sheet with a destination account; exclude transfers
  from spending totals.
- Tests first: source decreases, destination increases, spending totals exclude both legs,
  both legs share a group id, failure writes neither leg.

### 3. Then

- Mark Phase 2 done in `progress.md` with evidence.
- Run the physical-device smoke checklist on this PC.
- Start Phase 3 (organizing: custom categories, tags, merchants, saved entries, bulk edit).

---

## Open blockers / deferred

- **CI workflow not active.** Token lacks `workflow` scope. To enable, run
  `env -u GITHUB_TOKEN gh auth refresh -h github.com -s workflow` then follow
  `docs/ci/README.md`. The workflow is tracked at `docs/ci/android.yml`.
- **ktlint + detekt** deferred to Phase 10 (Gradle 9/AGP 9 support lags).
- **Physical-device smoke run** still pending. Checklist: create bank/card/loan, add expense,
  edit it, delete + undo, reconcile, toggle grouping, open Settings.
- **Phase 0** stays blocked until CI is activated.

---

## Rules for whoever resumes

1. `git pull` first. Check `git status`; if the local PC left uncommitted work, inspect it
   before touching anything.
2. Read `progress.md`; a phase is `Done` only with evidence.
3. TDD: failing test → RED verified → minimum code → GREEN → full suite → commit.
4. Conventional Commits, one logical change per commit. Push each slice.
5. Update `progress.md` at every phase/milestone change. Never mark a phase done in
   `docs/Chiu.md`; status lives in `progress.md`.
6. Money only through `AmountText`; every user-facing string in `strings.xml`; no secrets,
   real financial data, or keystores in the public repo.
7. If a skill/suggestion contradicts a locked decision, `docs/Chiu.md` wins; record the
   conflict instead of silently following it.

---

## Map

```
app/src/main/kotlin/com/chiu/finance/
  core/        money formatter/parser, AmountText, UUID v7
  domain/      accounts, transactions, categories, preferences (pure Kotlin)
  data/        Room entities/DAOs/mappers/repositories, DataStore
  di/          Hilt modules
  ui/          accounts, transactions, settings, theme
app/src/test/  mirrors the packages + integration/
docs/          plan, design, ADRs, CI template
progress.md    phase status + session log
HANDOFF.md     this file
```

Latest commits: `e7562fc` (edit/delete/undo), `3e3bef0` (docs).
