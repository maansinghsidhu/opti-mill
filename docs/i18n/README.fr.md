# OptiMill — Règle d'écart pupillaire et de monture

**OptiMill** (`com.northfield.optimill`) est un atelier optique de précision hors ligne pour mesurer l'écart pupillaire (EP), la hauteur de segment progressif et l'ajustement de monture ANSI sous Android, développé par **Northfield Software LTD**.

## Fonctionnalités principales
- **Verrouillage de perspective par largeur de carte :** Échelle millimétrique plane calibrée avec n'importe quelle carte ISO/IEC 7810 ID-1 (`85.60 mm`), pièce de référence (`24.26 mm`) ou règle de `50.00 mm` avec compensation d'inclinaison.
- **Loupes pupillaires submillimétriques 6x :** Réticules sur `Canvas` divisés interactifs de Compose pour l'alignement OD (Droit), OS (Gauche) et du pont nasal avec verniers de `0.5 mm`, retours haptiques et ajustement de précision de `0.1 mm`.
- **Laboratoire de hauteur de segment progressif et d'ajustement ANSI :** Mesure la hauteur du segment sur le biseau inférieur, l'EP de monture (`A + DBL`), le décentrement par œil et émet des verdicts cliniques d'ajustement.
- **Traitement hors ligne sans compte et importation par sélecteur de photos :** Tous les calculs principaux d'EP et d'ajustement s'exécutent localement sans connexion, publicité ni barrière payante.
- **OptiMill Pro (Google Play Billing v8) :** Débloque l'OCR multimodal d'ordonnances et de marquages de branches par Gemini 2.5 Flash, des profils optiques familiaux illimités, l'exportation de PDF pour opticiens et la synchronisation optionnelle avec le Cloud Vault.

## Architecture et compilation
- **Langage et UI :** Kotlin, Jetpack Compose, Material 3 (palette `Precision Optometry Lab`, chiffres tabulaires), widget d'écran d'accueil Jetpack Glance.
- **Persistance :** Room (`exportSchema = true`) + DataStore Preferences.
- **Cloud et IA (Optionnel / Pro) :** Firebase AI Logic (`gemini-2.5-flash`), Google Credential Manager + Firebase Auth multitenant (`opti-mill-v4zb0`), Cloud Firestore (`opti-mill`).
- **SDK :** `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, JDK 17.
