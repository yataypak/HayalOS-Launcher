# HayalOS Launcher • geliştirme durumu

**[Ana dal durumu ve kalan 19 iş](docs/KALAN_ISLER.md)** · #10 ve #11 ana dala aktarıldı. #152 imzalı pakette gömülü fragman testi geçmedi.

## [PR #11](https://github.com/yataypak/HayalOS-Launcher/pull/11) · [34 bölümde görevler](docs/MASTER_TASK_CHECKLIST.md)

- `55dd0f2` sürümü #10 çalışmasını içeriyor. Klasik görünüm korunuyor. Cinema Glass ve Canlı Merkez ayrı seçiliyor. Kitap geçmişi etiketi ve geç dönen röle yanıtları düzeltildi.
- [PWA v71 galerisi](docs/screenshots/pwa-v71/) 12 Chromium görüntüsü içerir. Üç kumanda görünümü, iki yönlü WebRTC ve dokunma hareketleri test sunucusunda geçti. Fiziksel TV ve telefon testi bekliyor.
- 42 kaynak denetimi ve 7 Python testi geçti. [GitHub kontrolleri](https://github.com/yataypak/HayalOS-Launcher/pull/11/checks) imzalı Android çalıştırması dahil ayrıca izlenmeli. Önceki sürümde YouTube gömülü oynatmayı reddetti.
- Öncelik Android çalıştırma, iki cihazda eşleştirme ve oynatma, ardından imzalı güncelleme. Yeni sürüm doğrulanmadan eski paketler ve dallar korunur.

**Kalıcı kapsam kararı** • [HayFeed tamamen kaldırıldı](docs/MASTER_TASK_CHECKLIST.md). Son kullanıcı talimatı önceki geliştirme listesinin 15. bölümünü ve 26. bölümdeki ilgili işi iptal eder. Eski yedeklerden veya isteğe bağlı modüllerden geri getirmeyin.

[PR #8](https://github.com/yataypak/HayalOS-Launcher/pull/8) · `fix/optional-components-integration` · [Görev takibi](docs/MASTER_GELISTIRME_TAKIBI.md) · [Yol haritası](docs/ROADMAP_MASTER.md)

## Geçerli kararlar

- HayFeed, HayLife ve HayUniverse kaldırıldı. Bu modüller tekrar etkinleştirilmez. Eski gezinme hedefleri ana ekrana düşer. Kişisel veriler silinmedi. Paylaşılan HTTP/JSON, HayBook kitap, eğitim ve sınav özellikleri korunur.
- [Arayüz ve bileşen değişiklikleri](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f) • Ayarlar'da telefon kategori ekranı, simge ve sayı ayrımı, Mistik ile birlikte 20 tema, HayCast v68, güvenilir fragman adayları, gerçek QuickJS ve galeri testleri.
- [Odak, kanal ve kitaplık](https://github.com/yataypak/HayalOS-Launcher/commit/1c0b274602d95b8c76c31e7e3ab3baba8b171f70) • Kaydırılmış ayarlar listesinde görünür satıra dönüş, kanal sayfalamasında sabit kaynak kimliği, indirilen kitap ayrımı, devam rafında son açılma sırası ve resmî iletişim bilgileri.
- [Tanıtım ve kılavuzlar](docs/promotion/README_TR.md) • Site ve forum içerikleri yayın hazırlığı içindir. Canlı DNS, Cloudflare Worker ve GitHub yayın etiketleri değiştirilmedi.
- Katalogda 144 TV, 690 radyo ve 914 adres bulunuyor. İzin dosyasında onay belgesi yok. Yeni yayın eklenmedi.

## Doğrulama sınırı

Önceki imzalı [#128](https://github.com/yataypak/HayalOS-Launcher/actions/runs/51285215376) çalışma zamanında HayPlayer ve HayCast medya adımları geçti. 11 farklı adayda YouTube gömme engeli görüldü. Gömme izni, güvenilir yayıncı ve cihazda sürenin ilerlemesi ayrı koşullardır. Yerel PWA testinde gerçek Chromium WebRTC eşleri ve bir test sunucusu kullanıldı. Telefon, tablet ve TV donanımı henüz doğrulanmadı.

Son SHA için üç zorunlu akış ve alt adımlar yeniden kontrol edilmeden yayın yapılmaz. [Canlı iş akışları](https://github.com/yataypak/HayalOS-Launcher/actions) · [Bilinen sorunlar](docs/promotion/KNOWN_ISSUES.md).

## Geçmiş

[Önceki teknik kayıt](https://github.com/yataypak/HayalOS-Launcher/blob/cde6dfebf8c0dc3a01baa246ef96fcf21afbec84/PROJECT_STATUS.md) tarihsel başvuru içindir. Eski görev ve sürüm kararları güncel gereksinim sayılmaz.

https://hayalos.tech · info@hayalos.tech

## Premium arayüz çalışması • 23 Aralık 2026

- Aurora Glass, Obsidian Cinema ve Solar Luxe kataloğa eklendi. Eski tema indeksleri korunuyor. Yeni temalarda başlık, devam kartı ve dock ölçüleri farklılaştırıldı.
- PWA için Aurora Yörünge, Mozaik Kontrol Merkezi ve Solar Buzlu Cam seçenekleri eklendi. Mevcut komutlar korunuyor.
- HayPlayer klasik ve Cinema Glass görünümü ayarlardan seçilebilir; yeni görünüm TV'de üst kategori ve mod şeridi içerir. HayBook kütüphane vitrini ve HayCast bağlantı paneli güncellendi.
- İlk tema commitinde 19 sabit katalog sayısı nedeniyle derleme durdu; denetim üç yeni temayı kapsayacak şekilde güncellendi. Görsel eşleşme, kumanda ve gerçek cihaz doğrulaması henüz tamamlanmadı. Fragman çalışma zamanı engeli devam ediyor. Oyun tasarımı bu çalışmanın dışında.

- Premium tasarım ikinci aşama: PWA v69 için üç ayrı kontrol grubu düzeni, yerel/yerleşik/röle kaynak eşitlemesi; sinematik oynatıcı için doğrudan kalite, dil, altyazı, favori, PIP, hız ve kilit kontrolleri; üç tema için farklı medya alanı oranları ve yüzey biçimleri; HayBook başlık ve HayCast QR panel düzeni. Kaynak düzeyinde düzenleme yapıldı, cihaz görselleri ve canlı röle dağıtımı henüz doğrulanmadı. İki önceki derleme engelinin (HayBook genişlik kapsamı, eski kart düzeni denetimi) düzeltmeleri de eklendi.

- Premium ortak bileşenler: tema bazlı köşe biçimleri uygulama kartlarında, hızlı ikonlarda, dock, ayar satırları, HayBook tuşları ve HayCast bağlantı kartında kullanılıyor. Kullanıcının özel kart şekilleri korunuyor. Ayar satırlarının işlevine göre ikonlar farklılaştırıldı; Player odaklanan kontrolü görünür alana kaydırıyor. HayBook geri dönüşte seçili kitap detayına veya öne çıkan kitaba odaklanmayı deniyor. Gerçek kumanda ve ekran görüntüsü doğrulaması bekleniyor.

- APK #135 ve PR #62 Kotlin derlemesini geçti ancak eski ayar katalog sayısı (455, Player 14) nedeniyle JVM denetimleri başarısız oldu. Yeni arayüz seçimi dahil 456 katalog satırı/15 Player satırı denetleniyor; ayrıca klasik ↔ Cinema Glass kalıcılık ve geri alma testi eklendi. Yeni CI sonuçları bekleniyor.

- Görsel doğrulama genişletildi: PR Validation içinde Chromium ile üç premium PWA görünümünü gerçek ayar arayüzünden seçme, kalıcılık, orijinal tuşların korunması, farklı ekran ölçülerinde taşma, klasik düzene dönüş ve ekran görüntüsü toplama denetimleri eklendi. İmzalı APK testinde HayCast bağlantı merkezi ekranı da kaydedilecek. Tema köşe değerleri için otomatik test eklendi. Henüz bu testlerin geçtiği veya yeni ekran görüntülerinin üretildiği iddia edilmemektedir.

- Raf sırası: Film → Dizi → TV → Radyo varsayılanı korunuyor, ancak kullanıcı yedi rafı Ayarlar / Raflar ve kartlar bölümünde istediği sıraya taşıyabiliyor. Eski kayıtlar normalleştiriliyor, gizli raflar ve kimlikler korunuyor, geri alma tüm eski sırayı geri yüklüyor. 7 gerçek sıra ayarıyla katalog denetimi 463 satıra genişletildi. Yeni testler henüz çalıştırılmadı.

- HayPlayer Cinema Glass kategori ve tür seçimleri doğrudan içerik listesini açıyor; dizi bölümünden dizi listesine geri dönme, kararlı kategori odak kimlikleri ve kilitleme sonrası odak yenilemesi eklendi. PIP/mini oynatıcı aynı güvenli yolu kullanıyor; cihaz reddederse önceki kontrol görünümü geri yükleniyor. HTML5 fragman hatasında başka uygun aday deneniyor. Yayıncı tarafından engellenen 101/150 fragmanların oynatılabilirliği doğrulanmadı; izin aşımı yapılmıyor.

- PR Validation #66: assembleDebug ve testDebugUnitTest başarılı; 63 statik PWA kontrolü ve kaynak eşitliği başarılı. Chromium kurulumunda Playwright 1.51 ile Ubuntu 26.04 uyumsuzluğu görüldü. PR çalıştırıcısı mevcut PWA paket iş akışıyla aynı Ubuntu 24.04 sürümüne sabitlendi. Tarayıcı testi kaldırılmadı, sonucu bekleniyor.

- PR #68 başarılı, imzalı APK #141 derlendi; Android 13 runtime devam ediyor. Android TV #131 70 testten 1 başarısız: ekran denetiminde eski 262/14 ayar sayıları. 269/15 sayılarıyla tüm satırları denetleyen ekran testi genişletildi. HayBook seçili kitap ve kayıtlı okuma ilerlemesi, dar ekranda tam genişlikli kütüphane menüsü ve odak dönüşü geliştirildi. HayCast dar ekranda QR ve eşleştirme kartlarını alt alta gösteriyor; bağlantı, yansıtma, PWA ve cihaz kısayolları eklendi; cihaz izni silindikten sonra odak geri yükleniyor. Yeni kod ve görseller için CI sonucu bekleniyor.

- #142 derleme engelleri: Compose sürümündeki Unit döndüren FocusRequester.requestFocus ve deneysel Foundation kaydırma API onayı. HayBook ve HayCast uyumluluğu düzeltildi. HayCast PWA v70: JPEG kalitesi, otomatik ekran karesi izni ve 1–8 saniye yenileme aralığı kalıcı TV ayarlarına bağlandı; yerel ve HTTPS röle yanıtı aynı aralığı taşır. WebRTC canlı video ve gerçek ekran kaydı bu ayarlardan bağımsızdır; izin ve güvenli ekran kısıtları korunur. Yeni derleme ve canlı dağıtım henüz doğrulanmadı.

- Mi Box ve fiziksel kumanda: MENU eş anlamlı tuşları aktiviteye standart MENU olarak iletiliyor, APP_SWITCH ayrı kalıyor. Aynı fiziksel basış cihaz/tuş/tarama kodu ve downTime ile tekilleştiriliyor; hızlı gerçek çift basış engellenmiyor. Keytest ham olayları koruyor. Pencere odağı kaybında MENU/BACK basış kayıtları temizleniyor; Player MENU tekrarı paneli sürekli açıp kapatmıyor. Birim ve kaynak denetimi eklendi. Fiziksel Mi Box doğrulaması henüz yapılmadı.

- 23 Aralık 2026: README, forum Markdown/BBCode/düz metin, özellikler, site içeriği, sürüm notları, bilinen sorunlar ve tema galerisi 23 tema, 6 PWA görünümü, 2 Player görünümü ve 463 ayar katalog satırı kapsamına göre güncellendi. Önceki gerçek ekran görüntüleri ve PR #70 PWA galerisi bağlantıları kullanıldı. Yeni tasarımların gerçek ekran görüntüleri, canlı site ve yayın doğrulaması bekleniyor. Mevcut APK bağlantıları 4.4.0-ci.45 ön sürümü olarak korunuyor.

- 23 Aralık 2026: PR #8 merge commit 39cdadd ana dalda doğrulandı. Güncel tanıtım, forum, kullanım rehberleri ve web sitesi eski sabit APK bağlantılarından, v68 metinlerinden ve eski ekran görsellerinden temizlendi. Resmî logo korunuyor; önceki ekran ve paket doğrulama kayıtları Git geçmişinde bulunur. PWA v70 kaynak dosyasıyla eşleşen Chromium arşiv bağlantısı korunuyor. Yeni gerçek ekran çekimleri ve canlı site dağıtımı henüz doğrulanmadı.

- 23 Aralık 2026 • Ana dal APK #146 imzalı derleme başarılı; Android 13 runtime ve Android TV #140 devam ederken yeni Cinema Glass işi ayrı PR dalında açıldı. Geniş ve yeterli yükseklikteki ekranlarda gerçek sol dikey içerik listesi ve sağ mevcut/sonraki EPG paneli eklendi. Klasik yatay liste, genişletilmiş içerik seçici, kayıt ve oynatma komutları korunuyor. Bir tek ortak liste durumu ve içerik kimlikleri kullanılıyor. Kısa ekranlarda mevcut kompakt görünüm kullanılır. Video tam ekran arka plan olarak kalır; ekran görüntüsü ve fiziksel kumanda doğrulaması bekleniyor.

- PR #10: önceki Cinema Glass SHA 22780a6 için PR Validation #74 başarılı. Ana dal Android Tests #140 başarılı, APK #146 imzalı derleme başarılı. Fragman panelinde engellenen videoya basma artık zorunlu harici yönlendirme yerine uygun alternatif arar; açık YouTube düğmesi isteğe bağlı kalır. Gerçek süre ilerlemesi durduğunda 20 saniyelik gömülü oynatma bekçisi alternatif hata akışını başlatır; kullanıcı duraklatması ve bitiş korunur. Google Drive aktarım durumu sunucunun onayladığı baytlar ve dosya sırasıyla güncellenir, bütünlük doğrulanana kadar yüzde 100 gösterilmez. Gerçek Google hesabı, video oynatma ve yeni CI doğrulaması bekleniyor.

- PR #10: PR Validation #75 başarılı. Main APK #146 imzalı derleme başarılı, Android 13 runtime gömülü fragman oynatma engeli nedeniyle başarısız; doğrulanmış yayın adımı bu nedenle durdu. Hazır TV/radyo akışında 15 dk başarısız adres sıralama cezası (adres silinmez), 25 sn gerçek konum donma denetimi; başarılı akışta negatif kayıt temizleme eklendi. Sınavda değişen soru bankası artık cevapları başka sorulara kaydırmıyor; eski sonuçlar korunuyor. Güncelleme Merkezi bekleyen APK etiketini, boyutunu ve SHA-256 değerini seçilen güncel paketle karşılaştırır, doğrulama UI dışındaki IO iş parçacığında çalışır. Yeni CI ve gerçek cihaz testleri bekleniyor.

- 23 Aralık 2026 • `fix/hayplayer-live-style-switcher` (`406a79a`): `HayTvPlayerPage` içinde `player_visual_style` tercihi `SharedPreferences.OnSharedPreferenceChangeListener` ile canlı/reaktif hale getirildi ve oynatıcı içi **Player Ayarları** menüsüne doğrudan **Klasik / Cinema Glass / Canlı Merkez** seçim butonları eklendi (`HayalSettingsCatalog.kt` açıklaması güncellendi). `check_launcher_regressions.py` (42/42) ve `check_haycast_remote.py` (63 kontrol) geçti; kaldırılan modül taramasında 0 kalıntı bulundu. APK #153 (`51379537452`) günlüğünde film (`drVqSxPSa6w`) ve dizi (`QwNWY6z93O4`, `v5acEAkbEOM`) fragmanlarının YouTube 101/150 gömme kısıtlamasına takıldığı ve `capture-app-screenshots.yml` (#27) akışının bu nedenle atlandığı doğrulandı. Push/CI/emülatör doğrulaması bekleniyor.

## Master Geliştirme Görevi yerel çalışma kaydı • 24 Aralık 2026

### Tamamlanan yerel değişiklikler
- **HayPlayer Ayarlar Merkezi görünürlüğü ve görsel önizleme (Bölüm 8)**: `Pages.kt` içinde `HayPlayer` (sekme 21) üst düzey kategori grubu yapıldı, `SharedPreferences.OnSharedPreferenceChangeListener` ile `player_visual_style` canlı eşitlemesi eklendi ve yeni `HayPlayerStylePicker.kt` bileşeni (`Klasik`, `Cinema Glass`, `Canlı Merkez` minyatür Compose önizlemeleri, `testTag` ve `contentDescription`) sekme 21 üstüne bağlandı. `SettingsCenterHelpers.kt` arama motoru Türkçe küçük harf ve aksan katlama (`ı/i`, `ğ/g`, `ş/s`, `ü/u`, `ö/o`, `ç/c`) desteğiyle düzeltildi (`"altyazi"`, `"canli merkez"`, `"canlı merkez"`, `"CANLI MERKEZ"` eşleşir).
- **Fragman oynatma, oEmbed JSON doğrulama ve kalıcı engelli önbelleği (Bölüm 4)**: `HayalTrailerSupport.kt` içine `isRuntimeBlockableError` (100/101/150 ve geçersiz kimlikleri engeller; 153 istemci yapılandırma hatasını video kimliğine zehirlemez), `isOEmbedPayloadValid` (2xx yanıtında `<iframe` JSON kontrolü, 401/403/404 reddi, geçici 429/5xx için fail-open) ve `filterBlockedIds` eklendi. `SilentMediaPreview.kt` içinde 24 saat TTL ve en fazla 120 kayıtlık `hayalos_trailer_blocked_v1` önbelleği, `.ifEmpty { ranked }` hatasının düzeltmesi ve ek `"movie trailer" / "tv trailer"` yedek sorgusu eklendi. `HayalMediaDetailDialog.kt` içinde geniş/kompakt `"Fragman"` düğmelerinin hata sonrası aynı engelli videoyu tekrar deneme hatası düzeltildi ve `"Fragman bulunamadı"` / `"Tekrar ara"` boş durum kartı eklendi.
- **Nuvio JS ve QuickJS kaldırma (Bölüm 26)**: `QuickJS` bileşeninin yalnızca Nuvio JS eklentilerince kullanıldığı doğrulandı. `HayalComponents.kt`, `HayalComponentMetadata.kt`, `HayalLanguageServices.kt`, `ModuleSystem.kt`, `LiveTvPluginRepositories.kt`, `HayTvSourceCenter.kt`, `LiveTvExperience.kt`, `HayTvPlayer.kt`, `HayTvWatchHistory.kt`, `Model.kt`, `Iptv.kt`, `Pages.kt`, `AndroidManifest.xml`, `settings.gradle.kts`, `app/src/main/assets/haycast/index.html`, `haycast-pwa/index.html`, `cloudflare/haycast-relay/src/index.ts`, `.github/workflows/android*.yml`, `scripts/check_apk_sizes.py` ve testlerden tüm Nuvio/QuickJS entegrasyonları temizlendi; `component-api/.../IQuickJs.aidl` ile `quickjscomponent/` modülü silindi. Ana APK içinde `libquickjs.so` bulunmadığını doğrulayan regresyon korumaları (`HayalOptionalComponentsTest`, `check_apk_sizes.py`) ve PDF/Cast testleri korundu.
- **Tema, oynatıcı, Mi Box, HayCast, HayBook ve Güncelleme Merkezi iyileştirmeleri**: `TvThemeCatalog.kt` (`skin-aurora-glass`, `skin-obsidian-cinema`, `skin-solar-luxe`) ve `HayTvPlayer.kt` (`classic`, `cinema`, `live_center`) doğrulandı. `HayTvPlayer.kt` içinde ilk HTTP `connect/read` zaman aşımı (`8s/10s`), `setPrioritizeTimeOverSizeThresholds(true)`, keyframe `backBuffer` (`5s/12s`) ve kayıt planlama uyarısı temizliği yapıldı. `MainActivity.kt` içinde pencere odağı kaybı ve `onDestroy` sırasında `remotePadHandler` geri çağrıları ve joystick eksenleri temizlendi. `PhoneEditCenter.kt` içinde izin onay/düzenleme satırları tam genişlikte `48.dp` `toggleable(Role.Checkbox)` yapıldı ve `HayCastConnectionHero` içinde aktif HTTPS durumu yeşil vurgulandı. `HayalUpdaterEngine.kt` içinde dışa aktarma hatasında kullanıcının önceden seçtiği belgenin silinmesi `if (ownsMediaStoreRow)` ile engellendi ve başarısız/eksik bekleyen APK durumunda eski `pending_install_tag` temizlendi. `HayBookPage.kt` içinde `BookKey` düğmelerine `minimumInteractiveComponentSize()` eklendi. `haycast-pwa/` ile `app/src/main/assets/haycast/` (`index.html`, `sw.js`, `manifest.webmanifest`, `icon.svg`) birebir eşitlendi.

### Çalıştırılan ve geçen yerel doğrulamalar
- `python3 scripts/check_launcher_regressions.py` → 42/42 test geçti (`OK`).
- `python3 scripts/check_haycast_remote.py` → 63 statik kontrol, v72, gelişmiş tercihler ve V8 gruplama/gamepad doğrulaması geçti.
- `python3 scripts/test_audit_ready_catalog.py && python3 scripts/test_release_ui.py` → 5/5 test geçti (`OK`).
- `node --test scripts/test_haycast_relay.mjs` → 1/1 geçti (`pass 1, fail 0`).
- `./gradlew :app:testDebugUnitTest --console=plain` → 102/102 JVM birim testi geçti (`17 XML`, `BUILD SUCCESSFUL in 33s`).
- `compile_applet` → `Build succeeded - the applet is compiled`.

### Harici ortam / erişim nedeniyle BLOCKED kalan maddeler
- **GitHub dal/PR denetimi ve temizliği (Bölüm 3 ve 34)**: Çalışma alanında `.git` deposu ve GitHub kimlik bilgisi yok.
- **Android 13 emülatör çalışma zamanı testleri ve gerçek ekran görüntüleri**: Bu ortamda emülatör/ADB yok; canlı YouTube fragman ilerlemesi ve yeni ekran görüntüleri çalıştırılamadı.
- **Fiziksel cihaz testleri**: Mi Box, Mi Stick, Google TV, Fire TV, telefon ve tablet donanımı yok.
- **Google Drive OAuth ve canlı yedek/kayıt testi**: Gerçek OAuth istemcisi ve Google hesabı yok.
- **Cloudflare canlı PWA dağıtımı**: Canlı dağıtım yetkisi/kimlik bilgisi yok.
- **Yayıncı izin belgeleri (Issue #9)**: Doğrulanmış yayın hakları belgeleri bu ortamda mevcut değil; yeni yayın eklenmedi.

### Nihai onarım ve temizlik geçişi • 24 Aralık 2026
- **Prompt ve kalıntı temizliği (`VERIFIED`)**: `public/assets/aistudio/Paste_December_24__2026_-_1_33AM_665e7fa7` silindi. `NuvioQuickJsAndPdfUnitTest.kt` dosyası PDF, Cast ve QuickJS-yokluk regresyon testleri korunarak `PdfComponentAndCastUnitTest.kt` olarak yeniden adlandırıldı. `Pages.kt` (Modül Merkezi ve Hakkımızda), `app/build.gradle.kts`, `README.md`, `docs/promotion/*`, `docs/ROADMAP_MASTER.md`, `docs/HAYALOS_TAMAMLAMA_KONTROL_LISTESI.md` ve `docs/MASTER_TASK_CHECKLIST.md` içindeki eski Nuvio/QuickJS metinleri temizlendi (`09.0455` iptal edildi). `THIRD_PARTY_NOTICES.md` içinde yasal atıf geçmişi korunarak modüllerin aktif dağıtımdan kaldırıldığı belirtildi. `HayalComponents.kt` (`runCatching { HayalComponent.valueOf(...) }`) eski tercih/intent değerleriyle çökmeden güvenli şekilde reddeder.
- **PWA ve Cloudflare Relay `v71 → v72` (`VERIFIED` yerel)**: `haycast-pwa/sw.js`, `haycast-pwa/index.html`, `app/src/main/assets/haycast/sw.js`, `app/src/main/assets/haycast/index.html` ve `cloudflare/haycast-relay/src/index.ts` (`UI_HTML`, `UI_SW`, `UI_MANIFEST`, `UI_ICON`) birebir eşitlenerek `v72` sürümüne yükseltildi; eski `haycast-shell:*` önbellekleri temizlenir. Tarihsel `pwa-v70`/`pwa-v71` ekran galerisi bağlantıları dürüstçe korundu.
- **Fragman WebView yaşam döngüsü (`CODED`, emülatörde `BLOCKED`)**: `Iptv.kt` içindeki `YouTubeStreamSurface.onRelease` bloğu `view.release()` öncesinde sesi kesip (`mute`, `pause`), iç içe `WebView` bileşenlerini özyinelemeli olarak durdurur (`stopLoading`, `onPause`, `loadUrl("about:blank")`); Android 8/9 ve Mi Box üzerinde kapanış sonrası arka plan sesi riskini azaltır.
- **Yerel test ve derleme kanıtları (`VERIFIED`)**:
  - `python3 scripts/check_launcher_regressions.py` → 42/42 geçti (`OK`).
  - `python3 scripts/check_haycast_remote.py` → 63 kontrol, `v72` PWA/asset/relay eşitliği ve V8/gamepad geçti.
  - `python3 scripts/test_audit_ready_catalog.py` ve `python3 scripts/test_release_ui.py` → 5/5 geçti (`OK`).
  - `node --test scripts/test_haycast_relay.mjs` → 1/1 geçti (`scopes, ticket and two-way signaling passed`).
  - `./gradlew :app:testDebugUnitTest --console=plain` → 99/99 JVM testi geçti (`BUILD SUCCESSFUL in 38s`).
- **Hâlâ harici ortam nedeniyle `BLOCKED` olan maddeler**: GitHub Actions `#157`/`#152` canlı kayıt erişimi, 4 eski dalın Git karşılaştırması/birleştirilmesi (`.git` yok), Android 13 emülatör/gerçek fragman oynatma ve ekran görüntüleri (`#28`), fiziksel Mi Box/Mi Stick/Google TV/Fire TV/telefon/tablet testleri, Google Drive OAuth, Cloudflare canlı `wrangler deploy`, yayıncı izin belgeleri ve imzalı release APK yayını.

### HayPlayer ve çoklu ekran son denetimi • 24 Aralık 2026
- **Tamamlanan hata düzeltmeleri (`VERIFIED` yerel)**:
  - `HayTvPlayer.kt` (`PlayerLifecycle.onDispose` ve `exitPlayerPlayback`): çıkış/kapatma sırasında `youtubePlayer` sessize alınıp duraklatılır (`mute`/`pause`, `youtubeIsPlaying = false`) ve `ExoPlayer` durdurulup medya kuyruğu temizlenir (`stop`/`clearMediaItems`).
  - `HayTvPlayer.kt` (`HayTvMultiViewDialog` çağrısı): `entries`, `favoriteEntries` ve `initialEntry` filtrelerine `!hayIsRadioEntry(it)` eklenerek radyo kanallarının TV çoklu ekranına karışması engellendi.
  - `HayTvPlayer.kt` (`resolveMultiViewSlots` yardımcısı ve `HayTvMultiViewDialog`): EPG/logo gibi liste yenilemelerinde aktif çoklu ekran yuvaları ve bilinçli boş yuvalar korunur, yalnızca kaldırılan kanallar temizlenir.
  - `HayTvPlayer.kt` (`HayTvMultiViewDialog` `ExoPlayer` ve erişilebilirlik): boş URL kontrolü ve `runCatching` ile güvenli oynatıcı oluşturma/yeniden deneme, hata durumunda temiz mesaj, `onDispose` sırasında `stop`/`clearMediaItems`/`release` ve yenile/ses ikon düğmelerinde `size(30.dp)` kaldırılarak `48.dp` dokunma alanı sağlandı.
  - Denetimde `recordListFocus` odak geri dönüşünün (`3803. satır`), `HayBookPage.kt` / `HayalSetup.kt` `BackHandler` bağlantılarının ve `HayBook*` / `HayalSetup*` / `haycast-pwa/` / `cloudflare/` içinde kaldırılmış modül kalıntısı olmadığının (`0` eşleşme) zaten temiz olduğu doğrulandı.
- **Yeni birim testi**: `SetupTrailerSettingsHelpersTest.kt` içine `resolveMultiViewSlotsPreservesActiveSlotsAcrossRefreshes` eklendi.
- **Son doğrulanan komutlar (`VERIFIED`)**:
  - `python3 scripts/check_launcher_regressions.py` → 42/42 geçti (`0.266s`).
  - `python3 scripts/check_haycast_remote.py` → 63 statik kontrol, `v72` PWA/asset/relay eşitliği ve V8/gamepad geçti.
  - `python3 scripts/test_audit_ready_catalog.py && python3 scripts/test_release_ui.py` → 5/5 geçti (`0.116s`).
  - `node --test scripts/test_haycast_relay.mjs` → 1/1 geçti (`311.6ms`).
  - `compile_applet` → `Build succeeded - the applet is compiled`.
  - `./gradlew :app:testDebugUnitTest --console=plain` → `BUILD SUCCESSFUL in 21s` (**100/100** JVM testi geçti: `total=100 fail=0 err=0 skip=0`).
- **`BLOCKED` kalan harici maddeler**: GitHub Actions `#157`/`#152` ve eski dal denetimleri (`.git`/kimlik bilgisi yok), Android 13 emülatör/gerçek fragman oynatma ve ekran görüntüleri (`#28`), fiziksel Mi Box/Mi Stick/Google TV/Fire TV/telefon/tablet testleri, Google Drive OAuth, Cloudflare canlı `wrangler deploy`, yayıncı izin belgeleri ve imzalı release APK yayını.

### Kalan görevler yerel uygulama turu • 24 Aralık 2026
- **P0-1 Alternatif gömülü fragman sağlayıcısı (`VERIFIED` yerel birim testleri, emülatör `BLOCKED`)**:
  - `HayalTrailerSupport.kt`: `TrailerCandidate` geriye uyumlu olarak `provider`, `embedUrl`, `thumbnailUrl` alanlarıyla genişletildi; `cleanDailymotionId`, `dailymotionEmbedUrl`, `dailymotionWatchUrl`, `isValidCandidate`, `watchUrlFor`, `openLabelFor` ve YouTube öncelikli / `provider:videoId` tekilleştirmeli `rankCandidates` eklendi.
  - `SilentMediaPreview.kt`: YouTube oEmbed / 101-150 engeli durumunda yasal ve API anahtarsız **Dailymotion** genel API araması (`findDailymotionCandidates`), Gson tabanlı `parseDailymotionCandidates` (`allow_embed`, süre, başlık ve `REJECT_PATTERNS` filtresi) ve sıkı HTTPS alan adı izin listeli `DailymotionEmbedSurface` (`onPageFinished` sonrası gerçek yükleme sinyali; sahte süre ilerlemesi yok; `onDispose` temizliği) eklendi.
  - `HayalMediaDetailDialog.kt`: Tüm YouTube adayları başarısız olduğunda otomatik tek seferlik Dailymotion yedeği arayıp geçiş yapar; sağlayıcıya göre `"YouTube'da aç"` / `"Dailymotion'da aç"` ve `" • DM"` etiketi gösterir.
- **P1-8 Film/dizi detay penceresi oran, odak ve kurtarma düzeltmeleri (`VERIFIED` yerel)**:
  - `HayalMediaDetailDialog.kt`: Film/dizi posterlerinde `ContentScale.Fit` → `ContentScale.Crop` (2:3 çerçevede siyah kenar boşlukları giderildi); açılış TV odağı Favori kalp ikonu (`headerFocus`) yerine birincil **Oynat / Devam et** düğmesine (`mainFocus`) alındı; geniş ve dar `"Fragman"` düğmeleri tutarlı ses odağı ve durum sıfırlama için `toggleTrailerPlayback()` akışına bağlandı.
  - `HayalMediaDetailSubDialogs.kt`: Tam ekran fragman diyaloğunda `101/150` gibi satır içi tekrar denenemeyen hatalarda gizlenen `"Başka fragman ara"` kurtarma düğmesi görünür hale getirildi ve sağlayıcıya uygun dış açılış etiketi bağlandı.
- **P2-12 ve P2-11 Google Drive kesintiden devam + zamanlanmış kayıt aktarım kurtarma (`VERIFIED` yerel)**:
  - `HayTvDriveRecording.kt`: Resumable oturum `Location` adresi 24 saat TTL ile `haytv_drive_uploads` altında saklanır (`isValidResumableUrl`, `readSavedSession`, `saveSession`, `clearSession`); kesinti/yeniden başlatmada `bytes */total` ile kaldığı bayttan devam eder; `200..299`/`404`/`410` durumlarında oturumu temizler; `401` hatasını net yenileme mesajıyla yeniden denenebilir `IOException` olarak bildirir.
  - `HayTvScheduledRecording.kt`: Yerel kayıt başarıyla bittikten sonra `drive:` hedefi geçici ağ hatasıyla başarısız olursa kaydı kaybetmek yerine `HayTvDriveRecording.enqueue(...)` ile otomatik arka plan yeniden deneme kuyruğuna alır.
- **Artık prompt dosyası temizliği (`VERIFIED`)**: `public/assets/aistudio/Paste_December_21__2026_-_2_39AM_a6cff177` silindi.
- **Yeni birim ve regresyon testleri (`VERIFIED`)**: `SetupTrailerSettingsHelpersTest.kt` içine `dailymotionFallbackValidationParsingAndRankingWorkSafely` ve `driveResumableSessionValidationWorksSafely` eklendi; `scripts/check_launcher_regressions.py` içindeki ilgili 2 sabit metin kontrolü güncellenip güçlendirildi.
- **Son doğrulanan komutlar (`VERIFIED`)**:
  - `python3 scripts/check_launcher_regressions.py` → 42/42 geçti (`0.225s`).
  - `python3 scripts/check_haycast_remote.py` → 63 kontrol, `v72` PWA/asset/relay eşitliği geçti.
  - `python3 scripts/test_audit_ready_catalog.py && python3 scripts/test_release_ui.py` → 5/5 geçti (`0.065s`).
  - `node --test scripts/test_haycast_relay.mjs` → 1/1 geçti (`308.7ms`).
  - `compile_applet` → `Build succeeded - the applet is compiled`.
  - `./gradlew :app:testDebugUnitTest --console=plain` → `BUILD SUCCESSFUL in 13s` (**102/102** JVM testi geçti: `total=102 fail=0 err=0 skip=0`).
- **Bu ortamda hâlâ `BLOCKED` kalan maddeler (harici erişim/donanım gerekli)**: GitHub push/PR ve 4 eski dal karşılaştırması (madde 19, `.git` ve kimlik bilgisi yok), canlı fragman oynatma ilerlemesi / emülatör testleri (madde 1, 2, 20), fiziksel çoklu ekran / Mi Box / telefon-TV / Güncelleme Merkezi APK kurulum testleri (madde 3, 13, 17, 18), referans görsellerle canlı ekran piksel karşılaştırması (madde 4–7), belgelenmiş yayın haklı TV/radyo kaynakları (madde 9), gerçek Google Drive OAuth hesabı (madde 12), Cloudflare canlı HTTPS `wrangler deploy` (madde 14), 62 eserlik canlı indirme ve TTS/ses cihaz testi (madde 15), canlı tanıtım/yayın/temizlik (madde 21–23).

### Fragman ortak kontrol ve gerçek ilerleme tamamlama • 24 Aralık 2026
- **P0-1 Dailymotion oynatma kontrolü ve çalışma zamanı doğrulama uyumu (`VERIFIED` yerel, emülatör `BLOCKED`)**:
  - `HayalTrailerSupport.kt`: Ortak `EmbeddedTrailerHandle` arayüzü (`play`, `pause`, `seekTo`, `mute`, `unMute`, `setVolume`) ve hem YouTube hem Dailymotion kimliklerini destekleyen `cleanAnyCandidateId` eklendi (`filterBlockedIds` ve `nextFallbackCandidate` artık Dailymotion engelli kimliklerini de süzer); `dailymotionEmbedUrl` `api=postMessage`, `start`, `mute` ve `autoplay` parametrelerini destekler.
  - `SilentMediaPreview.kt`: `pruneBlockedEntries` ve `recordBlockedVideoId` Dailymotion ID’lerini kalıcı olarak saklar; `YouTubePlayer.asTrailerHandle()` adaptörü eklendi; `DailymotionEmbedSurface` içindeki yapay sayaç tamamen kaldırılarak gerçek HTML5 `<video>` / Dailymotion `postMessage` konum-durum izlemesi (`state=PLAYING`/`PAUSED`, `position change=forward`/`rewind`, `playing second=...`, `Dailymotion error=...`, `released`) ve tam oynatma/duraklatma/sarma/sessiz/ses seviyesi komutları bağlandı.
  - `HayalMediaDetailDialog.kt`: `trailerPlayer` ve `surfacePlayer` ortak `EmbeddedTrailerHandle` üzerinden yönetilerek oynat, duraklat, ±10 sn sar, sessiz, ses odağı zayıflatma/bırakma, tam ekran konum aktarımı ve çıkışta durdurma YouTube ve Dailymotion arasında eşitlendi.
  - `scripts/verify_release_runtime.py`: `verify_trailer` düzenli ifadeleri hem 11 karakterli YouTube hem 6–13 karakterli Dailymotion video kimliklerini, `"YouTube'da aç"` ve `"Dailymotion'da aç"` etiketlerini kabul edecek şekilde güncellendi.
- **Son doğrulanan komutlar (`VERIFIED`)**:
  - `./gradlew :app:testDebugUnitTest :app:assembleDebug :app:assembleDebugAndroidTest --console=plain` → `BUILD SUCCESSFUL` (**102/102** JVM testi geçti: `17 XML`, `failures=0 errors=0 skipped=0`; Debug APK ve AndroidTest APK derlendi).
  - `python3 scripts/check_launcher_regressions.py` → 42/42 geçti (`0.208s`).
  - `python3 scripts/check_haycast_remote.py` → 63 kontrol, `v72` PWA/asset/relay eşitliği ve V8/gamepad geçti.
  - `python3 scripts/test_audit_ready_catalog.py && python3 scripts/test_release_ui.py` → 5/5 geçti (`0.038s`).
  - `node --test scripts/test_haycast_relay.mjs` → 1/1 geçti (`300.6ms`).
  - `bash scripts/test-release-notes.sh && python3 -m py_compile scripts/*.py` → başarılı (`ALL_SCRIPTS_OK`).
- **Emülatör / cihaz `BLOCKED`**: Bu ortamda emülatör, ADB cihazı, `.git`/GitHub erişimi, Playwright, Google Drive OAuth, Cloudflare canlı dağıtım yetkisi ve yayıncı izin belgeleri bulunmadığı için `verify_release_runtime.py` ve gerçek cihaz kontrolleri yerel olarak çalıştırılamadı.

### `postMessage` güvenlik sertleştirmesi, fragman doğrulama ve kalan işler denetimi • 24 Aralık 2026
- **Güvenlik, fragman izin filtresi ve belge temizliği (`VERIFIED` yerel)**:
  - `SilentMediaPreview.kt`: `DM_POLL_SCRIPT` içindeki `window.addEventListener('message', ...)` dinleyicisine katı `e.origin` (`https://*.dailymotion.com` veya `window.location.origin`) ve `e.source` (`null | window | window.parent`) doğrulaması eklendi; `DailymotionEmbedSurface` giden `postMessage(...)` çağrılarındaki `'*'` hedef joker değeri `dmTargetExpr()` ile değiştirildi. Ayrıca `parseDailymotionCandidates` içinde belirsiz/eksik `allow_embed` kayıtlarının (`?: true`) kabul edilmesi engellenerek açık `allow_embed == true` şartı getirildi; `REJECT_PATTERNS` (`full episode`, `clip`, `scene`, `interview`, `behind the scenes` vb.) genişletildi ve 4 karakter ve altı başlık kelimelerinde (`matchesTrailerTitleWords`) tam sözcük eşleşmesi zorunlu kılındı.
  - `haycast-pwa/sw.js`, `app/src/main/assets/haycast/sw.js` ve `cloudflare/haycast-relay/src/index.ts` (`UI_SW`): `message` olay dinleyicisine `event.origin !== self.location.origin` reddi eklendi ve `v72` birebir eşitliği korundu.
  - `.github/workflows/android.yml` (433. satır bileşen yayın notu) ve `docs/ROADMAP_MASTER.md` içindeki eski `QuickJS` / `HayalOS-QuickJS.apk` metinleri temizlendi.
  - `scripts/check_launcher_regressions.py` (`test_postmessage_origin_and_source_validation`) ve `SetupTrailerSettingsHelpersTest.kt` (`trailerFiltersRejectUncertainEmbedPermissionsShortSubstringsAndNonTrailers`) eklendi.
  - `app/src/main/assets/haybook/ehliyet.json` (100/100 soru, 0 bozuk kayıt), `catalog.json` (852), `editions.json` (62), `starter_plan.json` (62), `turkish_children.json` (40) ve `turkiye.json` (144 TV, 690 radyo, 3 kaynak) yerel JSON şema doğrulamasından geçirildi.
- **GitHub API salt-okunur denetim bulguları (`2026-12-24T04:49Z`)**:
  - `86f27dd` için `HayCast PWA Download #11` (`51511996933`) `success` ile tamamlandı; `Android Tests #158` (`51511997121`) `in_progress` ve `HayalOS #163` (`51511997018`) `pending` durumunda bekliyor. Önceki `HayalOS #158` (`830c420`) APK derlemesini geçip `Android 13 Release APK Çalışma Zamanı Testi` adımında durmuştu.
  - Eski 4 dal (`ci/signed-runtime-check`, `docs/screenshots-update`, `fix/epg-recording-selection`, `fix/remove-retired-feed`) karşılaştırıldı: gerekli kod ve regresyon korumaları (`test_retired_feed_is_absent_from_distribution`, EPG/ses odağı/fragman düzeltmeleri) ana dalda mevcut; tarihi ekran görselleri ve eski tanı iş akışları kasıtlı olarak korunmadı.
- **Son doğrulanan komutlar (`VERIFIED`)**:
  - `python3 scripts/check_launcher_regressions.py` → **43/43** geçti (`0.185s`).
  - `python3 scripts/check_haycast_remote.py` → 63 kontrol, `v72` PWA/asset/relay eşitliği ve V8/gamepad geçti.
  - `python3 scripts/test_audit_ready_catalog.py && python3 scripts/test_release_ui.py` → **5/5** geçti (`0.033s`).
  - `node --test scripts/test_haycast_relay.mjs` → **1/1** geçti (`249.4ms`).
  - `bash scripts/test-release-notes.sh && python3 -m py_compile scripts/*.py` → başarılı.
  - `./gradlew :app:testDebugUnitTest :app:assembleDebug :app:assembleDebugAndroidTest --console=plain` → `BUILD SUCCESSFUL in 15s` (**103/103** JVM testi, `17 XML`, `failures=0 errors=0 skipped=0`).
- **Harici ortam / donanım nedeniyle `BLOCKED` kalanlar**: Android 13 emülatör/ADB çalışma zamanı (`Android Tests #158`/`HayalOS #163` sonucu ve Dailymotion/YouTube gerçek video oynatma ilerlemesi), referans görsellerle canlı ekran piksel karşılaştırması ve yeni ekran görüntüleri, fiziksel Mi Box/TV/telefon çoklu ekran ve USB/disk doluluğu testleri, yayıncı hak belgeleri, Google Drive gerçek OAuth akışı, Cloudflare canlı `wrangler deploy`, HayBook canlı ağ ses/kitap indirme doğrulaması ve `.git`/kimlik bilgisi gerektiren GitHub push/release/dal temizliği.

### Kararlı sürüm hazırlığı ve son denetim • 24 Aralık 2026
- **CI ayrıştırma ve sürüm notları (`CODED` yerel betikler doğrulandı, GitHub push `BLOCKED`)**:
  - `scripts/verify_release_runtime.py`: `--suite all|core|trailers` eklendi (`core` fragman doğrulamasını atlar; `trailers` yalnızca film/dizi fragman adımını çalıştırır ve gerçek hatayı gizlemez).
  - `.github/workflows/android.yml` (`--suite core`) ve yeni `.github/workflows/trailer-runtime-check.yml` (yayın engelleyici olmayan bağımsız `workflow_run`/`workflow_dispatch` fragman doğrulaması) ayrıldı; `scripts/test_release_ui.py` (`ReleaseSuiteSeparationTest`) eklendi.
  - `scripts/generate-release-notes.sh` ve `scripts/test-release-notes.sh` kaldırılan modül eşleşmelerinden temizlenip aktif modüllere (`HayBook*`, `HayCast*`, `HayTv*`, `HayalSettings*`, `HayalSetup*`, CI iş akışları) güncellendi.
- **Güncelleme, kumanda, HayPlayer, çoklu ekran, DVR ve Google Drive iyileştirmeleri (`VERIFIED` birim/derleme, cihaz/emülatör `BLOCKED`)**:
  - `UpdateCenter.kt` ve `HayalUpdateManager.kt`: `ON_RESUME` sırasında `canInstallPackages` durumu ve kurulum mesajları tazelenir; `compareVersions(pendingTag, BuildConfig.VERSION_NAME) <= 0` olan bayat bekleyen APK kayıtları ile `PackageInstaller.STATUS_SUCCESS` sonrası geçici yollar temizlenir.
  - `MainActivity.kt`: `onPreviewKeyEvent` geri dönüşünde `apps` kapatılırken `lastMenuTapAt = 0L` yapılarak tek Menu basışının hemen ardından yanlış çift basışla arka plan uygulamalarının açılması önlendi.
  - `HayTvPlayer.kt`: `< 430.dp` dar ekranlarda `narrowCompactControls` ile kontrol satırı iki satıra sarılarak kırpılma önlendi; `HayTvMultiViewDialog` ikinci ekran oynatıcısı `DefaultRenderersFactory(..., enableDecoderFallback = true)`, 8s/10s HTTP zaman aşımı/çapraz yönlendirme ve kompakt `DefaultLoadControl` ile Mi Box/düşük RAM uyumlu hale getirildi; `detectIptvStreamMimeType` tetikleyicisi alan adındaki nokta yerine URL dosya yolunun son segmentini (`URI.path`) denetleyecek şekilde düzeltildi.
  - `HayTvLocalTimeshift.kt` (`HayTvRecordings.prepareRecordingFolder`) ve `HayTvDriveRecording.kt` (`shouldRefreshAuth`): Yarım kalmış `title.txt` içermeyen DVR klasörleri yeniden başlatma/yeniden deneme öncesinde güvenle temizlenir; uzun Drive resumable yüklemelerinde ilk `HTTP 401` yanıtında WorkManager deneme hakkı yakılmadan yerinde erişim belirteci yenilenir.
- **GitHub salt-okunur durumu (`2026-12-24`)**: `b3c7f174` için `HayalOS Android Tests #160` `success`, `HayalOS #164` (`51541200691`) çalışır durumdaydı; 4 eski dalın (`fix/epg-recording-selection`, `fix/remove-retired-feed`, `ci/signed-runtime-check`, `docs/screenshots-update`) gerekli düzeltmelerinin ana dalda bulunduğu doğrulandı (`Viewing full screen`, `test_retired_feed_is_absent_from_distribution`, EPG/ses odağı).
- **Son yerel doğrulamalar (`VERIFIED`)**:
  - `python3 scripts/check_launcher_regressions.py` → **43/43** (`0.209s`) · `check_haycast_remote.py` → 63 kontrol/v72 · `test_audit_ready_catalog.py` + `test_release_ui.py` → **5/5** · `test-release-notes.sh` → geçti · `node --test scripts/test_haycast_relay.mjs` → **1/1** · `audit_ready_catalog.py` → 144 TV / 690 radyo, **0** belgelenmiş yayıncı izni.
  - `./gradlew :app:testDebugUnitTest :app:assembleDebug :app:assembleDebugAndroidTest --console=plain` → **104/104** JVM testi geçti (`17 XML`, `fail=0`, Debug ve AndroidTest APK derlendi) ve `compile_applet` → `Build succeeded`.
  - `:app:lintAnalyzeDebug` 6 dakikalık komut zaman aşımını aştığı için tamamlanamadı; `:updater:testDebugUnitTest` `NO-SOURCE`.
- **`BLOCKED` kalan harici gereksinimler**: İmzalama anahtarı/keystore ve GitHub push/release/dal silme (`.git` ve kimlik bilgisi yok), Android 13 emülatör çalışma zamanı ve güncel ekran görüntüleri (`verify_release_runtime.py` / `capture-app-screenshots.py`), fiziksel Mi Box/Mi Stick/Google TV/Fire TV/telefon testi, gerçek Drive `HAYALOS_GOOGLE_DRIVE_OAUTH_CLIENT_ID`, Cloudflare `wrangler deploy` belirteci ve belgelenmiş yayıncı yayın izinleri.

### Nihai kod denetimi, güvenlik/uyumluluk düzeltmeleri ve Lint doğrulaması • 24 Aralık 2026
- **Uygulanan gerçek kaynak düzeltmeleri (`VERIFIED` yerel birim/derleme)**:
  - **HayCast dosya aktarımı sahiplik güvenliği** (`HayTvPhoneRemote.kt`): `/transfer/chunk`, `/transfer/complete`, `/transfer/cancel` uç noktalarına ve `/transfer/start` devam eşleştirmesine `isTransferOwnedBy` oturum sahiplik kontrolü eklendi; yabancı veya boş oturumların başka cihazın aktarımını bozması/iptal etmesi engellendi.
  - **HayPlayer canlı ayar eşitlemesi** (`HayTvPlayer.kt`): `syncPref` ile `haytv_player` tercihleri (sarma, en-boy, altyazı, bilgi paneli konumu/ölçeği, kontrol gizleme, kumanda profili/eşikleri, gamepad, kalite) aktif oturuma anında yansıtılır; sabit `"Bilgi paneli konumu: Sol üst"` metni etkileşimli `Sol / Sağ / Alt` seçiciye dönüştürüldü.
  - **HayBook sınav güvenilirliği ve sesli komut** (`HayBookExamPage.kt`, `HayBookVoice.kt`): `MutableCollectionMutableState` uyarısı giderilerek sınav oturum listeleri `rememberSaveable(stateSaver = listSaver(...))` ile değişmez `List` olarak saklandı; `"önceki soru"` sesli komutu (`hayExamPrev`) eklendi ve `step(-1)` ile bağlandı.
  - **Kayıt ve Drive kurtarma doğruluğu** (`HayTvScheduledRecording.kt`, `HayTvDriveRecording.kt`): `HayTvDriveRecording.enqueue` başarısız olduğunda `Result.success()` yerine doğru mesajla `Result.failure()` döndürülür; resumable yükleme oturumu başlangıcında (`POST`) `HTTP 401` alınırsa `shouldRefreshAuth` ile erişim belirteci bir kez yenilenir.
  - **Android uyumluluk / Lint düzeltmeleri** (`AndroidManifest.xml`, `Pages.kt`, `HayalShizukuAccess.kt`, `HayalShizukuUserService.kt`): Ethernet-only TV kutuları için `android.hardware.wifi required="false"` eklendi; API 29/28 `ACTION_PRIVACY_SETTINGS`/`ACTION_DATA_USAGE_SETTINGS` çağrıları `Build.VERSION.SDK_INT` ile API 26 uyumlu fallback'lere bağlandı; `Process.ROOT_UID` yerine `ROOT_UID = 0` kullanıldı.
- **Eklenen regresyon testleri**: `HayBookLibraryTest` (`examVoiceNavigationCommands`), `HayCastFileTransferStoreTest` (`transferOwnershipRejectsForeignOrBlankSessions`), `Hayal650SettingsAuditTest` (`infoPanelPositionCyclesPersistsAndCanBeUndone`).
- **Doğrulanan sonuçlar (`VERIFIED`)**:
  - `python3 scripts/check_launcher_regressions.py` → **43/43** geçti (`0.162s`).
  - `python3 scripts/check_haycast_remote.py` → 63 statik kontrol, `v72` PWA/asset/relay eşitliği ve V8/gamepad geçti.
  - `python3 scripts/test_audit_ready_catalog.py && python3 scripts/test_release_ui.py` → **5/5** geçti (`0.041s`).
  - `node --test scripts/test_haycast_relay.mjs` → **1/1** geçti (`369ms`).
  - `bash scripts/test-release-notes.sh && python3 -m py_compile scripts/*.py` → geçti.
  - `./gradlew :app:testDebugUnitTest :app:assembleDebug :app:assembleDebugAndroidTest --console=plain` → **107/107** JVM testi geçti (`17 XML`, `fail=0 err=0 skip=0`, Debug ve AndroidTest APK derlendi).
  - `compile_applet` → `Build succeeded - the applet is compiled`.
  - **Lint (düzeltme öncesi temel koşu, 6 modül)**: `:app:lintDebug` (5 dk 6 sn, **0 hata**, 560 uyarı, 33 ipucu), `:updater`, `:ocrcomponent`, `:pdfcomponent`, `:speechcomponent`, `:translationcomponent` (**0 hata**). Not: `speechcomponent` içindeki üçüncü taraf `vosk-android:0.3.47` ve `jna:5.13.0` `.so` dosyalarında `Aligned16KB` uyarısı kayıtlıdır.
- **Veri denetimi özeti**: 463 ayar katalog satırı (179 + 269 + 15); HayBook `catalog.json` 852 kayıt (55 yinelenen `(title, author)` Gutenberg baskı grubu var, yer imi güvenliği için kör silme yapılmadı), `editions.json` 62 eser, `turkish_children.json` 40 metin, `ehliyet.json` 100 soru; IPTV `turkiye.json` 144 TV / 690 radyo (**0 belgelenmiş yayın izni**).
- **Fiziksel cihaz ve harici erişim planı**: [docs/FINAL_DEVICE_TESTS.md](docs/FINAL_DEVICE_TESTS.md) (`DEVICE_TEST_PENDING` / `EXTERNAL_ACCESS_PENDING`).

### Kalan hatalar düzeltme turu (16 KB, Pixel Launcher ANR, Lint, HayBook tekilleştirme) • 24 Aralık 2026
- **Pixel Launcher ANR koruması (Madde 1, `CODED` + Python testi geçti, canlı emülatör `DEVICE_TEST_PENDING`)**:
  - `scripts/release_ui.py`: yalnızca `package="android"` ve `"pixel launcher"` / `"isn't responding"` (veya Türkçe karşılığı) eşleşen sistem ANR diyaloğunda en fazla 3 kez `"Wait"/"Bekle"` tıklayan `is_pixel_launcher_anr(root)` eklendi; HayalOS ANR ve izin pencerelerine dokunulmaz.
  - `scripts/verify_release_runtime.py`: `wait_for_boot()` içine `init.svc.bootanim`, `pm path android`, animasyon ölçeklerini `0` yapma ve 3 sn yerleşme beklemesi eklendi.
  - `.github/workflows/android.yml` ve `.github/workflows/android-tests.yml`: emülatör adımlarına `disable-animations: true` eklendi (`trailer-runtime-check.yml` korundu).
  - `scripts/test_release_ui.py`: `TemporaryDirectory` kapandıktan sonra çıktı dosyalarını okuma hatası giderildi ve `if __name__ == "__main__": unittest.main()` eklendi (**5/5** geçti).
- **Vosk ve JNA Android 15+ 16 KB hizalaması (Madde 2, `VERIFIED` ikili/Lint, cihaz `DEVICE_TEST_PENDING`)**:
  - `speechcomponent/build.gradle.kts`: `vosk-android:0.3.47 → 0.3.75`, `jna:5.13.0 → 5.18.1`, `useLegacyPackaging = false`.
  - `speechcomponent/src/main/AndroidManifest.xml`: çakışan `android:extractNativeLibs="true"` kaldırıldı.
  - `:speechcomponent:lintDebug` çıktısında **`Aligned16KB` uyarısı tamamen kalktı** (kalan 4 uyarı: `OldTargetApi`, `GradleDependency`, `DataExtractionRules`, `MissingApplicationIcon`); 64-bit `arm64-v8a` ve `x86_64` `.so` kütüphaneleri sıkıştırılmamış ve `0x4000` (16 KB) hizalı derlendi.
- **Gerçek `:app` Lint uyarı düzeltmeleri (Madde 3, `VERIFIED` derleme/test)**:
  - `HayalDiagnostics.kt` (`SwitchIntDef` → `ApplicationExitInfo.REASON_*`), `SystemAccessHelper.kt` (`InlinedApi` → açık `Build.VERSION_CODES`), `ThemeElementAppearance.kt` (lambda `.offset { IntOffset(...) }`), `Pages.kt` (`selectedMembers` değişmez `listSaver` ve `SettingsUiPrefs.reset().apply()`), `TvHome.kt` (`WeatherAppearancePrefs.reset().apply()`), `StudioHome.kt` (`ClockAppearancePrefs.reset().apply()`). Atomik geri yükleme bütünlüğü için `Backup.kt` `.commit()` çağrıları kasıtlı olarak korundu.
- **HayBook tekilleştirme (Madde 5, `VERIFIED` JSON/birim testi/derleme)**:
  - `app/src/main/assets/haybook/catalog.json` içindeki **55 mükerrer `(title, author)` grubundan 122 yinelenen kayıt** hiçbir sabitlenen `editions.json`, `starter_plan.json`, heritage veya önerilen ID silinmeden temizlendi (**852 → 730**, kalan mükerrer grup: **0**).
- **Denetim sonuçları (Madde 4, 6, 8, 9)**:
  - Ayarlar: `HayalSettingsCatalog.kt` içindeki tüm 15 doğrudan tercih anahtarı ve 5 Prefs nesnesi aktif kullanımda.
  - Google Drive OAuth: `HAYALOS_GOOGLE_DRIVE_OAUTH_CLIENT_ID` `BuildConfig` üzerinden güvenli şekilde okunuyor; eksik olduğunda kullanıcıya açıklayıcı uyarı gösteriliyor (sabitlenmiş sır yok).
  - IPTV/Radyo (`turkiye.json`): `144` TV / `690` radyo, **0 belgelenmiş yayın izni** (izin uydurulmadı).
- **Doğrulanan komutlar (`VERIFIED`)**:
  - `./gradlew :app:testDebugUnitTest :app:assembleDebug :app:assembleDebugAndroidTest :speechcomponent:lintDebug --console=plain` → `BUILD SUCCESSFUL in 1m 8s` (**107/107** JVM testi, `17 XML`, `fail=0 err=0 skip=0`).
  - `compile_applet` → `Build succeeded - the applet is compiled`.
  - `python3 scripts/check_launcher_regressions.py` → **43/43** geçti (`0.238s`).
  - `python3 scripts/check_haycast_remote.py` → **63** kontrol, `v72` eşitliği geçti.
  - `python3 scripts/test_audit_ready_catalog.py` → **5/5** geçti (`0.041s`).
  - `python3 scripts/test_release_ui.py -v` → **5/5** geçti (`0.013s`).
  - `node --test scripts/test_haycast_relay.mjs` → **1/1** geçti (`248.5ms`).
  - `bash scripts/test-release-notes.sh && python3 -m py_compile scripts/*.py` → geçti.
- **Harici erişim / fiziksel cihaz bekleyen maddeler (`EXTERNAL_ACCESS_PENDING` / `DEVICE_TEST_PENDING`)**: Canlı Android 13 emülatör koşusu ve güncel ekran görüntüleri (Madde 1/11), resmi MEB sınav medyası (Madde 7), belgelenmiş TV/radyo yayın hakları (Madde 8), canlı Cloudflare `wrangler deploy` (Madde 10), `.git`/GitHub erişimiyle 4 eski dal denetimi ve imzalı release APK yayını (Madde 12/13).

### Ek uyumluluk, Lint ve HayBook kayıt eşleştirme turu • 24 Aralık 2026
- **HayBook yinelenen baskı eşleştirme güvenliği (`VERIFIED` birim/derleme)**: Favori, yer imi, not ve okuma geçmişi `UUID` (`record.id`) ile tutulduğundan `catalog.json` tekilleştirmesi mevcut kullanıcı verisini silmez. `.git` ve eski 852 satırlı dosya bu ortamda olmadığından sabit ID→ID tablosu uydurulmadı; bunun yerine `HayBookLibrary.findInstalledMatch` eklendi ve `HayBookCatalogShelf` ile bağlandı. Artık aynı dilde normalize `(başlık, yazar)` eşleşen önceden indirilmiş alternatif Gutenberg baskısı yeniden indirilmek yerine doğrudan açılır (`findInstalledMatchPreservesAlternateGutenbergEditions` testi eklendi).
- **Kalan gerçek Lint uyarıları (`:app`, fragman dışı, `VERIFIED` derleme/test)**:
  - `DataExtractionRules`: `app/src/main/res/xml/backup_rules.xml` eklendi ve `AndroidManifest.xml` içine `android:fullBackupContent="@xml/backup_rules"` bağlandı (API 26–30 uyumu).
  - `UnusedAttribute`: `android:canTakeScreenshot="true"` `app/src/main/res/xml-v30/remote_accessibility.xml` dosyasına taşındı ve temel `res/xml/remote_accessibility.xml` dosyasından çıkarıldı.
  - `PictureInPictureIssue`: `HayTvPlayer.enterMiniPlayer()` içinde API 31+ `setAutoEnterEnabled(false)` ve `setSeamlessResizeEnabled(true)` ayarlandı.
  - Kasıtlı korunanlar: `Iptv.kt:4052` (fragman sistemi kapsam dışı), `Backup.kt` atomik `.commit()` çağrıları ve saf JVM test edilebilirliği için `UsableSpace` kontrolleri.
- **Doğrulanan katalog/yapılandırma özetleri**: `turkiye.json` **0** mükerrer URL/isim ve **0** belgelenmiş yayın izni (144 TV / 4 HTTP, 690 radyo / 136 HTTP); `turkish_children.json` 40/40 geçerli URL (5 çevrimdışı tam metin, 35 çevrimiçi); `ehliyet.json` 100/100 geçerli soru (**0** görsel/video); `HAYALOS_GOOGLE_DRIVE_OAUTH_CLIENT_ID` Gradle/CI/BuildConfig bağlantıları eksiksiz.
- **Doğrulanan komutlar (`VERIFIED`)**:
  - `./gradlew :app:testDebugUnitTest :app:assembleDebug :app:assembleDebugAndroidTest --console=plain` → `BUILD SUCCESSFUL in 42s` (**108/108** JVM testi, `17 XML`, `fail=0 err=0 skip=0`).
  - `compile_applet` → `Build succeeded - the applet is compiled`.
  - `check_launcher_regressions.py` (**43/43**), `check_haycast_remote.py` (**63** kontrol, v72), `test_audit_ready_catalog.py` (**5/5**), `test_release_ui.py` (**5/5**), `node --test scripts/test_haycast_relay.mjs` (**1/1**), `test-release-notes.sh`, `py_compile scripts/*.py` → geçti.
- **Harici yetki / cihaz bekleyenler (`EXTERNAL_ACCESS_PENDING` / `DEVICE_TEST_PENDING`)**: `#167`/`#163` GitHub Actions ve imzalı APK yayını, `.git` üzerinden 4 eski dal karşılaştırma/temizliği, canlı Cloudflare `wrangler deploy`, gerçek `HAYALOS_GOOGLE_DRIVE_OAUTH_CLIENT_ID` istemci kimliği, belgelenmiş TV/radyo yayın hakları, izinli/resmî ehliyet görsel-videoları, 35 çevrimiçi çocuk öyküsü için telif/çevrimdışı derleme ve gerçek ekran görüntüleri / tanıtım güncellemesi.

### Android Tests `#163` JNA yerel kütüphane hatası düzeltmesi • 24 Aralık 2026
- **Kök neden (doğrulandı)**: `speechcomponent` `useLegacyPackaging = false` nedeniyle birleştirilmiş manifestte `android:extractNativeLibs="false"` taşır. `libjnidispatch.so` ve `libvosk.so` dört ABI'de de (`arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64`) sıkıştırılmamış (`compress=0`) ve `data_off % 16384 == 0` hizalı olarak APK içinde saklanır; `info.nativeLibraryDir` boş kalır. `HayalComponents.kt` `DexClassLoader`'a yalnızca `info.nativeLibraryDir` geçirdiğinden `com.sun.jna.Native.loadNativeDispatchLibrary()` içindeki `System.loadLibrary("jnidispatch")` başarısız oluyor ve `UnsatisfiedLinkError: Native library (com/sun/jna/android-x86/libjnidispatch.so) not found` fırlatıyordu.
- **Uygulanan çözüm (`VERIFIED` yerel + ikili kanıt)**:
  - `HayalComponents.kt`: `buildNativeLibrarySearchPath` eklendi; `info.nativeLibraryDir` ile birlikte `Process.is64Bit()` ve `Build.SUPPORTED_ABIS` değerlerine uyan, APK/split APK ZIP içinde gerçekten mevcut olan `"<apk>!/lib/<abi>"` dizinlerini `DexClassLoader` arama yoluna ekler. 16 KB hizalama ve `HayalOptionalComponentsTest` değiştirilmeden korundu.
  - `HayalComponentsNativePathTest.kt`: `x86`, `x86_64`, `armeabi-v7a`, `arm64-v8a`, boş `nativeLibraryDir`, eski çıkarılmış `nativeLibraryDir` ve split APK senaryoları için 2 birim testi eklendi (`Files.createTempDirectory` ile uyarısız).
- **Doğrulanan sonuçlar**:
  - `./gradlew :app:testDebugUnitTest :app:assembleDebug :app:assembleDebugAndroidTest :speechcomponent:assembleDebug :speechcomponent:lintDebug --console=plain` → başarılı (**110/110** JVM testi, `18 XML`, `fail=0 err=0 skip=0`; `:speechcomponent:lintDebug` **0 `Aligned16KB` uyarısı**).
  - İkili APK doğrulaması (`speechcomponent-debug.apk`): 4 ABI'nin tamamında `libjnidispatch.so` ve `libvosk.so` `compress=0`, `data_off % 16384 == 0`; 64-bit `arm64-v8a`/`x86_64` `PT_LOAD 0x4000`.
  - `compile_applet` → başarılı. `check_launcher_regressions.py` (**43/43**), `check_haycast_remote.py` (**63** kontrol, v72), `test_audit_ready_catalog.py` (**5/5**), `test_release_ui.py` (**5/5**), `node --test scripts/test_haycast_relay.mjs` (**1/1**), `test-release-notes.sh`, `py_compile scripts/*.py` → başarılı.
- **Harici ortam bekleyenler**: `#168`/`#164`/`#163` GitHub Actions koşusu, imzalı APK yayını, `.git` üzerinden 4 eski dalın karşılaştırma/temizliği, canlı Cloudflare `wrangler deploy`, gerçek `HAYALOS_GOOGLE_DRIVE_OAUTH_CLIENT_ID`, belgelenmiş TV/radyo yayın hakları, izinli ehliyet sınav medyası ve gerçek ekran görüntüleri / tanıtım güncellemesi.

## Bağlantılı hesap üzerinden tamamlanan işler • 24 Aralık 2026

- **HayCast canlı dağıtım (DEPLOYED)**: Cloudflare Worker `haycast-relay` v72, `9fb5e1d` kaynak ağacından oluşturulan version `3c2f912a-0f07-41e5-9dbb-30bf4ded429c` ile %100 trafiğe açıldı. Deployment `8b65c0b2-182e-4190-ba50-c0ea78e700e1`; mevcut Durable Object bağlaması korundu. Önceki version `1cf50d4e-4e87-46e3-b79e-a66ac990f2d9` geri dönüş için mevcut. Cloudflare API canlı deployment kaydını doğruladı; bağımsız HTTP sağlık ve gerçek cihaz uçtan uca testi bekliyor.
- **Tema renkleri (CODED)**: `2838076` ile sanat ve imza temalarında açıkça seçilen raf başlık/ikon, kategori ve kart yazı renkleri uygulanır; varsayılan renk ve odak görünümleri korunur. 463 katalog satırının mevcut JVM mutasyon/kalıcılık/geri alma testi korunuyor; tüm görsel tüketiciler henüz tek tek doğrulanmış değildir.
- **HayBook (VERIFIED katalog)**: Global ASP açık kaynak Türkçe koleksiyonu (https://github.com/global-asp/global-asp/tree/master/tr) incelendi. 24 CC-BY metni yazar, çevirmen, lisans ve kaynak bağlantılarıyla eklendi; 40 kayıttan 29'u çevrimdışı, 11 CC-BY-NC eser çevrimiçi kaynak olarak kaldı. 40 kimliğin tekilliği, künye ve lisans sınırı doğrulandı. Yeni regresyon testi `50778a3` ile eklendi; Android CI sonucu henüz bekleniyor. Mevcut 730 kitaplık katalog ve kullanıcı kimlikleri değiştirilmedi.
- **Dallar**: `fix/epg-recording-selection`, `ci/signed-runtime-check`, `docs/screenshots-update`, `fix/remove-retired-feed` yeniden karşılaştırıldı. Eski değişiklikler güncel kaynakların üzerine yazılmadı; dal silme işlemi mevcut GitHub bağlantısı tarafından desteklenmediği ve yeni imzalı paket henüz doğrulanmadığı için hiçbir dal silinmedi.
- **Kalan harici işler**: gerçek Android OAuth istemci kimliği, belgelenmiş TV/radyo yeniden sunum izinleri, MEB sınav medyasının paket içinde dağıtım izni, kapsamlı katalog/ayar denetiminin kalan bölümleri, güncel gerçek ekran çekimleri ve yeni APK CI sonucu. Fiziksel testler FINAL_DEVICE_TESTS.md içinde ayrı tutulur.

- **Yayın düzeltmesi (CODED)**: Android APK ve Android test iş akışlarının kaynak filtreleri eşitlendi; yalnız belge değişiklikleri aynı commit için zorunlu Android testini iptal etmez. Vosk/JNA güncel yerel kütüphaneleri taşıyan ses bileşeni `versionCode=2`, `HayalOS-Ses-Tanima-v2.apk` olarak ayrı yayımlanır. Eski v1 dosyası korunur, yeni ana uygulama v2 paketini ister. İmza ve aynı commit test kapıları korunur. Yeni kaynak regresyonları eklendi; CI ve gerçek bileşen yükleme sonucu bekliyor.

- **Ayarlar — raf anahtarları ve önizleme (CODED):** Ayarlar Merkezi `movies/channels`, ana ekran `movie/live` kullanıyordu; ortak kanonik kayıt ve eksik alanların kayıpsız taşınmasıyla 60 raf ayarının gerçek tüketici bağlantısı düzeltildi. Çakışan eski değerlerde mevcut ana ekran ayarı korunur; eski kayıtlar silinmez. Kategori/kart canlı önizlemesi artık yazı rengi, font, yazı boyutu, nokta, zemin, kontur ve gölge değişikliklerini gösterir. JVM regresyonu eklendi. Önceki `a692c75` Android Tests #173 başarılı; APK #175 kontrolü sürüyor. Yeni commit için CI doğrulaması beklenir.

- **Ayarlar — gerçek raf tüketicileri (CODED):** İzlemeye Devam Et ve widget rafında gerçek tüketicisi olmayan 60 genel raf satırı kaldırıldı; İzlemeye Devam Et'in gerçek `ContinueShelfPrefs` deposundaki 16 ayar doğrudan Ayarlar Merkezi'ne bağlandı. Yeni denetim kapsamı 419 katalog satırı (179 üst menü + 225 raf + 15 HayPlayer); widget'ın mevcut özel düzenleme araçları ve kullanıcı verileri korunur. İzlemeye Devam Et sıfırlaması ve küçük ekran kaydırması düzeltildi. Yeni JVM testi eklendi. Önceki #174 Android testleri başarılı; bu commit için CI henüz bekleniyor.

- **HayBook sınav medyası (CODED):** 4 özgün levha çizimi/sorusu eklendi (6 → 10 yerleşik görsel/canlandırmalı alıştırma); resmî MEB sorusu olarak etiketlenmez. Geçersiz sahne kodları filtrelenir, hız birimi km/sa olarak düzeltilir. Canlandırma duraklat/devam/başa dön, video hazırlık ve tekrar yükleme, yaşam döngüsü ve ses odağı kontrolü iyileştirildi. MEB güncel resmî örnek duyurusu bağlantısı güncellendi. Arama ve HayApps üst menü anahtarları ortaklaştırıldı. JVM regresyonu eklendi; yeni commit CI doğrulaması bekliyor. Fiziksel testler kapsam dışında.

- **Katalog erişimi ve güvenlik (CODED):** HayBook filtreli raflarında ilk 60 kayıt sınırı yerine 24'lü sayfalama ve kaynak kimliğine göre tekilleştirme eklendi; aynı başlıklı farklı yazarlar artık gizlenmez. Vikikaynak'ta metni ve EPUB dışa aktarımı görülen üç yeni Ömer Seyfettin hikâyesi (Binecek Şey, Pireler, Elma) Türkçe klasik rafına eklendi; dosyalar kullanıcı seçimiyle kaynaktan indirilir, gerçek cihaz EPUB indirmesi henüz doğrulanmadı. Kaynak: https://tr.wikisource.org/wiki/Kişi:Ömer_Seyfettin . Hazır yayın URL denetiminde geçersiz portlar, yüzde kodlu ve boşluklu gizli oturum anahtarları reddedilir; kodlanmış normal değerler yanlışlıkla engellenmez. Python/JVM regresyonları eklendi. Ekran galerisi iş akışında kaynak commit ve yeni sürüm kontrolü iyileştirildi; eski APK'nın galerisini güncel diye yayımlamaz. Yeni gerçek görüntüler henüz çekilmedi. Yayıncı izinleri veya OAuth istemcisi uydurulmadı.
