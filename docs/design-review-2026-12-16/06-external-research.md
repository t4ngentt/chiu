# 06 — External research: what separates production polish from a good prototype

Snapshot: **2026-12-16**. Method: review of current Chiu docs, Phase 13 previews and relevant Compose source, plus public primary design guidance and design-team write-ups. No hands-on device testing was performed. Tags: **[G]** documented guideline/spec, **[R]** reported user research, **[O]** expert opinion.

## 1. Executive summary: nine non-generic principles

1. **Craft is local consistency, not surface novelty.** Production apps feel finished because every label, icon, control and amount obeys the same geometry. Linear's redesign work aligned labels, icons and buttons in the sidebar and tabs — something users feel after a few minutes rather than notice at a glance [S16, O]. AI prototypes often pass macro layout but fail spacing, grouping, contrast and optical alignment [S1, R].
2. **Composition is part of UX.** A screen whose content stops halfway down a tall phone reads unfinished even when every component is correct. Deliberate distribution of space, anchors and density is a design decision, not leftover padding.
3. **The unattended state is the real product.** First run, empty, sparse, loading, error, partial, permission, disabled, destructive and completed states determine whether the product feels trustworthy. Empty states should explain status, teach the feature and offer one direct path [S14, O].
4. **Typography is the data architecture.** In a ledger, the number column is the interface. IBM Plex Sans figures are all tabular width, with no proportional versions [S11, G], so hierarchy must come from size, weight, spacing and alignment. Android supports nonlinear scaling to 200% [S9, G]; fixed-height rows and single-line clipping break the ramp.
5. **Motion explains causality, with a ceiling.** Material separates spatial motion (bounds/shape) from effects motion (colour/alpha), and standard motion for recurring interactions from expressive motion for hero moments [S5, G]. Predictive back is a platform contract, not an app transition style [S6, G]. Chiu's 0–240 ms range is deliberately quieter than Material's long tokens and is defensible; the risk is inconsistent application, not the ceiling.
6. **Feedback is punctuation; haptics are not confetti.** Android asks for clear, consistent, infrequent haptics, with the same effect for the same meaning [S7, G]. Monzo's design lead makes the same point culturally: attention is currency, and if everything is a highlight then nothing is [S15, O].
7. **Platform fluency and accessibility are brand qualities.** 48dp targets [S8, G], predictive back, edge-to-edge insets, TalkBack state semantics, IME behavior, large text and adaptive layouts make an Android app feel native rather than ported. Android 16 ignores orientation/resizability restrictions on screens over 600dp, so phone-only composition is now compatibility debt [S18, G].
8. **Trust is interactional, not a badge.** Predictability, visible control and good friction at high-consequence moments [S15, O] strengthen trust. Monzo puts predictability before surprise; Actual Budget calls its figures the interface and restricts shadows to transient surfaces [S17, O].
9. **Perceived speed is interaction design.** 0.1 s feels like direct manipulation, 1 s preserves flow, 10 s is the attention limit [S13, R/G]. Fast first content and stable layout matter more than decorative loading animation; Android ties Baseline Profiles to roughly 30% faster code execution from first launch [S19, G].

## 2. What AI agents systematically miss

NN/g tested AI design and vibe-coding tools on a real profile-page brief. With detailed prompts, outputs got broad layout, components and brand colours close; at close range they still showed **weak grouping and hierarchy, overused colour, poor contrast and inconsistent margins**. With vague prompts they defaulted to generic sans-serif/minimal templates or forced an inappropriate pattern [S1, R]. Their phrase — “good from afar, but far from good” — describes most AI UI: composition is legible at thumbnail size; craft collapses at reading distance.

2026 practitioner evidence from Vercel and Salesforce sharpens the list. Agents can copy what shipped but not the **reason** behind it; context lives in reviews, PR comments and design decisions, not code [S3, S4, O]. Salesforce lists typical cracks: inconsistent spacing, missing empty state, placeholder error copy and two screens with different headline sizes [S4, O]. Both teams moved from prose guidance to **stable rule IDs, machine-readable tokens, linters where deterministic, evals and rendered verification**. Vercel states source inspection proves behaviour while a rendered interface proves visual and interaction quality [S3, O]. This is the layer Chiu still lacks: documents exist, but nothing fails when code violates them.

The repeatable misses are:

- **Micro rhythm:** 2/6/14dp drift, inconsistent leading/trailing alignment, dividers that miss content insets, controls with different optical centres.
- **State choreography:** happy path rendered; sparse months, filtered-empty results, disabled controls, validation failure, interrupted save and undo overlap get placeholder copy.
- **Default craft:** stock Material glyphs with mismatched fill/weight, identical corner radii everywhere, no optical adjustments, no large-text composition.
- **Motion physics:** animation added because it is available; no distinction between recurring and hero moments; reduced motion and predictive-back continuity untested.
- **Feedback loops:** haptics as decoration or one isolated call; no systematic mapping from commit/error/destructive events to feedback.
- **Platform details:** edge-to-edge visually but not with IME/insets, no expanded-width layout, no TalkBack selected/disabled/error semantics, assumptions about linear fontScale.
- **Verification:** claiming visual quality from code, screenshots at one width, no real data density or longest-value strings.

For Chiu, the implication is not a longer design brief — it already encodes most decisions. The missing layer is **enforcement and evaluation**: lint rules for hardcoded dp/hex/icon sizes, preview matrices with real values and worst-case strings, and rendered review against a short rubric.

## 3. Benchmarked craft standards and concrete numbers

### Motion, feedback and response

- **Material 3 duration tokens [G]:** short1–4 = 50/100/150/200 ms; medium1–4 = 250/300/350/400 ms; long1–4 = 450/500/550/600 ms; extra-long = 700–1000 ms. Routine Chiu interactions should stay within short/medium; the 120/180/220/160 ms Chiu tokens fit that band. Do not import long/extra-long for routine navigation [S5].
- **Material 3 Expressive motion [G]:** separate spatial and effects specs; `MotionScheme.standard()` for utilitarian recurring interactions and `expressive()` for prominent/hero elements [S5]. Current Material Web v34 tokens (2026) set spatial default spring damping 0.9 / stiffness 700, fast 0.9/1400, slow 0.9/300; effects are critically damped (1.0) at stiffness 1600/3800/800. Use springs for gesture-driven bounds, not text colour or money values [S5].
- **Predictive back [G]:** full-screen surface scales 100%→90% on exit; incoming scales 110%→100%; fade-through midpoint at 35% gesture progress; 8dp edge margin; interpolate with deceleration. Avoid interactive gestures under system gesture insets [S6].
- **Haptics [G]:** keyclick signals 10–20 ms; actuators can ring another 20–50 ms. Use predefined `HapticFeedbackConstants`/action constants, correlate strength with importance and frequency, use the same effect for the same interaction, prefer no haptics to buzzy haptics [S7].
- **Response limits [R/G]:** 0.1 s direct-manipulation threshold; 1.0 s flow threshold; 10 s attention threshold [S13].

### Typography, icons, spacing and contrast

- **Material baseline type roles [G]:** Display Large 57/64, tracking −0.25; Headline Medium 28/36, 0; Title Medium 16/24, +0.15; Body Medium 14/20, +0.25; Label Medium 12/16, +0.5 [S5]. Chiu's five-role ramp (40/44 hero to 11–12/16 label) is a deliberate narrower system; apply it without exceptions.
- **IBM Plex figures [G]:** all figures use tabular width; no proportional figures exist; rupee sign present [S11]. Keep `111111` over `666666` alignment verification; `tnum` feature flags are redundant but harmless.
- **Large text [G]:** Android 14+ scales nonlinearly to 200%. Use sp for text and lineHeight, never for padding/fixed heights; test 320dp width, 200% font and the longest realistic money string together [S9].
- **Contrast and targets [G]:** WCAG 2.2 AA is 4.5:1 normal text, 3:1 large text/non-text, 24×24 CSS px minimum targets. Android/Compose requires a 48dp minimum; 24px is a floor, not the Android target [S12, S8].
- **Material Symbols [G]:** optical size range 20–48dp, weight 100–700; `FILL` 0→1 is intended for state transitions; `GRAD` −25 reduces glare of light symbols on dark backgrounds and +200 increases emphasis [S10]. Use 20dp for dense rows and 24dp as default; 16–18dp glyphs need optical correction, not just downscaling.
- **Spacing/surfaces [G/O]:** Material's base is a 4dp grid with an 8dp rhythm and 16dp compact margins. Actual Budget's rule — persistent surfaces flat, shadows only on transient overlays; one accent on well under 10% of the screen — is a useful production-finance benchmark [S17].

## 4. Applying this to Chiu: quick wins and deeper work

| Principle | Where and what | Quick wins | Deeper work |
|---|---|---|---|
| Local rhythm | `TransactionsScreen.kt`, `BudgetsScreen.kt`, `AccountsScreen.kt`, `FloatingDock.kt` | Align every amount to one right edge and baseline; set one row start/end rhythm; fix dividers to content inset. Audit the active dock pill contrast (it appears faint in light previews). | Component-level spacing tokens and a design lint for hardcoded dp/hex/icon-size drift; screenshot goldens at 320dp and 200%. |
| Composition | `OnboardingScreen.kt` Welcome/Currency; `CalendarScreen.kt`; tall phones | Remove the large dead tail below Welcome's Appearance block and below the Calendar card: let the forest cover fill intentionally or pin a quiet secondary anchor near the bottom. | Responsive composition rules per window size; expanded-width layouts for calendar/month details and settings. |
| States | `ChiuEmptyState.kt`, `ChiuErrorState.kt`, `FlowScreen.kt`, filtered Transactions, widget `AddTransactionHost.kt` | Filtered-empty state names active criteria and offers Clear; Flow sparse-month state explains why there is no shape; never flash “no data” before load completes. | Full reachable-state matrix per screen (sparse, partial, permission, interrupted save, undo overlap) with preview/golden coverage. |
| Motion | `ChiuMotion.kt`, `Navigation.kt`, sheets, `ChartComponents.kt`, `FloatingDock.kt` | Replace ad-hoc durations/easings; tab/selection ≤120 ms or instant; charts snap first frame, animate data changes only ≤180 ms; predictive-pop uses same target spec as pop. Keep merge/exit via `sheetState.hide()`. | Audit gesture settles against Material standard/effects split; test `MotionDurationScale` 0 and 0.5; device-check predictive back. |
| Type/numbers | `Type.kt`, `AmountText`, Budgets breakdown, Flow labels, Ledger | Add a visual regression fixture with `111111`/`666666`, `₹99,99,99,999.99`, 320dp and 200%; align Budgets breakdown amounts and chart labels; keep money ≥ title weight. | Per-role tracking/line-height audit, stable precision across ledger screens, one money text component instead of local overrides. |
| Icons | `ChiuIcons.kt`, `FloatingDock.kt`, `Marks.kt` | Fix the dock's mixed visual weights/fills; replace ambiguous `StackedBarChart` Plan glyph with a bespoke unmistakable glyph; use filled-for-selected consistently; check optical weight at 18/20/24dp and in dark. | A small bespoke Chiu ledger icon family on a 24dp grid (20dp live area), with optical corrections for 16–20dp. |
| Haptics/feedback | `AddTransactionHost.kt`, delete confirmations, mark-paid, form validation | Centralise haptics in one helper: `Confirm` after persistence, consistent cue for confirmed destructive writes, no haptics for tabs/filters/scroll. Keep visible confirmation/undo — never haptic alone. | Feedback map covering commit, rejection, destructive confirmation and background completion; test with system haptics off. |
| Android platform | `AndroidManifest.xml`, `LockShell.kt`, `Navigation.kt`, adaptive layouts | Complete Phase 16 device pass: predictive back, IME/insets, rotation/process death, TalkBack reading order on charts/rows, 200% nonlinear scaling, landscape and split-screen. | Expanded-width two-pane list-detail for Transactions/Ledger/Settings; navigation rail instead of dock at expanded widths; foldable hinge handling. |
| Trust and calm | Settings → Data, `BudgetsScreen.kt`, `FlowScreen.kt`, Bills | Make local-only status concrete: on-device label, last export time/path, restore status; chart titles state a takeaway; destructive actions name the object and stay reversible. Keep copy global-neutral and non-judgmental. | Provenance/detail affordance for imported entries and a review queue later, only when a shared scope/schema phase is approved (ADR-0012). |
| Perceived speed | `MainActivity.kt`, Home, Transactions, chart/report paths | Add Macrobenchmark for startup TTFD, Home scroll, Transactions scroll and month switch; profile release builds; ensure press/selection response feels immediate and first content arrives < 1 s. | Baseline Profile for critical journeys, stable Compose models/lazy lists, and off-main report/aggregation work. |

## 5. Sources

- [S1] Wang, H.-H. & Brown, M. (NN/g), *Good from Afar, But Far from Good: AI Prototyping in Real Design Contexts*, 24 Oct 2025. https://www.nngroup.com/articles/ai-prototyping/ [R/O]
- [S2] Kaley, A. & Budiu, R. (NN/g), *The Custodial Era of UX: Cleaning Up After AI*, 28 Aug 2026. https://www.nngroup.com/articles/ai-ux-debt/ [O]
- [S3] Phamous, J. (Vercel), *Teaching agents product design at Vercel*, 25 Jun 2026. https://vercel.com/blog/teaching-agents-product-design-at-vercel [O]
- [S4] Weibel, A. (Salesforce), *Agents Can Mimic Good Design. Ours Know Why It Works*, 1 Oct 2026. https://www.salesforce.com/blog/coding-agents-product-design/ [O]
- [S5] Material Design 3, *M3 Expressive: New Motion System*; Compose `MotionScheme`; Material Web tokens v34.0.21. https://m3.material.io/blog/m3-expressive-motion-theming ; https://developer.android.com/reference/kotlin/androidx/compose/material3/MotionScheme [G]
- [S6] Android Developers, *Predictive back design*. https://developer.android.com/design/ui/mobile/guides/patterns/predictive-back [G]
- [S7] Android Developers, *Haptics design principles*. https://developer.android.com/develop/ui/views/haptics/haptics-principles [G]
- [S8] Android Developers, *API defaults — accessibility in Compose*. https://developer.android.com/develop/ui/compose/accessibility/api-defaults [G]
- [S9] Android Developers, *Android 14 features: Non-linear font scaling to 200%*. https://developer.android.com/about/versions/14/features [G]
- [S10] Google Fonts, *Material Symbols guide*. https://developers.google.com/fonts/docs/material_symbols [G]
- [S11] IBM Plex, *Old-style and proportional figures* issue #418; IBM Plex specs. https://github.com/IBM/plex/issues/418 ; https://www.ibm.com/plex/specs [G]
- [S12] W3C, *Web Content Accessibility Guidelines (WCAG) 2.2*, 12 Dec 2024. https://www.w3.org/TR/WCAG22/ [G]
- [S13] Nielsen, J. (NN/g), *Response Times: The 3 Important Limits*. https://www.nngroup.com/articles/response-times-3-important-limits/ [R/G]
- [S14] Kaplan, K. (NN/g), *Designing Empty States in Complex Applications: 3 Guidelines*, 19 Sep 2021. https://www.nngroup.com/articles/empty-state-interface-design/ [O]
- [S15] Aro, V. (Monzo), *How we design magic moments at Monzo*, 4 Nov 2022. https://monzo.com/blog/2022/11/04/how-we-design-magic-moments-at-monzo [O]
- [S16] Saarinen, K. et al. (Linear), *How we redesigned the Linear UI (part II)*, 28 Mar 2024; Figma, *Karri Saarinen's 10 rules for crafting products that stand out*. https://linear.app/now/how-we-redesigned-the-linear-ui ; https://www.figma.com/blog/karri-saarins-10-rules-for-great-products/ [O]
- [S17] Actual Budget, `DESIGN.md`. https://raw.githubusercontent.com/actualbudget/actual/master/DESIGN.md [O]
- [S18] Android Developers, *Canonical layouts* and *Behavior changes: apps targeting Android 16*. https://developer.android.com/develop/adaptive-apps/guides/canonical-layouts ; https://developer.android.com/about/versions/16/behavior-changes-16 [G]
- [S19] Android Developers, *Compare Compose and View metrics*. https://developer.android.com/develop/ui/compose/migrate/compare-metrics [G]
