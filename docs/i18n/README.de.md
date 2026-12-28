# OptiMill — PD & Fassungslineal

**OptiMill** (`com.northfield.optimill`) ist ein präziser, offline-erster optischer Arbeitsplatz für Pupillendistanz (PD), Gleitsicht-Segmenthöhe und ANSI-Fassungssitz für Android, entwickelt von **Northfield Software LTD**.

## Kernfunktionen
- **Kartenbreiten-Perspektivsperre:** Planare Millimeterskalierung, kalibriert auf jede ISO/IEC 7810 ID-1 Karte (`85.60 mm`), Referenzmünze (`24.26 mm`) oder `50.00 mm` Linealspanne mit Perspektiv-Neigungskompensation.
- **6x vergrößernde Submillimeter-Pupillenlupen:** Interaktive, geteilte Compose-`Canvas`-Fadenkreuze für RE (Rechts), LI (Links) und Nasensteg-Ausrichtung mit `0.5 mm` Nonius-Teilstrichen, haptischem Feedback und `0.1 mm` Präzisions-D-Pad-Verschiebung.
- **Gleitsicht-Segmenthöhe & ANSI-Fassungssitz-Labor:** Misst die Segmenthöhe am untersten Rand, Fassungs-PD (`A + DBL`), augenspezifische Dezentrierung und klinische Sitzurteile.
- **Offline-Verarbeitung ohne Konto & Fotoauswahl-Import:** Alle Kernberechnungen für PD und Fassungssitz laufen lokal ohne Anmeldung, Werbung oder Paywalls.
- **OptiMill Pro (Google Play Billing v8):** Schaltet multimodale Gemini 2.5 Flash Rezept- und Brillenbügel-OCR, unbegrenzte Familien-Optikprofile, optikerfertige PDF-Exporte, benutzerdefinierte Nah-Konvergenzvoreinstellungen und optionale Cloud Vault-Synchronisierung frei.

## Architektur & Build
- **Sprache & UI:** Kotlin, Jetpack Compose, Material 3 (Palette `Precision Optometry Lab`, Tabellarische Ziffern), Jetpack Glance Startbildschirm-Widget.
- **Persistenz:** Room (`exportSchema = true`) + DataStore Preferences.
- **Cloud & KI (Optional / Pro):** Firebase AI Logic (`gemini-2.5-flash`), Google Credential Manager + Multi-Tenant Firebase Auth (`opti-mill-v4zb0`), Cloud Firestore (`opti-mill`).
- **SDK-Ziele:** `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, JDK 17.
