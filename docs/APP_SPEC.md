# OptiMill (`opti-mill`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #80 of 150 (Wave 3 · Position #20/30)
- **Package ID:** `com.northfield.optimill`
- **Google Play Title (`<= 30` chars):** `OptiMill: PD & Frame Ruler`
- **Cluster & Pillar:** `B5` — CameraX Optical Rulers, Spatial Layout, Diagram OCR & Assistive Vision (Pillar B — Multimodal AI Scanner, Vision, Audio & Document Studios)
- **Research Rubric Score:** **92/100**
- **Firebase Blaze Project:** `fleet-04-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `opti-mill-v4zb0`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `opti-mill`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#opti-mill`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Measure monocular PD, progressive segment height, and frame-bridge fit offline using any standard card.
- **Competitor Gap Verified:** Play Store PD measurement apps draw 1-star bait-and-switch complaints for demanding mandatory accounts and charging subscriptions right before showing the millimeter result, plus brittle selfie loops in uneven light.
- **Primary ASO Keyword:** `pupillary distance pd ruler`
- **Secondary ASO Keywords:** `eyeglass frame fit measurer`, `progressive segment height app`, `monocular pd camera card`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Step-Guided Calibrator & Split Loupe Workbench**
- **Design Archetype:** Precision Optometry Lab
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#F4F8FB` · Dark Surface: `#0D1520`
  - Primary Accent: `#0284C7` · Secondary Accent: `#0D9488`
- **Typography Pairing:** Plus Jakarta Sans (clean clinical UI) + Inter (notes) + JetBrains Mono (millimeter PD and frame specs) (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Dual-Eye 6x Magnified Sub-Millimeter Pupil Crosshair Loupes with Card-Width Perspective Lock
- **Native Android Superpower:** Zero-Account Offline Local-Only Processing and Android Photo Picker Frame Spec Import
- **Permissions Policy:** `android.permission.CAMERA`

## 3. Core Pure-Kotlin Domain Engine
On-device planar millimeter scaling calibrated against ISO/IEC 7810 ID-1 card (85.60 mm) computing binocular far/near PD, left/right monocular PD, progressive bifocal segment height, and ANSI frame box dimensions (lens width, bridge, temple).

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline, zero-account, zero-paywall binocular and monocular PD measurement with standard reference card
- Dual 6x zoomed sub-millimeter pupil and frame-rim loupe controls for repeat-verified accuracy
- Progressive/bifocal segment-height and frame-bridge fit ratio check for current glasses
- Plain-text optical order summary share (Far PD, Near PD, Left/Right Monocular PD)

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`optimill_pro_monthly`): `$3.99/mo`
  - Annual Subscription (`optimill_pro_yearly`): `$24.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`optimill_pro_lifetime`): `$49.99`
- **Pro Features:**
- Gemini 2.5 Flash multimodal prescription-card and frame-temple-stamp OCR parsing sphere/cylinder/axis and frame size codes into structured optical profiles
- Family optical vault sync across devices via Firebase Auth and Cloud Firestore
- Branded optician-ready PDF measurement and frame-fit verification sheet export
- Multi-pair frame comparison matrix, historical prescription timeline, and custom near-reading distance presets
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Multimodal Gemini 2.5 Flash reader for crumpled optometrist Rx slips and tiny printed frame-arm size markings (e.g. 52-18-140) into validated structured optical parameters.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`users/{uid}/optical_profiles`, `users/{uid}/pd_measurements`, `users/{uid}/frame_records`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `app-security-audit`
- `android-qa-testing`
- `marketplace-review-checklists`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-card-calibrate-pd-loupe.yaml`
- `.maestro/02-segment-height-frame-fit.yaml`
- `.maestro/03-pro-family-optical-pdf.yaml`
