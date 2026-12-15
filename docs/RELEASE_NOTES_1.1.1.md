# Chiu 1.1.1

Phase 14 is a motion, navigation and state-resilience release: Chiu responds in ≤240ms,
behaves like a native Android app under system/predictive back, and keeps drafts and
filters through rotation and process death.

## Motion & navigation

- Added `ChiuMotion`: `snap` 0ms, `micro` 120ms, `inline` 180ms, `screenIn` 220ms,
  `screenOut` 160ms, `tab` 120ms, hard ceiling 240ms; two easing curves only (`Enter` and
  `Exit`) and 8dp/24dp shifts instead of screen-width fractions.
- Replaced Navigation 3's default 700ms crossfade with explicit specs: push fade + 24dp
  shift (220/160ms), pop and predictive-pop sharing the same target spec, and 120ms
  root-tab crossfades with no directional slide.
- Onboarding and calendar transitions use ≤24dp + fade; calendar keeps month direction.
- Category/budget bars and Vico charts animate data changes only (≤180ms, ease-out; Vico
  first-frame animation off). “More details” expands at 180ms. Privacy hide and lock still
  snap; unlock fades in gently; reduced motion at scale 0 and 0.5 is tested.
- System back walks onboarding steps 2–4 without finishing the activity; back on a non-Home
  root tab returns Home; dirty add-transaction back shows a discard confirmation. Manifest
  opts into predictive back; `windowSoftInputMode` moved to the activity.

## Sheets, state & focus

- Programmatic add/filter sheet closes run through `sheetState.hide()` before state is
  dropped; calendar day sheet hides before opening edit; snackbar/state commits don't wait
  on animation. Onboarding CTA is guarded during its transition; Add account and Start
  tracking show inline saving progress.
- Saved-entry chips and date/tag pickers clear focus first; amount focus is requested once
  per sheet opening after settle (no hardcoded delays), not re-opened after rotation or
  lock/unlock. Lock clears focus safely. Filter sheet gains `imePadding()` + sticky
  actions; Tag/Category editors use sticky footers.
- Add-sheet pickers, settings dialogs, calendar day sheet, transaction selection/dialogs and
  filter draft survive rotation via `rememberSaveable`.
- Onboarding draft, in-progress transaction entry, and transaction search/type/advanced
  filters restore after process death through `SavedStateHandle`.
- Snackbar host respects navigation-bar/IME insets and dock clearance, dismisses stale
  confirmations, and keeps Undo tied to the specific deleted transaction.
- Floating dock now has one measured moving active pill, merged tab/selected semantics,
  48dp targets, and active-tab reselect (Calendar → today; Home/Plan/Transactions → top).

## Verification

- **554 tests, 0 failures**; `lintDebug` **0 errors / 29 warnings** (28 prior + expected
  API-33 `enableOnBackInvokedCallback` attribute warning).
- Signed release artifacts: `chiu-release.apk` (**25,059,769 bytes**) and
  `chiu-release.aab` (**20,653,594 bytes**), signed with the existing Chiu certificate and
  containing `libsqlcipher.so` for all four packaged ABIs.
- Device-only checks (predictive-back feel, IME/rotation/process death on hardware, 1.1.0
  and 1.1.1 smoke) remain recommended on a physical device; the prior 1.0.2 device check
  was clean.

## Release

- Version `1.1.1`, `versionCode` 5.
- SHA-256: APK `abdd08fef91a3848c0690fc3872800c152fd4c0297e098c36d19682541c9fe20`;
  AAB `e8b15342570dda24577145c2555300d0a134ca775a36f5efa1cc622f8d9b2016`.
