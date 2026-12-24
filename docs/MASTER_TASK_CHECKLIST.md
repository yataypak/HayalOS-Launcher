# HayalOS Launcher görev kaydı

**[Ana dal durumu ve kalan 19 iş](KALAN_ISLER.md)** · #10 ve #11 ana dala aktarıldı. #152 imzalı pakette gömülü fragman testi geçmedi.

## Kalıcı karar · HayFeed kalıcı olarak kapsam dışında

Son kullanıcı kararı, önceki dosyadaki HayFeed geliştirme talimatlarının tamamını iptal eder. Başka ad altında veya opsiyonel bileşen olarak geri eklenmeyecek. Bu karar tasarımlar, ekran görüntüleri ve tanıtım içerikleri için de geçerlidir.

- [x] Okuyucu, kaynak yönetimi, sosyal akış, servis, önbellek, ekran, kısayol ve PWA komutu dağıtım kapsamından çıkarıldı.
- [x] Ana daldaki eski rota adı kaldırıldı. Tanınmayan sayfalarda ortak ana ekran davranışı kullanılıyor.
- [x] Uygulama kaynaklarını, bileşenleri, PWA ve aktarıcı kodunu denetleyen regresyon testi eklendi.
- [ ] İmzalı paket ve eski yedekle fiziksel cihaz kontrolü bekliyor.

Kullanıcı dosyaları veya eski tercihler silinmez. HayBook, HayCast ve HayPlayer ile uygulamaların medya önerilerinde kullanılan ortak veri işleme ve ağ işlevleri korunur.

Kaynak denetimleri için `python3 scripts/check_launcher_regressions.py` ve `python3 scripts/check_haycast_remote.py` çalıştırılır. Diğer işlerin geçmişi [ana takip dosyasında](MASTER_GELISTIRME_TAKIBI.md) tutulur.

## Güncel yerel tamamlama notu • 24 Aralık 2026

- [x] HayPlayer (sekme 21) Ayarlar Merkezi üst grubu, canlı stil eşitlemesi, `HayPlayerStylePicker.kt` önizleme kartları ve Türkçe aksan katlamalı arama düzeltildi.
- [x] Fragman oEmbed `<iframe` JSON doğrulaması, 24 saat TTL/120 kayıtlık engelli önbelleği, `.ifEmpty { ranked }` ve hero yeniden deneme düzeltmeleri tamamlandı.
- [x] `Nuvio JS` ve `QuickJS` uygulama, manifest, Gradle, `Pages.kt`, `README.md`, `docs/promotion/*`, `docs/ROADMAP_MASTER.md`, PWA, Cloudflare Relay, CI ve testlerden temizlendi (`09.0455` iptal); `quickjscomponent/` ve `IQuickJs.aidl` silindi, `NuvioQuickJsAndPdfUnitTest.kt` → `PdfComponentAndCastUnitTest.kt` olarak yeniden adlandırıldı, `public/assets/aistudio/Paste_December_24__2026_-_1_33AM_665e7fa7` silindi.
- [x] PWA ve Cloudflare relay önbellek sürümü `v71 → v72` olarak eşitlendi (`check_haycast_remote.py` ve `node --test scripts/test_haycast_relay.mjs` geçti).
- [x] `YouTubeStreamSurface.onRelease` içine iç içe `WebView` sessize alma/durdurma/`about:blank` temizliği eklendi (emülatörde `BLOCKED`).
- [x] `HayTvPlayer.kt` çıkış/kapatmada `youtubePlayer` ve `ExoPlayer` tam durdurma/sessize alma, TV çoklu ekranında radyo dışlama (`!hayIsRadioEntry`), `resolveMultiViewSlots` ile liste yenilemelerinde aktif yuvaları koruma, güvenli `ExoPlayer` başlatma/yeniden deneme ve `48.dp` dokunma alanı tamamlandı (`SetupTrailerSettingsHelpersTest.resolveMultiViewSlotsPreservesActiveSlotsAcrossRefreshes` eklendi).
- [x] Yerel test ve derleme: `check_launcher_regressions.py` (42/42), `check_haycast_remote.py` (63 kontrol), `test_audit_ready_catalog.py`, `test_release_ui.py` (5/5), `node --test scripts/test_haycast_relay.mjs` (1/1), `./gradlew :app:testDebugUnitTest --console=plain` (100/100 geçti, 21s), `compile_applet` başarılı.
- [ ] **BLOCKED (harici ortam/kimlik bilgisi gerekli)**: GitHub Actions `#157`/`#152`, 4 eski dalın Git denetimi/temizliği, Android 13 emülatör çalışma zamanı ve gerçek ekran görüntüleri, fiziksel TV/Mi Box/Fire TV/telefon testleri, Google Drive OAuth, Cloudflare canlı `wrangler deploy`, doğrulanmış yayıncı izin belgeleri ve imzalı release APK yayını.

## İzleme

[PR #11](https://github.com/yataypak/HayalOS-Launcher/pull/11) · [Kontroller](https://github.com/yataypak/HayalOS-Launcher/pull/11/checks) · [Chromium galerisi](screenshots/pwa-v71/) · [Referanslar](design-references/)

Her alt madde üstündeki bölümün öncelik, dosya, commit, test ve kalan iş bilgilerini paylaşır. Numaralar görev belgesinin satırlarına dayanır. Açık maddelerde tam doğrulama yoktur. Bölüm kanıtı yalnızca belirtilen işlemi kapsar. Chromium yerel test sunucusuna bağlıydı. Android görsel ve fiziksel cihaz onayı bekleniyor. PR #11, fcde7b4 ile main dalına birleştirildi.


## 1. MEVCUT PROJEYİ VE SON ÇALIŞMALARI DENETLE · P0

main d50b267 ile #10 karşılaştırıldı. #11 dört commit'i içeriyor.

**Açık iş** — Eski ekran ve tanı dalları saklanıyor. EPG, ses odağı, dosya seçici ve video kimliği kontrolleri mevcut kodda bulundu.


İlk olarak aşağıdaki alanların tamamını incele:

- [x] 01.0030 Ana dalın en güncel kaynak kodları.
- [x] 01.0031 Bütün açık pull request'ler.
- [ ] 01.0032 Birleştirilmemiş Codex çalışmaları.
- [ ] 01.0033 Birleştirilmemiş Gemini çalışmaları.
- [x] 01.0034 Diğer çalışma dalları.
- [x] 01.0035 Commit geçmişi.
- [x] 01.0036 Birleştirme çakışmaları.
- [x] 01.0037 Son başarılı ve başarısız derlemeler.
- [x] 01.0038 GitHub Actions iş akışları.
- [ ] 01.0039 Android çalışma zamanı testleri.
- [ ] 01.0040 Kullanıcı tarafından bildirilen çökme raporları.
- [ ] 01.0041 Gradle, Kotlin, Compose ve Android SDK yapılandırmaları.
- [ ] 01.0042 R8 ve ProGuard kuralları.
- [ ] 01.0043 Manifest ve uygulama izinleri.
- [ ] 01.0044 Mevcut temalar ve arayüzler.
- [ ] 01.0045 PWA kaynakları ve canlı dağıtımı.
- [ ] 01.0046 Kullanılmayan kodlar ve bağımlılıklar.
- [x] 01.0047 PROJECT_STATUS.md.
- [x] 01.0048 docs/ROADMAP_MASTER.md.

İşaretli satırlar belirtilen kapsamda doğrulandı. Diğerleri açık, eksik veya cihazda doğrulanmayı bekliyor.

- [ ] 01.0059 Daha önce düzgün şekilde tamamlanan özellikleri bozma veya gereksiz yere yeniden yazma. Önceki hata raporlarının güncel kodda hâlâ geçerli olup olmadığını kontrol et.
- [ ] 01.0061 Birleştirilmemiş faydalı geliştirmeleri kaybetmeden ana dala aktar.

## 2. SİSTEMDEN TAMAMEN KALDIRILACAK MODÜLLER · P0

55dd0f2 · MainActivity.kt ve check_launcher_regressions.py. Dağıtım kodu taraması geçti.

**Açık iş** — Eski yedek ve kurulu APK ile veri geçişi.


Aşağıdaki üç modül kesin olarak iptal edilmiştir:

- [x] 02.0069 HayFeed
- [x] 02.0070 HayUniverse
- [x] 02.0071 HayLife
- [ ] 02.0073 Bu modüllerin hiçbir özelliği sistemde kalmayacak.

Tamamen temizlenecek alanlar:

- [ ] 02.0077 Kaynak kodları.
- [ ] 02.0078 Sınıflar.
- [ ] 02.0079 Arayüzler.
- [ ] 02.0080 Navigasyon rotaları.
- [ ] 02.0081 Menü bağlantıları.
- [ ] 02.0082 Widget'lar.
- [ ] 02.0083 Ana sayfa bileşenleri.
- [ ] 02.0084 İkonlar ve logolar.
- [ ] 02.0085 Görseller.
- [ ] 02.0086 Tema bileşenleri.
- [ ] 02.0087 Ayarlar.
- [ ] 02.0088 Servisler.
- [ ] 02.0089 Arka plan görevleri.
- [ ] 02.0090 API bağlantıları.
- [ ] 02.0091 Bu modüllere özel veritabanı kayıtları.
- [ ] 02.0092 Kullanılmayan bağımlılıklar.
- [ ] 02.0093 Manifest kayıtları.
- [ ] 02.0094 Gereksiz izinler.
- [ ] 02.0095 PWA bağlantıları.
- [ ] 02.0096 Testler.
- [ ] 02.0097 README ve tanıtım açıklamaları.
- [ ] 02.0099 Bu modülleri başka isimlerle yeniden oluşturma.
- [ ] 02.0101 Ayrıca daha önce kaldırılmış olan eski Player, sistem içi VPN/DNS, eski web tarayıcısı, ağır uygulama mağazası, oyun ve emülatör motorlarının kullanılmayan kalıntılarını temizle.
- [ ] 02.0103 Mevcut Gamepad kontrol desteğini kaldırma.
- [ ] 02.0105 Ortak kullanılan kodları yanlışlıkla silme. Veri geçişlerini güvenli şekilde yönet.

## 3. YENİ TASARIMLAR — KESİN UYGULAMA KARARLARI · P1

55dd0f2 · docs/design-references altında dokuz PNG.

**Açık iş** — TV görüntüleriyle ölçü ve odak karşılaştırması.

- [ ] 03.0111 HayalOS-Codex-Tasarim-Referanslari.zip içerisindeki dokuz orijinal görseli aç ve yüksek çözünürlükte incele.
- [ ] 03.0113 Bu görseller yalnızca tanıtım görseli değildir. Gerçek uygulamaya uygulanacak tasarım referanslarıdır.

Kesin tasarım kapsamı

- [ ] 03.0118 Launcher —  Mevcut temalara 3 yeni tema ekle
- [ ] 03.0119 HayPlayer —  Mevcut arayüz seçeneklerine 2 yeni arayüz ekle
- [ ] 03.0120 HayCast —  Referans görsellere göre arayüzü yenile
- [ ] 03.0121 HayBook —  Referans görsellere göre arayüzü yenile
- [ ] 03.0122 PWA —  Hazırlanan yeni kumanda tasarımlarını uygula
- [ ] 03.0123 Ayarlar —  Yeni kurumsal tasarım sistemine uyarla
- [ ] 03.0124 Diğer bölümler —  Ortak tasarım diline uyumlu hale getir
- [ ] 03.0126 HayCast, HayBook ve diğer bölümler için gereksiz üçer arayüz oluşturma. Referans görsellerdeki tasarımları esas al.

Referans dosyaları

- [x] 03.0130 01-live-center.png
- [x] 03.0131 02-premium-themes.png
- [x] 03.0132 03-interface-showcase.png
- [x] 03.0133 04-media-ecosystem.png
- [x] 03.0134 05-neon-remote.png
- [x] 03.0135 06-design-system.png
- [x] 03.0136 07-pwa-remote-variants.png
- [x] 03.0137 08-player.png
- [x] 03.0138 09-launcher-home.png
- [ ] 03.0140 Dosyaların gerçek içeriğini inceleyerek her tasarımı doğru bölümle eşleştir. Dosya isminden hareketle yanlış modüle tasarım uygulama.

Aşağıdaki bütün görsel özellikleri referanslara uygun şekilde gerçekleştir:

- [ ] 03.0144 Ekran yerleşimleri.
- [ ] 03.0145 Arka planlar.
- [ ] 03.0146 Menü konumları.
- [ ] 03.0147 Kart oranları.
- [ ] 03.0148 Raflar.
- [ ] 03.0149 Kategori şeritleri.
- [ ] 03.0150 İkonlar.
- [ ] 03.0151 Butonlar.
- [ ] 03.0152 Renk paletleri.
- [ ] 03.0153 Yazı tipleri.
- [ ] 03.0154 Yazı boyutları.
- [ ] 03.0155 Saydamlık.
- [ ] 03.0156 Cam efektleri.
- [ ] 03.0157 Çerçeveler.
- [ ] 03.0158 Gölgeler.
- [ ] 03.0159 Işık efektleri.
- [ ] 03.0160 Animasyonlar.
- [ ] 03.0161 Odak göstergeleri.
- [ ] 03.0162 Widget'lar.
- [ ] 03.0163 Boşluklar ve hizalamalar.
- [ ] 03.0165 Referans görselleri tek parça arka plan olarak kullanma. Her bileşeni gerçek, etkileşimli ve çalışır şekilde kodla.
- [ ] 03.0167 Örnek film, kanal, saat ve program bilgilerini sabit veri olarak ekleme.
- [ ] 03.0169 Görsellerde iptal edilmiş modüller bulunuyorsa onları uygulama.

## 4. LAUNCHER — ÜÇ YENİ PREMIUM TEMA · P1

TvThemeCatalog.kt · Aurora Glass, Obsidian Cinema ve Solar Luxe mevcut 23 temaya dahil.

**Açık iş** — Küçük ekran ve kalıcı seçim testi.

- [ ] 04.0175 Mevcut bütün çalışan tema seçeneklerini koru.
- [ ] 04.0177 Bunlara aşağıdaki üç yeni temayı ekle.

4.1 Aurora Glass

- [ ] 04.0181 Kuzey ışıkları atmosferi.
- [ ] 04.0182 Mor, turkuaz ve mavi tonlar.
- [ ] 04.0183 Premium cam yüzeyler.
- [ ] 04.0184 Sinematik kartlar.
- [ ] 04.0185 Işıklı odak efektleri.
- [ ] 04.0186 Modern widget'lar.
- [ ] 04.0187 Referanstaki menü ve ekran yerleşimi.

4.2 Obsidian Cinema

- [ ] 04.0191 Sinematik siyah ve obsidyen tonları.
- [ ] 04.0192 Amber, altın ve turuncu vurgular.
- [ ] 04.0193 Yüksek kontrast.
- [ ] 04.0194 Koyu cam ve metalik detaylar.
- [ ] 04.0195 Referanstaki premium kart ve menü tasarımı.

4.3 Solar Luxe

- [ ] 04.0199 Aydınlık premium tasarım.
- [ ] 04.0200 Krem, mercan ve açık mavi tonlar.
- [ ] 04.0201 Sıcak gün batımı atmosferi.
- [ ] 04.0202 Modern cam yüzeyler.
- [ ] 04.0203 Yüksek okunabilirlik.
- [ ] 04.0204 Referanstaki özgün ekran yerleşimi.
- [ ] 04.0206 Bu üç tema sadece farklı renk veya duvar kâğıdından oluşmayacak. Referans görsellerdeki özgün tasarım özelliklerini taşıyacak.
- [ ] 04.0208 Mevcut Doğa, Aşk, İslami, Uzay, Light, Dark, Teknoloji, Sanat, Hayvanlar, Takımlar, Tarih, Mistik, Sahil, Gün Batımı ve diğer çalışan temaları koru.
- [ ] 04.0210 Bütün temaların gerçek önizlemelerini oluştur.
- [ ] 04.0212 Tema değiştirildiğinde ilgili menüler, kartlar, widget'lar, butonlar ve sistem bileşenleri seçilen tema ile uyumlu olacak.

## 5. LAUNCHER ANA SAYFA HATALARI VE EKSİKLERİ · P0

MainActivity.kt · eski hedefler temizlendi.

**Açık iş** — Raf taşması ve ana ekrana dönüş testi.

- [ ] 05.0218 Mevcut ana sayfa yapısını ve kullanıcının tercihlerini koru.

Üst menü

- [ ] 05.0222 Saat ve tarih hizalamalarını düzelt.
- [ ] 05.0223 Mevcut saat stillerini doğrula.
- [ ] 05.0224 Saat üzerine uzun basarak stil değiştirmeyi düzelt.
- [ ] 05.0225 Animasyonlu hava durumu widget'ını geliştir.
- [ ] 05.0226 Namaz vakitlerinin ekrana düzgün sığmasını sağla.
- [ ] 05.0227 Ezan açma ve kapatma ayarlarını doğrula.
- [ ] 05.0228 Namaz vaktinden bir dakika önce bildirim ve görsel uyarıyı doğrula.
- [ ] 05.0229 Wi-Fi, ses ve bildirim bileşenlerini düzenle.
- [ ] 05.0230 İkon halkalarını açma ve kapatma ayarını tamamla.
- [ ] 05.0231 Üst menü özelleştirmelerini çalışır hale getir.
- [ ] 05.0232 Gereksiz üst menü boşluklarını kaldır.

İçerik ve raflar

- [ ] 05.0236 Sinematik Hero içerik alanını geliştir.
- [ ] 05.0237 Film rafının içerik çekmeme sorununu düzelt.
- [ ] 05.0238 Dizi rafının içerik çekmeme sorununu düzelt.
- [ ] 05.0239 TV rafının boş kalma sorununu düzelt.
- [ ] 05.0240 Radyo rafının doğru içerikleri göstermesini sağla.
- [ ] 05.0241 TV ve radyo verilerinin birbirine karışmasını engelle.
- [ ] 05.0242 İzlemeye Devam Et kartlarını gerçek izleme geçmişine bağla.
- [ ] 05.0243 Film ve dizi posterlerini optimize et.
- [ ] 05.0244 Kanal ve radyo logolarını düzelt.
- [ ] 05.0245 Raf başlıklarını hizala.
- [ ] 05.0246 Kategori isimlerinin taşmasını önle.
- [ ] 05.0247 Raf yenileme sürelerini çalışır hale getir.
- [ ] 05.0248 Yükleme ve boş içerik ekranlarını düzenle.

Varsayılan raf sırası:


Film → Dizi → TV → Radyo


Alt dock

- [ ] 05.0256 Tam genişlikte olacak.
- [ ] 05.0257 Gereksiz ayrı ayarlar butonu bulunmayacak.
- [ ] 05.0258 İkonlar düzgün hizalanacak.
- [ ] 05.0259 Uygulama ekleme ve çıkarma çalışacak.
- [ ] 05.0260 İkon sıralaması değiştirilebilecek.
- [ ] 05.0261 İkon boyutları ve aralıkları özelleştirilebilecek.
- [ ] 05.0262 Uzun basarak dock düzenleme menüsü açılabilecek.
- [ ] 05.0264 Ana sayfadaki bütün uygun bileşenler kullanıcı tarafından eklenebilir, kaldırılabilir, gizlenebilir, sıralanabilir ve özelleştirilebilir olacak.

## 6. HAYPLAYER — İKİ YENİ SEÇİLEBİLİR ARAYÜZ · P1

9325469, 22780a6 ve 55dd0f2 · HayTvPlayer.kt, HayalSettingsCatalog.kt. Klasik, Cinema Glass ve Canlı Merkez.

**Açık iş** — 760 × 520 dp sınırının iki yanında yön tuşları ve EPG.

- [ ] 06.0270 Bu bölümün kapsamı kesindir.
- [ ] 06.0272 Mevcut HayPlayer arayüzünü ve mevcut çalışan seçenekleri koru.
- [ ] 06.0274 Referans görsellerde hazırlanan iki yeni HayPlayer tasarımını ekle.
- [ ] 06.0276 Sonuç olarak mevcut ana Player arayüzüyle birlikte en az üç seçilebilir Player görünümü bulunacak.
- [ ] 06.0278 Mevcut HayPlayer arayüzü.
- [ ] 06.0279 Yeni HayPlayer arayüzü 1.
- [ ] 06.0280 Yeni HayPlayer arayüzü 2.
- [ ] 06.0282 İki yeni arayüzün gerçek yerleşimleri referans görsellere göre oluşturulacak.
- [ ] 06.0284 Yalnızca renk değiştirerek aynı arayüzün kopyasını oluşturma.

Her arayüzde referansına uygun şekilde:

- [ ] 06.0288 Üst kategori menüsü.
- [ ] 06.0289 Kanal ve radyo listeleri.
- [ ] 06.0290 Kanal logosu.
- [ ] 06.0291 Yayın bilgi paneli.
- [ ] 06.0292 EPG paneli.
- [ ] 06.0293 Medya kontrol butonları.
- [ ] 06.0294 Kayıt kontrolleri.
- [ ] 06.0295 Favoriler.
- [ ] 06.0296 Araçlar.
- [ ] 06.0297 Kaynak yönetimi.
- [ ] 06.0298 Kütüphanem.
- [ ] 06.0299 Alt kanal şeridi.
- [ ] 06.0300 Tam ekran oynatma alanı.
- [ ] 06.0302 bulunacak.

Arayüz seçimi


Ayarlar → HayPlayer → Oynatıcı Arayüzü altında:

- [ ] 06.0308 Mevcut arayüz.
- [ ] 06.0309 Yeni arayüz 1.
- [ ] 06.0310 Yeni arayüz 2.
- [ ] 06.0312 seçenekleri bulunacak.
- [ ] 06.0314 Her seçeneğin kaliteli gerçek ekran önizlemesi olacak.
- [ ] 06.0316 Arayüz seçimi cihaz yeniden başlatıldığında korunacak.
- [ ] 06.0318 Launcher tema seçimi ile Player arayüz seçimi bağımsız olacak.
- [ ] 06.0320 Her üç arayüz aynı işlevsel oynatma altyapısını kullanacak. Üç ayrı medya motoru veya gereksiz kaynak kodu kopyası oluşturma.

## 7. HAYPLAYER HATALARI VE KONTROL SİSTEMİ · P0

HayTvPlayer.kt · kumanda eylemleri için kaynak kontrolleri geçti.

**Açık iş** — Fiziksel kumanda, kontrol kilidi ve PiP testi.


Daha önce bildirilen aşağıdaki hataları güncel kod üzerinde kontrol et ve devam edenleri düzelt:

- [ ] 07.0328 Kanal ve kategori listelerinin üst üste binmesi.
- [ ] 07.0329 Mobil yatay ekran taşmaları.
- [ ] 07.0330 Alt butonların ekrana sığmaması.
- [ ] 07.0331 Üst butonların kumanda odağı almaması.
- [ ] 07.0332 Alt butonlarda odak göstergesinin görünmemesi.
- [ ] 07.0333 Kanal seçildiğinde listenin kapanmaması.
- [ ] 07.0334 İlk üç kanaldan sonra listenin başa dönmesi.
- [ ] 07.0335 Kumanda ile kanal değiştirilememesi.
- [ ] 07.0336 Menü kapatıldığında yanlış odakta kalınması.
- [ ] 07.0337 İkinci çoklu ekranın açılmaması.
- [ ] 07.0338 PIP sorunları.
- [ ] 07.0339 Mini player sorunları.
- [ ] 07.0340 Oynatıcıdan çıkılınca yayının arka planda devam etmesi.
- [ ] 07.0341 Radyo listelerinin TV bölümüne eklenmesi.
- [ ] 07.0342 Radyo eklenince ana sayfa TV rafının boş kalması.
- [ ] 07.0343 Kayıt silme butonunun odak almaması.
- [ ] 07.0344 Gereksiz otomatik klavye açılması.

Kumanda davranışları


Kontroller kapalıyken:

- [ ] 07.0350 Yukarı ve aşağı: Canlı TV'de kanal değiştirme.
- [ ] 07.0351 Sağ ve sol: Desteklenen içeriklerde sarma.
- [ ] 07.0352 OK: Oynatıcı kontrollerini açma veya kapatma.
- [ ] 07.0354 Kontroller açıkken yön tuşları ilgili menü ve butonlar arasında gezinecek.
- [ ] 07.0356 Dokunmatik hareketleri, çift dokunarak sarma, parlaklık ve ses kontrolünü doğrula.
- [ ] 07.0358 Kontrol kilidi bütün ilgili dokunmatik hareketleri kapsayacak.

Korunacak oynatma özellikleri

- [ ] 07.0362 Oynat/duraklat.
- [ ] 07.0363 Hızlı sarma.
- [ ] 07.0364 Ses artırma ve azaltma.
- [ ] 07.0365 Sessize alma.
- [ ] 07.0366 Parlaklık.
- [ ] 07.0367 Altyazı.
- [ ] 07.0368 Ses dili.
- [ ] 07.0369 Yayın kalitesi.
- [ ] 07.0370 Oynatma hızı.
- [ ] 07.0371 Ekran oranı.
- [ ] 07.0372 PIP.
- [ ] 07.0373 Mini player.
- [ ] 07.0374 Çoklu ekran.
- [ ] 07.0375 EPG.
- [ ] 07.0376 Kayıt.
- [ ] 07.0377 Favoriler.
- [ ] 07.0378 Ekran kilidi.
- [ ] 07.0380 Bütün özellikler mevcut ve iki yeni Player arayüzünde çalışacak.

## 8. YAYIN KALİTESİ VE MEDYA MOTORU · P2

cde93ca · HayTvReadyStreamPolicy.kt yayın kurtarma değişikliği.

**Açık iş** — Gerçek ağda ilk kare, kanal geçişi ve çözünürlük ölçümü.

- [ ] 08.0386 Yayınların geç açılması.
- [ ] 08.0387 Kanal geçişlerinin yavaşlığı.
- [ ] 08.0388 Düşük görüntü kalitesi.
- [ ] 08.0389 Sürekli donma.
- [ ] 08.0390 Siyah ekran.
- [ ] 08.0391 Ses var, görüntü yok.
- [ ] 08.0392 Ses ve görüntü senkronizasyonu.
- [ ] 08.0393 Birkaç saniye sonra duran yayınlar.
- [ ] 08.0394 Bağlantı kesilmeleri.
- [ ] 08.0395 Yanlış kalite seçimi.
- [ ] 08.0396 Donanımsal kod çözücü sorunları.
- [ ] 08.0397 Yüksek RAM tüketimi.
- [ ] 08.0398 Gereksiz yeniden bağlantılar.
- [ ] 08.0400 Media3 ve mevcut diğer medya motorlarının yapılandırmalarını incele.
- [ ] 08.0402 Adaptif yayın kalitesi, buffer yönetimi, donanımsal hızlandırma, HLS, DASH, bağlantı kurtarma, codec uyumluluğu, ses parçaları ve altyazı desteğini optimize et.
- [ ] 08.0404 Mi Box ve Mi Stick gibi düşük donanımlı cihazlarda gerçek yayın performansını iyileştir.
- [ ] 08.0406 Yayınları gerçek çözünürlük ve bitrate bilgileriyle göster. Sahte HD veya 4K etiketleri kullanma.

## 9. HAZIR TV KANALLARI VE RADYOLAR · P2

audit_ready_catalog.py · 144 TV, 690 radyo, 914 adres biçim kontrolünü geçti.

**Açık iş** — İzin belgesi bulunan kanal sayısı sıfır. Canlılık ölçülmedi.

- [ ] 09.0412 HayPlayer boş bir oynatıcı olarak gelmeyecek.
- [ ] 09.0414 Türkiye ve uluslararası yayıncıların izin verdiği kaliteli hazır TV ve radyo kaynaklarını araştır.
- [ ] 09.0416 Sadece M3U ve IPTV listelerine bağımlı bir sistem oluşturma.
- [ ] 09.0418 Resmî yayıncı oynatıcıları, API'ler, izinli HLS/DASH yayınları, açık lisanslı kataloglar ve yetkilendirilmiş entegrasyonları değerlendir.
- [ ] 09.0420 GitHub ve GitLab üzerindeki uygun açık kaynak altyapılarını araştır.

Hazır kategoriler

- [ ] 09.0424 Türkiye ulusal TV kanalları.
- [ ] 09.0425 Yerel TV kanalları.
- [ ] 09.0426 Uluslararası kanallar.
- [ ] 09.0427 Haber.
- [ ] 09.0428 Spor.
- [ ] 09.0429 Belgesel.
- [ ] 09.0430 Çocuk.
- [ ] 09.0431 Müzik.
- [ ] 09.0432 Kültür.
- [ ] 09.0433 Eğitim.
- [ ] 09.0434 Türkiye ulusal radyoları.
- [ ] 09.0435 Yerel radyolar.
- [ ] 09.0436 Uluslararası radyolar.
- [ ] 09.0438 Her kaynakta kanal adı, logo, yayıncı, ülke, kategori, kalite, kaynak adresi, lisans bilgisi ve doğrulama durumu bulunacak.

Kaynak yönetimi

- [ ] 09.0442 Güncellenebilir hazır kaynak kataloğu.
- [ ] 09.0443 Kaynak önbelleği.
- [ ] 09.0444 Arka planda yenileme.
- [ ] 09.0445 Bozuk yayınların tespiti.
- [ ] 09.0446 Tekrarlanan kaynakların temizlenmesi.
- [ ] 09.0447 Kalite kontrolü.
- [ ] 09.0448 Kullanıcının kendi kaynağını eklemesi.
- [ ] 09.0449 M3U/M3U8.
- [ ] 09.0450 JSON.
- [ ] 09.0451 URL.
- [ ] 09.0452 Dosya.
- [ ] 09.0453 Yetkili Xtream kaynakları.
- [ ] 09.0454 GitHub/GitLab katalogları.
- [x] ~~09.0455 QuickJS ve Nuvio entegrasyonlarının doğrulanması.~~ (İPTAL — Nuvio JS ve QuickJS motorları kalıcı olarak kaldırıldı.)
- [ ] 09.0456 İmzalı katalog doğrulaması.
- [ ] 09.0458 Kullanıcı kaynak eklemek istediğinde şık ve anlaşılır telif, lisans ve kullanım bilgilendirme penceresi göster.
- [ ] 09.0460 İzinsiz ücretli yayınlar, korsan kaynaklar ve DRM aşma yöntemleri hazır kataloğa eklenmeyecek.

## 10. FİLM VE DİZİ DETAY PENCERELERİ · P2

083db06 · HayalTrailerSupport.kt ve HayalMediaDetailDialog.kt donma denetimi. Önceki imzalı testte gömülü video reddedildi.

**Açık iş** — İzinli film ve dizi kaynaklarında gerçek ilerleme.

- [ ] 10.0466 Mevcut orantısız detay pencerelerini profesyonel ve düzenli hale getir.
- [ ] 10.0468 Büyük poster.
- [ ] 10.0469 Sinematik arka plan.
- [ ] 10.0470 İçerik adı.
- [ ] 10.0471 IMDb puanı.
- [ ] 10.0472 Yayın yılı.
- [ ] 10.0473 Tür.
- [ ] 10.0474 Süre.
- [ ] 10.0475 Oyuncular.
- [ ] 10.0476 Yönetmen.
- [ ] 10.0477 Açıklama.
- [ ] 10.0478 Sezon ve bölüm bilgileri.
- [ ] 10.0479 Dil seçenekleri.
- [ ] 10.0480 Altyazı seçenekleri.
- [ ] 10.0481 İzleme kaynakları.
- [ ] 10.0482 Fragman.
- [ ] 10.0483 Favori.
- [ ] 10.0484 İzle.
- [ ] 10.0485 Kaldığı yerden devam et.
- [ ] 10.0487 Bütün alanlar orantılı ve okunabilir olacak. Kumanda ile erişilemeyen alan kalmayacak.

Kritik fragman sorunu


Önceki çalışma zamanı testinde bildirilen:


"VIDEO_NOT_PLAYABLE_IN_EMBEDDED_PLAYER"

- [ ] 10.0495 hatasını araştır.
- [ ] 10.0497 Fragmanın hemen durması.
- [ ] 10.0498 Fragmanın başlamaması.
- [ ] 10.0499 Siyah ekran.
- [ ] 10.0500 WebView uyumluluğu.
- [ ] 10.0501 Oynatıcı yaşam döngüsü.
- [ ] 10.0502 Tam ekran.
- [ ] 10.0503 Ses ve görüntü kontrolü.
- [ ] 10.0504 Kumanda desteği.
- [ ] 10.0506 Gömülü oynatmaya izin verilen resmî fragmanları doğrudan HayalOS içerisinde oynat.
- [ ] 10.0508 Engellenmiş videolar için izinli alternatif resmî fragmanları değerlendir.
- [ ] 10.0510 Platformun erişim kısıtlamalarını aşma.
- [ ] 10.0512 Gerçek çalışma zamanı testi yapılmadan fragman sorununun çözüldüğünü bildirme.

## 11. EPG VE GELİŞMİŞ KAYIT SİSTEMİ · P2

9325469 · HayTvPlayer.kt EPG yan paneli.

**Açık iş** — Zamanlı kayıt, kesinti ve disk doluluğu testi.

- [ ] 11.0518 Mevcut HayTvScheduledRecording altyapısını koruyarak eksiklerini tamamla.
- [ ] 11.0520 EPG program akışından kayıt oluşturma.
- [ ] 11.0521 Manuel tarih ve saat ile kayıt.
- [ ] 11.0522 Başlangıç ve bitiş zamanları.
- [ ] 11.0523 Tek seferlik ve tekrarlanan kayıtlar.
- [ ] 11.0524 Kalıcı kayıt planları.
- [ ] 11.0525 Cihaz yeniden başlatıldığında planların korunması.
- [ ] 11.0526 Anlık kayıt.
- [ ] 11.0527 Desteklenen motorlarda kayıt duraklatma.
- [ ] 11.0528 Kayda devam etme.
- [ ] 11.0529 Kayıt sonlandırma.
- [ ] 11.0530 Sağ üstte küçük kayıt kontrol paneli.
- [ ] 11.0531 Kayıt süresi ve dosya boyutu.
- [ ] 11.0532 Kayıt bildirimleri.
- [ ] 11.0533 Kayıt kütüphanesi.
- [ ] 11.0534 Kayıt oynatma.
- [ ] 11.0535 Kayıt silme.
- [ ] 11.0536 Kayıt düzenleme.
- [ ] 11.0537 Sezon ve bölüm klasörleri.
- [ ] 11.0538 ZIP dışa aktarma.
- [ ] 11.0539 Depolama alanı kontrolü.
- [ ] 11.0540 Mevcut 2 GB sınırının doğru yönetilmesi.
- [ ] 11.0541 Desteklenen MP4, MKV, MOV ve WebM formatlarının doğrulanması.
- [ ] 11.0543 Kayıt özelliğinin gerçek çalışmasını test et. Sadece kayıt butonunun bulunması yeterli değildir.

## 12. GOOGLE DRIVE KAYIT HEDEFİ VE YEDEKLEME · P2

083db06 · HayTvDriveRecording.kt aktarım ilerlemesi.

**Açık iş** — Google hesabı ile yükleme ve geri yükleme.

- [ ] 12.0549 Öncelikli olarak tamamlanacak eksiklerden biridir.
- [ ] 12.0551 Google hesabı bağlama.
- [ ] 12.0552 Gerçek OAuth entegrasyonu.
- [ ] 12.0553 Google Drive klasörü seçme.
- [ ] 12.0554 Yeni klasör oluşturma.
- [ ] 12.0555 Kayıt hedefi olarak Drive seçme.
- [ ] 12.0556 Büyük dosyaları devam ettirilebilir şekilde yükleme.
- [ ] 12.0557 Kesilen yüklemeleri kurtarma.
- [ ] 12.0558 Yükleme ilerlemesi.
- [ ] 12.0559 Depolama alanı kontrolü.
- [ ] 12.0560 Başarı ve hata bildirimi.
- [ ] 12.0561 Hesap değiştirme.
- [ ] 12.0562 Hesap bağlantısını kaldırma.
- [ ] 12.0563 Yerel depolamaya kayıt.
- [ ] 12.0564 Uygulama ayarlarını yedekleme.
- [ ] 12.0565 Favorileri yedekleme.
- [ ] 12.0566 Kaynakları yedekleme.
- [ ] 12.0567 Temaları ve özelleştirmeleri yedekleme.
- [ ] 12.0568 Yedekten geri yükleme.
- [ ] 12.0570 Göstermelik Google Drive entegrasyonu bırakma.
- [ ] 12.0572 Gerekli OAuth yapılandırması eksikse kurulum talimatlarını hazırla ve eksik yapılandırmayı açıkça belirt.
- [ ] 12.0574 Gizli erişim bilgilerini depoya yazma.
- [ ] 12.0576 Gerçek Google hesabı testi yapılmadan tam olarak doğrulandı kabul etme.

## 13. HAYCAST — YENİ REFERANS ARAYÜZÜ · P1

55dd0f2 · HayCastRelayClient.kt eski oturum yanıtı denetimi. WebRTC iki yönlü tarayıcı testi geçti.

**Açık iş** — Fiziksel cihazlar, bağlantı kesilmesi ve yeniden eşleştirme.

- [ ] 13.0582 HayCast'ın mevcut arayüzünü hazırlanan referans görsellerdeki tasarıma göre yenile.
- [ ] 13.0584 HayCast için gereksiz üç farklı arayüz oluşturma.

Yeni görünümde:

- [ ] 13.0588 Tam ekran profesyonel tasarım.
- [ ] 13.0589 Telefon, bilgisayar ve TV bağlantı görselleri.
- [ ] 13.0590 Ekran yansıtma alanı.
- [ ] 13.0591 Medya paylaşımı.
- [ ] 13.0592 Dosya aktarımı.
- [ ] 13.0593 QR bağlantı alanı.
- [ ] 13.0594 Bağlı cihazlar.
- [ ] 13.0595 Bağlantı durum kartları.
- [ ] 13.0596 PWA kumanda bağlantısı.
- [ ] 13.0597 Bağlantı ayarları.
- [ ] 13.0599 bulunacak.

İşlevsel hatalar ve eksikler

- [ ] 13.0603 HayCast çökmesi.
- [ ] 13.0604 Ekran yansıtma.
- [ ] 13.0605 Yerel ağ cihaz keşfi.
- [ ] 13.0606 QR eşleştirme.
- [ ] 13.0607 Manuel bağlantı.
- [ ] 13.0608 Video gönderme.
- [ ] 13.0609 Fotoğraf gönderme.
- [ ] 13.0610 Müzik gönderme.
- [ ] 13.0611 Desteklenen dosya aktarımı.
- [ ] 13.0612 Bağlı cihaz yönetimi.
- [ ] 13.0613 Güvenli oturum.
- [ ] 13.0614 Bağlantı kesilmeleri.
- [ ] 13.0615 Otomatik yeniden bağlantı.
- [ ] 13.0616 Gecikme optimizasyonu.
- [ ] 13.0617 Android sürüm uyumluluğu.
- [ ] 13.0618 Gerekli bağlantı izinleri.
- [ ] 13.0620 Desteklenmeyen protokolleri veya cihaz özelliklerini çalışıyor gibi gösterme.

## 14. PWA KUMANDA — YENİ TASARIMLAR · P1

55dd0f2 · haycast-pwa/index.html, sw.js ve gömülü kopyalar. Chromium ile üç tasarım ve kısayollar sınandı.

**Açık iş** — HTTPS kurulumu, gerçek telefon ve TV.

- [ ] 14.0626 05-neon-remote.png ve 07-pwa-remote-variants.png görsellerindeki yeni kumanda tasarımlarını uygula.

Referanslarda hazırlanan:

- [ ] 14.0630 Aurora Yörünge.
- [ ] 14.0631 Mozaik Kontrol Merkezi.
- [ ] 14.0632 Solar Buzlu Cam.
- [ ] 14.0634 görünümlerini gerçek PWA üzerinde kullanıcı tarafından seçilebilir hale getir.
- [ ] 14.0636 Görsellerdeki yön tuşları, kontrol grupları, medya butonları, sayısal tuş takımı, klavye, touchpad ve kısayol alanlarını birebir tasarım referansı olarak kullan.

Kumanda özellikleri

- [ ] 14.0640 Yön tuşları.
- [ ] 14.0641 OK.
- [ ] 14.0642 Home.
- [ ] 14.0643 Geri.
- [ ] 14.0644 Menü.
- [ ] 14.0645 Desteklenen cihazlarda güç kontrolü.
- [ ] 14.0646 Ses artırma ve azaltma.
- [ ] 14.0647 Kanal artırma ve azaltma.
- [ ] 14.0648 Sessize alma.
- [ ] 14.0649 Oynat ve duraklat.
- [ ] 14.0650 Hızlı ileri ve geri sarma.
- [ ] 14.0651 Sayısal tuş takımı.
- [ ] 14.0652 Türkçe klavye.
- [ ] 14.0653 Fare.
- [ ] 14.0654 Touchpad.
- [ ] 14.0655 Kaydırma.
- [ ] 14.0656 Özelleştirilebilir uygulama kısayolları.
- [ ] 14.0658 Klavye ve touchpad tek butonla açılıp kapanabilecek. Açıldığında kumanda yerleşimi taşmayacak.
- [ ] 14.0660 Kumanda mümkün olduğunca tek mobil ekrana sığacak.
- [ ] 14.0662 Mevcut Gamepad desteği korunacak ve yatay mobil görünümü düzeltilecek.

PWA yan menü

- [ ] 14.0666 Kumanda.
- [ ] 14.0667 Gamepad.
- [ ] 14.0668 PWA ayarları.
- [ ] 14.0669 Kumanda tasarımı seçimi.
- [ ] 14.0670 Güncelleme.
- [ ] 14.0671 Yazılım bilgileri.
- [ ] 14.0672 İletişim.
- [ ] 14.0673 Bağlantı yönetimi.

PWA teknik sorunları

- [ ] 14.0677 QR okutulduğunda doğru bağlantının açılması.
- [ ] 14.0678 Desteklenen tarayıcılarda PWA kurulum bildirimi.
- [ ] 14.0679 Manuel kurulum butonu.
- [ ] 14.0680 Web App Manifest.
- [ ] 14.0681 Service Worker.
- [ ] 14.0682 Güncelleme bildirimi.
- [ ] 14.0683 Eski önbelleklerin temizlenmesi.
- [ ] 14.0684 Güvenli eşleştirme.
- [ ] 14.0685 Bağlantı oturumları.
- [ ] 14.0686 Kopan bağlantının kurtarılması.
- [ ] 14.0687 Klavye komutlarının çalışmaması.
- [ ] 14.0688 Touchpad sorunları.
- [ ] 14.0689 Komut gecikmeleri.
- [ ] 14.0690 Yatay ve dikey mobil ekran uyumluluğu.
- [ ] 14.0691 Canlı PWA dağıtımı.
- [ ] 14.0693 Bütün tuşları gerçek cihaz bağlantısıyla doğrula.

## 15. HAYBOOK — YENİ REFERANS TASARIMI · P1

55dd0f2 · HayBookPage.kt seçili kitap geçmişi ile başlık eşleştirildi.

**Açık iş** — Kitap izinleri, PDF devamı, sayfa ve ses kontrolleri.

- [ ] 15.0699 HayBook'un mevcut arayüzünü hazırlanan referans görsellere göre yeniden düzenle.
- [ ] 15.0701 Gereksiz üç ayrı HayBook arayüzü oluşturma.

Kütüphane

- [ ] 15.0705 Gerçekçi kitap rafları.
- [ ] 15.0706 Kaliteli ve orantılı kitap kapakları.
- [ ] 15.0707 İnce kategori menüsü.
- [ ] 15.0708 Kitaplar.
- [ ] 15.0709 Eğitim.
- [ ] 15.0710 Sınavlar.
- [ ] 15.0711 Kütüphanem.
- [ ] 15.0712 Arama.
- [ ] 15.0713 Filtreleme.
- [ ] 15.0714 Favoriler.
- [ ] 15.0715 Son okunanlar.
- [ ] 15.0716 İndirilenler.
- [ ] 15.0717 Kitap detay ekranı.

Kitap kaynakları

- [ ] 15.0721 Türkçe kitaplara öncelik ver.
- [ ] 15.0723 Çocuk kitapları.
- [ ] 15.0724 Masallar.
- [ ] 15.0725 Hikâyeler.
- [ ] 15.0726 Romanlar.
- [ ] 15.0727 Dinî kitaplar.
- [ ] 15.0728 Tarih kitapları.
- [ ] 15.0729 Bilim kitapları.
- [ ] 15.0730 Eğitim kitapları.
- [ ] 15.0732 Açık lisanslı, kamu malı veya dağıtım izni bulunan yüzlerce kitabı destekleyen katalog oluştur.
- [ ] 15.0734 Her kategoride en az beş uygun hazır kitap bulunması yönündeki mevcut gereksinimi doğrula.
- [ ] 15.0736 Sadece kısa örnek metinlerden oluşan göstermelik kitaplar kullanma.
- [ ] 15.0738 Kullanıcı kendi kitaplarını ekleyebilmeli.

Kitap okuyucu

- [ ] 15.0742 PDF.
- [ ] 15.0743 EPUB.
- [ ] 15.0744 Desteklenen diğer kitap formatları.
- [ ] 15.0745 Gerçekçi açık kitap görünümü.
- [ ] 15.0746 Sayfa geçiş animasyonu.
- [ ] 15.0747 Sayfa geçiş sesi.
- [ ] 15.0748 Sayfa numarası.
- [ ] 15.0749 Yer işaretleri.
- [ ] 15.0750 Kaldığı yerden devam etme.
- [ ] 15.0751 Çevrim dışı okuma.
- [ ] 15.0752 Yazı tipi.
- [ ] 15.0753 Yazı boyutu.
- [ ] 15.0754 Okuma temaları.
- [ ] 15.0755 Gece modu.
- [ ] 15.0756 Sesli okuma.
- [ ] 15.0757 Kaliteli Türkçe sesler.
- [ ] 15.0758 Çocuklara uygun anlatım seçenekleri.
- [ ] 15.0759 Desteklenen yabancı kitapların Türkçe çevirisi.
- [ ] 15.0760 Kumanda ile sayfa geçişi.
- [ ] 15.0761 Sesli komutla sayfa geçişi.
- [ ] 15.0762 Telefonda okumaya devam etme.
- [ ] 15.0763 PDF oturumunun doğru geri yüklenmesi.

## 16. HAYBOOK EĞİTİM VE EHLİYET SINAVI · P2

cde93ca · HayBookExamPage.kt oturum düzeltmesi.

**Açık iş** — Sınavdan çıkış, dönüş ve video testi.


Yeni profesyonel tasarımla aşağıdaki özellikleri tamamla:

- [ ] 16.0771 Paylaşım izni bulunan güncel ehliyet soruları.
- [ ] 16.0772 Erişilebilir son 10 sınav veya güncel resmî örnekler.
- [ ] 16.0773 Resimli sorular.
- [ ] 16.0774 Videolu sorular.
- [ ] 16.0775 Soru bankaları.
- [ ] 16.0776 Deneme sınavları.
- [ ] 16.0777 Sınav süresi.
- [ ] 16.0778 Soru numarası.
- [ ] 16.0779 İlerleme göstergesi.
- [ ] 16.0780 Önceki ve sonraki soru.
- [ ] 16.0781 Doğru ve yanlış cevap analizi.
- [ ] 16.0782 Başarı puanı.
- [ ] 16.0783 Sonuç ekranı.
- [ ] 16.0784 Yanlış soruları yeniden çözme.
- [ ] 16.0785 Sınav geçmişi.
- [ ] 16.0786 Sınav oturumunu kaydetme.
- [ ] 16.0787 Sesli soru okuma.
- [ ] 16.0788 Sesli şık seçme.
- [ ] 16.0790 A, B, C, D ve uygun sınavlarda E şıklarının sesli seçilebilmesini sağla.
- [ ] 16.0792 Sonraki soru ve önceki soru sesli komutları çalışacak.
- [ ] 16.0794 Kullanıcı aktif eller serbest sınav oturumundayken mikrofonun her soru için yeniden açılması gerekmeyecek.
- [ ] 16.0796 Sınav sona erdiğinde veya kullanıcı dinlemeyi kapattığında mikrofon durdurulacak.

## 17. TÜM UYGULAMALAR VE AÇIK UYGULAMALAR · P2

Uygulama komutları test sunucusunda denendi.

**Açık iş** — TV paketleri ve sistem kısıtları.

- [ ] 17.0802 Mevcut uygulama yönetimi arayüzünü yeni kurumsal tasarım sistemine uyarla.
- [ ] 17.0804 Üstte yatay kategoriler.
- [ ] 17.0805 Kategoriye göre filtreleme.
- [ ] 17.0806 Uygulama arama.
- [ ] 17.0807 Klasör oluşturma.
- [ ] 17.0808 Uygulamaları gruplandırma.
- [ ] 17.0809 Favorilere ekleme.
- [ ] 17.0810 Uygulama gizleme.
- [ ] 17.0811 Uygulama sıralama.
- [ ] 17.0812 Dock'a ekleme.
- [ ] 17.0813 Uygulama bilgileri.
- [ ] 17.0814 Açık uygulamalar listesi.
- [ ] 17.0815 Gereksiz izin uyarıları.
- [ ] 17.0816 Zorla durdurulan uygulamaların yanlış gösterilmesi.
- [ ] 17.0817 Kumanda odağı.
- [ ] 17.0818 Desteklenen uygulama yönetimi işlemleri.
- [ ] 17.0820 Android'in erişim kısıtlamaları nedeniyle alınamayan sistem bilgilerini sahte şekilde gösterme.

## 18. KUMANDA, ODAK VE KLAVYE — SİSTEM GENELİ · P3

scripts/test_haycast_browser.py klavye, dokunma, kaydırma ve gamepad geçti.

**Açık iş** — Android ekranlarında odak sırası.

- [ ] 18.0826 Özellikle Xiaomi Mi Box Android 9 cihazındaki Menü ve Geri tuşu sorunlarını öncelikli olarak düzelt.
- [ ] 18.0828 Menü tuşu.
- [ ] 18.0829 Geri tuşu.
- [ ] 18.0830 Home tuşu.
- [ ] 18.0831 Yön tuşları.
- [ ] 18.0832 OK.
- [ ] 18.0833 Uzun basma.
- [ ] 18.0834 Çift basma.
- [ ] 18.0835 Odak kaybolması.
- [ ] 18.0836 Yanlış odak.
- [ ] 18.0837 Görünmeyen odak çerçevesi.
- [ ] 18.0838 Menü kapanınca eski odağın geri gelmemesi.
- [ ] 18.0839 Yatay liste gezinmesi.
- [ ] 18.0840 Dikey liste gezinmesi.
- [ ] 18.0841 Otomatik kaydırma.
- [ ] 18.0842 Açılır pencere odağı.
- [ ] 18.0843 Silme ve düzenleme butonları.
- [ ] 18.0844 Android TV klavyesinin açılmaması.
- [ ] 18.0845 Gereksiz otomatik klavye açılması.
- [ ] 18.0846 Fare ve dokunmatik kontrol.

Daha önce belirlenen davranış:

- [ ] 18.0850 Menü tuşuna bir kez basma: Tüm Uygulamalar.
- [ ] 18.0851 Menü tuşuna iki kez basma: Açık Uygulamalar.
- [ ] 18.0853 Cihazın desteklediği yöntemlerle bu işlevi doğrula.
- [ ] 18.0855 Sistemde kumanda ile erişilemeyen normal uygulama butonu veya ayarı kalmayacak.

## 19. GELİŞMİŞ ÖZELLEŞTİRME SİSTEMİ · P2

Mevcut tema ayarları korundu.

**Açık iş** — Profil ve yedekten geri yükleme.


Aşağıdaki bütün uygun bileşenlerin özelleştirme ayarlarını denetle:

- [ ] 19.0863 Üst menü.
- [ ] 19.0864 Dock.
- [ ] 19.0865 Raflar.
- [ ] 19.0866 Kartlar.
- [ ] 19.0867 Kategoriler.
- [ ] 19.0868 Widget'lar.
- [ ] 19.0869 İkonlar.
- [ ] 19.0870 Butonlar.
- [ ] 19.0871 Arka planlar.
- [ ] 19.0872 Menüler.
- [ ] 19.0873 Bildirimler.
- [ ] 19.0874 Açılır pencereler.
- [ ] 19.0875 Odak efektleri.

Eksik ayarları tamamla:

- [ ] 19.0879 Renk.
- [ ] 19.0880 Şekil.
- [ ] 19.0881 Boyut.
- [ ] 19.0882 Konum.
- [ ] 19.0883 Saydamlık.
- [ ] 19.0884 Gölge.
- [ ] 19.0885 Işık.
- [ ] 19.0886 Parlama.
- [ ] 19.0887 Animasyon.
- [ ] 19.0888 Çerçeve.
- [ ] 19.0889 Kenar yuvarlaklığı.
- [ ] 19.0890 Hazır ikon paketleri.
- [ ] 19.0891 Hazır renk paletleri.
- [ ] 19.0892 Hazır arka planlar.
- [ ] 19.0893 Yazı tipleri.
- [ ] 19.0894 Yazı boyutu.
- [ ] 19.0895 Hizalama.
- [ ] 19.0896 Öğe aralıkları.
- [ ] 19.0897 Görünürlük.
- [ ] 19.0898 Yenileme süresi.
- [ ] 19.0900 Hazır seçeneklerin gerçek görsel önizlemeleri olacak.
- [ ] 19.0902 Boş kutuları, görünmeyen ikonları, anlaşılmayan renk seçeneklerini, karşılığı olmayan artı/eksi butonlarını ve işlevsiz ayarları düzelt.
- [ ] 19.0904 İlgili bileşene uzun basıldığında düzenleme menüsü açılacak.
- [ ] 19.0906 Kumandayla boş alana erişilemeyen bölümlerde ilk odaklanabilir öğe üzerinden bölüm düzenlemesine ulaşılabilecek.
- [ ] 19.0908 Tercihler cihaz yeniden başlatıldığında korunacak.

## 20. AYARLAR MERKEZİ · P3

55dd0f2 · HayalSettingsCatalog.kt oynatıcı seçimi.

**Açık iş** — Her ayarın gerçek etkisini sınama.

- [ ] 20.0914 06-design-system.png görselindeki kurumsal Ayarlar Merkezi tasarımını uygula.
- [ ] 20.0916 Genel.
- [ ] 20.0917 Ana Sayfa.
- [ ] 20.0918 Tema ve Görünüm.
- [ ] 20.0919 Widget'lar.
- [ ] 20.0920 HayPlayer.
- [ ] 20.0921 HayCast.
- [ ] 20.0922 HayBook.
- [ ] 20.0923 Uygulamalar.
- [ ] 20.0924 Kaynak Yönetimi.
- [ ] 20.0925 Kayıtlar.
- [ ] 20.0926 Depolama.
- [ ] 20.0927 Yedekleme.
- [ ] 20.0928 Ağ ve Bağlantı.
- [ ] 20.0929 Gizlilik.
- [ ] 20.0930 Performans.
- [ ] 20.0931 Güncelleme Merkezi.
- [ ] 20.0932 Hakkımızda.
- [ ] 20.0934 Ayarlar içerisinde üç yeni Launcher teması ve mevcut temalar seçilebilir olacak.
- [ ] 20.0936 HayPlayer ayarları içerisinde mevcut Player arayüzü ve iki yeni arayüz seçilebilir olacak.
- [ ] 20.0938 PWA içerisinde referans kumanda tasarımları seçilebilir olacak.

Bütün ayarları tek tek denetle:

- [ ] 20.0942 Karşılığı olmayan ayarlar.
- [ ] 20.0943 İşlevsiz anahtarlar.
- [ ] 20.0944 Yanlış kaydedilen tercihler.
- [ ] 20.0945 Yeniden başlatıldığında sıfırlanan ayarlar.
- [ ] 20.0946 Tekrarlanan seçenekler.
- [ ] 20.0947 Eksik açıklamalar.
- [ ] 20.0948 Kumanda ile erişilemeyen seçenekler.
- [ ] 20.0949 Gereksiz izinler.
- [ ] 20.0950 Yanlış kategoride bulunan ayarlar.
- [ ] 20.0952 İptal edilen modüllere ait hiçbir ayar bulunmayacak.

## 21. KURUMSAL TASARIM VE MARKA KİMLİĞİ · P1

Dokuz tasarım referansı ve PWA galerisi ayrı klasörlerde.

**Açık iş** — Ekranlar arası ikon ve kontrast denetimi.

- [ ] 21.0958 06-design-system.png görselini ortak tasarım sistemi referansı olarak kullan.
- [ ] 21.0960 Güncel resmî HayalOS logosunu koru.

Bütün sistemde uyumlu hale getirilecek alanlar:

- [ ] 21.0964 Modül ikonları.
- [ ] 21.0965 Medya kontrol ikonları.
- [ ] 21.0966 Birincil ve ikincil butonlar.
- [ ] 21.0967 Cam ve çerçeveli butonlar.
- [ ] 21.0968 İçerik kartları.
- [ ] 21.0969 Kitap kartları.
- [ ] 21.0970 Kanal kartları.
- [ ] 21.0971 Kategori şeritleri.
- [ ] 21.0972 Widget'lar.
- [ ] 21.0973 Raf başlıkları.
- [ ] 21.0974 Bildirimler.
- [ ] 21.0975 Açılır pencereler.
- [ ] 21.0976 Onay ekranları.
- [ ] 21.0977 Hata ekranları.
- [ ] 21.0978 Yükleme göstergeleri.
- [ ] 21.0979 Odak çerçeveleri.
- [ ] 21.0980 Tipografi.
- [ ] 21.0981 Renk paletleri.
- [ ] 21.0983 Normal, seçili, odaklanmış, basılı, devre dışı ve hata durumlarını ayrı ayrı tasarla.
- [ ] 21.0985 Türkçe karakterler eksiksiz desteklenecek.
- [ ] 21.0987 Eski ve yeni tasarımın uyumsuz şekilde karıştığı ekranlar kalmayacak.

## 22. ÇÖKME VE DERLEME HATALARI · P0

#11 derleme, imza ve Android 11 testleri geçti. Android 13 gömülü fragman denetimi başarısız oldu.

**Açık iş** — Derleme, imza ve çalışma zamanı sonuçlarını ayrı doğrula.

- [ ] 22.0993 Önceki hata kayıtlarını güncel kaynak koduyla karşılaştır.

Özellikle araştırılacak sorunlar:

- [ ] 22.0997 HayPlayer çökmesi.
- [ ] 22.0998 HayCast çökmesi.
- [ ] 22.0999 Mi Box Android 9 çalışma zamanı hataları.
- [ ] 22.1000 Android 13 çalışma zamanı hataları.
- [ ] 22.1001 R8 VerifyError.
- [ ] 22.1002 Register tür uyuşmazlığı.
- [ ] 22.1003 NullPointerException.
- [ ] 22.1004 Compose RowScope.weight hatası.
- [ ] 22.1005 JP2Decoder bağımlılık sorunu.
- [ ] 22.1006 QuickJS çalışma zamanı hataları.
- [ ] 22.1007 ProGuard eksiklikleri.
- [ ] 22.1008 Gradle hataları.
- [ ] 22.1009 Kotlin derleme hataları.
- [ ] 22.1010 ANR.
- [ ] 22.1011 Bellek sızıntıları.
- [ ] 22.1012 Uygulamanın açıldıktan birkaç saniye sonra kapanması.
- [ ] 22.1014 Hataların asıl nedenlerini bul ve düzelt.
- [ ] 22.1016 Gereksiz geniş ProGuard kuralları veya try-catch bloklarıyla sorunları gizleme.
- [ ] 22.1018 Debug ve küçültme etkin Release sürümlerini ayrı ayrı test et.

## 23. PERFORMANS OPTİMİZASYONU · P3

Kanal kurtarma politikası değişti.

**Açık iş** — Düşük bellek ve uzun kullanım ölçümleri.

- [ ] 23.1024 Mi Box ve Mi Stick gibi düşük donanımlı cihazlara öncelik ver.
- [ ] 23.1026 APK boyutunu optimize et.
- [ ] 23.1027 RAM tüketimini azalt.
- [ ] 23.1028 CPU tüketimini azalt.
- [ ] 23.1029 GPU yükünü optimize et.
- [ ] 23.1030 Açılış süresini iyileştir.
- [ ] 23.1031 Ana sayfa yükleme süresini azalt.
- [ ] 23.1032 Raf kaydırmalarını akıcı hale getir.
- [ ] 23.1033 Coil görsel önbelleğini optimize et.
- [ ] 23.1034 Gereksiz Compose recomposition işlemlerini azalt.
- [ ] 23.1035 Gereksiz ağ isteklerini kaldır.
- [ ] 23.1036 Arka plan servislerini denetle.
- [ ] 23.1037 Medya motorlarını optimize et.
- [ ] 23.1038 ABI uyumluluğunu doğrula.
- [ ] 23.1039 İsteğe bağlı medya motorlarını denetle.
- [ ] 23.1040 Android 8 ve 9 uyumluluğunu koru.
- [ ] 23.1041 Mobil cihazları optimize et.
- [ ] 23.1042 Full HD ve 4K ekranları doğrula.
- [ ] 23.1044 Hafif, dengeli ve yüksek kaliteli görünüm performans modlarını işlevsel hale getir.
- [ ] 23.1046 Premium tasarım efektleri düşük donanımlı cihazlarda performansa göre azaltılabilecek.

## 24. GÜNCELLEME MERKEZİ VE APK KURULUMU · P0

cde93ca · UpdateCenter.kt ve HayalUpdaterEngine.kt bekleyen APK kontrolü.

**Açık iş** — Kalıcı imzayla yerinde güncelleme ve veri koruma.


Aşağıdaki geçmiş hata ve sorunları yeniden kontrol et:

- [ ] 24.1054 Yeni sürümün algılanmaması.
- [ ] 24.1055 Eski sürüm bilgisinin gösterilmesi.
- [ ] 24.1056 HTTP 404.
- [ ] 24.1057 Yavaş APK indirme.
- [ ] 24.1058 Kesilen indirmenin devam edememesi.
- [ ] 24.1059 İmza eşleşmiyor hatası.
- [ ] 24.1060 INSTALL_FAILED_INTERNAL_ERROR.
- [ ] 24.1061 Session files in use.
- [ ] 24.1062 Kurulum tamamlanmadı.
- [ ] 24.1063 Kurulum onayı bekliyor.
- [ ] 24.1064 Sürekli güncelleme döngüsü.
- [ ] 24.1065 Kurulum sonrası yanlış sürüm bilgisi.
- [ ] 24.1066 Mi Box güncelleme sorunları.
- [ ] 24.1068 Güncelleme sistemini güvenilir hale getir.
- [ ] 24.1070 APK bütünlük kontrolü.
- [ ] 24.1071 SHA256 doğrulaması.
- [ ] 24.1072 Paket adı doğrulaması.
- [ ] 24.1073 APK imzası doğrulaması.
- [ ] 24.1074 VersionCode ve VersionName kontrolü.
- [ ] 24.1075 İndirme yüzdesi.
- [ ] 24.1076 Kesintiden devam etme.
- [ ] 24.1077 Kurulum durumları.
- [ ] 24.1078 Türkçe sürüm notları.
- [ ] 24.1079 Manuel güncelleme kontrolü.
- [ ] 24.1080 Otomatik güncelleme bildirimi.
- [ ] 24.1082 Mevcut resmî paket adı ve imza korunacak.
- [ ] 24.1084 Eski derlemeler kaldırılırken VersionCode sıfırlanmayacak veya geriye düşürülmeyecek.
- [ ] 24.1086 Android'in kurulum onayları ve güvenlik mekanizmaları atlatılmayacak.

## 25. VARSAYILAN LAUNCHER VE İLK KURULUM · P0

HayalSetup.kt mevcut kurulum akışı.

**Açık iş** — Farklı üreticilerde varsayılan launcher seçimi.

- [ ] 25.1092 Desteklenen cihazlarda HayalOS varsayılan launcher olarak ayarlanabilecek.
- [ ] 25.1094 Android TV.
- [ ] 25.1095 Google TV.
- [ ] 25.1096 Mi Box.
- [ ] 25.1097 Mi Stick.
- [ ] 25.1098 Fire TV Stick.
- [ ] 25.1099 Android telefon.
- [ ] 25.1100 Android tablet.
- [ ] 25.1102 Cihaz açılışındaki launcher davranışını ve Home tuşunu doğrula.
- [ ] 25.1104 İlk kurulum ekranını modern tasarım sistemine uyarla.
- [ ] 25.1106 Karşılama ekranı.
- [ ] 25.1107 Cihaz tanımlama.
- [ ] 25.1108 Gerekli izinlerin açıklanması.
- [ ] 25.1109 Varsayılan launcher seçimi.
- [ ] 25.1110 Performans seçimi.
- [ ] 25.1111 Tema seçimi.
- [ ] 25.1112 İlk kullanım kılavuzu.
- [ ] 25.1114 Gereksiz izin isteme.
- [ ] 25.1116 İşletim sisteminin kısıtladığı cihazlarda desteklenen yöntemleri kullan ve gerçek sınırlamaları açıkça belirt.

## 26. GÜVENLİK, GİZLİLİK VE LİSANSLAR · P3

Röle izin ve bilet testleri geçti.

**Açık iş** — İzinlerin cihaz denetimi ve katalog hak belgeleri.

- [ ] 26.1122 API anahtarlarının güvenli saklanması.
- [ ] 26.1123 OAuth erişim bilgilerinin korunması.
- [ ] 26.1124 Gömülü gizli anahtarların temizlenmesi.
- [ ] 26.1125 Gereksiz Android izinlerinin kaldırılması.
- [ ] 26.1126 Mikrofon izinlerinin doğru yönetilmesi.
- [ ] 26.1127 Depolama izinlerinin doğru yönetilmesi.
- [ ] 26.1128 PWA eşleştirme güvenliği.
- [ ] 26.1129 Yerel ağ bağlantı güvenliği.
- [ ] 26.1130 Harici kaynak doğrulaması.
- [ ] 26.1131 QuickJS güvenliği.
- [ ] 26.1132 WebView güvenliği.
- [ ] 26.1133 Harici eklenti güvenliği.
- [ ] 26.1134 Kullanıcı bilgilerinin hata kayıtlarından temizlenmesi.
- [ ] 26.1135 Gizlilik politikası.
- [ ] 26.1136 Kullanım koşulları.
- [ ] 26.1137 Açık kaynak lisansları.
- [ ] 26.1138 Telif bilgilendirmeleri.
- [ ] 26.1139 Hakkımızda bölümü.
- [ ] 26.1141 Telif uyarılarının tek başına hukuki sorumlulukları ortadan kaldırmadığını dikkate al.

## 27. GÜNCEL UYGULAMA TANITIMINI HAZIRLA · P4

55dd0f2 · README.md ve docs/promotion kaynak özellikleri güncellendi.

**Açık iş** — Yayınlanan sürümle son karşılaştırma.

- [ ] 27.1147 Bütün geliştirmeler tamamlandıktan sonra GitHub README dosyasını profesyonel bir ürün tanıtım sayfasına dönüştür.

Tanıtım içeriği

- [ ] 27.1151 Güncel HayalOS logosu.
- [ ] 27.1152 Yeni profesyonel kapak görseli.
- [ ] 27.1153 Güncel uygulama açıklaması.
- [ ] 27.1154 Güncel sürüm bilgisi.
- [ ] 27.1155 Güncel APK indirme bağlantısı.
- [ ] 27.1156 Desteklenen cihazlar.
- [ ] 27.1157 Launcher özellikleri.
- [ ] 27.1158 Mevcut ve üç yeni Launcher teması.
- [ ] 27.1159 HayPlayer özellikleri.
- [ ] 27.1160 Mevcut ve iki yeni HayPlayer arayüzü.
- [ ] 27.1161 Yenilenen HayCast.
- [ ] 27.1162 Yenilenen HayBook.
- [ ] 27.1163 Yeni PWA kumanda görünümleri.
- [ ] 27.1164 Gamepad desteği.
- [ ] 27.1165 Yayın kayıt sistemi.
- [ ] 27.1166 Google Drive desteğinin doğrulanmış durumu.
- [ ] 27.1167 Uygulama yönetimi.
- [ ] 27.1168 Gelişmiş özelleştirme.
- [ ] 27.1169 Ayarlar Merkezi.
- [ ] 27.1170 Güncelleme Merkezi.
- [ ] 27.1171 Kurulum kılavuzu.
- [ ] 27.1172 Türkçe kullanım kılavuzu.
- [ ] 27.1173 İzin açıklamaları.
- [ ] 27.1174 Gizlilik bilgileri.
- [ ] 27.1175 Lisans bilgileri.
- [ ] 27.1176 Güncel resmî proje bağlantıları.
- [ ] 27.1178 Her bölüm için ayrı görselli tanıtım alanı oluştur.
- [ ] 27.1180 Uygulama içindeki Hakkımızda, Yardım, Kullanım Kılavuzu ve ilgili proje tanıtım sayfalarını aynı güncel bilgilerle düzenle.
- [ ] 27.1182 Sadece gerçek ve doğrulanmış özellikleri tanıt.

## 28. TÜM BÖLÜMLERİN YENİ EKRAN GÖRÜNTÜLERİ · P4

docs/screenshots/pwa-v71 içinde 12 Chromium görüntüsü.

**Açık iş** — Android ekranları ve gerçek telefonda doğrulama.

- [ ] 28.1188 Yeni uygulamanın güncel APK'sını çalıştırarak gerçek ekran görüntülerini oluştur.

Launcher görüntüleri

- [ ] 28.1192 Ana sayfa.
- [ ] 28.1193 Aurora Glass.
- [ ] 28.1194 Obsidian Cinema.
- [ ] 28.1195 Solar Luxe.
- [ ] 28.1196 Mevcut bütün güncel temalar.
- [ ] 28.1197 Film rafı.
- [ ] 28.1198 Dizi rafı.
- [ ] 28.1199 TV rafı.
- [ ] 28.1200 Radyo rafı.
- [ ] 28.1201 İzlemeye Devam Et.
- [ ] 28.1202 Dock.
- [ ] 28.1203 Widget'lar.
- [ ] 28.1204 Tema seçim ekranı.
- [ ] 28.1205 Özelleştirme ekranları.

HayPlayer görüntüleri

- [ ] 28.1209 Mevcut Player arayüzü.
- [ ] 28.1210 Yeni Player arayüzü 1.
- [ ] 28.1211 Yeni Player arayüzü 2.
- [ ] 28.1212 Player arayüz seçim ekranı.
- [ ] 28.1213 Canlı TV.
- [ ] 28.1214 Film.
- [ ] 28.1215 Dizi.
- [ ] 28.1216 Radyo.
- [ ] 28.1217 Kanal listeleri.
- [ ] 28.1218 Kategoriler.
- [ ] 28.1219 EPG.
- [ ] 28.1220 Favoriler.
- [ ] 28.1221 Mini player.
- [ ] 28.1222 Çoklu ekran.
- [ ] 28.1223 Kayıt paneli.
- [ ] 28.1224 Zamanlanmış kayıtlar.
- [ ] 28.1225 Kayıt kütüphanesi.
- [ ] 28.1226 Kaynak Yönetimi.
- [ ] 28.1227 Film ve dizi detay pencereleri.
- [ ] 28.1228 Fragman oynatma.

HayCast görüntüleri

- [ ] 28.1232 Yenilenen ana ekran.
- [ ] 28.1233 Ekran yansıtma.
- [ ] 28.1234 Medya paylaşımı.
- [ ] 28.1235 QR bağlantısı.
- [ ] 28.1236 Cihaz yönetimi.
- [ ] 28.1237 PWA bağlantısı.

HayBook görüntüleri

- [ ] 28.1241 Yenilenen kütüphane.
- [ ] 28.1242 Kitap rafları.
- [ ] 28.1243 Kitap kategorileri.
- [ ] 28.1244 Kitap detayları.
- [ ] 28.1245 Açık kitap okuyucu.
- [ ] 28.1246 Sesli okuma.
- [ ] 28.1247 Eğitim.
- [ ] 28.1248 Ehliyet sınavı.
- [ ] 28.1249 Resimli sorular.
- [ ] 28.1250 Videolu sorular.
- [ ] 28.1251 Sınav sonuçları.

PWA görüntüleri

- [x] 28.1255 Aurora Yörünge.
- [x] 28.1256 Mozaik Kontrol Merkezi.
- [x] 28.1257 Solar Buzlu Cam.
- [x] 28.1258 Sayısal tuş takımı.
- [x] 28.1259 Klavye.
- [x] 28.1260 Touchpad.
- [x] 28.1261 Fare kontrolleri.
- [x] 28.1262 Gamepad.
- [x] 28.1263 Yan menü.
- [x] 28.1264 Kumanda ayarları.
- [x] 28.1265 Tasarım seçim ekranı.

Diğer görüntüler

- [ ] 28.1269 Tüm Uygulamalar.
- [ ] 28.1270 Açık Uygulamalar.
- [ ] 28.1271 Ayarlar Merkezi.
- [ ] 28.1272 Bildirim Merkezi.
- [ ] 28.1273 Güncelleme Merkezi.
- [ ] 28.1274 Google Drive bağlantısı.
- [ ] 28.1275 Yedekleme.
- [ ] 28.1276 Kurulum ekranları.
- [ ] 28.1278 Ekran görüntülerini güncel ve düzenli bir klasör yapısında sakla.
- [ ] 28.1280 Eski APK'lardan alınan görselleri kullanma.
- [ ] 28.1282 Konsept tasarımlar ile gerçek uygulama görüntülerini birbirine karıştırma.
- [ ] 28.1284 Yeni tasarımın referanslarla uyumunu görsel olarak doğrula.

## 29. GITHUB DEPOSUNUN TAM TEMİZLİĞİ · P4

Silinen dal, sürüm, derleme ve artifact sayısı sıfır.

**Açık iş** — Yeni imzalı sürüm doğrulanana kadar koru.

- [ ] 29.1290 Bu aşamayı yeni kodlar ana dala aktarıldıktan, yeni APK başarıyla üretildikten ve gerekli testler tamamlandıktan sonra gerçekleştir.
- [ ] 29.1292 Önce yeni ve geçerli sürümün korunacağını kesin olarak doğrula.

Dal temizliği

- [ ] 29.1296 Birleştirilmemiş Codex çalışmalarını incele.
- [ ] 29.1297 Birleştirilmemiş Gemini çalışmalarını incele.
- [ ] 29.1298 Yararlı değişiklikleri ana dala aktar.
- [ ] 29.1299 Çakışmaları çöz.
- [ ] 29.1300 Aktarılmış eski Codex dallarını kaldır.
- [ ] 29.1301 Aktarılmış eski Gemini dallarını kaldır.
- [ ] 29.1302 Kullanılmayan geliştirme dallarını kaldır.
- [ ] 29.1303 Eski test dallarını kaldır.
- [ ] 29.1304 Artık gereksiz çalışma dallarını kaldır.
- [ ] 29.1305 Yalnızca main dalını kalıcı ana dal olarak bırak.
- [ ] 29.1307 Birleştirilmemiş gerekli kodu kaybetme.

Eski sürümlerin temizliği

- [ ] 29.1311 Eski GitHub Releases kayıtlarını kaldır.
- [ ] 29.1312 Eski ön sürümleri kaldır.
- [ ] 29.1313 Eski taslak sürümleri kaldır.
- [ ] 29.1314 Eski APK dosyalarını kaldır.
- [ ] 29.1315 Eski sürümlere ait gereksiz tag'leri kaldır.
- [ ] 29.1316 Eski APK indirme bağlantılarını temizle.
- [ ] 29.1317 Eski sürüm açıklamalarını kaldır.
- [ ] 29.1318 Yalnızca en güncel doğrulanmış sürümü bırak.

GitHub Actions temizliği

- [ ] 29.1322 Eski başarılı derleme kayıtlarını kaldır.
- [ ] 29.1323 Eski başarısız derleme kayıtlarını kaldır.
- [ ] 29.1324 Eski iptal edilmiş derleme kayıtlarını kaldır.
- [ ] 29.1325 Eski test derlemelerini kaldır.
- [ ] 29.1326 Eski Actions artifact dosyalarını kaldır.
- [ ] 29.1327 Eski APK artifact dosyalarını kaldır.
- [ ] 29.1328 Eski ve gereksiz derleme önbelleklerini temizle.
- [ ] 29.1329 Kullanılmayan eski workflow dosyalarını kaldır.
- [ ] 29.1330 Güncel CI/CD sistemini koru.
- [ ] 29.1331 Güncel başarılı derleme ve ona ait gerekli artifact dosyalarını bırak.

Görsel ve belge temizliği

- [ ] 29.1335 Eski sürümlere ait geçersiz ekran görüntülerini kaldır.
- [ ] 29.1336 Eski uygulama tanıtımlarını kaldır.
- [ ] 29.1337 Eski logoları kaldır.
- [ ] 29.1338 Eski sürüm bilgilerini kaldır.
- [ ] 29.1339 Artık kullanılmayan arşiv görsellerini kaldır.
- [ ] 29.1340 Eski PWA görsellerini kaldır.
- [ ] 29.1341 Kullanılmayan tasarım dosyalarını kaldır.
- [ ] 29.1342 Geçersiz belge bağlantılarını temizle.
- [ ] 29.1343 Güncel referans tasarımları koru.
- [ ] 29.1344 Yeni APK'nın gerçek ekran görüntülerini ekle.
- [ ] 29.1345 Güncel tanıtım materyallerini koru.
- [ ] 29.1346 README içerisindeki bütün bağlantıları doğrula.
- [ ] 29.1348 Eski ve geçersiz içerik temizliği sırasında yeni özgün tasarım görsellerini yanlışlıkla silme.

Güvenlik kuralları

- [ ] 29.1352 Main dalını silme.
- [ ] 29.1353 Güncel kaynak kodlarını silme.
- [ ] 29.1354 Güncel APK'yı silme.
- [ ] 29.1355 Uygulama imzalama anahtarlarını silme veya değiştirme.
- [ ] 29.1356 Güncel GitHub Actions secret bilgilerini kaldırma.
- [ ] 29.1357 Geçerli lisansları silme.
- [ ] 29.1358 Git commit geçmişini zorla yeniden yazma.
- [ ] 29.1359 Gerekli kullanıcı verilerini silme.
- [ ] 29.1360 Güncel derleme yapılandırmasını bozma.
- [ ] 29.1362 GitHub API'si tarafından kaldırılmasına izin verilmeyen geçmiş PR, denetim ve benzeri kayıtlar varsa bunları açıkça raporla.
- [ ] 29.1364 Eski derlemeleri ve yayınları gerçekten kaldır. Yalnızca README bağlantılarını gizlemekle yetinme.

## 30. ZORUNLU GÖRSEL VE İŞLEVSEL TESTLER · P4

42 kaynak kontrolü, 7 Python testi, Chromium ve röle testi geçti.

**Açık iş** — TV donanımı ve imzalı sürüm doğrulaması.


Derleme testleri

- [ ] 30.1372 Gradle.
- [ ] 30.1373 Kotlin.
- [ ] 30.1374 Debug APK.
- [ ] 30.1375 Release APK.
- [ ] 30.1376 R8/ProGuard.
- [ ] 30.1377 APK imzası.
- [ ] 30.1378 APK bütünlüğü.
- [ ] 30.1379 Lint.
- [ ] 30.1380 Birim testleri.
- [ ] 30.1381 Entegrasyon testleri.
- [ ] 30.1382 Compose UI testleri.

Çalışma zamanı testleri

- [ ] 30.1386 Android 8 uyumluluğu.
- [ ] 30.1387 Android 9.
- [ ] 30.1388 Android 13.
- [ ] 30.1389 Güncel hedef Android sürümleri.
- [ ] 30.1390 Android TV.
- [ ] 30.1391 Mi Box.
- [ ] 30.1392 Mi Stick.
- [ ] 30.1393 Google TV.
- [ ] 30.1394 Mobil cihazlar.

Özellik testleri

- [ ] 30.1398 Launcher ana sayfası.
- [ ] 30.1399 Mevcut temalar.
- [ ] 30.1400 Üç yeni tema.
- [ ] 30.1401 Mevcut Player arayüzü.
- [ ] 30.1402 İki yeni Player arayüzü.
- [ ] 30.1403 Player arayüz seçiminin kaydedilmesi.
- [ ] 30.1404 TV ve radyo oynatma.
- [ ] 30.1405 Film ve dizi rafları.
- [ ] 30.1406 İzlemeye Devam Et.
- [ ] 30.1407 Fragman oynatma.
- [ ] 30.1408 EPG.
- [ ] 30.1409 Kayıt sistemi.
- [ ] 30.1410 Google Drive gerçek hesap testi.
- [ ] 30.1411 HayCast bağlantısı.
- [ ] 30.1412 Yenilenen HayCast arayüzü.
- [ ] 30.1413 PWA kumanda tasarımları.
- [ ] 30.1414 PWA canlı dağıtımı.
- [ ] 30.1415 PWA bütün tuşları.
- [ ] 30.1416 Klavye ve touchpad.
- [ ] 30.1417 Gamepad.
- [ ] 30.1418 HayBook okuyucu.
- [ ] 30.1419 Sesli okuma.
- [ ] 30.1420 Ehliyet sınavı.
- [ ] 30.1421 Kumanda odağı.
- [ ] 30.1422 Ayarlar.
- [ ] 30.1423 Özelleştirme.
- [ ] 30.1424 Güncelleme ve kurulum.
- [ ] 30.1425 Varsayılan launcher davranışı.

Mevcut testleri de çalıştır:

- [ ] 30.1429 scripts/check_launcher_regressions.py
- [ ] 30.1430 scripts/check_haycast_remote.py
- [ ] 30.1431 SettingsScreenAuditTest
- [ ] 30.1432 LauncherSettingsAndWidgetStateTest
- [ ] 30.1434 Testlerin gerçek güncel proje içeriğini doğruladığından emin ol.
- [ ] 30.1436 Başarısız testleri kaldırarak veya devre dışı bırakarak sahte başarı elde etme.

Görsel testler

- [ ] 30.1440 Yeni gerçek ekran görüntülerini tasarım referanslarıyla karşılaştır.
- [ ] 30.1442 Hizalama.
- [ ] 30.1443 Kart oranları.
- [ ] 30.1444 Menü yerleşimleri.
- [ ] 30.1445 İkonlar.
- [ ] 30.1446 Renkler.
- [ ] 30.1447 Yazılar.
- [ ] 30.1448 Arka planlar.
- [ ] 30.1449 Odak göstergeleri.
- [ ] 30.1450 Saydamlık.
- [ ] 30.1451 Animasyonlar.
- [ ] 30.1452 Ekran taşmaları.
- [ ] 30.1454 Full HD TV, düşük çözünürlüklü TV, 4K TV ve mobil ekranları test et.
- [ ] 30.1456 Fiziksel cihaz veya gerçek hesap bulunmuyorsa ilgili testi doğrulanmamış olarak kaydet.

## 31. SON GÜNCEL APK VE YAYIN · P4

app/build.gradle.kts temel sürümü 4.4.0. Bu dal için yeni yayın yok.

**Açık iş** — İmza, kurulum, güncelleme ve indirme kontrolü.


Bütün uygulanabilir geliştirmeler tamamlandıktan sonra:

- [ ] 31.1464 Güncel ana dalı doğrula.
- [ ] 31.1465 Release APK oluştur.
- [ ] 31.1466 Mevcut resmî imzayla imzala.
- [ ] 31.1467 VersionCode artışını koru.
- [ ] 31.1468 APK SHA256 değerini hesapla.
- [ ] 31.1469 Kurulum ve güncelleme uyumluluğunu test et.
- [ ] 31.1470 Türkçe sürüm notlarını hazırla.
- [ ] 31.1471 Güncel GitHub Release oluştur.
- [ ] 31.1472 Güncel APK'yı yükle.
- [ ] 31.1473 İndirme bağlantısını doğrula.
- [ ] 31.1474 Güncelleme Merkezi'nin yeni sürümü doğru algıladığını doğrula.
- [ ] 31.1475 README indirme bağlantısını güncelle.
- [ ] 31.1476 Eski sürüm ve derleme temizliğini tamamla.
- [ ] 31.1478 Depoda yalnızca güncel doğrulanmış dağıtım sürümü ve ona ait geçerli APK dosyaları bulunacak.

## 32. ÇALIŞMA ÖNCELİĞİ · P0

Öncelikler bu kayıtta gruplandı.

**Açık iş** — Önce engelleyici hataları kapat.


P0 — Kritik hatalar

- [ ] 32.1486 1. Derleme hataları.
- [ ] 32.1487 2. Uygulama çökmeleri.
- [ ] 32.1488 3. R8 ve VerifyError.
- [ ] 32.1489 4. Mi Box uyumluluğu.
- [ ] 32.1490 5. Kumanda Menü ve Geri tuşları.
- [ ] 32.1491 6. Fragman oynatma.
- [ ] 32.1492 7. APK imza ve güncelleme sorunları.
- [ ] 32.1493 8. İptal edilen modüllerin temizlenmesi.

P1 — Tasarımlar

- [ ] 32.1497 1. Dokuz referans görselin incelenmesi.
- [ ] 32.1498 2. Mevcut temalara üç yeni tema eklenmesi.
- [ ] 32.1499 3. Mevcut Player'a iki yeni arayüz eklenmesi.
- [ ] 32.1500 4. HayCast arayüzünün yenilenmesi.
- [ ] 32.1501 5. HayBook arayüzünün yenilenmesi.
- [ ] 32.1502 6. PWA kumanda tasarımlarının uygulanması.
- [ ] 32.1503 7. Ortak kurumsal tasarım sistemi.
- [ ] 32.1504 8. Ayarlar ve diğer ekranların uyumlandırılması.

P2 — Eksik özellikler

- [ ] 32.1508 1. Hazır yasal TV ve radyo kaynakları.
- [ ] 32.1509 2. Yayın kalitesi.
- [ ] 32.1510 3. Film ve dizi detayları.
- [ ] 32.1511 4. EPG ve kayıt sistemi.
- [ ] 32.1512 5. Google Drive.
- [ ] 32.1513 6. HayCast bağlantıları.
- [ ] 32.1514 7. PWA kumanda işlevleri.
- [ ] 32.1515 8. HayBook kitap ve sınav sistemi.
- [ ] 32.1516 9. Uygulama yönetimi.
- [ ] 32.1517 10. Gelişmiş özelleştirme.

P3 — Genel kalite

- [ ] 32.1521 1. Bütün işlevsiz ayarların onarılması.
- [ ] 32.1522 2. Sistem genelinde kumanda ve odak kontrolü.
- [ ] 32.1523 3. Performans optimizasyonu.
- [ ] 32.1524 4. Güvenlik.
- [ ] 32.1525 5. Gereksiz kod temizliği.
- [ ] 32.1526 6. Türkçe dil bütünlüğü.

P4 — Test, tanıtım ve yayın

- [ ] 32.1530 1. Bütün işlevsel testler.
- [ ] 32.1531 2. Görsel karşılaştırmalar.
- [ ] 32.1532 3. Güncel APK.
- [ ] 32.1533 4. Tüm bölümlerin gerçek ekran görüntüleri.
- [ ] 32.1534 5. Yeni profesyonel uygulama tanıtımı.
- [ ] 32.1535 6. README ve kullanım kılavuzu.
- [ ] 32.1536 7. Güncel sürümün yayınlanması.
- [ ] 32.1537 8. Eski dalların kaldırılması.
- [ ] 32.1538 9. Eski sürümlerin kaldırılması.
- [ ] 32.1539 10. Eski derleme kayıtlarının kaldırılması.
- [ ] 32.1540 11. Son depo kontrolü.

## 33. KALICI GÖREV TAKİP SİSTEMİ · P4

MASTER_TASK_CHECKLIST.md, PROJECT_STATUS.md ve ROADMAP_MASTER.md.

**Açık iş** — Her yeni kanıtı ilgili satıra işle.

- [x] 33.1546 "docs/MASTER_TASK_CHECKLIST.md" dosyasını oluştur.
- [x] 33.1548 Her görevi ayrı numarayla kaydet.
- [x] 33.1550 Görev adı.
- [x] 33.1551 İlgili bölüm.
- [ ] 33.1552 Hata veya eksik açıklaması.
- [x] 33.1553 Öncelik.
- [ ] 33.1554 Mevcut durum.
- [ ] 33.1555 Yapılan geliştirme.
- [ ] 33.1556 Değiştirilen dosyalar.
- [ ] 33.1557 Test sonucu.
- [ ] 33.1558 Görsel doğrulama.
- [ ] 33.1559 Commit bilgisi.
- [x] 33.1560 PR bilgisi.
- [x] 33.1561 Kalan eksikler.
- [ ] 33.1562 Harici erişim gereksinimleri.
- [x] 33.1564 PROJECT_STATUS.md ve docs/ROADMAP_MASTER.md dosyalarını gerçek proje durumuna göre güncelle.
- [x] 33.1566 Codex oturumu veya kullanım limiti sona erdiğinde sonraki oturum aynı listeden kaldığı yerden devam edebilmeli.
- [ ] 33.1568 Tamamlanmış işleri tekrar yapma.

## 34. NİHAİ TESLİM RAPORU · P4

#11 ve PROJECT_STATUS.md ara sonuçları içeriyor.

**Açık iş** — APK, imza ve cihaz sonuçları sonrası nihai rapor.

- [ ] 34.1574 Bütün çalışma sonunda Türkçe ve ayrıntılı rapor oluştur.

Raporda şu bilgiler bulunacak:

- [ ] 34.1578 Düzeltilen hatalar.
- [ ] 34.1579 Tamamlanan eksikler.
- [ ] 34.1580 Eklenen üç yeni tema.
- [ ] 34.1581 Eklenen iki yeni HayPlayer arayüzü.
- [ ] 34.1582 Yenilenen HayCast.
- [ ] 34.1583 Yenilenen HayBook.
- [ ] 34.1584 Yeni PWA tasarımları.
- [ ] 34.1585 Eklenen diğer özellikler.
- [ ] 34.1586 Kaldırılan modüller.
- [ ] 34.1587 Temizlenen kaynak kodları.
- [ ] 34.1588 Performans iyileştirmeleri.
- [ ] 34.1589 Başarılı testler.
- [ ] 34.1590 Başarısız testler.
- [ ] 34.1591 Gerçek cihaz testleri.
- [ ] 34.1592 Doğrulanamayan özellikler.
- [ ] 34.1593 Güncel ekran görüntüleri.
- [ ] 34.1594 Güncel APK sürümü.
- [ ] 34.1595 APK imza durumu.
- [ ] 34.1596 Güncel APK indirme bağlantısı.
- [ ] 34.1597 Ana dalın durumu.
- [ ] 34.1598 Kaldırılan eski dalların sayısı.
- [ ] 34.1599 Kaldırılan eski sürümlerin sayısı.
- [ ] 34.1600 Kaldırılan eski derlemelerin sayısı.
- [ ] 34.1601 Kaldırılan eski artifact dosyaları.
- [ ] 34.1602 Kalan işler ve gerçek engeller.

KESİN SON TALİMAT

- [ ] 34.1608 1. Mevcut çalışan özellikleri bozma.
- [ ] 34.1609 2. Mevcut temaları kaldırma.
- [ ] 34.1610 3. Mevcut temalara üç yeni tema ekle.
- [ ] 34.1611 4. Mevcut Player arayüzünü kaldırma.
- [ ] 34.1612 5. Mevcut Player'a iki yeni seçilebilir arayüz ekle.
- [ ] 34.1613 6. HayCast ve HayBook arayüzlerini referans görsellere göre yenile.
- [ ] 34.1614 7. Yeni PWA kumanda tasarımlarını uygula.
- [ ] 34.1615 8. HayFeed, HayUniverse ve HayLife'ı tamamen kaldır.
- [ ] 34.1616 9. Bütün gerçek hataları düzelt.
- [ ] 34.1617 10. Eksik işlevleri tamamla.
- [ ] 34.1618 11. İşlevsiz buton veya ayar bırakma.
- [ ] 34.1619 12. Test edilmemiş özelliği doğrulandı olarak gösterme.
- [ ] 34.1620 13. Referans görselleri gerçek arayüzlere dönüştür.
- [ ] 34.1621 14. Güncel uygulamanın bütün bölümlerinin gerçek ekran görüntülerini oluştur.
- [ ] 34.1622 15. Profesyonel güncel uygulama tanıtımını hazırla.
- [ ] 34.1623 16. Doğrulanan bütün çalışmaları ana dala aktar.
- [ ] 34.1624 17. Yeni imzalı APK'yı oluştur ve yayınla.
- [ ] 34.1625 18. Yeni sürüm doğrulandıktan sonra GitHub'daki eski dalları, eski sürümleri, eski APK'ları, eski derleme kayıtlarını ve geçersiz görselleri kaldır.
- [ ] 34.1626 19. Güncel kaynak kodlarını, imzayı ve kullanıcı verilerini koru.
- [ ] 34.1627 20. Yalnızca güncel, düzenli ve doğrulanmış proje yapısını bırak.
- [ ] 34.1629 Sadece yapılacaklar listesi oluşturup durma. Her görevi doğrudan gerçekleştir.
- [ ] 34.1631 Bir görev harici hesap, yetki veya fiziksel cihaz eksikliği nedeniyle tamamlanamıyorsa engeli açıkça belgele ve yapılabilen diğer görevlere devam et.
- [ ] 34.1633 HayalOS Launcher'ın bütün bölümleri referans tasarımlara uyumlu, profesyonel, özgün, hızlı, kararlı, güvenli, Türkçe ve kumanda uyumlu hale gelene kadar bütün uygulanabilir görevleri tamamla.
