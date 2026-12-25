<p align="center"><img width="84" src="docs/promotion/assets/logos/hayalos.png" alt="HayalOS"></p>

![HayalOS Launcher](docs/promotion/assets/banners/kapak.png)

# HayalOS Launcher

HayalOS Launcher, Android TV’de uygulamaları, film ve dizi raflarını, TV ve radyoyu bir araya getiren açık kaynaklı bir ana ekran uygulamasıdır. Kumandayla rafları düzenleyebilir, HayCast ile telefonunuzu kullanabilir ve HayBook’ta kendi kitaplarınızı okuyabilirsiniz.

[![Android testleri](https://github.com/yataypak/HayalOS-Launcher/actions/workflows/android-tests.yml/badge.svg?branch=main)](https://github.com/yataypak/HayalOS-Launcher/actions/workflows/android-tests.yml)
[![APK](https://github.com/yataypak/HayalOS-Launcher/actions/workflows/android.yml/badge.svg?branch=main)](https://github.com/yataypak/HayalOS-Launcher/actions/workflows/android.yml)
[![Ön sürüm](https://img.shields.io/github/v/release/yataypak/HayalOS-Launcher?include_prereleases&filter=v*-ci.*)](https://github.com/yataypak/HayalOS-Launcher/releases)

**[hayalos.tech](https://hayalos.tech)** · [Tanıtım](docs/promotion/README_TR.md) · [GitHub sürümleri](https://github.com/yataypak/HayalOS-Launcher/releases)

## Güncel özellikler

[Kalan işler](docs/KALAN_ISLER.md) · [Görev takibi](docs/MASTER_TASK_CHECKLIST.md) · [Kumanda ekranları (v71 çekimleri)](docs/screenshots/pwa-v71/) · [Tasarım referansları](docs/design-references/)

Kaynak kodundaki yenilikler ile yayımlanan APK sürümü farklı olabilir. Güncel imzalı paketler ve sürüm notları GitHub Releases sayfasındadır.

| 10 tema | 9 kumanda görünümü | 3 ortak + 3 temaya özel Player görünümü | 419 ayar katalog satırı |
| --- | --- | --- | --- |
| Nova Command, Mosaic Pro, Ivory Lounge | Klasik ve premium PWA seçenekleri | Klasik / Cinema Glass / Canlı Merkez | Denetim kapsamı |

### 10 tema ve kişiselleştirme

10 seçilebilir tema: HayalOS, Doğa, İslami, Uzay, Aurora Glass, Obsidian Cinema, Solar Luxe, Nova Command, Mosaic Pro ve Ivory Lounge. Son üç tema ana ekran, HayPlayer, HayBook ve HayCast için farklı yerleşimler sunar. Kaldırılan tema seçimi ana temaya güvenli biçimde taşınır; kişisel veriler silinmez. Üst menü, widget, kart, ikon, dock ve yüzeyler özelleştirilebilir; yedi rafın sırası ve görünürlüğü değiştirilebilir.

### HayPlayer

Ayarlar Merkezi’nde Klasik, Cinema Glass veya Canlı Merkez seçilebilir; üç yeni temada temaya özel otomatik yerleşim vardır. Canlı Merkez geniş ekranlarda kanal şeridini altta, yayın akışını sağda gösterir. TV, film, dizi ve radyo, kaynak yönetimi, EPG, favoriler, kalite, ses dili, altyazı, hız, PIP, kontrol kilidi ve izinli yayınlarda kayıt seçenekleri bu dalın kaynak kodundadır. Kaynak desteği gereklidir.

### HayBook

Kişisel kitaplar, indirilenler, çocuk kitaplığı, sınav merkezi, okuma konumu, sesli okuma, kitap vitrini ve seçili kitap detayları. PDF/OCR ve çeviri için uygun bileşen gerekebilir.

### HayCast ve PWA v74 (kaynak)

QR ile eşleştirme, cihaz izinleri, ekran yansıtma, medya paylaşımı, klavye, dokunmatik alan ve fiziksel kumanda komutları. Dokuz seçilebilir kumanda görünümü: önceki altı seçenek ve Nova Command, Mosaic Pro, Ivory Lounge. Yeni temalarda eşleştirme QR kodu uygun görünümü önerir. Otomatik JPEG ekran karelerinde %35–85 kalite ve 1–8 sn yenileme; WebRTC ayrı çalışır.

### Ayarlar ve kumanda

419 katalog satırı hedeflenen otomatik denetim kapsamındadır; bu sayı doğrulanmış bağımsız özellik sayısı değildir. Kategoriler bileşene göre ayrılır; arama, kapsamlı uzun basma düzenleyicileri, geri alma, sıfırlama onayı, ayar kalıcılığı ve kumanda odak geçişleri desteklenir.

### Modüler altyapı

PDF, OCR, çeviri ve ses tanıma gibi ihtiyaç duyulan imzalı bileşenler ayrı kurulur; HayCast/WebRTC temel APK'da korunur. Kullanıcı kaynakları ve kişisel verileri otomatik olarak silinmez.

[Detaylı özellikler](docs/promotion/FEATURES.md) · [Birleştirme kaydı](https://github.com/yataypak/HayalOS-Launcher/pull/8)

## Gerçek ekran görüntüleri

Görseller gerçek emülatör ve yerel Chromium çekimleridir. Mevcut temalar, sınav merkezi, telefon ana ekranı ve klasik PWA görünümü örnek olarak korunur. Yeni premium tasarımların son APK çekimleri henüz eklenmedi. Film/kanal görselleri abonelik veya yayın hakkı anlamına gelmez.

<details><summary>Doğa teması</summary>

![Doğa teması](docs/promotion/assets/themes/skin-nature.webp)

</details>

<details><summary>Ayarlar Merkezi</summary>

![Ayarlar Merkezi](docs/promotion/assets/themes/skin-nature-settings.webp)

</details>

<details><summary>Sınav Merkezi</summary>

![Sınav Merkezi](docs/promotion/assets/screenshots/exam.webp)

</details>

<details><summary>Telefon ana ekranı</summary>

![Telefon ana ekranı](docs/promotion/assets/screenshots/home.png)

</details>

[20 mevcut temanın ana ekran ve ayar galerisi](docs/promotion/assets/themes/README.md) · [Üç yeni PWA görünümünün Chromium test görselleri](https://github.com/yataypak/HayalOS-Launcher/actions/runs/51333562708/artifacts/17662898654) (süreli CI arşivi)

## Android 8 ve üzeri için APK

[Güncel APK ve sürüm kayıtları](https://github.com/yataypak/HayalOS-Launcher/releases) — Universal, ARM64, ARMv7, x86 ve x86_64 seçeneklerini yayımlanan sürümün kendi dosya listesinden seçin. APK imzası, boyutu ve SHA-256 bilgisi varsa seçilen paketin kaydından kontrol edin.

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

- Android 13 temel çalışma zamanı ve aynı commit'in Android testleri yayın için zorunludur. Bağımsız fragman testinin sonuçları ayrıca raporlanır.
- Bazı TV modelleri Home, Menü ve Geri tuşlarını işletim sisteminde yakalar. Fiziksel Mi Box, Mi Stick, Fire TV ve telefon doğrulamaları eksik.
- Kanal ve radyo listelerinin ulaşılabilirliği, kalitesi ve yeniden sunum izinleri sağlayıcıya bağlıdır. Bağlantı kontrolü bir izin belgesi değildir.
- Mobil tarayıcılarda ekran aktarımı, mikrofon ve kurulum desteği değişir. HayCast v72, 24 Aralık 2026 tarihinde Cloudflare Workers üzerinde canlıya alındı. [Röle sağlık adresi](https://haycast-relay.hayalos-relay.workers.dev/health); v74 güncel kaynak sürümüdür; canlı dağıtımı ve gerçek TV/telefon bağlantı testi bekliyor.
- Google Drive için Android OAuth istemcisi ve ilgili imza kaydı gerekir. PDF, OCR ve çeviri bileşenleri uygun sürüm ve mimari gerektirir.

[Yol haritası](docs/ROADMAP_MASTER.md) · [Görev kaydı](docs/MASTER_GELISTIRME_TAKIBI.md) · [Proje durumu](PROJECT_STATUS.md) · [Sürüm notları](docs/promotion/RELEASE_NOTES.md)

## Modüler mimari

Temel APK küçük tutulur; ağır yerel kütüphaneler yalnızca kullanıcı onayıyla ayrı imzalı APK bileşenleri olarak (`hayalos-components-v1` sürüm etiketinden) indirilir. Kısmi indirmeler HTTP `Content-Range` ve `.part.sha256` yan dosyasıyla doğrulanır; `416` veya uyuşmayan yanıtlarda temiz yeniden indirme başlatılır. Kurulumdan önce paket adı, sürüm, ABI, SHA-256 ve sertifika imzası denetlenir:

| Modül | Paket | Açıklama |
| --- | --- | --- |
| Temel Launcher (`:app`) | `com.hayalos.launcher` | Ana ekran, HayPlayer, HayBook, HayCast, Ayarlar ve İzin Merkezi |
| Ses tanıma (`:speechcomponent`) | `com.hayalos.launcher.component.speech` | İsteğe bağlı çevrimdışı Vosk motoru |
| Çeviri (`:translationcomponent`) | `com.hayalos.launcher.component.translation` | İsteğe bağlı çevrimdışı ML Kit çeviri motoru |
| Metin tanıma (`:ocrcomponent`) | `com.hayalos.launcher.component.ocr` | İsteğe bağlı PDF/görsel OCR motoru |
| PDF (`:pdfcomponent`) | `com.hayalos.launcher.component.pdf` | İsteğe bağlı PDF metin çıkarma bileşeni |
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
