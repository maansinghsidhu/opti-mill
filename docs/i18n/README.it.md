# OptiMill — Righello per PD e Montatura (Italiano)

**OptiMill** (`com.northfield.optimill`) è un banco di lavoro ottico offline di precisione per la misurazione della distanza pupillare (PD), dell'altezza dei segmenti progressivi e della calzata ANSI per Android, sviluppato da **Northfield Software LTD**.

## Funzionalità Principali
- **Blocco prospettico larghezza carta:** Scala millimetrica planare calibrata rispetto a qualsiasi carta ISO/IEC 7810 ID-1 (`85,60 mm`), moneta (`24,26 mm`) o righello da `50,00 mm` con compensazione dell'inclinazione prospettica.
- **Lenti pupillari con ingrandimento 6x:** Reticoli a canvas interattivi per l'allineamento di OD (Destro), OS (Sinistro) e ponte nasale con tacche vernier da `0,5 mm`, aptica tattile e pulsantiera di precisione da `0,1 mm`.
- **Laboratorio altezza segmenti e calzata ANSI:** Misura l'altezza dei segmenti del bordo inferiore, la PD della montatura (`A + DBL`), il decentramento per occhio e i verdetti clinici.
- **Elaborazione offline senza account e importazione da Photo Picker:** Tutti i calcoli chiave di PD e calzata vengono eseguiti localmente senza login, annunci o paywall.
- **OptiMill Pro (Google Play Billing v8):** Sblocca OCR multimodale Gemini 2.5 Flash per prescrizioni e stampi montatura, profili ottici familiari illimitati, esportazione PDF brandizzata per l'ottico, preset di lettura personalizzati e sincronizzazione Cloud Vault tenant-isolated opzionale.

## Architettura e Compilazione
- **Linguaggio e UI:** Kotlin, Jetpack Compose, Material 3 (palette `Precision Optometry Lab`, numeri tabulari), widget schermata iniziale Jetpack Glance.
- **Persistenza:** Room (`exportSchema = true`) + DataStore Preferences.
- **Cloud e IA (Opzionale / Pro):** Firebase AI Logic (`gemini-2.5-flash`), Google Credential Manager + Firebase Auth multi-tenant (`opti-mill-v4zb0`), Cloud Firestore denominato (`opti-mill`).
- **Target SDK:** `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, JDK 17.
