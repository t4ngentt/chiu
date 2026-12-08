# Chiu

A personal finance tracker for Indian finances — accounts, credit cards, loans, UPI-aware
transactions, budgets, a finance calendar, and local-only privacy.

**Status:** pre-development. The design and phased implementation plan live in
[`docs/Chiu.md`](docs/Chiu.md). No application code exists yet.

## What it will be

- Native Android, Kotlin + Jetpack Compose.
- Fully local: no server, no account, no network calls. Your data never leaves the phone.
- Indian by default: `₹1,00,000` / lakh / crore formatting, UPI spend vs P2P vs
  self-transfer, SIP/EMI/credit-card cycles.
- Privacy mode: one toggle blurs every money value. Biometric lock guards access.

## Principles

- Test-driven development: no production code without a failing test first.
- Readable, modular, secure — see the engineering standards in the plan.
- Every amount renders through one `AmountText` primitive, so privacy mode can never leak.

## Repository layout

```
docs/Chiu.md    # the plan: features, phases, rules, TDD strategy
```

The Android project (`app/`, `gradle/`, etc.) is added in Phase 0.

## Privacy

This repository is public. It must never contain real financial data, screenshots with
real amounts, keystores, or `local.properties`. See `.gitignore`.

## License

No license has been chosen yet. Without one, all rights are reserved.
