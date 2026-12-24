# HayalOS • Ana dal ve kalan işler

**23 Aralık 2026** · [Ana dala aktarılan kod](https://github.com/yataypak/HayalOS-Launcher/commit/fcde7b456c827a343ebc9520bddd6e1331894e9d) · [34 bölümün ayrıntılı listesi](MASTER_TASK_CHECKLIST.md) · [Cihaz denetimleri](ROADMAP_MASTER.md)

## Teslim edilenler

[PR #10](https://github.com/yataypak/HayalOS-Launcher/pull/10) ve [PR #11](https://github.com/yataypak/HayalOS-Launcher/pull/11) ana dalda. Altı commit tek birleştirmeyle aktarıldı. Ana dalın kaynak ağacı 8d2d36d ile aynıydı. Bu raporda uygulama sürümü olarak fcde7b4 esas alınır.

- HayPlayer klasik görünümü koruyor. Cinema Glass dikey içerik ve EPG paneli ekliyor. Canlı Merkez geniş ekranda kanal şeridi ve sağda EPG sunuyor. Kanal kurtarma, fragman donma denetimi ve Drive aktarım ilerlemesi güncellendi.
- HayCast v71 kumanda kısayolları, izinlere göre görünürlük, üç premium düzen ve eski röle yanıtlarını eleme değişikliklerini içeriyor. [PWA ZIP](https://github.com/yataypak/HayalOS-Launcher/releases/download/latest-pwa/HayCast-PWA-latest.zip) [ana dalda paketlendi](https://github.com/yataypak/HayalOS-Launcher/actions/runs/51379537445). ZIP güncellemesi HTTPS sunucusuna kurulum kanıtı değildir.
- HayBook geçmiş etiketi, sınav oturumu ve güncelleme merkezinde bekleyen APK doğrulaması düzeltildi. Aurora Glass, Obsidian Cinema ve Solar Luxe önceki 23 temanın içinde yer alıyor.
- Kaldırılan üç modülün dağıtım kaynaklarında adları bulunmadı. Eski hedefler, tanıtım ve regresyon korumaları kontrol edildi. Gamepad korundu.

## Test sınırları

| Denetim | Sonuç |
| --- | --- |
| [PR doğrulaması](https://github.com/yataypak/HayalOS-Launcher/actions/runs/51369073811) ve [Android 11](https://github.com/yataypak/HayalOS-Launcher/actions/runs/51369073731) | Geçti. Emülatörde 71 test çalıştı. Aynı uygulama kaynaklarında 100 JVM testi geçti. |
| [İmzalı #152](https://github.com/yataypak/HayalOS-Launcher/actions/runs/51369073751) | Derleme ve imza geçti. İlk denemede Pixel Launcher yanıt vermedi. Tekrarda film ve dizi fragmanları gömülü oynatılamadı. Yayın atlandı. |
| [Ana dal #153](https://github.com/yataypak/HayalOS-Launcher/actions/runs/51379537452) ve [Android testleri #147](https://github.com/yataypak/HayalOS-Launcher/actions/runs/51379537471) | Birleştirme sonrası ayrı çalıştırmalar. Nihai sonuç için ilgili GitHub kaydını açın. |
| [Kumanda galerisi](screenshots/pwa-v71/) | 12 Chromium ekranı. Yerel TV simülasyonunda WebRTC iki yön, dokunma, kaydırma ve durdurma geçti. Fiziksel ağ ve donanım açık. |
| [Kitap dosyaları](https://github.com/yataypak/HayalOS-Launcher/releases/tag/haybook-editions-v1) | 62 dosya adı ve GitHub SHA-256 değeri editions.json ile eşleşti. Başlangıç planında 12 kategoride en az beş eser var. 852 katalog kaydının her biri için indirilebilir tam kitap doğrulanmadı. |

## Kalan işler ve kabul ölçütleri

Aşağıdaki liste aynı hedefe ait tekrarlanan maddeleri birleştirir. Test bekleyen maddeler doğrulanmış arıza sayılmaz.

| No | Alan | Yapılacak iş ve kapanış ölçütü |
| --- | --- | --- |
| P0-01 | Android 13 | İzinli film ve dizi fragmanlarında gerçek oynatma ilerlemesini doğrula. #152 günlüğünde YouTube VIDEO_NOT_PLAYABLE_IN_EMBEDDED_PLAYER döndü. Dış oynatıcıya geçişi gömülü başarı olarak sayma. |
| P0-02 | Yayın | İmzalı paket, R8 eşlemesi, bileşen imzaları ve çalışma zamanı aynı sürümde geçmeli. Yayımlanan dosyanın özeti test edilen paketle eşleşmeli. |
| P0-03 | Güncelleme ve veri | ARM32 ve ARM64 üzerinde önceki kalıcı imzadan güncelleme, temiz kurulum, geri yükleme ve kesilen indirmeyi dene. Eski modüller geri gelmemeli. Kişisel kitap, liste ve tercihler korunmalı. |
| P1-01 | HayCast | Telefon → TV ve TV → telefon canlı görüntüyü gerçek cihazlarda doğrula. İzin reddi, ekran döndürme, ses, gecikme, bağlantı kesilmesi, oturum iptali ve yeniden eşleştirmeyi kaydet. |
| P1-02 | PWA | HTTPS üretim sürümü, kurulum, çevrimdışı önbellek ve eski sürümden yükseltmeyi kontrol et. QR, PIN, röle, BLE, fare, klavye, gamepad ve her komutu TV tarafında doğrula. |
| P1-03 | [Kanal ve radyo #9](https://github.com/yataypak/HayalOS-Launcher/issues/9) | 144 TV ve 690 radyo için 914 adres biçim kontrolünü geçti. Denetimde belgeli onay sayısı sıfır. Yayıncı, bölge, oynatma, logo ve EPG izinlerini kaydet. Yalnız doğrulanmış kaynakları hazır sun. |
| P1-04 | Kalite | Ulusal ve yerel yayınlarda ilk kare, kanal geçiş süresi, tamponlama ve gerçek çözünürlüğü ölç. Yavaş ağ, kopma, bozuk liste, alternatif bağlantı ve düşük RAM senaryolarını dene. |
| P1-05 | HayPlayer | Üç düzende küçük ekran, 760 × 520 dp sınırı, odak dönüşü, kategori, arama, favori, EPG, altyazı, ses, PiP, kilit ve en boy oranını karşılaştır. Film ve dizi detaylarında poster ve bölüm eşlemesini doğrula. |
| P1-06 | Kayıt ve Drive | Program değişimi, saat dilimi, çakışma, yeniden başlatma, dolu disk ve USB kopmasını dene. OAuth istemcisi ile gerçek Drive kaydı, iptal, devam ve yedek geri yükleme testini tamamla. |
| P1-07 | Android ana ekranı | 23 temada odak, kartlar, widget, dock, poster dönüşü ve kalıcı seçimi test et. Dokuz referansı aynı çözünürlükte gerçek ekranlarla karşılaştır. |
| P2-01 | Kitaplık | 62 eseri uygulamadan indirip aç. 40 çocuk metninin kaynak ve lisanslarını denetle. Kişisel kitap ekleme, PDF, EPUB, çevrimdışı okuma, yer imi, kaldığı sayfa ve telefon devamını doğrula. |
| P2-02 | Eğitim ve ses | 100 sınav sorusunu güncellik, cevaplar ve medya kapsamı için incele. Yarım sınav, sonuç, TTS, Türkçe ses, çeviri ve ses odağını test et. |
| P2-03 | Ayarlar | 463 katalog satırında görünürlük, gerçek etki, çakışan kayıtlar ve yeniden açılışta kalıcılığı eşleştir. Sistem izinleri, profil, erişilebilirlik ve bildirim filtrelerini dene. |
| P2-04 | Uygulamalar | Açık ve yüklü uygulama listeleri, korunan sistem paketleri, toplu işlem, dosya seçici, USB, desteklenmeyen dosya ve yetki reddini doğrula. |
| P2-05 | Kurulum | On adımlı sihirbaz, varsayılan ana ekran, Home ve Geri davranışı, Play Protect, OCR, PDF, çeviri ve konuşma kurulumunu gerçek cihazlarda kontrol et. |
| P2-06 | Performans | Android 8+, Mi Box, Mi Stick, Google TV, Fire TV, telefon ve tablette açılış süresi, bellek, uzun kullanım, ısınma, ANR ve ağsız davranışı ölç. |
| P3-01 | Görseller | Ana ekran, ayarlar, HayBook, HayCast, oynatıcı ve kurulumun güncel TV ve telefon görüntülerini al. Kişisel bilgiler ile eşleştirme kodlarını dışarıda tut. |
| P3-02 | Tanıtım | Kararlı sürüm sonrası kılavuz, web sitesi, forum, kullanım videoları ve Türkçe sürüm notlarının ekran ve bağlantılarını eşleştir. |
| P3-03 | Depo | Yeni sürüm ve geri dönüş paketi doğrulandıktan sonra eski dalları, sürümleri ve CI çıktılarını tek tek değerlendir. Bu aktarımda hiçbir kayıt silinmedi. |

## Diğer dallar

- `fix/epg-recording-selection` içindeki kanal değişiminde kayıt seçimi sıfırlama, ses odağı, fragman kimliği ve dosya seçici kontrolleri ana dalda mevcut. Önceki kod bunların üzerine yazılmadı.
- `fix/remove-retired-feed` kapsamındaki temizlik ana dalda. Ana dal daha geniş bir yasaklı modül denetimi kullanıyor.
- `ci/signed-runtime-check` dalındaki tam ekran uyarısı, kaydırma ve HTTP üzerinden PWA görüntüsü alma ana dalda mevcut. Eski APK sürümlerine özel tanı iş akışı ve zorunlu APK_COMMIT değişkeni taşınmadı.
- `docs/screenshots-update` dalından [iki yardımcı araç](../tools/gallery/) alındı. Eski tanıtım ekranları ve yayın iş akışı korunmuş güncel araçların üzerine yazılmadı. PWA aracında dört görüntü testi geçti. Ek Android aracının emülatör denemesi açık.

## Yerel güncelleme • 24 Aralık 2026

- **Tamamlananlar**: `HayPlayer` (sekme 21) Ayarlar Merkezi’nde üst grup yapıldı, canlı önizleme seçicisi (`HayPlayerStylePicker.kt`) ve canlı tercih dinleyicisi eklendi; Türkçe aksan katlamalı arama düzeltildi. Fragman oEmbed `<iframe` JSON doğrulaması, 24 saat TTL/120 kayıtlık engelli önbelleği, `.ifEmpty { ranked }`, hero yeniden deneme hatası ve `YouTubeStreamSurface.onRelease` iç içe `WebView` durdurma/sessize alma eklendi. YouTube engeli durumunda API anahtarsız **Dailymotion** yasal gömülü fragman yedeği (`HayalTrailerSupport.kt`, `SilentMediaPreview.kt` Gson parser + `DailymotionEmbedSurface`, `HayalMediaDetailDialog.kt`, `HayalMediaDetailSubDialogs.kt`), ortak `EmbeddedTrailerHandle` (oynat/duraklat/±10 sn sar/sessiz/ses odağı/tam ekran konum aktarımı), `cleanAnyCandidateId` ile Dailymotion engelli önbelleği, gerçek HTML5 `<video>` / `postMessage` konum-durum izlemesi (`HayTrailer` logları ve `scripts/verify_release_runtime.py` çoklu sağlayıcı ID uyumu), katı `e.origin`/`e.source` ve `dmTargetExpr()` `postMessage` doğrulaması, açık `allow_embed == true` izin kontrolü, genişletilmiş fragman-dışı reddi ve kısa sözcük tam eşleşmesi (`matchesTrailerTitleWords`) tamamlandı; detay penceresi `ContentScale.Crop` poster, `mainFocus` açılış odağı, `toggleTrailerPlayback()` ve tam ekran kurtarma düğmesi eklendi. `HayTvPlayer.kt` içinde çıkış/kapatmada `youtubePlayer` ve `ExoPlayer` tam durdurma/sessize alma, TV çoklu ekranında radyo dışlama (`!hayIsRadioEntry`), `resolveMultiViewSlots` ile liste yenilemelerinde aktif yuvaları koruma, güvenli `ExoPlayer` başlatma/yeniden deneme, ikon düğmelerinde `48.dp` dokunma alanı, ilk HTTP `connect/read` zaman aşımı (`8s/10s`), `setPrioritizeTimeOverSizeThresholds(true)`, profil bazlı keyframe `backBuffer` (`5s/12s`) ve gereksiz `start==null` uyarısı temizliği eklendi. `MainActivity.kt` içinde pencere odağı kaybı ve `onDestroy` sırasında `remotePadHandler` geri çağrıları ve joystick eksenleri sıfırlandı. `PhoneEditCenter.kt` içinde izin düzenleme/eşleştirme satırları tam genişlikte `48.dp` `Modifier.toggleable(role = Role.Checkbox)` haline getirildi ve `HayCastConnectionHero` içinde aktif HTTPS durumu yeşil vurgulandı. `HayalUpdaterEngine.kt` içinde APK dışa aktarma hatasında kullanıcının mevcut seçili dosyasının silinmesi `if (ownsMediaStoreRow)` ile engellendi ve eksik/başarısız bekleyen APK temizliğinde `pending_install_tag` de silindi. `HayBookPage.kt` içinde `BookKey` düğmelerine `minimumInteractiveComponentSize()` eklendi. `HayTvDriveRecording.kt` içinde 24 saat TTL’li kalıcı resumable oturum kurtarma (`bytes */total` devam, `401` yenileme hatası) ve `HayTvScheduledRecording.kt` içinde `drive:` aktarım hatasında otomatik yeniden deneme kuyruğu eklendi. `Nuvio JS`/`QuickJS` tüm kod, manifest, Gradle, `.github/workflows/android.yml`, `Pages.kt`, `README.md`, `docs/promotion/*` ve `docs/ROADMAP_MASTER.md` dosyalarından temizlendi; `NuvioQuickJsAndPdfUnitTest.kt` → `PdfComponentAndCastUnitTest.kt` olarak yeniden adlandırıldı ve `public/assets/aistudio/` altındaki otomatik prompt dosyaları silindi. PWA `sw.js` (`event.origin` doğrulaması dahil), `index.html`, `manifest.webmanifest`, `icon.svg`, Android assets ve Cloudflare relay `v72` olarak birebir eşitlendi.
- **Salt-okunur GitHub denetimi (`2026-12-24T04:49Z`)**: `86f27dd` için `HayCast PWA Download #11` `success` tamamladı; `Android Tests #158` `in_progress` ve `HayalOS #163` `pending` durumundaydı; 4 eski dalın gerekli düzeltmelerinin ana dalda mevcut olduğu doğrulandı.
- **Yerel doğrulama**: `check_launcher_regressions.py` (**43/43** — `test_postmessage_origin_and_source_validation` dahil), `check_haycast_remote.py` (63 kontrol, v72), `test_audit_ready_catalog.py`, `test_release_ui.py` (5/5), `node --test scripts/test_haycast_relay.mjs` (1/1), `test-release-notes.sh`, `py_compile scripts/*.py`, HayBook/Turkiye JSON doğrulaması (100/100 ehliyet sorusu, 852/62/40 kitap, 144 TV/690 radyo) ve `./gradlew :app:testDebugUnitTest :app:assembleDebug :app:assembleDebugAndroidTest --console=plain` (**103/103** JVM testi, 17 XML dosyası, Debug & AndroidTest APK) başarılı.
- **BLOCKED (harici ortam gerekli)**: GitHub push/Actions `#158`/`#163` sonucunu bekleme ve 4 eski dalı temizleme (`.git`/kimlik bilgisi yok), Android 13 emülatör canlı fragman/ekran görüntüleri (`verify_release_runtime.py`), fiziksel TV/Mi Box/Mi Stick/Fire TV/telefon/tablet ve USB/disk doluluğu testleri, Google Drive gerçek OAuth hesabı, Cloudflare canlı `wrangler deploy`, doğrulanmış yayıncı izin belgeleri, HayBook canlı indirme/TTS testi ve imzalı release APK yayını.
