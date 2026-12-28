# OptiMill — Regla de PD y Montura

**OptiMill** (`com.northfield.optimill`) es un banco de trabajo óptico de precisión sin conexión para medir la distancia interpupilar (PD), la altura de segmento progresivo y el ajuste de monturas ANSI para Android, desarrollado por **Northfield Software LTD**.

## Capacidades Principales
- **Bloqueo de perspectiva por ancho de tarjeta:** Escalado milimétrico plano calibrado con cualquier tarjeta ISO/IEC 7810 ID-1 (`85.60 mm`), moneda de referencia (`24.26 mm`) o regla de `50.00 mm` con compensación de inclinación de perspectiva.
- **Lupas de pupila submilimétricas 6x:** Retículas en `Canvas` divididas interactivas de Compose para la alineación OD (Derecho), OS (Izquierdo) y puente nasal con marcas de nonius de `0.5 mm`, respuesta háptica y ajuste de precisión de `0.1 mm`.
- **Laboratorio de altura de segmento progresivo y ajuste ANSI:** Mide la altura del segmento en el borde inferior, la PD de montura (`A + DBL`), la decentración por ojo y emite veredictos clínicos de ajuste.
- **Procesamiento sin conexión sin cuentas e importación por selector de fotos:** Todos los cálculos principales de PD y ajuste de montura se ejecutan localmente sin inicio de sesión, anuncios ni barreras de pago.
- **OptiMill Pro (Google Play Billing v8):** Desbloquea OCR multimodal de recetas y marcas de varillas con Gemini 2.5 Flash, perfiles ópticos familiares ilimitados, exportación de PDF para ópticas, preajustes de convergencia personalizados y sincronización opcional con Cloud Vault.

## Arquitectura y Compilación
- **Lenguaje y UI:** Kotlin, Jetpack Compose, Material 3 (paleta `Precision Optometry Lab`, numerales tabulares), widget de pantalla de inicio Jetpack Glance.
- **Persistencia:** Room (`exportSchema = true`) + DataStore Preferences.
- **Nube e Inteligencia Artificial (Opcional / Pro):** Firebase AI Logic (`gemini-2.5-flash`), Google Credential Manager + Firebase Auth multitenant (`opti-mill-v4zb0`), Cloud Firestore (`opti-mill`).
- **SDKs:** `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, JDK 17.
