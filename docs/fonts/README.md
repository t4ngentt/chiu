# Bundled fonts

`IBM-Plex-OFL.txt` is the SIL Open Font License for IBM Plex Sans.

The app bundles three weights (`regular`, `medium`, `semibold`) from the IBM Plex project:
https://github.com/IBM/plex — `packages/plex-sans/fonts/complete/ttf`.

They are used through `ui/theme/Type.kt`. Do not add a fourth weight without a measured
reason; each weight costs roughly 200 KB.
