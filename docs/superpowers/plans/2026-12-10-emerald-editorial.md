# Emerald Editorial Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Give Chiu a visible, tonal green personality in light mode, keep dark as a peer, and add an immediately effective Light/System/Dark preference.

**Architecture:** Extend the existing Material 3 scheme and `ChiuColors` with forest/sage/sand roles, apply them to one hero surface per screen, the dock, icon halos, section rules, and progress tracks. Add `ThemeMode` to DataStore and resolve it in `ChiuTheme`. Onboarding itself is Phase 8.5; this plan only inserts its roadmap section and builds the theme foundation it will reuse.

**Tech Stack:** Kotlin 2.3.20, Compose (BOM 2026.03.01), Material3, Hilt, DataStore, JUnit 4, Robolectric Compose tests.

**Spec:** [`docs/superpowers/specs/2026-12-10-emerald-editorial-onboarding-design.md`](../specs/2026-12-10-emerald-editorial-onboarding-design.md)

## Scope

This plan implements **workstream 1** (Emerald Editorial) and the **Phase 8.5 roadmap text**.
The four onboarding screens are specified but **not implemented here**; they get their own
plan when Phase 8.5 starts. The theme preference and Settings picker built here are exactly
what onboarding will write later.

## Global Constraints

- minSdk 26; compileSdk/targetSdk 36; Gradle 9.1.0; AGP 9.0.1; JDK 21.
- No new dependencies. IBM Plex Sans stays the only app font in this plan.
- Every colour pair used for text meets 4.5:1; interactive borders meet 3:1.
- Light mode gains personality; **dark tokens keep their current character** and only map
  the new roles.
- At most one forest content surface per screen; sage stays under ~20% of the viewport.
- No gradients, glass, neon, or a second brand hue.
- All strings in `strings.xml`; money through `AmountText`.
- TDD for behaviour; visual changes are verified by rendered light/dark screenshots.
- Conventional Commits, one logical change per commit. Do not push unless asked.

## Review Focus

- **Contrast regressions:** every new pair, especially cream-on-forest, emerald-on-sage,
  muted-on-paper, and control outlines in both themes.
- **Over-colouring:** more than one forest content block, a sage slab, or green text used as
  body copy means the design failed even if contrast passes.
- **Dark-mode drift:** the light refresh must not wash green across dark surfaces; dark should
  still read as deep ink with precise emerald.
- **Theme switching:** Light/System/Dark must change immediately, survive relaunch, and not
  flash the wrong background at startup.
- **Large text and narrow width:** hero, dock, settings rows, and empty states must hold at
  200% font and 360dp.

Each focus line maps to a test in Tasks 1–4, except the purely visual “over-colouring” check,
which is a rendered-screenshot gate in Tasks 2, 3, and 5.

---

### Task 1: Theme tokens, `ThemeMode`, and contrast guards

**Files:**
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/theme/Color.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/theme/Theme.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/domain/preferences/UserPreferences.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/data/preferences/DataStorePreferencesRepository.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/settings/SettingsViewModel.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/MainActivity.kt`
- Modify: `app/src/test/kotlin/com/chiu/finance/testing/FakePreferencesRepository.kt`
- Modify: `app/src/test/kotlin/com/chiu/finance/ui/settings/SettingsViewModelTest.kt`
- Create: `app/src/main/kotlin/com/chiu/finance/domain/preferences/ThemeMode.kt`
- Test: `app/src/test/kotlin/com/chiu/finance/domain/preferences/ThemeModeTest.kt`
- Test: `app/src/test/kotlin/com/chiu/finance/ui/theme/ThemeContrastTest.kt`
- Test: `app/src/test/kotlin/com/chiu/finance/data/preferences/DataStorePreferencesRepositoryTest.kt`

**Interfaces:**
- Produces:
  - `enum class ThemeMode { LIGHT, SYSTEM, DARK }`
  - `fun ThemeMode?.isDark(systemDark: Boolean): Boolean` (null behaves as SYSTEM)
  - `UserPreferences(..., themeMode: ThemeMode? = null)`
  - `PreferencesRepository.setThemeMode(themeMode: ThemeMode)`
  - `ChiuTheme(themeMode: ThemeMode? = null, content)`
  - `ChiuColors` gains `heroSurface`, `onHero`, `heroMuted`, `heroAccent`, `heroNegative`,
    `sage`, `sand`, `progressTrack`, `dockActive`, `onDockActive`, `todayRing`.

- [ ] **Step 1: Write the failing resolution and contrast tests**

`ThemeModeTest.kt`:

```kotlin
package com.chiu.finance.domain.preferences

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeModeTest {

  @Test
  fun light_never_uses_dark() {
    assertFalse(ThemeMode.LIGHT.isDark(systemDark = true))
  }

  @Test
  fun dark_always_uses_dark() {
    assertTrue(ThemeMode.DARK.isDark(systemDark = false))
  }

  @Test
  fun system_follows_the_device() {
    assertTrue(ThemeMode.SYSTEM.isDark(systemDark = true))
    assertFalse(ThemeMode.SYSTEM.isDark(systemDark = false))
  }

  @Test
  fun unset_follows_the_device_for_upgrades() {
    assertTrue(null.isDark(systemDark = true))
    assertFalse(null.isDark(systemDark = false))
  }
}
```

`ThemeContrastTest.kt`:

```kotlin
package com.chiu.finance.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import kotlin.math.max
import kotlin.math.min
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeContrastTest {

  @Test
  fun light_text_pairs_meet_aa() {
    assertContrast(ForestLight, OnForestLight, 7.0)
    assertContrast(EmeraldLight, Color.White, 4.5)
    assertContrast(MutedInkLight, PaperLight, 4.5)
    assertContrast(InkLight, PaperLight, 7.0)
    assertContrast(NegativeLight, PaperLight, 4.5)
    assertContrast(HeroNegativeLight, ForestLight, 4.5)
    assertContrast(HeroAccentLight, ForestLight, 4.5)
  }

  @Test
  fun light_control_outline_is_visible() {
    assertContrast(OutlineLight, PaperLight, 3.0)
  }

  @Test
  fun light_green_on_sage_meets_aa() {
    assertContrast(EmeraldLight, SageLight, 4.5)
    assertContrast(InkLight, SageLight, 4.5)
  }

  @Test
  fun dark_pairs_keep_their_character() {
    assertContrast(EmeraldDark, PaperDark, 4.5)
    assertContrast(MutedInkDark, PaperDark, 4.5)
    assertContrast(InkDark, PaperDark, 7.0)
    assertContrast(OutlineDark, PaperDark, 3.0)
  }

  private fun assertContrast(a: Color, b: Color, minimum: Double) {
    val ratio = ratio(a, b)
    assertTrue("$a on $b was $ratio, wanted >= $minimum", ratio >= minimum)
  }

  private fun ratio(a: Color, b: Color): Double {
    val la = a.luminance().toDouble() + 0.05
    val lb = b.luminance().toDouble() + 0.05
    return max(la, lb) / min(la, lb)
  }
}
```

`SettingsViewModelTest.kt` gains:

```kotlin
  @Test
  fun setting_a_theme_mode_delegates_to_the_repository() = runTest(dispatcher) {
    viewModel.setThemeMode(ThemeMode.DARK)
    advanceUntilIdle()

    assertEquals(listOf(ThemeMode.DARK), repository.themeChanges)
  }
```

- [ ] **Step 2: Run tests to verify they fail**

Run: `./gradlew testDebugUnitTest --tests "com.chiu.finance.domain.preferences.ThemeModeTest" --tests "com.chiu.finance.ui.theme.ThemeContrastTest"`
Expected: FAIL — unresolved `ThemeMode` and new colour tokens.

- [ ] **Step 3: Implement the tokens and theme mode**

`Color.kt` final values (replace the light block, add dark roles):

```kotlin
val PaperLight = Color(0xFFF6F3EC)
val SurfaceLight = Color(0xFFFFFFFF)
val InkLight = Color(0xFF121A17)
val MutedInkLight = Color(0xFF5D6862)
val BorderLight = Color(0xFFDDD8CC)
val OutlineLight = Color(0xFF7C877F)
val EmeraldLight = Color(0xFF0F6B57)
val EmeraldContainerLight = Color(0xFFD9ECE4)
val SageLight = Color(0xFFE7F0EA)
val SandLight = Color(0xFFEFE7D7)
val ForestLight = Color(0xFF103B32)
val OnForestLight = Color(0xFFF3F8F4)
val ForestMutedLight = Color(0xFFB9CFC4)
val HeroAccentLight = Color(0xFF8FE3C7)
val HeroNegativeLight = Color(0xFFFFB4A6)
val NegativeLight = Color(0xFFB3402F)
val WarningLight = Color(0xFF8A5A00)

val OutlineDark = Color(0xFF5A686F)
val BorderDark = Color(0xFF2A313A)
val SageDark = Color(0xFF1A2A25)
val SandDark = Color(0xFF2A2418)
val ForestDark = Color(0xFF102A24)
val OnForestDark = Color(0xFFE6F4EE)
val ForestMutedDark = Color(0xFF9DB8AC)
```

Keep `PaperDark`, `SurfaceDark`, `InkDark`, `MutedInkDark`, `EmeraldDark`,
`EmeraldContainerDark`, `NegativeDark`, `WarningDark` unchanged.

`Theme.kt`:
- Add the fields to `ChiuColors` and the `LocalChiuColors` default.
- Light scheme: `background = PaperLight`, `surfaceContainerLow = SurfaceLight`,
  `surfaceContainerLowest = SurfaceLight`, `surfaceContainer = PaperLight`,
  `surfaceContainerHigh = Color(0xFFEFEAE0)`, `outline = OutlineLight`,
  `outlineVariant = BorderLight`, `secondaryContainer = SageLight`,
  `onSecondaryContainer = Color(0xFF123A33)`, `tertiaryContainer = SandLight`.
- Dark scheme: `outline = OutlineDark`, `outlineVariant = BorderDark`,
  `secondaryContainer = SageDark`, `onSecondaryContainer = Color(0xFFCFE2D7)`.
- Provide `heroSurface = if (dark) SurfaceDark else ForestLight`, `onHero = if (dark) InkDark
  else OnForestLight`, `heroMuted = if (dark) MutedInkDark else ForestMutedLight`,
  `heroAccent = if (dark) EmeraldDark else HeroAccentLight`, `heroNegative = if (dark)
  NegativeDark else HeroNegativeLight`, `sage = if (dark) SageDark else SageLight`,
  `sand = if (dark) SandDark else SandLight`, `progressTrack = if (dark)
  Color(0xFF222932) else SageLight`, `dockActive = if (dark) EmeraldDark else
  ForestLight`, `onDockActive = if (dark) Color(0xFF06251F) else OnForestLight`,
  `todayRing = if (dark) EmeraldDark else ForestLight`.
- `ChiuTheme(themeMode: ThemeMode? = null, content)` resolves
  `darkTheme = themeMode.isDark(isSystemInDarkTheme())`.

`ThemeMode.kt`:

```kotlin
package com.chiu.finance.domain.preferences

enum class ThemeMode { LIGHT, SYSTEM, DARK }

fun ThemeMode?.isDark(systemDark: Boolean): Boolean =
  when (this) {
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
    ThemeMode.SYSTEM, null -> systemDark
  }
```

`UserPreferences`: add `val themeMode: ThemeMode? = null`.
`PreferencesRepository`: add `suspend fun setThemeMode(themeMode: ThemeMode)`.
`DataStorePreferencesRepository`: key `stringPreferencesKey("theme_mode")`, write
`themeMode.name`, parse with `ThemeMode.entries.firstOrNull { it.name == stored }`.

`SettingsViewModel`: add `fun setThemeMode(themeMode: ThemeMode) { viewModelScope.launch { repository.setThemeMode(themeMode) } }`.

`FakePreferencesRepository`: add `val themeChanges = mutableListOf<ThemeMode>()` and the setter,
updating `preferences.value` to `copy(themeMode = themeMode)`.

`MainActivity`: collect `settingsViewModel.uiState`, derive
`(state as? SettingsUiState.Content)?.preferences?.themeMode`, pass to `ChiuTheme(themeMode = ...)`.
This changes the theme live when Settings writes it.

- [ ] **Step 4: Add the persistence test**

`DataStorePreferencesRepositoryTest.kt`:

```kotlin
package com.chiu.finance.data.preferences

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.chiu.finance.domain.preferences.ThemeMode
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DataStorePreferencesRepositoryTest {

  @get:Rule val tempFolder = TemporaryFolder()

  @Test
  fun theme_mode_survives_a_new_repository_instance() = runBlocking {
    val file = File(tempFolder.root, "settings.preferences_pb")
    val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    try {
      val store = PreferenceDataStoreFactory.create(scope = scope, produceFile = { file })
      val repository = DataStorePreferencesRepository(store)
      repository.setThemeMode(ThemeMode.DARK)
      assertEquals(ThemeMode.DARK, repository.preferences.first().themeMode)
    } finally {
      scope.cancel()
    }
  }
}
```

- [ ] **Step 5: Run tests to verify they pass**

Run: `./gradlew testDebugUnitTest --tests "com.chiu.finance.domain.preferences.ThemeModeTest" --tests "com.chiu.finance.ui.theme.ThemeContrastTest" --tests "com.chiu.finance.data.preferences.DataStorePreferencesRepositoryTest" --tests "com.chiu.finance.ui.settings.SettingsViewModelTest"`
Expected: PASS.

- [ ] **Step 6: Commit**

```bash
git add app/src/main/kotlin/com/chiu/finance/ui/theme app/src/main/kotlin/com/chiu/finance/domain/preferences app/src/main/kotlin/com/chiu/finance/data/preferences app/src/main/kotlin/com/chiu/finance/ui/settings/SettingsViewModel.kt app/src/main/kotlin/com/chiu/finance/MainActivity.kt app/src/test/kotlin/com/chiu/finance
git commit -m "feat(theme): add emerald editorial tokens and theme mode"
```

---

### Task 2: Home hero, quick actions, dock, and section rule

**Files:**
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/charts/ChartComponents.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/dashboard/DashboardScreen.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/navigation/FloatingDock.kt`
- Create: `app/src/main/kotlin/com/chiu/finance/ui/components/SectionHeading.kt`

**Interfaces:**
- Consumes: `LocalChiuColors` fields from Task 1.
- Produces:
  - `Sparkline(points, summary, modifier, color: Color = MaterialTheme.colorScheme.primary)`
  - `SectionHeading(title: String, modifier: Modifier = Modifier)`
  - `KpiCard` renders its own hero colours (no `amountColor` parameter).

- [ ] **Step 1: Implement the hero and accents**

`KpiCard`: use `CardDefaults.cardColors(containerColor = hero.heroSurface)`; label colour
`hero.heroMuted`; amount colour `hero.onHero` unless the value is negative, then
`hero.heroNegative`; sparkline colour `hero.heroAccent`. Remove the `amountColor` parameter and
update the Home call. The dark hero is the normal dark surface, so it stays quiet.

`QuickAction`: wrap the icon in a 40dp `Box` with `sage` circle and `primary` tint; keep the
white card, 78dp height, and ink label.

`FloatingDock`: active pill uses `dockActive` container and `onDockActive` content; inactive
items unchanged; quick-add stays `primary`.

`SectionHeading`: a `Column` with a 2dp × 16dp `primary` rule, 8dp gap, then the title in
`titleMedium`. Use it for the Accounts header on Home (replace the plain `Text`), export it for
Settings sections in Task 3, and add it to `ui/components/README.md`.

- [ ] **Step 2: Render Home and review**

Run: `android --sdk=/tmp/android-sdk preview render :app --fqn com.chiu.finance.ui.dashboard.DashboardScreenKt.DashboardContentPreview --output=/tmp/chiu-editorial-home`

Review light and dark:
- exactly one forest content surface (the hero);
- cream amount/label and mint sparkline on forest;
- sage icon halos, ink labels;
- forest active dock pill with cream content (light), emerald pill (dark);
- no green-on-green and no sage slab.

Expected: the light Home reads warmer and more branded; dark is materially unchanged.

- [ ] **Step 3: Commit**

```bash
git add app/src/main/kotlin/com/chiu/finance/ui/charts/ChartComponents.kt app/src/main/kotlin/com/chiu/finance/ui/dashboard/DashboardScreen.kt app/src/main/kotlin/com/chiu/finance/ui/navigation/FloatingDock.kt app/src/main/kotlin/com/chiu/finance/ui/components/SectionHeading.kt
git commit -m "feat(theme): add editorial home hero and accents"
```

---

### Task 3: Secondary surfaces and remaining screens

**Files:**
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/budgets/BudgetsScreen.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/components/ChiuEmptyState.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/dashboard/DashboardScreen.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/transactions/TransactionsScreen.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/calendar/CalendarScreen.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/settings/SettingsScreen.kt`

**Interfaces:**
- Consumes: `LocalChiuColors.sage`, `.progressTrack`, `.todayRing`, `.heroSurface`, and
  `SectionHeading`.
- Produces: no new public API; existing composables keep their signatures.
- [ ] **Step 1: Apply sage and today-ring tokens**

- `BudgetBar` track: `LocalChiuColors.current.progressTrack` (sage in light,
  `surfaceContainerHigh` in dark).
- `ChiuEmptyState` halo: `LocalChiuColors.current.sage`; icon stays `primary`.
- Dashboard `AccountSummaryCard` icon circle: `sage`; icon `primary`.
- Transactions category icon circle: `sage`; icon `primary`.
- Calendar day-sheet category circle: `sage`; icon `primary`.
- Calendar today border: `LocalChiuColors.current.todayRing`.
- Settings `SettingsSection` headers: use `SectionHeading`.
- Keep all semantic negative/warning colours unchanged.

- [ ] **Step 2: Render the remaining screens**

Run: `android --sdk=/tmp/android-sdk preview render :app --fqn com.chiu.finance.ui.budgets.BudgetsScreenKt.BudgetsContentPreview --fqn com.chiu.finance.ui.calendar.CalendarScreenKt.CalendarContentPreview --fqn com.chiu.finance.ui.settings.SettingsScreenKt.SettingsContentPreview --fqn com.chiu.finance.ui.transactions.TransactionsScreenKt.TransactionRowPreview --output=/tmp/chiu-editorial-secondary`

Review light and dark:
- sage tracks/halos are washes, not slabs;
- today ring is visible in both themes;
- settings section rules are consistent, not noisy;
- no screen has two forest content surfaces.

- [ ] **Step 3: Commit**

```bash
git add app/src/main/kotlin/com/chiu/finance/ui/budgets app/src/main/kotlin/com/chiu/finance/ui/components app/src/main/kotlin/com/chiu/finance/ui/dashboard app/src/main/kotlin/com/chiu/finance/ui/transactions app/src/main/kotlin/com/chiu/finance/ui/calendar app/src/main/kotlin/com/chiu/finance/ui/settings
git commit -m "feat(theme): apply sage accents across secondary surfaces"
```

---

### Task 4: Settings appearance and Phase 8.5 roadmap

**Files:**
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/settings/SettingsScreen.kt`
- Modify: `app/src/main/res/values/strings.xml`
- Modify: `docs/Chiu.md`
- Modify: `docs/DESIGN.md`
- Modify: `progress.md`
- Modify: `HANDOFF.md`
- Modify: `CHANGELOG.md`
- Test: `app/src/test/kotlin/com/chiu/finance/ui/settings/SettingsScreenTest.kt`

**Interfaces:**
- Consumes: `SettingsViewModel.setThemeMode`, `ThemeMode`, `SectionHeading`.
- Produces: Settings Appearance card with Light/System/Dark; Phase 8.5 in the roadmap.

- [ ] **Step 1: Write the failing Settings test**

```kotlin
package com.chiu.finance.ui.settings

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.chiu.finance.domain.preferences.ThemeMode
import com.chiu.finance.testing.FakePreferencesRepository
import com.chiu.finance.ui.theme.ChiuTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SettingsScreenTest {

  @get:Rule val compose = createComposeRule()

  private val repository = FakePreferencesRepository()

  @Test
  fun choosing_dark_writes_the_theme_preference() {
    compose.setContent {
      ChiuTheme {
        SettingsScreen(
          viewModel = SettingsViewModel(repository),
          onOpenCategories = {},
          onBack = {},
        )
      }
    }
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("Appearance").fetchSemanticsNodes().isNotEmpty()
    }
    compose.onNodeWithText("Dark").performClick()
    compose.waitUntil(5_000) { repository.themeChanges.contains(ThemeMode.DARK) }
  }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew testDebugUnitTest --tests "com.chiu.finance.ui.settings.SettingsScreenTest"`
Expected: FAIL — no Appearance section.

- [ ] **Step 3: Implement the Appearance card and roadmap docs**

Strings:

```xml
<string name="appearance">Appearance</string>
<string name="appearance_hint">Choose how Chiu looks. System follows your phone.</string>
<string name="theme_light">Light</string>
<string name="theme_light_hint">Warm paper and forest hero</string>
<string name="theme_system">System</string>
<string name="theme_system_hint">Follow the phone</string>
<string name="theme_dark">Dark</string>
<string name="theme_dark_hint">Deep ink with emerald accents</string>
```

Settings: insert an Appearance `SettingsSection` before the currency section, with a `Card`
of three `ChoiceRow`s using `preferences.themeMode ?: ThemeMode.SYSTEM` for selection, calling
`viewModel::setThemeMode`. Use the existing `ChoiceRow`.

`docs/Chiu.md`: insert **Phase 8.5 — Optional onboarding** after `- [ ] Phase 8 complete` and
before Phase 9, with the deliverables/tests/exit from the spec’s Roadmap section. Do not
renumber existing phases.

`docs/DESIGN.md`: replace the colour section with the Emerald Editorial rules (three tones,
presence discipline, outline roles, light/dark values) and add the onboarding/theme note.
`progress.md` and `HANDOFF.md`: add the 8.5 row as “Not started”; update the current phase
status language. `CHANGELOG.md`: add a `### Changed` bullet for the visual refresh and theme
picker.

- [ ] **Step 4: Run tests to verify they pass**

Run: `./gradlew testDebugUnitTest --tests "com.chiu.finance.ui.settings.SettingsScreenTest"`
Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/kotlin/com/chiu/finance/ui/settings app/src/main/res/values/strings.xml app/src/test/kotlin/com/chiu/finance/ui/settings docs/Chiu.md docs/DESIGN.md progress.md HANDOFF.md CHANGELOG.md
git commit -m "feat(settings): add appearance and phase 8.5 roadmap"
```

---

### Task 5: Full verification and visual close-out

**Files:**
- Modify: `progress.md`
- Modify: `docs/UI_AUDIT.md` (only if a new finding is discovered)

**Interfaces:**
- Consumes: all previous tasks.
- Produces: verified light/dark screenshots, updated evidence, final commit.

- [ ] **Step 1: Run the full verification**

```bash
source scripts/dev-env.sh
./gradlew testDebugUnitTest assembleDebug lintDebug
```

Expected: `BUILD SUCCESSFUL`; all tests green; lint 0 errors (warnings only for dependency
updates and pre-existing unused strings).

- [ ] **Step 2: Render the full matrix**

```bash
rm -rf /tmp/chiu-editorial && mkdir -p /tmp/chiu-editorial
android --sdk=/tmp/android-sdk preview render :app \
  --fqn com.chiu.finance.ui.dashboard.DashboardScreenKt.DashboardContentPreview \
  --fqn com.chiu.finance.ui.budgets.BudgetsScreenKt.BudgetsContentPreview \
  --fqn com.chiu.finance.ui.flow.FlowScreenKt.FlowContentPreview \
  --fqn com.chiu.finance.ui.calendar.CalendarScreenKt.CalendarContentPreview \
  --fqn com.chiu.finance.ui.settings.SettingsScreenKt.SettingsContentPreview \
  --output=/tmp/chiu-editorial
```

Review every light/dark pair against the Review Focus. If any screen breaks the two-green
rule or contrast, fix it before documenting.

- [ ] **Step 3: Update the evidence**

Add a session-log entry to `progress.md` with the test/lint result, the rendered screens, and
the design decisions. If the screenshots exposed a real defect, add a row to
`docs/UI_AUDIT.md` and the fix.

- [ ] **Step 4: Commit**

```bash
git add progress.md docs/UI_AUDIT.md
git commit -m "docs: record emerald editorial verification"
```

---

## Self-review notes

- Spec coverage: palette/tokens (Task 1), hero/dock/quick actions/rule (Task 2), secondary
  surfaces (Task 3), Settings appearance + Phase 8.5 roadmap (Task 4), full matrix (Task 5).
  Onboarding screens are intentionally outside this plan.
- Dark mode is preserved by mapping new roles to existing dark surfaces, not by recolouring.
- Contrast is tested in code; over-colouring is a screenshot gate because it is visual.
- Type names used consistently: `ThemeMode`, `isDark`, `ChiuColors.heroSurface`,
  `SectionHeading`, `setThemeMode`.
