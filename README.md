# HayalOS Launcher

<p align="center">
  <strong>Android TV, Google TV, TV Box, Fire TV Stick, tablet ve telefon için açık kaynaklı, kumanda odaklı başlatıcı ve medya merkezi.</strong>
</p>

<p align="center">
  <a href="https://github.com/yataypak/HayalOS-Launcher/releases"><strong>APK ve Sürümler</strong></a> ·
  <a href="https://github.com/yataypak/HayalOS-Launcher/actions"><strong>GitHub Actions</strong></a> ·
  <a href="https://github.com/yataypak/HayalOS-Launcher/issues/new"><strong>Hata Bildir / Öneri</strong></a> ·
  <a href="https://github.com/yataypak/HayalOS-Launcher/releases/download/latest-pwa/HayCast-PWA-latest.zip"><strong>HayCast PWA ZIP</strong></a>
</p>

<p align="center">
  <img alt="Android 8.0+" src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white" />
  <img alt="Kotlin 2.2" src="https://img.shields.io/badge/Kotlin-2.2-7F52FF?logo=kotlin&logoColor=white" />
  <img alt="Jetpack Compose" src="https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4" />
  <img alt="Sürüm 4.4.0" src="https://img.shields.io/badge/Sürüm-4.4.0-1F6FEB" />
</p>

> **Not:** Bu projede doğrulanmış resmî web sitesi veya Telegram bağlantısı tanımlı değildir; tüm güncellemeler, derlemeler ve bildirimler yalnızca yukarıdaki resmî GitHub bağlantılarından yapılır.

---

## Öne çıkan özellikler

- **10 adımlı modüler ve animasyonlu kurulum sihirbazı:** Karşılama, donanım/ABI/RAM/depolama tanıma, tema seçimi, kontrol yöntemi (kumanda/dokunmatik/fare/gamepad), temel Android izinleri, bildirim erişimi, gerçek GitHub Release verisine bağlı modüler bileşen seçimi, duraklat/devam et/iptal/tekrar dene destekli indirme kuyruğu, varsayılan launcher seçimi ve kurulum özeti. **10 farklı aşama animasyonlu** Compose `Canvas` maskot, düşük RAM veya kapalı sistem animasyonlarında durağan moda geçer.
- **650 gerçek, kalıcı ve canlı bağlı ayar (`SETTINGS_REGISTRY.md`):** Temel/Gelişmiş görünüm kipi, kategori ve alt kategorilerde gerçek ayar sayıları, **17 sekmenin tamamını kapsayan kategoriler arası canlı arama**, Geri tuşuyla temizleme, favori ve son kullanılan sekmeler, gerçek geri alma yığını (`SettingsUndoStack`) ve doğrudan İzin Merkezi / Kurulum Sihirbazı / Modüler Bileşen kısayolları.
- **14 kategorili birleşik ana ekran düzenleyicisi (`UnifiedHomeEditor`):** Uzun basmayla açılan düzenleyici 12 bileşen hedefini destekler (`Genel`, `Boyut`, `Konum ve yerleşim`, `Renkler`, `Arka plan`, `İkonlar`, `Yazılar ve fontlar`, `Çerçeve`, `Gölge ve ışık`, `Animasyon`, `Kumanda odağı`, `İçerik ve kaynaklar`, `Hazır tasarımlar`, `Yönetim ve sıfırlama`), canlı mini önizleme ve renk/yazı tipi örnekleri sunar ve Ayarlar Merkezi ile **aynı `SharedPreferences` depolarını** paylaşır.
- **HayPlayer ve sertleştirilmiş fragman oynatıcısı:** Canlı TV, IPTV, EPG, film/dizi detayları, doğrulanmış YouTube `videoId` kontrolü, `153` / `101` / `150` / `100` / `2` / `5` hata eşlemesi, çift `loadVideo` önlemi, `BackHandler` ile tam ekrandan güvenli çıkış, 12 sn zaman aşımı, satır içi tekrar deneme ve doğrudan **YouTube'da aç** yedeği.
- **HayBook kütüphanesi:** Çevrimdışı kitaplık, 62 isteğe bağlı indirilebilir baskı ve talep üzerine kurulan imzalı **Ses tanıma (Vosk)**, **Çeviri (ML Kit)** ve **OCR** modülleri.
- **HayCast:** QR eşleştirme ve açık kullanıcı onayıyla yerel telefon kumandası ve medya paylaşımı (HTTPS PWA eşlikçisiyle).
- **Çevrimdışı Kullanım Kılavuzu ve Hakkımızda:** Arama, kategori filtresi, **büyütülebilir (zoomable)** gömülü rehber ekran görüntüleri, doğrudan `Ayarlar Merkezi` / `Modüller` / `Hakkımızda` kısayolları, gerçek sürüm/ABI/RAM/bileşen durumu ve lisans bilgileri.
- **Gizlilik ve İzin Uyumluluğu:** Her izin için neden/gizlilik/zorunluluk açıklaması, desteklenmeyen cihaz tespiti ve hassas parola alanlarını maskeleyen erişilebilirlik koruması. Ayrıntılar: [`docs/PLAY_PROTECT_AUDIT.md`](docs/PLAY_PROTECT_AUDIT.md).

---

## Gerçek uygulama ekran görüntüleri

> Aşağıdaki yeni galeriler, `HayalOS 4.4.0-ci.45` **imzalı Release APK’sı** çalıştırılarak üretildi (Android build run [50937952995](https://github.com/yataypak/HayalOS-Launcher/actions/runs/50937952995), APK kaynak commit `f197a52606428371e6dd02eeb70f63b3ae838fdb`, SHA-256 `e44f63befaabc44bf9955cdb25c71a01e3d28aeccc3543e489412af2437a6c8f`). Android TV yakalamaları API 30 / Android TV x86 emülatöründe 1920×1080; telefon yakalamaları API 30 / x86 emülatöründe 1080×2400 çözünürlük zorlamasıyla alındı. Bunlar emülatör görüntüleridir, fiziksel TV/telefon fotoğrafı değildir.

### Android TV — imzalı APK

| Ana ekran | HayPlayer | HayBook | HayCast |
| :---: | :---: | :---: | :---: |
| ![HayalOS ana ekranı](docs/screenshots/captures/4.4.0-ci.45-f197a52606428371e6dd02eeb70f63b3ae838fdb/android-tv/ana-ekran.webp) | ![HayPlayer](docs/screenshots/captures/4.4.0-ci.45-f197a52606428371e6dd02eeb70f63b3ae838fdb/android-tv/modul-hayplayer.webp) | ![HayBook](docs/screenshots/captures/4.4.0-ci.45-f197a52606428371e6dd02eeb70f63b3ae838fdb/android-tv/modul-haybook.webp) | ![HayCast](docs/screenshots/captures/4.4.0-ci.45-f197a52606428371e6dd02eeb70f63b3ae838fdb/android-tv/modul-haycast.webp) |

### HayCast PWA — gerçek web arayüzü

> Bu dört görsel gerçek `haycast-pwa/index.html` arayüzünün Chromium’da 1080×2400 piksel render’ıdır. Bağlantı durumu yalnızca test amaçlı yerel **Mock TV** backend’inden gelir; fiziksel TV ile eşleştirme/komut veya gerçek gamepad bağlantısı olarak yorumlanmamalıdır. Ayrıntılar, görüntü başına sürüm/commit/zamanı içeren manifesttedir.

| Kumanda | Klavye | Touchpad | Gamepad Pro |
| :---: | :---: | :---: | :---: |
| ![HayCast PWA kumandası](docs/screenshots/captures/4.4.0-ci.45-f197a52606428371e6dd02eeb70f63b3ae838fdb/haycast-pwa/haycast-pwa-01-kumanda.png) | ![HayCast PWA klavyesi](docs/screenshots/captures/4.4.0-ci.45-f197a52606428371e6dd02eeb70f63b3ae838fdb/haycast-pwa/haycast-pwa-02-klavye.png) | ![HayCast PWA touchpad](docs/screenshots/captures/4.4.0-ci.45-f197a52606428371e6dd02eeb70f63b3ae838fdb/haycast-pwa/haycast-pwa-03-touchpad.png) | ![HayCast PWA Gamepad Pro](docs/screenshots/captures/4.4.0-ci.45-f197a52606428371e6dd02eeb70f63b3ae838fdb/haycast-pwa/haycast-pwa-04-gamepad-pro.png) |

Her Android screenshot klasöründeki `screenshots.json`, yalnızca gerçekten alınan ekranları, erişilemeyen ekranları ve emulator/API/ABI bilgilerini listeler. Kurulum aşamaları, ayar kategorileri ve ana ekran editörü için tüm kayıtlar [TV galerisi](docs/screenshots/captures/4.4.0-ci.45-f197a52606428371e6dd02eeb70f63b3ae838fdb/android-tv/) ve [telefon galerisi](docs/screenshots/captures/4.4.0-ci.45-f197a52606428371e6dd02eeb70f63b3ae838fdb/android-phone/) altındadır.

---

## Modüler mimari

Temel APK küçük tutulur; ağır yerel kütüphaneler yalnızca kullanıcı onayıyla ayrı imzalı APK bileşenleri olarak (`hayalos-components-v1` sürüm etiketinden) indirilir. Kısmi indirmeler HTTP `Content-Range` ve `.part.sha256` yan dosyasıyla doğrulanır; `416` veya uyuşmayan yanıtlarda temiz yeniden indirme başlatılır. Kurulumdan önce paket adı, sürüm, ABI, SHA-256 ve sertifika imzası denetlenir:

| Modül | Paket | Açıklama |
| --- | --- | --- |
| Temel Launcher (`:app`) | `com.hayalos.launcher` | Ana ekran, HayPlayer, HayBook, HayCast, Ayarlar ve İzin Merkezi |
| Ses tanıma (`:speechcomponent`) | `com.hayalos.launcher.component.speech` | İsteğe bağlı çevrimdışı Vosk motoru |
| Çeviri (`:translationcomponent`) | `com.hayalos.launcher.component.translation` | İsteğe bağlı çevrimdışı ML Kit çeviri motoru |
| Metin tanıma (`:ocrcomponent`) | `com.hayalos.launcher.component.ocr` | İsteğe bağlı PDF/görsel OCR motoru |
| Güncelleyici (`:updater`) | — | İmzalı sürüm denetimi ve doğrulama yardımcısı |

---

## Kurulum ve kullanım

1. [GitHub Releases](https://github.com/yataypak/HayalOS-Launcher/releases) sayfasından cihaz mimarinize uygun APK'yı (veya evrensel APK'yı) indirin ya da [GitHub Actions](https://github.com/yataypak/HayalOS-Launcher/actions) üzerinden başarılı bir derleme artefaktı seçin.
2. İlk açılışta **10 adımlı kurulum sihirbazı** cihaz profilinizi algılar ve yalnızca kullanacağınız izinleri / bileşenleri isteğe bağlı olarak sunar.
3. Ana ekranda herhangi bir alana uzun basarak **14 kategorili düzenleyiciyi** açabilir, tüm ayarlara **Ayarlar** ekranından ulaşabilir ve rehberi **Ayarlar → Sistem → HayalOS kullanım kılavuzu** bölümünden çevrimdışı okuyabilirsiniz.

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

## Belgeler

- [Ayarlar kayıt defteri (650 gerçek ayar)](SETTINGS_REGISTRY.md)
- [Tam uygulama rehberi](docs/HAYALOS-TAM-UYGULAMA-REHBERI.md)
- [Play Protect ve izin denetimi](docs/PLAY_PROTECT_AUDIT.md)
- [Proje durumu](PROJECT_STATUS.md)
- [Yol haritası](docs/ROADMAP_MASTER.md)
- [Üçüncü taraf bildirimleri](THIRD_PARTY_NOTICES.md)

---

## Lisans ve sorumluluk notu

HayalOS Launcher açık kaynaklı bir başlatıcı ve medya oynatıcıdır. Üçüncü taraf yayınlar veya telifli içerikler üzerinde mülkiyet iddia etmez; kullanıcı yalnızca izleme ve kullanım hakkına sahip olduğu kaynakları eklemekten sorumludur. Ayrıntılar için [`LICENSE`](LICENSE) ve uygulama içi **Hakkımızda** ekranına bakın.
