# HayalOS Master Mimari Denetimi ve Harici Yapılandırma Rehberi

Bu belge, `HayalOSLauncher` (paket: `com.hayalos.launcher`, sürüm: `4.4.0`, API 26+) üzerinde yapılan **3. ve 4. aşama merkezi mimari** iyileştirmelerinin gerçek durumunu ve bu ortamda harici yapılandırma gerektiren entegrasyonları dürüstçe özetler.

## 1. Öncelikli 20 madde durum tablosu

| # | Alan | Durum | Yapılan / Not |
|---|---|---|---|
| 1 | Merkezi kumanda odak motoru | Kodlandı + Sistem geneli kısmen bağlı | `HayalCoreRuntime.kt` (`HayalFocusHub`, `FocusRequester.safeRequest()`, genişletilmiş geliştirici odak HUD: önceki odak, yön, kaynak, tuş kodu, geçiş ms, engellenen tekrar) |
| 2 | Bütün ekranlarda odak hafızası | Kodlandı + Kısmen bağlı | `FocusMemoryStore` + `ScrollAnchor` (`rememberScroll`/`restoreScroll`); `MainActivity`, `TvHome.HayalCenterShell` (`top_nav`) ve `HayBookPage` bağlı; tüm alt raflarda cihaz testi gerekli |
| 3 | Akıllı yatay/dikey kaydırma | Kısmen doğrulandı | `ScrollAnchor` altyapısı eklendi; mevcut `BringIntoViewRequester` / `LazyListState` yapısı korundu; tüm listelerde canlı cihaz doğrulaması açık |
| 4 | Merkezi ekran gezinme sistemi | Derleme doğrulandı | `BackHandler` öncelik zinciri ve `Advanced.kt` içindeki `"widgets" -> "studio"` ölü rota hatası düzeltildi |
| 5 | Geri, Menü ve Home çakışmaları | Kodlandı + Birim testi doğrulandı | `isDiscreteDeduplicatedAction` izin listesi ile hızlı yön/ses/kanal/ileri-geri/rakam tuşları artık engellenmez; yalnızca ayrık komutlar (`menu`, `home`, `back` vb.) dedup edilir |
| 6 | Gelişmiş Button Mapper ve profiller | Derleme + Birim testi doğrulandı | 4 gizli zamanlama satırı düzeltildi, tekrar hızı, giriş cihazları, JSON içe/dışa aktarım ve eylem denetimi tamamlandı |
| 7 | TV'de kayıtlı Google hesabı | Harici yapılandırma gerekiyor | Depoda OAuth istemci kimliği ve `play-services-auth` yok; sahte giriş eklenmedi |
| 8 | Doğrudan Google Drive yedekleme | REST istemcisi hazır / Harici OAuth gerekli | Mevcut AES-GCM/PBKDF2 + SAF (`HayalCloudBackup.kt`) korundu; sıfır-şişkinlik OkHttp Drive v3 `appDataFolder` istemcisi (`HayalDriveClient.kt`) eklendi; canlı kullanım için Google Cloud OAuth gerekli |
| 9 | Merkezi ekran ölçeklendirme | Kodlandı + Kısmen bağlı | `DisplayScalePolicy` + `LocalDisplayScale` `MainActivity` ağacında sağlanır ve `HayalCenterShell` TV overscan boşluklarına bağlıdır |
| 10 | Merkezi animasyon performans yönetimi | Kodlandı + Derleme doğrulandı | `HayalPerformancePolicy` + `allowPreview` ile `ThemeBackground`, `bootAnimation`, `animationScale` ve `SilentLiveCardPreview` profil/güvenli moda bağlı |
| 11 | Merkezi RAM, CPU ve GPU optimizasyonu | Kodlandı + Derleme doğrulandı | `onTrimMemory` (UI_HIDDEN / RUNNING_MODERATE / RUNNING_CRITICAL) gerçek `HayalImageCache.clearMemory()` + `AppCache.clear()` bağlı |
| 12 | Merkezi medya ve ses yönetimi | Kodlandı + Sistem geneli bağlı | `HayalAudioFocusCoordinator` (API 26+ `AudioFocusRequest`) artık `AdhanPlaybackService`, `HayTvPlayerPage` (`Owner.PLAYER`) ve `BookSpeech` (`Owner.HAYBOOK_TTS`) içinde aktif |
| 13 | Merkezi görsel önbellek | Kodlandı + Derleme doğrulandı | `HayalImageCache` (Coil bellek % ve disk MB sınırları performans moduna ve `isLowRamDevice`'a göre canlı güncellenir) |
| 14 | Güvenli başlangıç ve kurtarma modu | Kodlandı + Birim testi doğrulandı | `CrashLoopPolicy` (120 sn içinde 3+ çökme -> veri silmeden Güvenli Mod + kurtarma penceresi), `isWidgetTempDisabled` ve 30 sn çökmesiz çalışma sonrası `markCleanStart` |
| 15 | Google Cast ve Chromecast | Hazırlık kontrolü hazır / Harici yapılandırma gerekli | `HayalCastProtocol.readiness` gerçek durumu raporlar; resmi Cast SDK ve Receiver App ID gömülü değil; HayCast yerel/röle bağlantısı korunuyor |
| 16 | Türkçe sesli komut sistemi | Kısmen doğrulandı | Android `SpeechRecognizer` ve isteğe bağlı Vosk `:speechcomponent` gerçek durumu `readExternalIntegrations` ile gösterilir |
| 17 | HayCast PWA işlev ve komut denetimi | Doğrulandı (statik + JS) | 62/62 statik `data-action` komutu Kotlin işleyicilerine eşleşiyor; 3 kopya eşit; pano, Wake Lock, RTT geçmişi, `haycast-shell:` kapsamlı önbellek temizleme |
| 18 | Merkezi arka plan görev yönetimi | Kodlandı + Birim testi doğrulandı | `HayalBackgroundTasks` (15 dk bayat kilit süresi + `cancel`) `content_refresh`, `cloud_backup` (`HayalCloudBackup`) ve `update_check` (`HayalUpdateWorker`) işlerine bağlı |
| 19 | Bölüm bazlı güncelleme altyapısı | Kodlandı + Birim testi doğrulandı | `HayalComponents` içinde `isAbiCompatible`, `verifySha256`, `isApiCompatible`, kurulum geçmişi ve `openUninstaller` eklendi |
| 20 | Güvenlik ve işlevsellik denetimi | Kısmen doğrulandı | `redactSensitiveDiagnostics` OAuth sırlarını ve `/data/user/`, `/storage/emulated/` yollarını maskeler; ABI/imza/SHA-256 doğrulaması eklendi; canlı ağ sızma testi yapılamadı |

## 2. Doğrudan Google Drive API v3 için gereken Google Cloud ayarları

Bu depoda Google Cloud OAuth istemcisi tanımlı değildir; istemci sırları APK içine **kesinlikle gömülmemelidir**. Doğrudan Drive API v3 entegrasyonu açılmak istendiğinde:

1. Google Cloud Console üzerinde bir proje oluşturun ve **Google Drive API** servisini etkinleştirin.
2. OAuth onay ekranında yalnızca gerekli en dar kapsamları tanımlayın:
   - Gizli uygulama yedekleri için: `https://www.googleapis.com/auth/drive.appdata`
   - İsteğe bağlı kullanıcı görünür yedek dosyaları için: `https://www.googleapis.com/auth/drive.file`
   - Gmail, Kişiler veya tam Drive erişimi **istenmemelidir**.
3. Android OAuth 2.0 istemci kimliği oluşturun:
   - Paket adı: `com.hayalos.launcher`
   - Debug derlemeleri için: `com.hayalos.launcher.debug`
   - İmza parmak izi: Kalıcı release keystore **SHA-1** ve **SHA-256** özetlerini ekleyin.
4. OAuth istemci kimliğini güvenli derleme yapılandırması (GitHub Actions secret / AI Studio Secrets) üzerinden verin; Android uygulamasında `CredentialManager` veya `AuthorizationClient` akışını ekleyin.
5. Google hesabı veya Drive uygulaması bulunmayan TV cihazlarında mevcut **SAF + AES-GCM/PBKDF2 (`HayalCloudBackup.kt`)** yedeklemesi çalışmaya devam etmelidir.

## 3. Google Cast / Chromecast için gerekenler

- Resmi `play-services-cast-framework` bağımlılığı ve Cast Developer Console üzerinden alınmış geçerli **Receiver Application ID** gereklidir.
- Receiver ID yapılandırılana kadar HayalOS sahte Chromecast keşfi göstermez; mevcut **HayCast yerel/röle bağlantısı** kullanılır.

## 4. Cloudflare HayCast Relay dağıtımı

- `cloudflare/haycast-relay/src/index.ts` yerel dosyası `haycast-pwa/` ve `app/src/main/assets/haycast/` ile birebir eşittir.
- **Bu ortamdan Cloudflare'a canlı dağıtım yapılmamıştır.** Canlı HTTPS PWA kurulumu için depo sahibinin Wrangler ile dağıtım yapması gerekir.

## 5. Fiziksel cihaz uyumluluk test matrisi (çalıştırılmadı)

Bu ortamda `adb`, emülatör ve fiziksel cihaz yoktur. Yayın öncesi doğrulanacak hedefler:

- Xiaomi Mi Box (Android TV, düşük RAM)
- Xiaomi Mi Stick (Android TV, düşük RAM / ARM32)
- Google TV cihazı
- Amazon Fire TV Stick (Fire OS)
- Xiaomi 22101316I (Android 13 telefon)
- Android tablet (yatay/dikey ölçeklendirme)

Her cihazda kontrol edilecekler: varsayılan launcher, izin yönlendirmeleri, kumanda odak hafızası ve tuş tekrar hızı, `RecentAppsPage` korumalı uygulama davranışı, HDMI/HDR/Surround okumaları, ezan/oynatıcı ses odağı geçişi, güvenli başlangıç kurtarma penceresi, HTTPS HayCast PWA kurulumu/pano/Wake Lock ve kalıcı release imzalı güncelleme.
