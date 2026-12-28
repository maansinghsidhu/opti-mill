# OptiMill — PD & Çerçeve Cetveli (Turkish)

**OptiMill** (`com.northfield.optimill`), **Northfield Software LTD** tarafından geliştirilen; klinik güvenilirlikle gözlük siparişi vermek için tasarlanmış çevrimdışı öncelikli bir optik gözbebeği mesafesi (PD), progresif segment yüksekliği ve ANSI çerçeve uyum ölçüm tezgahıdır.

## Temel Yetenekler
- **Kart Genişliği Perspektif Kilidi:** Perspektif eğimi telafisi ile herhangi bir standart ISO/IEC 7810 ID-1 kartı (`85.60 mm`), referans madeni para (`24.26 mm`) veya `50.00 mm` cetvel aralığına göre kalibre edilmiş düzlemsel milimetre ölçeklendirmesi.
- **Çift Gözlü 6x Büyütülmüş Alt Milimetre Gözbebeği Büyüteçleri:** OD (Sağ), OS (Sol) ve burun köprüsü merkez hizalaması için `0.5 mm` verniyer çentikleri, dokunsal geribildirim ve `0.1 mm` hassasiyetli D-pad ince ayarı içeren interaktif bölünebilir Compose `Canvas` nişangahları.
- **Progresif Segment Yüksekliği ve ANSI Çerçeve Uyumu Laboratuvarı:** Alt kenar segment yüksekliğini, çerçeve PD'sini (`A + DBL`), göz başına düşen merkezden kaçıklığı ve klinik uyum kararlarını ölçer.
- **Hesapsız Çevrimdışı İşleme ve Fotoğraf Seçici İçe Aktarımı:** Tüm temel PD ve çerçeve uyumu hesaplamaları, giriş, reklam veya ödeme duvarı olmaksızın yerel olarak çalışır.
- **OptiMill Pro (Google Play Billing v8):** Gemini 2.5 Flash çok modlu reçete kağıdı ve çerçeve sapı damgası OCR'sini, sınırsız aile optik profillerini, markalı optisyen PDF dışa aktarımını, özel okuma mesafesi konverjans ön ayarlarını ve isteğe bağlı kiracı izoleli Bulut Kasası eşitlemesini açar.

## Mimari ve Yapı
- **Dil ve Arayüz:** Kotlin, Jetpack Compose, Material 3 (`Precision Optometry Lab` paleti, tablo rakamları), Jetpack Glance Ana Ekran Bileşeni.
- **Kalııcılık:** Room (`exportSchema = true`) + DataStore Tercihleri.
- **Bulut ve Yapay Zeka (İsteğe Bağlı / Pro):** Firebase AI Logic (`gemini-2.5-flash`), Google Credential Manager + Çok Kiracılı Firebase Kimlik Doğrulaması (`opti-mill-v4zb0`), Adlandırılmış Cloud Firestore (`opti-mill`).
- **SDK Hedefleri:** `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, JDK 17.