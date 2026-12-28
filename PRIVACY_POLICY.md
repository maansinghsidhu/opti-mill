# Privacy Policy — OptiMill (`com.northfield.optimill`)

**Effective Date:** December 28, 2026  
**Developer:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Contact:** maanindersinghsidhu@gmail.com  
**Web Reference:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#opti-mill

## 1. Local-First Optical Processing
OptiMill computes pupillary distance (PD), monocular OD/OS symmetry, progressive segment height, and ANSI frame-fit ratios entirely on your device. No account registration is required, and no advertising SDKs or third-party behavioral analytics are bundled in OptiMill.

## 2. Camera & Photo Picker Access
- **Android Photo Picker:** Grants one-time read access strictly to the single image you choose to load into the Calibration Rig or Rx Scanner.
- **Camera (`android.permission.CAMERA`):** Used solely when you explicitly choose to capture a calibration or prescription photo. Photos remain in volatile memory or local app storage unless you explicitly invoke an export or Pro cloud sync action.

## 3. Optional Pro Services
- **Google Play Billing:** Subscriptions and lifetime purchases are processed securely by Google Play.
- **Gemini 2.5 Flash Rx OCR (Pro):** When you trigger Rx or frame-arm OCR, only the submitted prescription text or selected photo is transmitted via Firebase AI Logic to parse structured optical parameters.
- **Optional Cloud Optical Vault (Pro):** If you choose to sign in with Google Credential Manager in Lab Settings, your optical profiles are stored under your tenant-scoped user record (`users/{uid}`) in Cloud Firestore. You may sign out or delete profiles at any time.

## 4. Data Export & Deletion
You can export your measurements as plain text, CSV, or optician-ready PDF sheets, or delete stored profiles directly within the Vault tab. For data deletion or support inquiries, email maanindersinghsidhu@gmail.com.
