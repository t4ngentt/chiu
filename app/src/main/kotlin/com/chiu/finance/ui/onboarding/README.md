# ui/onboarding

The one-time, optional first-run flow.

- `OnboardingViewModel` combines accounts and preferences to decide:
  - **existing install** (any account, flag unset) → complete with System theme and show the app;
  - **new install** (no accounts, flag unset) → four-screen flow with Light staged;
  - **completed** → app.
- Choices are staged in memory. The app-wide theme does not change until Finish/Skip writes all
  preferences in one DataStore edit.
- The first account is saved immediately through `AccountRepository`; Ready shows its name.
- Skip persists the staged choices; there is no resume surface.
- `OnboardingScreen` wraps the flow in the staged `ChiuTheme` so appearance previews live.
