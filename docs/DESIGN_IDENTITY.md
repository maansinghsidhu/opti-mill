# OptiMill — Bespoke Design Identity (`Precision Optometry Lab`)

## 1. Brand & Aesthetic Archetype
- **App Name:** OptiMill (`OptiMill: PD & Frame Ruler`)
- **Package:** `com.northfield.optimill`
- **Archetype:** **Precision Optometry Lab** — inspired by clinical pupillometers, Haag-Streit reticules, and millimeter vernier calipers. Crisp optical cyan and surgical teal calibration lines rest on calm clinical alabaster (light) or deep optometry slate (dark), keeping focus squarely on corneal reflex alignment and ANSI frame geometry.
- **Navigation Paradigm:** **Step-Guided Calibrator & Split Loupe Workbench**
  - Rather than a generic bottom-tab CRUD shell, OptiMill opens directly onto a 3-stage clinical step rail (`1. Card Lock` -> `2. Dual Loupes` -> `3. Fit & Rx`) paired with top-bar quick sheets for the **Family Optical Vault**, **Gemini Rx & Frame OCR**, **OptiMill Pro**, and **Lab Settings**.
  - Zero mandatory login wall, zero ads, zero paywall blocking millimeter PD or segment-height results.

## 2. Verified WCAG AA (`>= 4.5:1`) Color System
### Light Mode (`OptiMillLightColors`)
- `background` / `surface`: `#F4F8FB` (Clinical Alabaster)
- `surfaceContainerLow`: `#E8F0F7` · `surfaceContainer`: `#DCE7F1` · `surfaceContainerHigh`: `#CFDFEC`
- `onSurface` / `onBackground`: `#0B1726` (Optical Ink — ~16.4:1 on `#F4F8FB`)
- `onSurfaceVariant`: `#33475B` (~8.7:1 on `#F4F8FB`)
- `primary`: `#0369A1` with `onPrimary`: `#FFFFFF` (**5.93:1** WCAG AA)
- `primaryContainer`: `#D6EEFC` with `onPrimaryContainer`: `#07334E` (> 10:1)
- `secondary`: `#0F766E` with `onSecondary`: `#FFFFFF` (**5.32:1** WCAG AA)
- `secondaryContainer`: `#CCFBF1` with `onSecondaryContainer`: `#093D38` (> 10:1)
- `tertiary`: `#0284C7` (Precision Reticle Stroke) · `error`: `#B91C1C` / `onError`: `#FFFFFF` (**6.47:1**)

### Dark Mode (`OptiMillDarkColors`)
- `background` / `surface`: `#0D1520` (Deep Optometry Slate)
- `surfaceContainerLow`: `#131F2E` · `surfaceContainer`: `#19283B` · `surfaceContainerHigh`: `#21334A`
- `onSurface` / `onBackground`: `#EFF6FC` (~15.5:1 on `#0D1520`)
- `onSurfaceVariant`: `#B3C7DB` (~9.1:1 on `#0D1520`)
- `primary`: `#38BDF8` with `onPrimary`: `#04243A` (~9.3:1)
- `primaryContainer`: `#0C4A6E` with `onPrimaryContainer`: `#E0F2FE` (~10.2:1)
- `secondary`: `#2DD4BF` with `onSecondary`: `#042B28` (~10.5:1)
- `secondaryContainer`: `#115E59` with `onSecondaryContainer`: `#CCFBF1` (~9.4:1)
- `error`: `#FCA5A5` with `onError`: `#450A0A` (~8.6:1)

- **Material You Dynamic Color:** Optional opt-in toggle in Lab Settings (`dynamicColorEnabled = false` by default so the clinical Precision Optometry Lab palette defines the storefront and first launch).

## 3. Typography & Tabular Numerals
- **Display & Clinical UI:** Plus Jakarta Sans typographic scale (mapped cleanly to bundled/offline sans-serif weights with tight clinical tracking on headlines and crisp 14–16sp body copy).
- **Notes & Clinical Verdicts:** Inter-proportioned body scale (`bodyMedium` / `bodySmall`) with generous line height (`20–24sp`) for `150%` fontScale legibility.
- **Millimeter Readouts & Optical Specs:** JetBrains Mono-proportioned `FontFamily.Monospace` with `fontFeatureSettings = "tnum"` applied to every PD readout, segment height, ANSI frame box (`A-DBL-Temple`), and scale ratio (`px/mm`) so digits never jitter while nudging crosshairs.

## 4. Signature Interactive Compose `Canvas` & Tactile Motion
- **Dual-Eye 6x Magnified Sub-Millimeter Pupil Crosshair Loupes with Card-Width Perspective Lock:**
  - Step 1 renders an interactive **Card-Width Perspective Lock Canvas** calibrated against the ISO/IEC 7810 ID-1 card standard (`85.60 mm`), with draggable left/right edge handles, tilt compensation angle (`0°–15°`), and live `px/mm` scale factor.
  - Step 2 renders **Split Dual-Eye 6x Loupe Reticules (OD / OS)** with vernier `0.5 mm` tick rings, direct touch drag, `0.1 mm` precision D-pad nudgers, `HapticFeedbackType.TextHandleMove` ticks on sub-millimeter steps, and `AnimatedContent` numeric transitions.
  - Step 3 renders the **Segment Height & ANSI Frame Box Overlay Canvas**, visualizing lens width (`A`), bridge (`DBL`), lens height (`B`), temple length, and per-eye optical decentration.

## 5. Native Android Superpowers
1. **Zero-Account Offline Local-Only Processing:** 100% of millimeter geometry, Room vault storage, and plain-text/CSV/JSON/PDF optical exports run offline with zero forced sign-in.
2. **Android Photo Picker Frame Spec & Calibration Import:** Supports `ActivityResultContracts.PickVisualMedia` plus `ACTION_SEND` / `ACTION_VIEW` image share targets to open photos of frames, cards, or Rx slips directly into OptiMill.
3. **Jetpack Glance Home Screen Widget (`OptiMillPdWidget`):** Displays the active profile's Far PD, Near PD, OD/OS Monocular PD, and saved frame box (`A-DBL-Temple`) with 1-tap launch.
4. **Static App Shortcuts (`shortcuts.xml`):** Quick-jump shortcuts for `Calibrate PD`, `Frame Fit Check`, and `Scan Rx Slip`.
