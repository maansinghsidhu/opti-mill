# Datenschutzbestimmungen — OptiMill (`com.northfield.optimill`)

**Gültig ab:** 28. Dezember 2026  
**Entwickler:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Kontakt:** maanindersinghsidhu@gmail.com  
**Web-Referenz:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#opti-mill

## 1. Lokale optische Verarbeitung
OptiMill berechnet Pupillendistanz (PD), monokulare RE/LI-Symmetrie, Gleitsicht-Segmenthöhe und ANSI-Fassungssitzverhältnisse vollständig auf Ihrem Gerät. Es ist keine Kontoregistrierung erforderlich, und OptiMill enthält keine Werbe-SDKs oder Verhaltensanalysen von Drittanbietern.

## 2. Kamera- und Fotoauswahl-Zugriff
- **Android-Fotoauswahl:** Gewährt einmaligen Lesezugriff ausschließlich auf das einzelne Bild, das Sie zur Kalibrierung oder für den Rezeptscanner auswählen.
- **Kamera (`android.permission.CAMERA`):** Wird ausschließlich dann verwendet, wenn Sie sich explizit für die Aufnahme eines Kalibrierungs- oder Rezeptfotos entscheiden. Fotos verbleiben im flüchtigen Speicher oder im lokalen App-Speicher, es sei denn, Sie lösen ausdrücklich eine Export- oder Pro-Cloud-Synchronisierungsaktion aus.

## 3. Optionale Pro-Dienste
- **Google Play Billing:** Abonnements und lebenslange Käufe werden sicher über Google Play abgewickelt.
- **Gemini 2.5 Flash Rezept-OCR (Pro):** Wenn Sie die Rezept- oder Bügel-OCR ausführen, werden nur der übertragene Rezepttext oder das ausgewählte Foto über Firebase AI Logic übertragen, um strukturierte optische Parameter zu analysieren.
- **Optionaler Cloud-Optik-Tresor (Pro):** Wenn Sie sich in den Laboreinstellungen über den Google Credential Manager anmelden, werden Ihre Optikprofile unter Ihrem mandantenbezogenen Datensatz in Cloud Firestore gespeichert (`users/{uid}`). Sie können sich jederzeit abmelden oder Profile löschen.

## 4. Datenexport und -löschung
Sie können Ihre Messungen als Klartext, CSV oder optikerfertige PDF-Bögen exportieren oder gespeicherte Profile direkt im Tresor-Tab löschen. Für Datenlöschung oder Support-Anfragen wenden Sie sich an maanindersinghsidhu@gmail.com.
