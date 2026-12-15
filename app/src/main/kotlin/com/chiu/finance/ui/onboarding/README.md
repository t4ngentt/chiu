# ui/onboarding

The one-time, optional first-run flow.

- `OnboardingViewModel` combines accounts and preferences to decide:
  - **existing install** (any account, flag unset) → complete with System theme and show the app;
  - **new install** (no accounts, flag unset) → four-screen flow with Light staged;
  - **completed** → app.
- Choices and the first-account draft are staged and mirrored into `SavedStateHandle`; process
  death restores the step and fields, while completing clears the draft. The app-wide theme does
  not change until Finish/Skip writes all preferences in one DataStore edit.
- The first account is saved immediately through `AccountRepository`; Ready shows its name.
- Skip persists the staged choices; Welcome and Currency expose one Skip outcome.
- System back on steps 2–4 walks back one step without finishing the activity.
- `AnimatedContent` uses a ≤24dp + fade transition through `ChiuMotion`; the footer CTA is
  disabled while that transition runs, and Add account / Start tracking show inline saving
  progress with disabled labels.
- `OnboardingScreen` wraps the flow in the staged `ChiuTheme` so appearance previews live.
