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
  <img alt="Kotlin 2.x" src="https://img.shields.io/badge/Kotlin-2.2-7F52FF?logo=kotlin&logoColor=white" />
  <img alt="Jetpack Compose" src="https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4" />
  <img alt="Sürüm 4.4.0" src="https://img.shields.io/badge/Sürüm-4.4.0-1F6FEB" />
</p>

---

## Öne çıkan özellikler

- **10 adımlı modüler ve animasyonlu kurulum sihirbazı:** Karşılama, donanım/ABI/depolama tanıma, tema seçimi, kontrol yöntemi, temel izinler, bildirim erişimi, modüler bileşen seçimi, duraklat/devam et destekli sıralı indirme kuyruğu, varsayılan launcher seçimi ve kurulum özeti. Compose `Canvas` tabanlı yardımcı maskot düşük RAM ve kapalı sistem animasyonlarında hafif/durağan moda geçer.
- **Birleşik ana ekran ve 7 sekmeli düzenleyici:** Uzun basmayla açılan düzenleme merkezi (`Genel`, `Boyut ve yerleşim`, `Renk ve stil`, `İkon ve yazılar`, `Efekt ve animasyon`, `Hazır tasarımlar`, `Yönetim`) doğrudan Ayarlar Merkezi ile aynı tercih deposunu kullanır ve geri alma (`Geri al`) desteği sunar.
- **Gelişmiş Ayarlar Merkezi:** Temel / Gelişmiş görünüm kipi, favori ve son kullanılan sekmeler, gerçek geri alma yığını (`SettingsUndoStack`), canlı görünüm özeti, doğrudan İzin Merkezi / Kurulum Sihirbazı / Modüler Bileşen kısayolları.
- **HayPlayer ve Film/Dizi Detay Merkezi:** Canlı TV, IPTV, EPG, film/dizi detayları, doğrulanmış YouTube `videoId` kontrolü, yükleniyor göstergesi, 12 sn zaman aşımı, Türkçe hata mesajları, satır içi tekrar deneme ve doğrudan **YouTube'da aç** yedeği.
- **HayBook kütüphanesi:** Çevrimdışı kitaplık, 62 isteğe bağlı indirilebilir baskı ve talep üzerine kurulan imzalı **Ses tanıma (Vosk)**, **Çeviri (ML Kit)** ve **OCR** modülleri.
- **HayCast:** QR eşleştirme ve açık kullanıcı onayıyla yerel telefon kumandası ve medya paylaşımı (HTTPS PWA eşlikçisiyle).
- **Çevrimdışı Kullanım Kılavuzu ve Hakkımızda:** Uygulama içi arama, kategori filtresi, gömülü rehber ekran görüntüleri, gerçek sürüm/ABI/RAM/bileşen durumu ve lisans bilgileri.
- **Gizlilik ve İzin Uyumluluğu:** Her izin için neden/gizlilik/zorunluluk açıklaması, desteklenmeyen cihaz tespiti ve hassas parola alanlarını maskeleyen erişilebilirlik koruması. Ayrıntılar: [`docs/PLAY_PROTECT_AUDIT.md`](docs/PLAY_PROTECT_AUDIT.md).

---

## Gerçek uygulama ekran görüntüleri

> Depoda mevcut olan emülatör/uygulama görüntüleri aşağıda listelenmiştir. Oyun Merkezi daha önce kapsamdan çıkarıldığı için burada yer almamaktadır.

| Ana ekran (TV) | Kontrol Merkezi | Ayarlar |
| :---: | :---: | :---: |
| ![Ana ekran](docs/screenshots/tv-emulator/05-ana-ekran.webp) | ![Kontrol Merkezi](docs/screenshots/tv-emulator/02-kontrol-merkezi.webp) | ![Ayarlar](docs/screenshots/tv-emulator/03-ayarlar-genel.webp) |

| Uygulama Merkezi | Canlı TV / IPTV | Güncelleme Merkezi |
| :---: | :---: | :---: |
| ![Uygulama Merkezi](docs/screenshots/tv-emulator/35-uygulama-merkezi.webp) | ![Canlı TV](docs/screenshots/iptv-canli-tv.webp) | ![Güncelleme Merkezi](docs/screenshots/guncelleme-merkezi.webp) |

---

## Modüler mimari

Temel APK küçük tutulur; ağır yerel kütüphaneler yalnızca kullanıcı onayıyla ayrı imzalı APK bileşenleri olarak indirilir ve SHA-256 + sertifika imzası + paket adı + sürüm + ABI doğrulamasından geçer:

| Modül | Paket | Açıklama |
| --- | --- | --- |
| Temel Launcher (`:app`) | `com.hayalos.launcher` | Ana ekran, HayPlayer, HayBook, HayCast, Ayarlar ve İzin Merkezi |
| Ses tanıma (`:speechcomponent`) | `com.hayalos.launcher.component.speech` | İsteğe bağlı çevrimdışı Vosk motoru |
| Çeviri (`:translationcomponent`) | `com.hayalos.launcher.component.translation` | İsteğe bağlı çevrimdışı ML Kit çeviri motoru |
| Metin tanıma (`:ocrcomponent`) | `com.hayalos.launcher.component.ocr` | İsteğe bağlı PDF/görsel OCR motoru |
| Güncelleyici (`:updater`) | — | İmzalı sürüm denetimi ve doğrulama yardımcısı |

---

## Kurulum

1. [GitHub Releases](https://github.com/yataypak/HayalOS-Launcher/releases) sayfasından cihaz mimarinize uygun APK'yı (veya evrensel APK'yı) indirin ya da [GitHub Actions](https://github.com/yataypak/HayalOS-Launcher/actions) üzerinden başarılı bir derleme artefaktı seçin.
2. İlk açılışta **10 adımlı kurulum sihirbazı** cihaz profilinizi algılar ve yalnızca kullanacağınız izinleri / bileşenleri isteğe bağlı olarak sunar.
3. Kurulumdan sonra tüm izinleri **Ayarlar → Bildirim ve izin merkezi** bölümünden, rehberi ise **Ayarlar → Sistem → HayalOS kullanım kılavuzu** bölümünden yönetebilirsiniz.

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

- [Tam uygulama rehberi](docs/HAYALOS-TAM-UYGULAMA-REHBERI.md)
- [Play Protect ve izin denetimi](docs/PLAY_PROTECT_AUDIT.md)
- [Proje durumu](PROJECT_STATUS.md)
- [Yol haritası](docs/ROADMAP_MASTER.md)
- [Üçüncü taraf bildirimleri](THIRD_PARTY_NOTICES.md)

---

## Lisans ve sorumluluk notu

HayalOS Launcher açık kaynaklı bir başlatıcı ve medya oynatıcıdır. Üçüncü taraf yayınlar veya telifli içerikler üzerinde mülkiyet iddia etmez; kullanıcı yalnızca izleme ve kullanım hakkına sahip olduğu kaynakları eklemekten sorumludur. Ayrıntılar için [`LICENSE`](LICENSE) ve uygulama içi **Hakkımızda** ekranına bakın.
