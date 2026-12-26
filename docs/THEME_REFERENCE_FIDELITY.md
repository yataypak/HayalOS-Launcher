# Tema ve Player referans uyumu • 26 Aralık 2026

PR #37 test arşivindeki bazı ana ekran görüntüleri geçiş anından alınmış veya boş. Bu yüzden yalnızca dosya adını/CI başarısını birebir tasarım kanıtı saymıyoruz. Gallery capture gerçek çizim, semantik kimlik, platform sunumu bekleme ve renk çeşitliliği kontrolü ile sıkılaştırıldı.

| Tasarım | Canlı düzen |
|---|---|
| HayalOS, Doğa, İslami, Uzay | Korunan ana ekran düzenleri, bağımsız görünüm/widget tercihleri |
| Aurora Glass, Obsidian Cinema, Solar Luxe | Üst durum alanı, navigasyon, büyük vitrin/sağ modül kartları, devam et ve poster şeridi, uygulama rafı; farklı renk/işlev stili |
| Nova Command | Sol menü, vitrin, seçki, izlemeye devam ve varsayılan sağ dock |
| Mosaic Pro | Bento vitrin, TV/kitap modül kartları, devam et ve gerçek saat/hava kartı |
| Ivory Lounge | Sol devam/modüller, sağ vitrin ve uygulama dock |
| Hayal Aurora TV | Kuzey ışıkları, üst radyo keşif/oynatma, vitrin + poster, yatay raf ve navigasyon |
| Hayal Gold Vista | Özgün foto-gerçekçi altın vadi, yatay raflar ve sağ radyo paneli |
| Aurora Experience | Web tasarımındaki geniş manzara, ikonlu modül şeridi, medya ve uygulama rafları |
| Signature Studio | Web tasarımındaki sol gezinme, geniş altın vitrin, devam ve alt dock |

Yeni arka planlarda ses, video veya sahte arayüz yoktur. İçerik, kullanıcı kaynaklarından ve kurulu uygulamalardan gelir. Dış kaynak videoları/medya afişleri otomatik olarak varmış gibi gösterilmez. Kullanıcının kaydettiği tema/öğe tercihleri korunur ve önceki ortak yerleşim ayarları bir defa kopyalanır.

HayPlayer 7 seçilebilir ortak görünüm ve 3 temaya özel görünüm; düşük dp yatay ekranda adaptif raylar, tasarım seçilince başlangıçta kontrol gösterimi, özgün tam ekran istasyon sahnesi, Mini radyo düğmesi ve tema başına konum tercihleri. Fiziksel TV testi ve yeni APK galeri çekimi CI sonrası gerekir. PWA v79 kaynak olarak yerel, gömülü ve röle kopyalarında eşit; canlı Worker dağıtımı bu değişiklikte yapılmaz.

**Doğrulama:** Kaynak/yerel testler ayrı, imzalı APK ve ekran çekimleri ayrı. Önceki PR #37 emülatör ekranları sadece tarihsel test örnekleridir. Web konseptleri gerçek APK çekimi değildir.

### 26 December: visual comparison against the prior APK
The earlier emulator frames were compared side-by-side with the approved concept images, not treated as matches. Aurora Glass, Obsidian and Solar had a common navigation/header and wrong hero/shortcut positions. Nova lacked the right app dock; Mosaic had undersized app tiles and no dedicated status tile. Ivory/Aurora/Gold screenshots also included stale previous-theme frames. HayBook showed empty history shelves before useful books; the Ivory reference instead has a left reading/menu panel and right poster rows. Atlas playback reference has a left channel search/category rail and a lower-right EPG, not a common top category bar.

The reference branch now includes separate home topology, theme-scoped component preferences, distinct Player rail positioning, an actual radio station stage and mini controls. This follow-up moves Atlas TV search and categories into the left rail and its program info to the lower-right; poster-led HayBook designs surface real recommendations first, with a compact reading card and left menu in sidebar layouts. HayCast includes a real QR/action area on the left, right or as a mosaic, with the same pairing state. No invented book/media history is used.

Automated signed-release gallery coverage requires every registered theme's Home, HayPlayer, HayBook and HayCast screens. The Android gallery also captures seven reference module combinations. A captured frame must belong to the selected theme and must not be blank. The generated references and previous APK screenshots are **not** current runtime proof. The new Android build and actual screenshot inspection are still required before claiming visual fidelity.

### Numbered reference implementation pass
The 52-reference manifest and the screen-by-screen Turkish plan are stored in `docs/promotion/reference-manifest.json` and `docs/superpowers/plans/2026-12-26-hayalos-reference-fidelity.md`. The final 14 theme IDs remain unchanged. Signature TV now has separately measured video/grid/EPG columns; content TV has separate category and channel rails; content film has category and continue panels; series has the right season/episode list. Website TV themes now use their own single header/side navigation, scenic banner and landscape shelf geometry instead of the old common poster. The Settings entry opens the category grid. Frost PWA v79 uses the actual touchpad in the center of the main remote, with a functional D-pad switch and a single DOM touchpad, respecting remote permission.

Local checks: 65 Python assertions/tests, 12 isolated Kotlin JVM tests, 10 Kotlin file syntax checks, Node relay/cache and 7 sync tests. Interactive Chromium could not run on this cloud environment (browser binary unavailable); GitHub browser job remains required. The prior Android artifact run reported a blank midnight screen; the gallery now attempts real Compose-window capture, records failure diagnostics, and retains the same blank detection. The new Player instrumentation captures actual controls using clearly labeled isolated local image/silent audio fixtures, not live channels. Visual and Android results remain unverified until the new runs finish.

### Third reference pass: actual screenshots, not only palettes
PR #38 commit 3a110e9: PR validation, signed APK build and Android 13 release runtime succeeded. Android instrumentation was 87/88; the remaining failure was the previous 225-row settings assertion after adding the independent radio-bar visibility row (226 rows). The gallery captured all 14 home and settings variants, seven pairs of HayBook/HayCast screens and all seven Player fixtures, including radio. The gallery uses actual installed-app icons and clearly labeled local media fixtures. The next changes restore TV module cards independently of optional legacy shelves, fix Ivory's empty-history sidebar and portrait book cover proportions, add the real seven-action HayCast dashboard and storage/device status, and make Atlas/Signature headers, TV transport, Prism carousel and selected style colors distinct. PWA v80 moves the existing live controls into three reference topologies and restores original controls on style switching. Local Chromium passed all nine layout switches, viewport geometry and HTTP commands with a test TV; the full local browser run reached the WebRTC video test and did not pass that test on the available headless Chromium binary. GitHub's full browser test and a new signed release runtime check remain required. Concept/fixture images are not production release screenshots.
