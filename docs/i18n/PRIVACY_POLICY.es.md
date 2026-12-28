# Política de Privacidad — OptiMill (`com.northfield.optimill`)

**Fecha de vigencia:** 28 de diciembre de 2026  
**Desarrollador:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Contacto:** maanindersinghsidhu@gmail.com  
**Referencia web:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#opti-mill

## 1. Procesamiento óptico local
OptiMill calcula la distancia interpupilar (PD), la simetría monocular OD/OS, la altura de segmento progresivo y las proporciones de ajuste ANSI de la montura íntegramente en su dispositivo. No se requiere registro de cuenta y no se incluyen SDKs de publicidad ni análisis de comportamiento de terceros en OptiMill.

## 2. Acceso a cámara y selector de fotos
- **Selector de fotos de Android:** Concede acceso de lectura de un solo uso estrictamente a la imagen única que decida cargar en el banco de calibración o escáner de recetas.
- **Cámara (`android.permission.CAMERA`):** Se utiliza únicamente cuando decide explícitamente capturar una foto de calibración o receta. Las fotos permanecen en la memoria volátil o almacenamiento local de la aplicación a menos que invoque explícitamente una acción de exportación o sincronización en la nube Pro.

## 3. Servicios Pro Opcionales
- **Google Play Billing:** Las suscripciones y compras de por vida son procesadas de forma segura por Google Play.
- **OCR de recetas Gemini 2.5 Flash (Pro):** Cuando activa el OCR de recetas o varillas, solo el texto de la receta enviado o la foto seleccionada se transmiten a través de Firebase AI Logic para analizar parámetros ópticos estructurados.
- **Bóveda óptica en la nube opcional (Pro):** Si decide iniciar sesión con Google Credential Manager en los ajustes de laboratorio, sus perfiles ópticos se almacenan bajo su registro de usuario en Cloud Firestore (`users/{uid}`). Puede cerrar sesión o eliminar perfiles en cualquier momento.

## 4. Exportación y eliminación de datos
Puede exportar sus mediciones como texto plano, CSV o en hojas PDF listas para ópticas, o eliminar perfiles guardados directamente en la pestaña Bóveda. Para la eliminación de datos o consultas de asistencia, escriba a maanindersinghsidhu@gmail.com.
