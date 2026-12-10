# 99 Names — Urdu wordmark

Approved direction: **A, stacked Nastaleeq**, spelling **اسماء الحسنیٰ**.
Derived from the app's existing Jameel Noori Nastaleeq font, with a custom stacked
arrangement and detached flourish. Font credits remain in Settings and README.

## Masters

- `wordmark.svg`: black, transparent background; source of truth for geometry.
- `wordmark-white.svg`: reversed lettering.
- `wordmark-bronze.svg`: brand lettering on a transparent background.
- `app-icon.svg`: the app icon ("Glow"), the same drawing as `AppLogo.kt`: ink blue
  brightening toward the middle, a fine bronze double ring, and the lettering at 80%
  in a soft bronze gradient. Used in dark mode, on the Play Store and on the website.
- `app-icon-light.svg`: the same drawing on warm sand (#F4EEE2) with deep bronze
  (#86622B) lettering.
- `app-icon-emerald.svg`: the same drawing on deep green (#0E3B2E) with the bronze
  lettering.
- `app-icon-gold.svg`: the same drawing on bronze-gold (#CFAE74) with ink (#18222C)
  lettering and ring.

Brand colours: ink blue **#101820**, muted bronze **#D9BC89**. The dark icon is the
default and the Play Store icon; users can switch the launcher icon to Light,
Emerald or Gold in Settings → App icon (`LauncherIcon.kt`, one launcher activity-alias per
icon). Launchers read an icon once, so it can't follow the phone's light or dark mode
by itself; the shared monochrome layer gives Android's themed icons.

Keep the proportions and the whitespace in the 256 × 256 master. Do not stretch,
rotate, add shadows, separate the diacritics, or add competing patterns. Give the
standalone lettering at least 16 master units of clear space. Prefer 64 px or
larger for reading the full phrase; at favicon sizes it serves as a recognisable
silhouette. Android foreground and monochrome layers use 66% scale to protect
lettering under launcher masks.

## Where it is used

- In the app, `AppLogo` (`native/…/ui/AppLogo.kt`) draws the lettering from
  `Wordmark.kt`, the outlines of `wordmark.svg` as Compose paths. No SVG library
  and no font loading at startup.
- The launcher icons are exported by `native/tool/export_icons.py`:
  `app-icon.svg` → `ic_launcher`, `app-icon-light.svg` → `ic_launcher_light`,
  `app-icon-emerald.svg` → `ic_launcher_emerald`, `app-icon-gold.svg` →
  `ic_launcher_gold` (all `mipmap-*`). Run it after changing a master (or pass the
  masters to export just those).
- The Play Store icon (`store/app_icon.png`) and the website icons are exports of
  `app-icon.svg`. After changing it, export them again at the same sizes.

The square source deliberately has no rounded corners; launcher masks and UI
widgets apply their own corner treatment. Third-party font terms and the
project's branding policy continue to apply.
