# OptiMill — PD & Frame Ruler

**OptiMill** (`com.northfield.optimill`) is a precision offline-first optical pupillary distance (PD), progressive segment height, and ANSI frame-fit measurement workbench for Android, engineered by **Northfield Software LTD**.

## Core Capabilities
- **Card-Width Perspective Lock:** Planar millimeter scaling calibrated against any ISO/IEC 7810 ID-1 card (`85.60 mm`), reference coin (`24.26 mm`), or `50.00 mm` ruler span with perspective tilt compensation.
- **Dual-Eye 6x Magnified Sub-Millimeter Pupil Loupes:** Interactive split Compose `Canvas` reticules for OD (Right), OS (Left), and nasal bridge alignment with `0.5 mm` vernier ticks, tactile haptics, and `0.1 mm` precision D-pad nudging.
- **Progressive Segment Height & ANSI Frame-Fit Lab:** Measures lower-rim segment height, frame PD (`A + DBL`), per-eye decentration, and clinical fit verdicts.
- **Zero-Account Offline Processing & Photo Picker Import:** All core PD and frame-fit calculations run locally without login, ads, or paywalls.
- **OptiMill Pro (Google Play Billing v8):** Unlocks Gemini 2.5 Flash multimodal Rx slip & frame-arm stamp OCR, unlimited family optical profiles, branded optician PDF export, custom reading-distance convergence presets, and optional tenant-isolated Cloud Vault sync.

## Architecture & Build
- **Language & UI:** Kotlin, Jetpack Compose, Material 3 (`Precision Optometry Lab` palette, tabular numerals), Jetpack Glance Home Screen Widget.
- **Persistence:** Room (`exportSchema = true`) + DataStore Preferences.
- **Cloud & AI (Optional / Pro):** Firebase AI Logic (`gemini-2.5-flash`), Google Credential Manager + Multi-Tenant Firebase Auth (`opti-mill-v4zb0`), Named Cloud Firestore (`opti-mill`).
- **SDK Targets:** `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, JDK 17.
