# Screenshot matrix

Phase 9 visual audit was rendered with the real Compose previews at phone width using:

```bash
cd app
source ../scripts/dev-env.sh
android preview render \
  --fqn=com.chiu.finance.ui.dashboard.DashboardScreenKt.DashboardContentPreview \
  --fqn=com.chiu.finance.ui.accounts.AccountsScreenKt.AccountCardPreview \
  --fqn=com.chiu.finance.ui.transactions.TransactionsScreenKt.TransactionRowMarksPreview \
  --fqn=com.chiu.finance.ui.budgets.BudgetsScreenKt.BudgetsContentPreview \
  --fqn=com.chiu.finance.ui.calendar.CalendarScreenKt.CalendarContentPreview \
  --fqn=com.chiu.finance.ui.calendar.CalendarScreenKt.CalendarDaySheetPreview \
  --fqn=com.chiu.finance.ui.flow.FlowScreenKt.FlowContentPreview \
  --fqn=com.chiu.finance.ui.settings.SettingsScreenKt.SettingsContentPreview \
  --fqn=com.chiu.finance.ui.navigation.FloatingDockKt.FloatingDockPreview \
  --fqn=com.chiu.finance.ui.onboarding.OnboardingScreenKt.OnboardingReadyPreview \
  -o /tmp/chiu-phase9
```

## Covered

| Surface | Light | Dark | Privacy |
|---|---|---|---|
| Dashboard + hero | ✅ | ✅ | ✅ (preview fails closed) |
| Accounts / account card | ✅ | — | ✅ (inherits fail-closed) |
| Budgets | ✅ | ✅ | ✅ (inherits fail-closed) |
| Calendar month + day sheet | ✅ | ✅ | ✅ (inherits fail-closed) |
| Flow | ✅ | ✅ | ✅ (amount labels masked) |
| Net worth | — | — | — (preview not rendered yet) |
| Bills | — | — | — (preview not rendered yet) |
| Settings | ✅ | ✅ | ✅ (toggle checked in preview wrapper) |
| Transaction row marks | ✅ | ✅ | ✅ dedicated preview |
| Dock | ✅ | ✅ | n/a |
| Onboarding Ready | ✅ | — | n/a |

Dashboard, Budgets, Calendar, and Flow also render at 200% font scale. The dock has a
dedicated 200% preview. Tag-row marks at 200% are covered by fixed-size mark rendering, not a
separate preview yet.

## Known gaps for Phase 10

- Screen previews inherit `LocalPrivacy = true` because the component defaults fail closed.
  They are therefore privacy screenshots unless a wrapper provides `false`. Normal-amount
  variants need a wrapper when the automated Roborazzi matrix is added.
- Roborazzi is not wired yet; the matrix above is rendered on demand. Phase 10 should record
  goldens under `build/outputs/roborazzi` and verify them in CI.
- Net worth and Bills do not have dedicated previews yet; add them with the automated matrix.
- Long-content stress at 320dp and a full TalkBack traversal remain manual/device checks.
