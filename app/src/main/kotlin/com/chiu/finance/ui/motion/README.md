# ui/motion

`ChiuMotion` is the single semantic motion scale.

- Tokens: `snap` 0ms, `micro` 120ms, `inline` 180ms, `screenIn` 220ms, `screenOut` 160ms,
  `tab` 120ms, hard ceiling 240ms.
- Curves: `Enter` `(0.16, 1, 0.30, 1)` and `Exit` `(0.40, 0, 1, 1)` only. No bounce or overshoot.
- Distances: `8dp` inline, `24dp` screen; never a fraction of screen width.
- All routine motion goes through Compose animation specs so `MotionDurationScale` (including
  “Remove animations”) applies. Some things must stay unanimated: privacy hide, lock
  appearance, theme/appearance change, list mutations, chart-on-visit; only unlock fades in.
