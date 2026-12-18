# Chiu 1.2.1

Patch release fixing the floating dock elevation shadow introduced in 1.2.0.

## Fixed

- The dock’s content-size animation no longer wraps the `Surface` elevation layer. Applying
  `animateContentSize` to the outer Surface clipped its rounded shadow into a rectangular
  backplate; the animation now lives inside the Surface content, preserving the size
  transition while the rounded shadow renders normally on all sides.

## Included from 1.2.0

- Phase 15 journeys/copy, Phase 17 production feel & craft, and secondary follow-up polish
  (onboarding day pickers, dirty-discard guards on all editor sheets, adaptive 640dp width,
  complete trend data tables, 48dp calendar cells at 320dp, saveable TagPicker draft, unified
  dock motion token, lock/privacy correctness, and system surfaces).
- No schema, permission, network, dependency, or localization changes.

## Verification

- **611 tests, 0 failures**; `lintDebug` **0 errors / 26 warnings** (no new warnings).
- Signed with the existing Chiu certificate
  (`SHA-256 553c7b93587a7bd6f58d6dad1d6aa777e5394f582c33ff1abc2f0fa48b848150`);
  `apksigner verify` and `jarsigner -verify` pass; `libsqlcipher.so` present for arm64-v8a,
  armeabi-v7a, x86 and x86_64.
- `chiu-release.apk`: **25,187,773 bytes**;
  SHA-256 `218c371bd7e851e5b694f6600f54ffcf2bf5ac774f540eb97a6bdc6b45565d42`.
- `chiu-release.aab`: **20,751,398 bytes**;
  SHA-256 `64cc98d08ba63a4f04d7f9f372afa2e2aa60bbe78896214cff87b0bb20bf8ec7`.
- Version `1.2.1`, `versionCode` 7. Rendered preview/device QA remains recommended.
