<p align="center"><img width="84" src="docs/promotion/assets/logos/hayalos.png" alt="HayalOS"></p>

![HayalOS Launcher](docs/promotion/assets/banners/kapak.png)

# HayalOS Launcher

HayalOS Launcher, Android TV’de uygulamaları, film ve dizi raflarını, TV ve radyoyu bir araya getiren açık kaynaklı bir ana ekran uygulamasıdır. Kumandayla rafları düzenleyebilir, HayCast ile telefonunuzu kullanabilir ve HayBook’ta kendi kitaplarınızı okuyabilirsiniz.

[![Android testleri](https://github.com/yataypak/HayalOS-Launcher/actions/workflows/android-tests.yml/badge.svg?branch=fix%2Foptional-components-integration)](https://github.com/yataypak/HayalOS-Launcher/actions/workflows/android-tests.yml)
[![APK](https://github.com/yataypak/HayalOS-Launcher/actions/workflows/android.yml/badge.svg?branch=fix%2Foptional-components-integration)](https://github.com/yataypak/HayalOS-Launcher/actions/workflows/android.yml)
[![Ön sürüm](https://img.shields.io/github/v/release/yataypak/HayalOS-Launcher?include_prereleases&filter=v*-ci.*)](https://github.com/yataypak/HayalOS-Launcher/releases)

**[hayalos.tech](https://hayalos.tech)** · [Tanıtım](docs/promotion/README_TR.md) · [GitHub sürümleri](https://github.com/yataypak/HayalOS-Launcher/releases)

## Geliştirme sürümünün öne çıkanları

**Geliştirme dalı — 23 Aralık 2026:** Aşağıdaki yenilikler PR #8 kaynak koduna eklenmiştir; 4.4.0-ci.45 ön sürümünün özellikleri olarak sunulmaz. Yeni imzalı APK ve fiziksel cihaz doğrulaması tamamlanmadı.

| 23 tema | 6 kumanda görünümü | 2 Player görünümü | 463 ayar katalog satırı |
| --- | --- | --- | --- |
| Aurora Glass, Obsidian Cinema, Solar Luxe | Klasik ve premium PWA seçenekleri | Klasik / Cinema Glass | Denetim kapsamı |

### 23 tema ve kişiselleştirme

Aurora Glass, Obsidian Cinema ve Solar Luxe yeni düzen seçenekleridir. Önceki 20 tema korunur. Üst menü, widget, kart, ikon, dock ve yüzeyler özelleştirilebilir; yedi rafın sırası ve görünürlüğü değiştirilebilir.

### HayPlayer

Klasik ve Cinema Glass görünümü Ayarlar Merkezi'nden seçilir. TV, film, dizi ve radyo, kaynak yönetimi, EPG, favoriler, kalite, ses dili, altyazı, hız, PIP, kontrol kilidi ve izinli yayınlarda kayıt seçenekleri geliştirme dalındadır. Kaynak desteği gereklidir.

### HayBook

Kişisel kitaplar, indirilenler, çocuk kitaplığı, sınav merkezi, okuma konumu, sesli okuma, kitap vitrini ve seçili kitap detayları. PDF/OCR ve çeviri için uygun bileşen gerekebilir.

### HayCast ve PWA v70

QR ile eşleştirme, cihaz izinleri, ekran yansıtma, medya paylaşımı, klavye, dokunmatik alan ve fiziksel kumanda komutları. Üç eski ve üç yeni kumanda görünümü: Aurora Yörünge, Mozaik Kontrol Merkezi ve Solar Buzlu Cam. Otomatik JPEG ekran karelerinde %35–85 kalite ve 1–8 sn yenileme; WebRTC ayrı çalışır.

### Ayarlar ve kumanda

463 katalog satırı hedeflenen otomatik denetim kapsamındadır; bu sayı doğrulanmış bağımsız özellik sayısı değildir. Kompakt kategoriler, arama, geri alma, ayar kalıcılığı, fiziksel Menü/Geri kodları ve odak geçişleri için geliştirmeler var.

### Modüler altyapı

PDF, OCR, çeviri ve QuickJS gibi ihtiyaç duyulan imzalı bileşenler ayrı kurulur; HayCast/WebRTC temel APK'da korunur. HayLife, HayFeed ve HayUniverse kaldırıldı; HayBook korunur. Kullanıcı kaynakları ve kişisel verileri otomatik olarak silinmez.

[Detaylı özellikler](docs/promotion/FEATURES.md) · [Güncel PR ve testler](https://github.com/yataypak/HayalOS-Launcher/pull/8)

## Gerçek ekran görüntüleri

Görseller daha önceki gerçek emülatör ve yerel Chromium çekimleridir; son tasarımların birebir ekran görüntüleri değildir. Film/kanal görselleri abonelik veya yayın hakkı anlamına gelmez.

<details><summary>TV ana ekranı</summary>

![TV ana ekranı](docs/promotion/assets/screenshots/05-ana-ekran.webp)

</details>

<details><summary>Mistik teması</summary>

![Mistik teması](docs/promotion/assets/themes/skin-mystic.webp)

</details>

<details><summary>Ayarlar Merkezi</summary>

![Ayarlar Merkezi](docs/promotion/assets/themes/skin-mystic-settings.webp)

</details>

<details><summary>Canlı TV / HayPlayer</summary>

![Canlı TV / HayPlayer](docs/promotion/assets/screenshots/38-canli-tv.webp)

</details>

<details><summary>HayBook kitaplığı</summary>

![HayBook kitaplığı](docs/promotion/assets/screenshots/haybook.webp)

</details>

<details><summary>Sınav Merkezi</summary>

![Sınav Merkezi](docs/promotion/assets/screenshots/exam.webp)

</details>

<details><summary>Uygulama Merkezi</summary>

![Uygulama Merkezi](docs/promotion/assets/screenshots/35-uygulama-merkezi.webp)

</details>

<details><summary>Güncelleme Merkezi</summary>

![Güncelleme Merkezi](docs/promotion/assets/screenshots/guncelleme-merkezi.webp)

</details>

<details><summary>Telefon ana ekranı</summary>

![Telefon ana ekranı](docs/promotion/assets/screenshots/home.png)

</details>

<details><summary>Kurulum</summary>

![Kurulum](docs/promotion/assets/screenshots/kurulum-01.png)

</details>

[20 temanın ana ekran ve ayar galerisi](docs/promotion/assets/themes/README.md) · [Üç yeni PWA görünümünün Chromium test görselleri](https://github.com/yataypak/HayalOS-Launcher/actions/runs/51333562708/artifacts/17662898654) (süreli CI arşivi)

## Android 8 ve üzeri için APK

[4.4.0-ci.45](https://github.com/yataypak/HayalOS-Launcher/releases/tag/v4.4.0-ci.45) ön sürümdür. Android imzası ve [dosya özetleri](docs/promotion/APK_SHA256.txt) kontrol edilmiştir. Galerideki geliştirme sürümünü indirmez.

[Universal](https://github.com/yataypak/HayalOS-Launcher/releases/download/v4.4.0-ci.45/HayalOS-4.4.0-ci.45.apk) · [x86_64](https://github.com/yataypak/HayalOS-Launcher/releases/download/v4.4.0-ci.45/HayalOS-4.4.0-ci.45-x86_64.apk) · [ARM64](https://github.com/yataypak/HayalOS-Launcher/releases/download/v4.4.0-ci.45/HayalOS-4.4.0-ci.45-arm64-v8a.apk) · [x86](https://github.com/yataypak/HayalOS-Launcher/releases/download/v4.4.0-ci.45/HayalOS-4.4.0-ci.45-x86.apk) · [ARMv7](https://github.com/yataypak/HayalOS-Launcher/releases/download/v4.4.0-ci.45/HayalOS-4.4.0-ci.45-armeabi-v7a.apk)

Android TV, Google TV, Mi Box, Mi Stick, Fire TV Stick, telefon ve tablet hedeflenir. Fiziksel cihaz ve üretici desteği değişir.

## Ana ekran ve temalar

Rafların varsayılan sırası Film → Dizi → TV → Radyo. Uygulamaları klasörlere ayırın, simgeleri ve widget’ları düzenleyin. Saat, hava durumu ve namaz vakitlerini ihtiyacınıza göre seçin.

[Tema galerisi ve renk paletleri](docs/promotion/assets/themes/README.md)

## HayPlayer

Kendi kaynaklarınızı, favorilerinizi ve desteklenen yayınlarda EPG ile kayıtları yönetin. Kanal kalitesi, yayın ve kayıt hakları kaynağa bağlıdır. Abonelik dahil değildir.

## HayCast ve PWA

TV’de QR kodunu açın ve telefonunuzu onaylayın. Ekran paylaşımı için ayrı izin gerekir. Görüntüler Chromium’da yerel test sunucusuyla alınmıştır.

<img src="docs/promotion/assets/pwa/kumanda.png" width="215" alt="HayCast kumanda"> <img src="docs/promotion/assets/pwa/klavye.png" width="215" alt="Klavye ve dokunmatik alan">

## HayBook

Kitap dosyalarınızı içe aktarın, okuma konumunu saklayın ve çalışma sorularını çözün. Sesli okuma ve metin çıkarma desteklenen bileşenlere bağlıdır.

## Ayarlar Merkezi

Geniş ekranlarda kategori menüsünü, dikey telefonda kategori sayfasını kullanın. Uzun ayar listelerinde arama ve favorilerle gezin.

## Kurulum ve kullanım

1. Ayarlarınızın ve kişisel dosyalarınızın yedeğini alın. Android 8 veya üstünü kullandığınızı doğrulayın.
2. [GitHub sürümlerinden](https://github.com/yataypak/HayalOS-Launcher/releases) cihazınızın Android mimarisine uyan imzalı paketi indirin. Emin değilseniz Universal seçin. Ön sürüm etiketine dikkat edin.
3. APK dosya özetini ilgili kayıttaki SHA-256 ile karşılaştırın. Mevcut kurulumla imza uyuşmuyorsa işlemi durdurun. Uygulamayı silmek verilerinizi kaybettirebilir.
4. Sistem kurulum ekranından onay verin. Sadece kullandığınız dosya yöneticisine geçici yükleme izni tanıyın. İşlem bitince izni kapatın.
5. İlk açılışta temayı ve gerekli izinleri seçin. Varsayılan ana ekran seçimi üreticiye bağlıdır. Seçim yoksa uygulamayı normal yoldan başlatın.
6. Yön tuşları ile gezinin, OK ile açın ve Geri ile bir önceki ekrana dönün. HayCast için TV’de görünen QR kodunu okutun ve tanıdığınız cihazı onaylayın.

[Hızlı başlangıç](docs/KULLANIM-KILAVUZU.md) · [El kitabı](docs/HAYALOS-TAM-UYGULAMA-REHBERI.md) · [Sık sorulan sorular](docs/promotion/FAQ.md)

## Bilinen sorunlar ve yol haritası

- İmzalı Android 13 testinde film ve dizi fragmanları için YouTube 101/150 engeli görüldü. Gerçek oynatma doğrulanmadan kararlı yayın yapılmaz.
- Bazı TV modelleri Home, Menü ve Geri tuşlarını işletim sisteminde yakalar. Fiziksel Mi Box, Mi Stick, Fire TV ve telefon doğrulamaları eksik.
- Kanal ve radyo listelerinin ulaşılabilirliği, kalitesi ve yeniden sunum izinleri sağlayıcıya bağlıdır. Bağlantı kontrolü bir izin belgesi değildir.
- Mobil tarayıcılarda ekran aktarımı, mikrofon ve kurulum desteği değişir. HayCast v70 kaynak kodundadır; canlı dağıtım doğrulanmadı.
- Google Drive için Android OAuth istemcisi ve ilgili imza kaydı gerekir. PDF, OCR ve QuickJS bileşenleri uygun sürüm ve mimari gerektirir.

[Yol haritası](docs/ROADMAP_MASTER.md) · [Görev kaydı](docs/MASTER_GELISTIRME_TAKIBI.md) · [Proje durumu](PROJECT_STATUS.md) · [Sürüm notları](docs/promotion/RELEASE_NOTES.md)

## Modüler mimari

Temel APK küçük tutulur; ağır yerel kütüphaneler yalnızca kullanıcı onayıyla ayrı imzalı APK bileşenleri olarak (`hayalos-components-v1` sürüm etiketinden) indirilir. Kısmi indirmeler HTTP `Content-Range` ve `.part.sha256` yan dosyasıyla doğrulanır; `416` veya uyuşmayan yanıtlarda temiz yeniden indirme başlatılır. Kurulumdan önce paket adı, sürüm, ABI, SHA-256 ve sertifika imzası denetlenir:

| Modül | Paket | Açıklama |
| --- | --- | --- |
| Temel Launcher (`:app`) | `com.hayalos.launcher` | Ana ekran, HayPlayer, HayBook, HayCast, Ayarlar ve İzin Merkezi |
| Ses tanıma (`:speechcomponent`) | `com.hayalos.launcher.component.speech` | İsteğe bağlı çevrimdışı Vosk motoru |
| Çeviri (`:translationcomponent`) | `com.hayalos.launcher.component.translation` | İsteğe bağlı çevrimdışı ML Kit çeviri motoru |
| Metin tanıma (`:ocrcomponent`) | `com.hayalos.launcher.component.ocr` | İsteğe bağlı PDF/görsel OCR motoru |
| PDF ve QuickJS | `:pdfcomponent`, `:quickjscomponent` | Metin çıkarma ve kullanıcı onaylı eklenti motoru |
| Güncelleyici (`:updater`) | — | İmzalı sürüm denetimi ve doğrulama yardımcısı |

---

## Derleme ve testler

Gereksinimler: **JDK 17**, **Android SDK (API 36)**, **Gradle 8.11.1**.

```bash
# Kaynak regresyon kontrolleri
python3 scripts/check_launcher_regressions.py

# Debug APK ve JVM birim testleri
./gradlew :app:assembleDebug :app:testDebugUnitTest --console=plain
```

---

## Lisans ve iletişim

[GNU GPL v3](LICENSE) · [Üçüncü taraf bildirimleri](THIRD_PARTY_NOTICES.md) · [Gizlilik ve kullanım](docs/promotion/WEBSITE_CONTENT_TR.md)

[info@hayalos.tech](mailto:info@hayalos.tech) · [Hata bildirin](https://github.com/yataypak/HayalOS-Launcher/issues/new)
