# OptiMill — Régua de DP e Armação

O **OptiMill** (`com.northfield.optimill`) é uma bancada de trabalho óptica offline de precisão para medir a distância interpupilar (DP), altura de segmento progressivo e ajuste de armações ANSI para Android, desenvolvida pela **Northfield Software LTD**.

## Principais Recursos
- **Trava de perspectiva por largura de cartão:** Escalonamento milimétrico plano calibrado com qualquer cartão ISO/IEC 7810 ID-1 (`85.60 mm`), moeda de referência (`24.26 mm`) ou régua de `50.00 mm` com compensação de inclinação de perspectiva.
- **Lupas de pupila submétricas 6x:** Retículas em `Canvas` divididas interativas do Compose para alinhamento OD (Direito), OS (Esquerdo) e centro nasal com marcas de nônio de `0.5 mm`, feedback tátil e ajuste de precisão de `0.1 mm`.
- **Laboratório de altura de segmento progressivo e ajuste ANSI:** Mede a altura do segmento na borda inferior, DP da armação (`A + DBL`), decentração por olho e emite veredictos clínicos de ajuste.
- **Processamento offline sem contas e importação por seletor de fotos:** Todos os cálculos principais de DP e ajuste de armação rodam localmente sem login, anúncios ou barreiras de pagamento.
- **OptiMill Pro (Google Play Billing v8):** Desbloqueia OCR multimodal de receitas e marcações de hastes com Gemini 2.5 Flash, perfis ópticos familiares ilimitados, exportação de PDF para ópticas, preajustes de convergência personalizados e sincronização opcional com o Cloud Vault.

## Arquitetura e Compilação
- **Linguagem e UI:** Kotlin, Jetpack Compose, Material 3 (paleta `Precision Optometry Lab`, numerais tabulares), widget de tela inicial Jetpack Glance.
- **Persistência:** Room (`exportSchema = true`) + DataStore Preferences.
- **Nuvem e IA (Opcional / Pro):** Firebase AI Logic (`gemini-2.5-flash`), Google Credential Manager + Firebase Auth multitenant (`opti-mill-v4zb0`), Cloud Firestore (`opti-mill`).
- **SDKs:** `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, JDK 17.
