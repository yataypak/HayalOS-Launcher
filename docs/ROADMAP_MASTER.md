# HayalOS Launcher — Açık Eksikler ve İyileştirme Listesi

**[Ana dal durumu ve kalan 19 iş](KALAN_ISLER.md)** · #10 ve #11 ana dala aktarıldı. #152 imzalı pakette gömülü fragman testi geçmedi.

## [PR #11](https://github.com/yataypak/HayalOS-Launcher/pull/11) · [34 bölümde görevler](MASTER_TASK_CHECKLIST.md)

- `55dd0f2` sürümü #10 çalışmasını içeriyor. Klasik görünüm korunuyor. Cinema Glass ve Canlı Merkez ayrı seçiliyor. Kitap geçmişi etiketi ve geç dönen röle yanıtları düzeltildi.
- [PWA v71 galerisi](screenshots/pwa-v71/) 12 Chromium görüntüsü içerir. Üç kumanda görünümü, iki yönlü WebRTC ve dokunma hareketleri test sunucusunda geçti. Fiziksel TV ve telefon testi bekliyor.
- 42 kaynak denetimi ve 7 Python testi geçti. [GitHub kontrolleri](https://github.com/yataypak/HayalOS-Launcher/pull/11/checks) imzalı Android çalıştırması dahil ayrıca izlenmeli. Önceki sürümde YouTube gömülü oynatmayı reddetti.
- Öncelik Android çalıştırma, iki cihazda eşleştirme ve oynatma, ardından imzalı güncelleme. Yeni sürüm doğrulanmadan eski paketler ve dallar korunur.

**Kalıcı kapsam kararı** • [HayFeed tamamen kaldırıldı](MASTER_TASK_CHECKLIST.md). Son kullanıcı talimatı önceki geliştirme listesinin 15. bölümünü ve 26. bölümdeki ilgili işi iptal eder. Eski yedeklerden veya isteğe bağlı modüllerden geri getirmeyin.

[26 bölüm ve 105 başlık için takip](MASTER_GELISTIRME_TAKIBI.md) · [PR #8](https://github.com/yataypak/HayalOS-Launcher/pull/8)

- [ ] Üç yeni temada kumanda odağını, küçük ekran önizlemesini ve kayıtlı seçimleri cihazda doğrula.
- [ ] İmzalı Android 13 testinde film ve dizi ilerlemesi, HayCast ve HayPlayer geçmeden APK yayımlama.
- [ ] Yayın izinlerini kanal ve adres bazında belgele. Üretim PWA sürümünü ve fiziksel uçları doğrula.

## Geçerli ürün kapsamı

HayFeed, HayLife ve HayUniverse kaldırıldı. Eski ayarları geri getirirken bu rotaları tekrar açma. HayBook, HayPlayer ve HayCast çalışmaya devam eder.

- [ ] Film ve dizi oynatma testlerini izinli yayıncı kaynaklarıyla doğrula. YouTube 101/150 engelini başarı sayma.
- [ ] Ayarlar Merkezi’nde 29 konu başlığının mevcut işlevlerle eşleştirmesini tamamla. TV’de uzun listelerde odak dönüşü ile dikey telefonda Geri davranışını kontrol et.
- [ ] 23 tema için gerçek cihaz kontrastı, yazı kesilmesi ve düşük RAM ölçümleri al.
- [ ] [Tanıtım paketindeki](promotion/README_TR.md) görselleri kararlı sürümden önce yenile. Alan adı yetkisi ile yayın iznini ayrı kontrol et.

## HayalOS-Launcher cihaz doğrulaması

- [ ] Fiziksel ARM32 ve ARM64 TV’de evrenselden cihaza özel APK’ya güncellemeyi, HayCast yayını, OCR ve çevrimdışı çeviriyi doğrula.
- [ ] İki ardışık imzalı V2 sürümüyle fiziksel TV'de zamanlanmış denetimi, kesilen indirmeyi ve kullanıcı onaylı kurulumu doğrula. [Kurulum adımları](GEMINI_V2_UPDATES.md)
- [ ] Yeni 10 adımlı kurulum sihirbazı, 10 aşamalı Compose maskot (reduced-motion / düşük RAM Mi Stick), gerçek `hayalos-components-v1` metadata + HTTP `206 Content-Range` / `.part.sha256` devamlı indirme kuyruğu, YouTube `153`/`101`/`150` fragman kurtarma + `BackHandler` tam ekran kontrol çubuğu, **14 kategorili** canlı mini önizlemeli birleşik ana ekran düzenleyicisi, ayarlar genel araması ve büyütülebilir çevrimdışı rehberi fiziksel TV/telefon/Fire TV cihazlarında doğrula.
- [ ] Gerçek cihazda Play Protect uyarısının durumunu test et ve gerekirse `docs/PLAY_PROTECT_AUDIT.md` metniyle resmi itiraz sürecini başlat.

> Bu belge yalnızca henüz tamamlanmamış, cihazda doğrulanmamış veya daha iyi hale getirilmesi gereken işleri içerir. Tamamlanmış işler görev listesine eklenmez.
> Repo: `yataypak/HayalOS-Launcher` · Çalışma tabanı: `main` (PR #11 birleştirildi)
> Sohbetler arası devam kaydı: [PROJECT_STATUS.md](../PROJECT_STATUS.md)

## Çalışma kuralları

- Önce mevcut kodu ve en son commit'i incele; zaten çalışan özelliği yeniden yapma.
- Kullanıcının onayladığı ana ekran ve tema görünümünü koru.
- Her maddeyi ancak kod, başarılı ilgili Actions derlemesi ve mümkünse gerçek cihaz testiyle doğrulandıktan sonra kapat.
- Derleme ve gerçek cihaz testini ayrı kaydet.
- TV kumandası/D-pad, gamepad, fare ve dokunmatik desteğini ilgili tüm ekranlarda denetle.
- Açık kaynak entegrasyonlarında lisans ve atıf şartlarına uy; lisanssız ROM/oyun varlıklarını gömme.
- Büyük değişiklikleri önce ayrı dalda dene; doğrulamadan `main` dalına alma.

## 1. Ana ekran — kalan denetim ve iyileştirmeler

- [ ] Poster/afiş eşleştirmelerinin gerçek içerikle doğruluğunu kontrol et; yanlış başlık/poster eşleşmelerini ve boş görselleri azalt.
- [ ] 15 poster/banner rotasyonunun sıralı çalışmasını ve 2–3 dakikalık geçiş davranışını doğrula.
- [ ] Netflix, Prime Video, YouTube, Disney+, Exxen, Stremio, TVMate ve diğer desteklenen uygulamalardan alınan içeriklerin gerçek kaynak/erişim durumunu denetle; desteklenmeyen uygulama için sahte içerik gösterme.
- [ ] Film, dizi ve kanal raflarının veri kaynaklarının birbirine karışmadığını doğrula.
- [ ] Dock ve kısayollarda TV kumandası odak sırası, odak kaybı ve yatay/dikey ekran taşmalarını düzelt.
- [ ] Ana ekranı TV, TV Box, tablet ve telefon boyutlarında görsel olarak test et; yalnızca gerçek sorunları düzelt.

## 2. Tema ve görsel tutarlılık — yalnızca kalan farklar

- [ ] Ana tema ve diğer temalarda dock renk paletinin kart, çerçeve, poster, raf ve kategori yüzeyleriyle tutarlılığını kontrol et; uyumsuz kalan alanları düzelt.
- [ ] 15 yeni Signature varyantını ana tema ile TV/telefon ekran görüntüsü ve kontrast açısından karşılaştır; Light ve dört takım rengini ayrıca doğrula.
- [ ] Tüm temalarda kumanda odak görünürlüğü, kontrast ve erişilebilirliği denetle.
- [ ] Tema değişiminde renklerin/tercihlerin kaydedilmesini ve yeniden açılışta korunmasını test et.

## 3. HayPlayer / IPTV — kalan işlev ve cihaz testleri

### Hazır TV ve radyo — yüksek öncelik ([#9](https://github.com/yataypak/HayalOS-Launcher/issues/9))

- [ ] 144 TV / 690 radyo kayıtlı mevcut topluluk kataloğunu yayıncı bazında teknik ve lisans yönünden denetle. Lisanslı olarak doğrulanmamış kaydı izinli diye etiketleme.
- [ ] Resmi yayıncı API/SDK, izinli HTTPS HLS/DASH ve ses akışları için yayıncı onayı/kanıtı, bölge, logo ve EPG haklarını kaydet; resmi uygulama bağlantılarını gömülü oynatmadan ayrı tut.
- [ ] İmzalı hazır katalog, geri çekme/karantina, güvenli arka plan güncellemesi ve kaynak başına gerçek yayın sağlığı doğrulamasını tamamla. Kullanıcı M3U, IP veya hesap girmek zorunda kalmasın; manuel kaynaklar ayrı kalsın.
- [ ] Media3 uyarlanabilir kalite, gerçek çözünürlük/bitrate, başlangıç ve kanal geçiş süresi p50/p95, yeniden tamponlama ve radyo ses kalitesi ölçümlerini Android 9 Mi Box, Android 13 ve ARM32/ARM64 cihazlarda doğrula.
- [ ] TRT, ATV, Kanal D, Show TV, Star, NOW, TV8, ulusal/yerel ve tematik TV; TRT, Kral, Power, Süper FM, Metro FM ve yerel radyolar için izin kanıtı ve gerçek oynatma sonuçlarını kaydet. Play Store uygulaması veya halka açık bağlantı tek başına izin değildir. [Araştırma ve doğrulama notları](READY_TV_RADIO_AUDIT.md)


- [ ] TV, Film, Dizi ve Radyo modlarında kanal/içerik/bölüm geçiş davranışlarını gerçek kaynaklarla doğrula.
- [ ] D-pad, OK, geri tuşu ve dokunmatik hareketlerinin çakışmadan çalışmasını tamamla.
- [ ] Kontrollerin otomatik gizlenmesi, oynatıcıdan çıkış ve arka plan sesinin durması sorunlarını doğrula.
- [ ] EPG'nin kaynaklardan düzenli alınmasını, kanal eşleştirmesini ve mevcut/sonraki program bilgisini doğrula.
- [ ] EPG çekmecesi, PiP, alt kontrol satırı, araçlar ve kütüphane çekmecelerinin odak/yerleşim sorunlarını gider.
- [ ] M3U/M8U, Xtream, JSON, URL ve dosya kaynaklarını ekleme, düzenleme, yenileme ve silme akışlarını test et.
- [ ] Ses, altyazı, kalite, hız, sessiz, ileri/geri ve ses seviyesi kontrollerinin gerçek oynatma sırasında çalıştığını doğrula.
- [ ] Yatay/dikey ekranda kanal listesi, kategori ve kontrollerin çakışmasını gider.
- [ ] IPTV ayarlarını tek tek denetle; yalnızca eksik veya çalışmayan ayarları ekle/düzelt. Hedeflenen 100 ayar sayısını göstermelik kontrollerle doldurma.
- [ ] Farklı IPTV kaynakları ve ağ koşullarında TV/Box/telefon testi yap.

## 4. HayBook — dijital kütüphane

- [ ] HayBook kitaplık, sesli okuma, çeviri, sınav ve odak dönüşünü doğrula.
- [ ] HayBook’un İndirilenler ve Okumaya Devam Et raflarını gerçek dosya, transfer ve çevrimiçi kaynaklarla karşılaştır.

## 5. HayCast — bağlantı ve dosya merkezi

- [ ] Android dosya seçicisi ve desteklenen USB sağlayıcıları; video/sesin HayPlayer'a aktarımı, belge açma, izin reddi ve dosya kaldırılması senaryoları.
- [ ] Kumanda, bağlantı, ekran paylaşımı ve aktarımın fiziksel cihaz testleri; onaylı İmparator tasarımının uygulanması.
- [ ] v72 HayCast PWA kurulum istemi ve çevrimdışı önbellek davranışının gerçek HTTPS telefon/tarayıcı üzerinde doğrulanması.
- [ ] HayStore ve yerleşik Oyun Merkezi artık kapsam dışı; yeni geliştirme yapılmaz.

## 6. Ayarlar — eksik/çalışmayan kontroller

- [ ] Ayar ekranlarını bölüm bölüm denetle; aynı ayarın birden fazla yerde görünmesini önle.
- [ ] Her ayarın gerçekten ilgili davranışı değiştirdiğini ve uygulama yeniden açıldığında korunduğunu test et.
- [ ] İlk açılış izinleri ve bildirim izinlerinin açıklama/izin akışını doğrula.
- [ ] Mi Box, Mi Stick, Google TV, Fire TV ve telefonda İzinler ve Sistem Erişimleri merkezi alternatif ayar yönlendirmelerini, 10 kategori filtresini, varsayılan launcher davranışını ve ayarlanabilir kumanda basış/tekrar süreleri ile profil JSON içe/dışa aktarımını gerçek cihazlarda doğrula.
- [ ] Açık Uygulamalar ekranında kullanım süresi, korumalı sistem uygulaması uyarısı, çoklu seçim ve Performans Laboratuvarı (`Hafif`/`Dengeli`/`Yüksek kalite`) ile Coil önbellek/ses/HDR/ağ/odak/güvenli mod/anonim rapor panellerini gerçek cihazda doğrula.
- [ ] Doğrudan Google Drive API v3 yedekleme için Google Cloud Console üzerinde Android OAuth Client ID + SHA-1 (`HAYALOS_GOOGLE_DRIVE_OAUTH_CLIENT_ID`) ve isteğe bağlı özel Google Cast Receiver (`HAYALOS_GOOGLE_CAST_RECEIVER_ID`) konsol yapılandırmalarını tamamla (`docs/MASTER_AUDIT_AND_CLOUD_SETUP.md`).
- [ ] `AdhanPlaybackService` + HayPlayer + HayBook TTS arasında `HayalAudioFocusCoordinator` geçişlerini, önizleme profil kapatmasını (`SilentLiveCardPreview`), `LocalDisplayScale` TV overscan boşluklarını ve çökme sonrası Güvenli Başlangıç kurtarma / 30 sn temiz açılış sıfırlamasını gerçek cihazda test et.
- [ ] Geliştirici odak HUD katmanında fiziksel ve HayCast yön/ses/kanal tuşlarının düşürülmeden çalıştığını, ayrık komut dedup sayacını, `HayalComponents` SHA-256/API/kurulum geçmişi ve `HayalBackgroundTasks` bayat kilit kurtarmasını cihaz üzerinde doğrula.
- [ ] Bildirim merkezinde okundu/okunmadı rozeti, uygulama filtresi ve uygulama bazlı sessize alma davranışını gerçek bildirim dinleyici bağlantısıyla test et.
- [ ] Kullanılmayan veya artık başka bölüme taşınmış eski ayar kalıntılarını temizle.
- [ ] Kaldırılması kararlaştırılmış Su Asistanı ve Web Browser menülerini geri ekleme.

## 7. Güncelleme ve yayın — kalan doğrulamalar

- [ ] Güncelleme kataloğunun doğru kanal için en yeni sürümü bulduğunu canlı GitHub Releases verisiyle doğrula.
- [ ] HTTP 404, eksik artifact ve bir sürüm geriden görünme senaryolarını tekrar test et.
- [ ] İndirilen APK'nın FileProvider/kurulum oturumuna doğru aktarıldığını Android 13 cihazda doğrula.
- [ ] Kalıcı release imzasıyla mevcut kurulum üzerine güncelleme ve temiz kurulum testi yap.
- [ ] Her yayın için APK ve ZIP artifact'lerinin gerçekten üretildiğini ve erişilebilir olduğunu doğrula.
- [ ] Türkçe sürüm notlarının doğru sürümle eşleştiğini kontrol et.

## 8. Genel kalite ve uyumluluk

- [ ] Android 8+ sürümlerinde derleme/çalışma uyumluluğunu doğrula.
- [ ] Android 13 / Xiaomi 22101316I üzerinde açılış, gezinme, HayPlayer, HayBook ve HayCast testlerini yap.
- [ ] Android TV/Google TV/TV Box, tablet ve telefon için regresyon testleri uygula.
- [ ] Çökme, ANR, bellek tüketimi, ilk açılış ve içerik yükleme performansını ölç; sorunları düzelt.
- [ ] Ağ yok, API hatası, bozuk liste, izin reddi ve depolama dolu senaryolarını test et.
- [ ] Erişilebilir odak, metin boyutu, kontrast ve uzaktan kullanım sorunlarını gider.

## Öncelik

1. HayBook ve HayCast: güncel merkezlerin cihaz ve kumanda doğrulaması (v72 PWA canlı Cloudflare `wrangler deploy` ve Google Cast gerçek alıcı testi dahil).
2. HayPlayer: oynatma, EPG, kumanda/dokunmatik ve gerçek kaynak testleri (Nuvio JS ve QuickJS kalıcı olarak kaldırıldı).
3. HayCast: yerel medya ve dosya erişimi.
4. Ana ekran: poster ve uygulama kataloglarının doğruluğu, dock/odak regresyonu.
5. Ayarlar: eksik ve çalışmayan kontroller.
6. Güncelleme ve yayın: gerçek cihazda son kurulum doğrulaması.
7. Genel kalite: Android sürümleri ve farklı ekranlarda regresyon.

## Görev kapatma kaydı

Her kapatılan iş için `PROJECT_STATUS.md` içine yalnızca kısa kanıt kaydı ekle: değişiklik, commit SHA, Actions run sonucu, APK/ZIP ve gerçek cihaz testi. Tamamlanan madde bu açık işler listesinden kaldırılır. *(24 Aralık 2026 güncel yerel doğrulama: **107/107** JVM testi (`17 XML`), Debug + AndroidTest APK, `compile_applet`, **43/43** regresyon denetimi, **63** PWA v72 kontrolü, **5/5** katalog testi, **5/5** `test_release_ui.py` testi, **1/1** Node relay testi ve `:speechcomponent:lintDebug` **0 `Aligned16KB` uyarısı** geçti. `vosk-android:0.3.75`/`jna:5.18.1` + `useLegacyPackaging = false`, Pixel Launcher ANR koruması, `:app` gerçek Lint uyarı düzeltmeleri ve `catalog.json` tekilleştirme (`852 → 730`, `0` mükerrer grup) tamamlandı. Fiziksel cihaz/harici erişim listesi: [FINAL_DEVICE_TESTS.md](FINAL_DEVICE_TESTS.md).)*

- [ ] İsteğe bağlı imzalı ses tanıma, çeviri, OCR ve PDF (`HayalOS-PDF.apk`) paketlerinin gerçek cihazda kurulum, iptal, kaldırma, yeniden kurulum ve ana APK güncellemesiyle uyumluluğunu doğrula; temel APK'da Vosk/PDFBox/QuickJS yerel kütüphanelerinin kalmadığını cihazda ölç.

- [ ] Birleştirilmiş ABI/isteğe bağlı motorlar, JP2 JPEG2000 R8 bağımlılığı ve açık depo anahtarsız güncelleme akışını CI + fiziksel cihazlarda doğrula; eski depo ve imza sistemini geri getirme.
