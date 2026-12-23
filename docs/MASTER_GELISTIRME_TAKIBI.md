# HayalOS geliştirme takibi

[PR #8](https://github.com/yataypak/HayalOS-Launcher/pull/8) · [İncelenen kod ve değişen dosyalar](https://github.com/yataypak/HayalOS-Launcher/commit/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1)

Bu tablo 365 kutuyu kaynak kodu ve eldeki test kayıtlarıyla eşleştirir. Bölüm bağlantıları inceleme noktalarıdır. Geçmişte tamamlanmış işleri bu değişiklikte yeniden yapılmış saymaz. Yarım kaldı sınıfı kanıtı eksik işleri de içerir. Cihaz bekleyen kayıtlar kod düzeyinde adaydır. Önceki imzalı çalıştırma #127, yeni sürümün sonucu değildir.

Üç ek tema bu 365 kutunun dışındadır. Kutup Işıkları, Bakır Atlas ve Gece Sedefi için Themes.kt, SignatureBackdrop.kt, HayalSetup.kt ve UnifiedHomeThemeTest.kt değişti. Launcher denetimleri geçti. TV ve mobil görsel onay bekliyor.

Doğrulama dosyaları [Launcher](../scripts/check_launcher_regressions.py), [PWA](../scripts/test_haycast_browser.py), [aktarım](../scripts/test_haycast_relay.mjs), [sürüm notları](../scripts/test-release-notes.sh), [katalog](../scripts/test_audit_ready_catalog.py) ve [ekran okuma](../scripts/test_release_ui.py).

- Yarım kaldı — 123
- Hatalı — 4
- Geliştirildi ancak cihaz testi bekliyor — 208
- Harici izin veya yapılandırma gerekiyor — 22
- Tamamlandı ve doğrulandı — 5
- Henüz başlanmadı — 3

## 2. Öncelikli kritik hatalar

[HayalMediaDetailDialog](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/HayalMediaDetailDialog.kt) · [HayalTrailerSupport](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/HayalTrailerSupport.kt) · [HayTvPlayer](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/HayTvPlayer.kt) · [LauncherMenuRoutingPolicy](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/LauncherMenuRoutingPolicy.kt)

| No | İş | Durum | Kanıt veya bekleyen kontrol |
|---|---|---|---|
| 2.1 | Android 13 çalışma zamanı FATAL EXCEPTION hatasının tam stack trace kaydını incele ve kök nedenini düzelt. | Yarım kaldı | #127 • UIAutomator childNafCheck. Yeni XML okuma ve hata kaydı için 2 test geçti. Android 13 tekrarı gerekli. |
| 2.2 | HayPlayer ve HayCast R8/ProGuard kaynaklı VerifyError, NullPointerException ve register uyuşmazlıklarını kontrol et. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 2.3 | Film fragmanlarının açılmaması veya hemen durması sorununu çöz. | Hatalı | #127 • YouTube 101/150. Film ilerlemesi kanıtlanmadı. |
| 2.4 | Dizi fragmanlarının açılmaması sorununu çöz. | Hatalı | #127 • Dizi oynatma ilerlemesi doğrulanamadı. |
| 2.5 | YouTube 101/150 ve VIDEO_NOT_PLAYABLE_IN_EMBEDDED_PLAYER hatalarını platform kurallarına uygun yönet. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 2.6 | Gömülü oynatmaya izin verilen alternatif resmî fragmanları bulabilen kaynak sistemi oluştur. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 2.7 | Fragman oynatmayı HayalOS içinde gerçekleştir. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 2.8 | HayCast imzalı Android 13 çalışma zamanı testini tamamla. | Geliştirildi ancak cihaz testi bekliyor | #127 • HayCast adımı geçti. Güncel imzalı APK tekrar sınanmalı. |
| 2.9 | Mi Box Menü ve Geri tuşlarının algılanmaması sorununu düzelt. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 2.10 | Kumanda odak kaybı, yanlış odak sıralaması ve görünmeyen odak çerçevelerini düzelt. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 2.11 | Arka planda istem dışı yayın oynatılması sorununu gider. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 2.12 | Bellek sızıntılarını, ANR ve beklenmeyen çökmeleri incele. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |

## 3. Launcher ana sayfa tasarımı

[TvHome](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/TvHome.kt) · [UnifiedHomeThemeTest](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/androidTest/java/com/hayalos/launcher/UnifiedHomeThemeTest.kt)

| No | İş | Durum | Kanıt veya bekleyen kontrol |
|---|---|---|---|
| 3.1 | Mevcut ana sayfanın tasarımını bozmadan daha kurumsal, modern ve profesyonel görünüm sağla. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 3.2 | Gereksiz boşlukları, orantısız kartları ve hizalama hatalarını düzelt. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 3.3 | Üst menü, raflar, kartlar ve dock arasında görsel bütünlük oluştur. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 3.4 | Sağ alttaki gereksiz ayarlar butonunu kaldır. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 3.5 | Dock menüyü tam genişlikte kullan. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 3.6 | Varsayılan raf sıralaması Film → Dizi → TV → Radyo olsun. | Geliştirildi ancak cihaz testi bekliyor | UnifiedHomeThemeTest raf sırası ve sıfırlamayı sınar. |
| 3.7 | Kullanıcı bütün rafları taşıyabilsin, gizleyebilsin, kaldırabilsin ve yeniden ekleyebilsin. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 3.8 | Film ve dizi raflarının içerik çekmeme sorunlarını gider. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 3.9 | TV ve radyo raflarının birbirine karışmasını engelle. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 3.10 | İzlemeye Devam Et kartlarını gerçek izleme geçmişiyle eşleştir. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 3.11 | İzlemeye Devam Et alanında 3×2 düzeni destekle. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 3.12 | Raf içeriklerinin belirlenen aralıklarla arka planda yenilenmesini sağla. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 3.13 | Kategori isimlerinin kesilmesini ve taşmasını engelle. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 3.14 | TV kategorilerini yatay, tür ve ülke bazlı düzenle. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 3.15 | Düşük donanımlı TV cihazlarında akıcı kaydırma ve animasyon sağla. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |

## 4. Üst menü ve widget sistemi

[Widgets](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/Widgets.kt) · [ArtWidgetComponents](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/ArtWidgetComponents.kt) · [TvHome](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/TvHome.kt)

| No | İş | Durum | Kanıt veya bekleyen kontrol |
|---|---|---|---|
| 4.1 | Saat, tarih, hava durumu, namaz vakitleri, bildirim, Wi-Fi ve ses bileşenlerini eksiksiz kontrol et. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 4.2 | Saat için 50'den fazla kullanılabilir görünüm seçeneği oluştur veya mevcut seçenekleri tamamla. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 4.3 | Gün adı ve tarih gösterimini düzenle. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 4.4 | Hava durumunda güneş, yağmur, kar, dolu, rüzgâr ve bulut animasyonları ekle. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 4.5 | Namaz vakitlerinin ekrana eksiksiz sığmasını sağla. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 4.6 | Ezan açma/kapatma ve bir dakika önce bildirim seçeneklerini doğrula. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 4.7 | İkon halkalarını isteğe bağlı açma/kapatma ayarı ekle. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 4.8 | Widget sıralama, gizleme, ekleme ve kaldırma işlevlerini tamamla. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 4.9 | Kaldırılan widget'ların eski yedeklerden yeniden etkinleşmesini engelle. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 4.10 | Döviz barı gibi daha önce kaldırılması istenen bileşenleri izinsiz geri getirme. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 4.11 | Uzun basarak widget ve üst menü düzenleme ekranlarına erişim sağla. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |

## 5. Gelişmiş özelleştirme sistemi

[ThemeElementAppearance](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/ThemeElementAppearance.kt) · [TopIconAppearance](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/TopIconAppearance.kt) · [Advanced](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/Advanced.kt)

| No | İş | Durum | Kanıt veya bekleyen kontrol |
|---|---|---|---|
| 5.1 | Renk ve renk paleti | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 5.2 | Şekil ve köşe yuvarlaklığı | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 5.3 | Genişlik ve yükseklik | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 5.4 | İkon boyutu ve aralıkları | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 5.5 | Saydamlık | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 5.6 | Cam efekti ve bulanıklık | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 5.7 | Gölge | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 5.8 | Işık ve parlama | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 5.9 | Kenarlık ve çerçeve | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 5.10 | Animasyon türü ve hızı | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 5.11 | Yazı tipi, boyutu, kalınlığı ve rengi | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 5.12 | Hazır ikon paketleri | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 5.13 | Hazır arka planlar | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 5.14 | Hazır çerçeveler | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 5.15 | Odaklanma görünümü | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 5.16 | Canlı ön izleme | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 5.17 | Varsayılana döndürme | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 5.18 | Ayarları kaydetme ve geri yükleme | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |

## 6. Tema ve görünüm merkezi

[Themes](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/Themes.kt) · [SignatureBackdrop](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/SignatureBackdrop.kt) · [HayalSetup](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/HayalSetup.kt) · [UnifiedHomeThemeTest](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/androidTest/java/com/hayalos/launcher/UnifiedHomeThemeTest.kt)

| No | İş | Durum | Kanıt veya bekleyen kontrol |
|---|---|---|---|
| 6.1 | Ana temanın mevcut yerleşimini koru. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 6.2 | Bütün temalar aynı bileşen düzenini kullansın. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 6.3 | Tema, widget, ikon ve duvar kâğıdı düzenleyicilerini birleşik sekmeli merkezde tamamla. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 6.4 | HayPlayer, HayCast, HayFeed, HayBook, Uygulamalar ve Ayarlar aynı tasarım dilini kullansın. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 6.5 | Dark, Light, Doğa, Aşk, İslami, Uzay, Teknoloji, Sanat, Hayvanlar, Takımlar, Tarih, Mistik, Gün Batımı ve Sahil temalarını kontrol et. | Yarım kaldı | Eski 16 kimlik korundu. Mistik adıyla ayrı tema bulunamadı. |
| 6.6 | Temaya uygun gerçek arka planlar, renk paletleri ve ikon stilleri kullan. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 6.7 | Tema değişiminde kullanıcı ayarlarının kaybolmasını engelle. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 6.8 | Cam Etiket temasında renklerin dock paletiyle uyumunu sağla. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 6.9 | Logo ve uygulama ikonlarının güncel HayalOS marka kimliğiyle uyumunu kontrol et. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 6.10 | Eski logo ve marka kalıntılarını temizle. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 6.11 | Temaların TV ve mobil ekranlarda tam ekran görünmesini sağla. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |

## 7. Film ve dizi bilgi pencereleri

[HayalMediaDetailDialog](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/HayalMediaDetailDialog.kt) · [HayalDetailDiscovery](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/HayalDetailDiscovery.kt)

| No | İş | Durum | Kanıt veya bekleyen kontrol |
|---|---|---|---|
| 7.1 | Mevcut orantısız bilgi pencerelerini daha şık ve düzenli hâle getir. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 7.2 | Poster, arka plan ve içerik bilgilerini dengeli yerleştir. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 7.3 | IMDb puanı, tür, yıl, süre, oyuncular, yönetmen ve açıklama göster. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 7.4 | Mevcut ses dili ve altyazı bilgilerini göster. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 7.5 | Dizi sezon ve bölüm seçimini ekle veya düzelt. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 7.6 | Fragman oynatıcıyı bilgi penceresiyle bütünleştir. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 7.7 | Fragman açılır açılmaz durmamalı. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 7.8 | YouTube uygulamasına zorunlu yönlendirme yapma. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 7.9 | İzle, Devam Et, Favoriye Ekle ve Fragman butonlarını işlevsel yap. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 7.10 | İçerik sağlayıcısını açıkça göster. | Harici izin veya yapılandırma gerekiyor | İzin, cihaz veya yapılandırma gerekli. |
| 7.11 | Yetkili yayın kaynaklarını kullan. | Harici izin veya yapılandırma gerekiyor | İzin, cihaz veya yapılandırma gerekli. |
| 7.12 | Eksik poster ve bilgiler için düzgün yedek görünüm oluştur. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 7.13 | Kumanda odağını bütün butonlarda doğrula. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |

## 8. HayPlayer arayüzü

[HayTvPlayer](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/HayTvPlayer.kt) · [Iptv](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/Iptv.kt)

| No | İş | Durum | Kanıt veya bekleyen kontrol |
|---|---|---|---|
| 8.1 | Tek ve tam ekran oynatıcı mimarisini koru. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 8.2 | Eski oynatıcı kalıntılarını ve çift oynatıcı sistemlerini temizle. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 8.3 | Mevcut kontrol yerleşimini koruyarak daha ince ve profesyonel tasarım oluştur. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 8.4 | Üst sağdaki üç butonu sağ kenara uygun şekilde hizala. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 8.5 | Sol üst logonun yüksekliğini azaltıp yatay oranını iyileştir. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 8.6 | Kanal listelerini yarı saydam, yatay ve kaydırılabilir yap. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 8.7 | Üst kategori şeridini ince ve düzenli tut. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 8.8 | EPG penceresini daha ince, şık ve saydam yap. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 8.9 | Kanal logosu, şu anki program ve sonraki program bilgilerini göster. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 8.10 | Alt kontrol butonlarının taşmasını engelle. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 8.11 | Telefon yatay modunda kategori ve kanal listelerinin üst üste binmesini engelle. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 8.12 | Favori TV ve Favori Radyo bölümlerini ayrı tut. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 8.13 | Araçlar ve Kütüphanem alanlarını uygun alt kontrol bölümünde konumlandır. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 8.14 | Menülerin açılıp kapanmasını ve otomatik gizlenmesini düzelt. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |

## 9. HayPlayer kontrol sistemi

[HayTvPlayer](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/HayTvPlayer.kt)

| No | İş | Durum | Kanıt veya bekleyen kontrol |
|---|---|---|---|
| 9.1 | Menü kapalıyken yukarı/aşağı tuşları kanal değiştirsin. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 9.2 | Menü kapalıyken sağ/sol tuşları uygun içeriklerde ileri/geri sarsın. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 9.3 | Menü açıkken yön tuşları arayüzde dolaşsın. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 9.4 | OK tuşu oynatıcı kontrollerini açıp kapatsın. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 9.5 | Kumanda ile kanal değiştirme eksiksiz çalışsın. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 9.6 | Dokunmatik kaydırmayla kanal değiştirme hatasını gider. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 9.7 | İlk üç kanaldan sonra başa dönme sorununu düzelt. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 9.8 | Sol dikey kaydırma parlaklığı, sağ dikey kaydırma sesi değiştirsin. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 9.9 | Çift dokunmayla ileri/geri sarma çalışsın. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 9.10 | Ses artırma, azaltma ve sessize alma butonları çalışsın. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 9.11 | Kontrol kilidi bütün dokunmatik hareketleri kapsasın. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 9.12 | Klavye gereksiz yere otomatik açılmasın. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 9.13 | Üst ve alt butonlarda kumanda odağı görünür olsun. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 9.14 | Menü kapanınca odak doğru alana dönsün. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |

## 10. Hazır TV ve radyo yayınları

[Iptv](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/Iptv.kt) · [audit_ready_catalog.py](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/scripts/audit_ready_catalog.py) · [turkiye_catalog.py](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/scripts/turkiye_catalog.py)

| No | İş | Durum | Kanıt veya bekleyen kontrol |
|---|---|---|---|
| 10.1 | Türkiye'deki ve uluslararası erişime açık resmî TV ve radyo yayınlarını araştır. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 10.2 | Yayıncıların resmî internet yayınları, izinli API'leri ve açık yayın altyapılarını incele. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 10.3 | Sadece kullanımı ve yeniden sunulması izinli kaynakları hazır kataloğa ekle. | Harici izin veya yapılandırma gerekiyor | Yeni eklemeler için izin denetimi geçti. Mevcut 914 bağlantıda belgeli izin yok. |
| 10.4 | Mümkün olan en yüksek görüntü ve ses kalitesini kullan. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 10.5 | SD, HD, Full HD ve varsa yetkili 4K kaynaklarını destekle. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 10.6 | Ulusal, Yerel, Spor, Haber, Belgesel, Çocuk, Müzik ve Uluslararası kategorileri oluştur. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 10.7 | Radyo kanallarını ulusal, yerel ve tür bazlı ayır. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 10.8 | Kanal logolarını izinli kaynaklardan temin et. | Harici izin veya yapılandırma gerekiyor | İzin, cihaz veya yapılandırma gerekli. |
| 10.9 | EPG desteği olan kanalları otomatik eşleştir. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 10.10 | Çalışmayan kaynakları tespit eden sağlık kontrolü oluştur. | Yarım kaldı | Bağlantı biçimi ile erişim ve oynatma ayrı kontrollerdir. |
| 10.11 | Yetkili alternatif kaynaklara otomatik geçiş desteği ekle. | Harici izin veya yapılandırma gerekiyor | İzin, cihaz veya yapılandırma gerekli. |
| 10.12 | Yayın açılış süresi, donma, tamponlama ve bağlantı hatalarını ölç. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 10.13 | Kullanıcı tarafından eklenen kaynaklarla hazır kaynakları ayrı tut. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 10.14 | Kaynak kataloğunu önbellekten hızlı aç ve arka planda güncelle. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |

## 11. Yayın kalitesi ve oynatma motoru

[HayTvPlayer](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/HayTvPlayer.kt) · [HayalCoreRuntime](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/HayalCoreRuntime.kt)

| No | İş | Durum | Kanıt veya bekleyen kontrol |
|---|---|---|---|
| 11.1 | Media3/ExoPlayer altyapısını güncel ve uyumlu sürümler açısından incele. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 11.2 | HLS, DASH, MP4 ve desteklenen diğer yayın formatlarını doğrula. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 11.3 | Adaptif bitrate sistemi oluştur veya mevcut sistemi iyileştir. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 11.4 | Otomatik ve manuel kalite seçimini destekle. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 11.5 | Donanımsal kod çözme öncelikli olsun. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 11.6 | Desteklenmeyen codec durumlarını güvenli yönet. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 11.7 | Ses ve görüntü senkronizasyonunu kontrol et. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 11.8 | HDR ve SDR cihaz uyumluluğunu doğrula. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 11.9 | Ağ durumuna göre tamponlama ayarlarını optimize et. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 11.10 | Ses odağı değişiminde kullanıcının ses seviyesini koru. | Geliştirildi ancak cihaz testi bekliyor | Çoklu yayında izin öncesi ses kapalı. Cihazda odak kaybını doğrula. |
| 11.11 | Altyazı, ses dili, hız ve ekran oranı ayarlarını tamamla. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 11.12 | PIP, mini player ve çoklu ekran sistemlerini test et. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 11.13 | İkinci ekranın açılmaması sorununu düzelt. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 11.14 | Yayın kapanınca kaynakların serbest bırakılmasını sağla. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |

## 12. Kaynak Merkezi ve QuickJS

[HayTvSourceCenter](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/HayTvSourceCenter.kt) · [quickjscomponent](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/quickjscomponent)

| No | İş | Durum | Kanıt veya bekleyen kontrol |
|---|---|---|---|
| 12.1 | M3U, M3U8, JSON, URL, dosya ve desteklenen Xtream kaynaklarını kontrol et. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 12.2 | GitHub ve GitLab kaynak ekleme işlevlerini doğrula. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 12.3 | Yerel JavaScript dosyası seçimini tamamla. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 12.4 | QuickJS manifest keşfi ve bileşen yükleme sistemini tamamla. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 12.5 | QuickJS IPC çalıştırmasını gerçek cihazda doğrula. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 12.6 | JavaScript kaynaklarını izole ve sınırlı yetkilerle çalıştır. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 12.7 | Kullanıcı onayı olmadan kod çalıştırma. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 12.8 | Kaynakların dosya, ağ ve hassas verilere erişimini sınırlandır. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 12.9 | Bellek, işlem süresi ve ağ kullanımına sınırlar koy. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 12.10 | Film/dizi kimliği, sezon ve bölüm eşleştirmelerini tamamla. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 12.11 | Geçersiz veya bozuk kaynaklarda uygulamanın çökmesini engelle. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 12.12 | Kaynak ekleme, düzenleme, silme, yenileme ve yedekleme işlevlerini test et. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 12.13 | Kaynak ve telif sorumlulukları hakkında anlaşılır kullanıcı onay penceresi oluştur. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |

## 13. Yayın kayıt sistemi

[HayTvRecordingStorage](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/HayTvRecordingStorage.kt) · [HayTvScheduledRecording](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/HayTvScheduledRecording.kt) · [HayTvDriveRecording](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/HayTvDriveRecording.kt)

| No | İş | Durum | Kanıt veya bekleyen kontrol |
|---|---|---|---|
| 13.1 | Anlık TV ve radyo kaydını doğrula. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 13.2 | EPG üzerinden zamanlanmış kayıt oluşturulabilsin. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 13.3 | Başlangıç ve bitiş saatleri elle belirlenebilsin. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 13.4 | Cihaz yeniden başlatıldığında zamanlanmış kayıtlar korunmalı. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 13.5 | Kayıt sırasında sağ üstte küçük kontrol paneli göster. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 13.6 | Duraklat, devam et ve sonlandır butonlarını doğrula. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 13.7 | Kayıtlı yayınların silme butonunda kumanda odağını düzelt. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 13.8 | Kayıtları film, dizi, sezon ve bölüm bazında düzenle. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 13.9 | Desteklenen kayıt formatlarını doğrula. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 13.10 | ZIP dışa aktarma işlevini test et. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 13.11 | Yerel depolama ve USB kayıt hedeflerini tamamla. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 13.12 | Google Drive kayıt hedefi ve OAuth bağlantısını tamamla. | Harici izin veya yapılandırma gerekiyor | Android OAuth istemcisi ve imza kaydı gerekiyor. |
| 13.13 | Büyük kayıt dosyalarında depolama sınırlarını güvenli yönet. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 13.14 | Kayıt yarıda kesildiğinde kurtarma mekanizması oluştur. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 13.15 | Yalnızca kayıt izni bulunan içeriklerin kaydedilmesini destekle. | Harici izin veya yapılandırma gerekiyor | İzin, cihaz veya yapılandırma gerekli. |

## 14. HayCast sistemi

[HayCastWebRtcCaptureService](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/HayCastWebRtcCaptureService.kt) · [HayCastPhoneSenderActivity](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/HayCastPhoneSenderActivity.kt) · [HayCastDiscovery](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/HayCastDiscovery.kt)

| No | İş | Durum | Kanıt veya bekleyen kontrol |
|---|---|---|---|
| 14.1 | HayCast ekran aktarımı ve WebRTC bağlantısını eksiksiz test et. | Geliştirildi ancak cihaz testi bekliyor | Chromium iki yönde WebRTC görüntü testi geçti. Fiziksel uçlar bekliyor. |
| 14.2 | Telefon, tablet ve Android TV bağlantılarını doğrula. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 14.3 | Bağlantı kopması durumunda güvenli yeniden bağlanma sağla. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 14.4 | Ses ve görüntü gecikmesini azalt. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 14.5 | Görüntü kalitesi ve bitrate ayarlarını tamamla. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 14.6 | Yerel ağ cihaz keşfini iyileştir. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 14.7 | Kullanıcı onaylı ve güvenli eşleştirme sistemi oluştur. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 14.8 | Yetkisiz uzaktan bağlantıları engelle. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 14.9 | Android 13 imzalı APK üzerinde çalışma zamanı testlerini tamamla. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 14.10 | Ana APK içerisindeki HayCast ve WebRTC bileşenlerinin yanlışlıkla kaldırılmasını engelle. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |

## 15. HayCast PWA kumanda

[haycast-pwa](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/haycast-pwa) · [test_haycast_browser.py](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/scripts/test_haycast_browser.py)

| No | İş | Durum | Kanıt veya bekleyen kontrol |
|---|---|---|---|
| 15.1 | QR okutulduğunda PWA kurulum seçeneği göster. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 15.2 | PWA kurulum desteği olmayan tarayıcılar için uygun yönlendirme göster. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 15.3 | Kurulu PWA için güncelleme bildirimi oluştur. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 15.4 | Service Worker ve önbellek yönetimini tamamla. | Geliştirildi ancak cihaz testi bekliyor | Yerelde v67. Son canlı kontrolde v65. Dağıtım yapılmadı. |
| 15.5 | Kumanda tasarımını tek ekrana sığdır. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 15.6 | Kumanda butonlarını kompakt ve gruplandırılmış yap. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 15.7 | Yön tuşları, OK, Geri, Home, Menü, ses ve kanal tuşlarını tamamla. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 15.8 | Oynatma, duraklatma ve ileri/geri sarma tuşlarını ekle. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 15.9 | Klavye ve touchpad'i tek butonla açıp kapat. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 15.10 | Klavye açıldığında diğer tuşlar düzgün konumlansın. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 15.11 | Türkçe karakter girişini doğrula. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 15.12 | Fare tıklaması, kaydırma ve touchpad hareketlerini düzelt. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 15.13 | Uygulama kısayolları kullanıcı tarafından değiştirilebilsin. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 15.14 | YouTube, Netflix, Prime Video, Disney+, Spotify ve Stremio kısayollarını destekle. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 15.15 | Gamepad modunu yatay ekran için tamamla. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 15.16 | Yan menüde kumanda, gamepad, güncelleme, yazılım bilgileri, iletişim ve ayarlar bulunsun. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 15.17 | Tüm PWA menüleri gerçekten çalışsın. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |

## 16. HayFeed

[FeedScreen](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/FeedScreen.kt) · [FeedReader](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/FeedReader.kt) · [FeedReaderTest](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/androidTest/java/com/hayalos/launcher/FeedReaderTest.kt) · [MainActivity](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/MainActivity.kt) · [Pages](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/Pages.kt)

| No | İş | Durum | Kanıt veya bekleyen kontrol |
|---|---|---|---|
| 16.1 | HayLife ve eski akış sistemi kalıntılarını temizle. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 16.2 | RSS, Atom, HTTP ve JSON kaynaklarını öncelikli destekle. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 16.3 | Haber, forum, video ve sosyal medya kaynaklarını ayrı kategorilere ayır. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 16.4 | URL üzerinden kaynak ekleme işlevini düzelt. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 16.5 | TV kumandasıyla kaynak eklerken klavye açılmama sorununu çöz. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 16.6 | Kaynak eklenmesine rağmen içerik gelmemesi durumunu incele. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 16.7 | Geçersiz kaynakları anlaşılır şekilde bildir. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 16.8 | İçerikleri mümkün ve izinli olduğu ölçüde HayFeed içinde göster. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 16.9 | Video büyütme ve tam ekran işlevlerini düzelt. | Yarım kaldı | Video eki HayPlayer’a iletilir. Okuyucu içinde büyütme yok. |
| 16.10 | Üst menü, arama ve filtre tasarımını iyileştir. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 16.11 | İçerik kartlarını daha düzenli hâle getir. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 16.12 | Favoriler, okuma geçmişi ve kaldığı yer sistemini tamamla. | Yarım kaldı | Favori ve geçmiş, kaynağın döndürdüğü güncel öğelerle sınırlı. |
| 16.13 | İlk aşamada yorum yapma, beğenme ve konu açma özellikleri ekleme. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 16.14 | Sosyal medya ve mesajlaşma platformlarında yalnızca izinli entegrasyonları kullan. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 16.15 | Eski ve işlevsiz feed yedekleme yollarını kaldır. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |

## 17. HayBook

[HayBookPage](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/HayBookPage.kt) · [HayBookLibrary](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/HayBookLibrary.kt) · [HayBookVoice](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/HayBookVoice.kt) · [HayBookTextExtraction](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/HayBookTextExtraction.kt)

| No | İş | Durum | Kanıt veya bekleyen kontrol |
|---|---|---|---|
| 17.1 | Tam ekran gerçekçi kitap rafı tasarımını tamamla. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 17.2 | Kitap kapaklarının düzgün görünmesini sağla. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 17.3 | Rafları yaş, dil, tür ve kategoriye göre ayır. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 17.4 | Türkçe kitaplara öncelik ver. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 17.5 | Çocuk, masal, hikâye, eğitici, tarihî ve dinî kitap kategorilerini tamamla. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 17.6 | Kamu malı ve açık lisanslı kitap kataloglarını genişlet. | Harici izin veya yapılandırma gerekiyor | İzin, cihaz veya yapılandırma gerekli. |
| 17.7 | Her uygun kategoride en az beş izinli hazır kitap sun. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 17.8 | Kullanıcının kendi PDF, EPUB ve desteklenen kitaplarını eklemesini sağla. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 17.9 | PDF bileşeninin imzalı opsiyonel kurulumunu tamamla. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 17.10 | Tek PDF belge oturumu mimarisini doğrula. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 17.11 | Sayfa geçiş animasyonlarını ve seslerini iyileştir. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 17.12 | Kumandayla sayfa değiştirme sorununu çöz. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 17.13 | Kaldığı yer, yer imi ve favorileri kaydet. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 17.14 | Yazı boyutu, satır aralığı ve okuma temalarını tamamla. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 17.15 | Türkçe sesli okuma seçeneklerini iyileştir. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 17.16 | Çocuk hikâyeleri için uygun anlatım sesleri sun. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 17.17 | Yabancı dildeki kitaplar için isteğe bağlı Türkçe çeviri desteği oluştur. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 17.18 | Sesli komutları kullanıcı onayıyla çalıştır. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 17.19 | Mikrofonun gereksiz yere sürekli açık kalmasını engelle. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 17.20 | Kitapları telefona aktarma ve okumaya devam etme işlevlerini tamamla. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |

## 18. HayBook sınav ve eğitim merkezi

[HayBookExamPage](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/HayBookExamPage.kt) · [HayBookDrivingResources](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/HayBookDrivingResources.kt)

| No | İş | Durum | Kanıt veya bekleyen kontrol |
|---|---|---|---|
| 18.1 | Ehliyet sınavı bölümünü tamamla. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 18.2 | Erişimi ve kullanımı izinli son 10 sınav veya güncel örnek soru setlerini araştır. | Harici izin veya yapılandırma gerekiyor | İzin, cihaz veya yapılandırma gerekli. |
| 18.3 | Resimli ve videolu soruları destekle. | Harici izin veya yapılandırma gerekiyor | İzin, cihaz veya yapılandırma gerekli. |
| 18.4 | A, B, C, D ve E seçeneklerini destekle. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 18.5 | Sesle şık seçme ve Sonraki Soru komutlarını doğrula. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 18.6 | Gerçek sınav süresi ve puanlama sistemi oluştur. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 18.7 | Deneme sınavı, konu çalışması ve soru çözme modları ekle. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 18.8 | Yanlış cevapların açıklamalarını göster. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 18.9 | Sonuçları ve gelişim istatistiklerini kaydet. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 18.10 | Eksik veya yanlış cevap anahtarlarını engelle. | Harici izin veya yapılandırma gerekiyor | İzin, cihaz veya yapılandırma gerekli. |
| 18.11 | Telifli sınav kitaplarını izinsiz dağıtma. | Harici izin veya yapılandırma gerekiyor | İzin, cihaz veya yapılandırma gerekli. |

## 19. Uygulamalar ve uygulama yönetimi

[Pages](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/Pages.kt) · [LauncherMenuRoutingPolicy](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/LauncherMenuRoutingPolicy.kt)

| No | İş | Durum | Kanıt veya bekleyen kontrol |
|---|---|---|---|
| 19.1 | Tüm Uygulamalar ekranının tasarımını iyileştir. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 19.2 | Üstte yatay kategori menüsü oluştur. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 19.3 | Uygulamaları türlerine göre otomatik sınıflandır. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 19.4 | Kullanıcı kendi kategorilerini ve klasörlerini oluşturabilsin. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 19.5 | Uygulama arama sistemini düzelt. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 19.6 | Uygulama gizleme, sıralama ve favori işlevlerini tamamla. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 19.7 | Uygulama ikonlarının boyut ve stil ayarlarını ekle. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 19.8 | Menü tuşuna bir kez basıldığında Tüm Uygulamalar açılsın. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 19.9 | İki kez basıldığında desteklenen cihazlarda açık uygulamalar ekranı açılsın. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 19.10 | Açık uygulamalar için izin uyarılarını düzelt. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 19.11 | Zorla durdurulan uygulamaların yanlışlıkla açık görünmesini engelle. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 19.12 | Android'in izin vermediği sistem işlemlerinde kullanıcıya doğru bilgi göster. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 19.13 | Ağır mağaza altyapısı yerine hafif ve güvenli uygulama yönetimi kullan. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 19.14 | Kaldırılması istenen eski HayStore bileşenlerini izinsiz geri getirme. | Tamamlandı ve doğrulandı | Launcher regresyon paketi eski HayStore dosyası ve rotasının bulunmadığını doğruladı. |

## 20. Opsiyonel oyun ve bileşen sistemi

[HayalComponents](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/HayalComponents.kt) · [pdfcomponent](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/pdfcomponent) · [quickjscomponent](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/quickjscomponent)

| No | İş | Durum | Kanıt veya bekleyen kontrol |
|---|---|---|---|
| 20.1 | Ana APK'yı gereksiz oyun ve emülatör dosyalarından arındır. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 20.2 | Oyunları isteğe bağlı indirilebilir bileşen olarak sun. | Henüz başlanmadı | Uygulama kaydı bulunamadı. |
| 20.3 | TV uyumlu retro ve arcade altyapısını araştır. | Henüz başlanmadı | Uygulama kaydı bulunamadı. |
| 20.4 | Kumanda ve telefon gamepad desteğini doğrula. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 20.5 | Çok oyunculu özellikleri desteklenen oyunlarda tamamla. | Henüz başlanmadı | Uygulama kaydı bulunamadı. |
| 20.6 | Yalnızca dağıtım izni olan oyun içeriklerini kullan. | Harici izin veya yapılandırma gerekiyor | İzin, cihaz veya yapılandırma gerekli. |
| 20.7 | PDF ve QuickJS bileşenlerinin ayrı paketlenmesini doğrula. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 20.8 | Bileşen imzası, bütünlüğü, sürümü ve ABI uyumluluğunu kontrol et. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 20.9 | Bileşen indirme, güncelleme ve kaldırma sistemini tamamla. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 20.10 | Opsiyonel bileşen kurulu olmadığında ana uygulama çökmemeli. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 20.11 | Başarısız bileşen güncellemesinde güvenli geri dönüş sağla. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |

## 21. Sistem ayarları

[HayalSettingsCatalog](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/HayalSettingsCatalog.kt) · [Pages](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/Pages.kt)

| No | İş | Durum | Kanıt veya bekleyen kontrol |
|---|---|---|---|
| 21.1 | Karşılığı olmayan ayarları tespit et. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 21.2 | İşlevsiz anahtarları, butonları ve seçenekleri düzelt. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 21.3 | Ayar değişikliklerinin ilgili bileşene anında yansımasını sağla. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 21.4 | Ayarların uygulama yeniden başlatıldığında korunmasını doğrula. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 21.5 | Ayarlarda arama özelliğini tamamla. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 21.6 | Tema, ekran, ses, ağ, oynatıcı, kumanda, widget, bildirim, depolama, gizlilik ve erişilebilirlik kategorilerini düzenle. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 21.7 | Varsayılan ayarlara dönme işlevini tamamla. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 21.8 | Seçili ayarları dışa aktarma ve geri yükleme desteği ekle. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 21.9 | Bozuk ve eski yedekleri güvenli şekilde yönet. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 21.10 | Cihazın desteklemediği seçenekleri uygun şekilde gizle veya açıkla. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 21.11 | Kullanıcıya anlaşılır izin açıklamaları göster. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 21.12 | Gereksiz izinleri kaldır. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 21.13 | Daha önce kaldırılan VPN, DNS ve genel ses tanıma sistemlerini izinsiz geri getirme. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |

## 22. Varsayılan Launcher ve cihaz uyumluluğu

[MainActivity](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/MainActivity.kt) · [ModuleSystem](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/ModuleSystem.kt)

| No | İş | Durum | Kanıt veya bekleyen kontrol |
|---|---|---|---|
| 22.1 | Android TV, Google TV, Mi Box, Mi Stick ve Fire TV Stick için varsayılan launcher davranışını incele. | Harici izin veya yapılandırma gerekiyor | İzin, cihaz veya yapılandırma gerekli. |
| 22.2 | Desteklenen cihazlarda Home tuşunun HayalOS'u açmasını sağla. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 22.3 | Cihaz açılışında HayalOS'un varsayılan launcher olarak çalışmasını doğrula. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 22.4 | Android sürümlerine ve üretici kısıtlamalarına uygun yöntemler kullan. | Harici izin veya yapılandırma gerekiyor | İzin, cihaz veya yapılandırma gerekli. |
| 22.5 | Geri ve Menü tuşu sorunlarını cihaz bazında çöz. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 22.6 | Gereksiz erişilebilirlik izinleri isteme. | Harici izin veya yapılandırma gerekiyor | İzin, cihaz veya yapılandırma gerekli. |
| 22.7 | Telefon, tablet ve TV ekran ölçeklendirmelerini doğrula. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 22.8 | 720p, 1080p ve 4K ekranlarda taşma testleri yap. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 22.9 | Düşük RAM'li cihazlarda performans profili uygula. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |

## 23. Güncelleme Merkezi

[HayalUpdateManager](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/HayalUpdateManager.kt) · [HayalUpdaterEngine](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/HayalUpdaterEngine.kt) · [UpdateCenter](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/UpdateCenter.kt)

| No | İş | Durum | Kanıt veya bekleyen kontrol |
|---|---|---|---|
| 23.1 | Uygulama içi güncelleme sistemini tamamla. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 23.2 | GitHub sürüm algılama hatalarını düzelt. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 23.3 | HTTP 404 ve yanlış APK bağlantılarını engelle. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 23.4 | Güncelleme indirme hızını iyileştir. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 23.5 | Kesilen indirmeleri güvenli şekilde devam ettir. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 23.6 | INSTALL_FAILED_INTERNAL_ERROR hatalarını incele. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 23.7 | Session files in use sorununu çöz. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 23.8 | İmza eşleşmesi ve paket kimliğini doğrula. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 23.9 | Güncelleme onayı bekleme döngüsünü düzelt. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 23.10 | Mi Box ve Android TV kurulum sorunlarını gider. | Harici izin veya yapılandırma gerekiyor | İzin, cihaz veya yapılandırma gerekli. |
| 23.11 | Sürüm numarası ve versionCode karşılaştırmasını düzelt. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 23.12 | Manuel güncelleme kontrolü ve bildirimleri tamamla. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 23.13 | Sürüm notlarının tamamı Türkçe olsun. | Yarım kaldı | test-release-notes.sh geçti. |
| 23.14 | İngilizce commit başlıklarını doğrudan kullanıcıya gösterme. | Tamamlandı ve doğrulandı | test-release-notes.sh geçti. |
| 23.15 | İmzasız veya bütünlüğü doğrulanmamış APK yükleme. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 23.16 | Kullanıcı verilerini güncelleme sırasında koru. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |

## 24. Performans ve sistem temizliği

[HayalCoreRuntime](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/HayalCoreRuntime.kt) · [check_launcher_regressions.py](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/scripts/check_launcher_regressions.py)

| No | İş | Durum | Kanıt veya bekleyen kontrol |
|---|---|---|---|
| 24.1 | HayUniverse kalıntılarını temizle. | Tamamlandı ve doğrulandı | Launcher regresyon testinde eski HayUniverse rotası ve dosya denetimi geçti. |
| 24.2 | HayLife kalıntılarını temizle. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 24.3 | Eski oynatıcı ve tarayıcı bileşenlerini incele. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 24.4 | Kullanılmayan kodları, kaynakları ve bağımlılıkları kaldır. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 24.5 | Çift çalışan servisleri tespit et. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 24.6 | Arka plan görevlerini optimize et. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 24.7 | Gereksiz ağ isteklerini azalt. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 24.8 | Poster, logo ve kitap kapağı önbelleğini iyileştir. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 24.9 | Büyük görsellerin bellek tüketimini sınırlandır. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 24.10 | Ana sayfa açılış süresini azalt. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 24.11 | Raf yükleme ve kaydırma performansını iyileştir. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 24.12 | Düşük RAM'li Mi Box cihazlarında bellek kullanımını ölç. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 24.13 | APK boyutunu opsiyonel bileşenlerle küçült. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 24.14 | Pil ve işlemci tüketimini optimize et. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 24.15 | R8 optimizasyonlarını test ederek uygula. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 24.16 | Çalışan özellikleri yanlışlıkla kaldırma. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |

## 25. Güvenlik, gizlilik ve hukuki bilgilendirme

[HayCastMediaResolver](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/HayCastMediaResolver.kt) · [HayalComponentMetadata](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/HayalComponentMetadata.kt)

| No | İş | Durum | Kanıt veya bekleyen kontrol |
|---|---|---|---|
| 25.1 | Kullanıcı kaynakları ile hazır kaynakların sorumluluklarını açıkça belirt. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 25.2 | Hakkımızda bölümüne anlaşılır telif ve kullanım koşulları ekle. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 25.3 | Gizlilik politikasını tamamla. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 25.4 | Kullanıcı verilerinin gereksiz toplanmasını engelle. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 25.5 | Hassas API anahtarlarını APK veya GitHub içine gömme. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 25.6 | OAuth kimlik bilgilerini güvenli yönet. | Harici izin veya yapılandırma gerekiyor | İzin, cihaz veya yapılandırma gerekli. |
| 25.7 | Kaynak URL'leri ve kimlik bilgilerini hata günlüklerinde gizle. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 25.8 | JavaScript çalıştırma ortamını güvenlik açısından denetle. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 25.9 | PWA eşleştirme ve uzaktan kontrol yetkilendirmesini doğrula. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 25.10 | Cloudflare dağıtım ve API yapılandırmasını kontrol et. | Harici izin veya yapılandırma gerekiyor | İzin, cihaz veya yapılandırma gerekli. |
| 25.11 | Üçüncü taraf kütüphanelerin lisans bildirimlerini ekle. | Harici izin veya yapılandırma gerekiyor | İzin, cihaz veya yapılandırma gerekli. |
| 25.12 | İmzalı bileşen ve APK bütünlük kontrollerini tamamla. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |

## 26. Kurulum ekranı ve kullanım kılavuzu

[HayalSetup](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/HayalSetup.kt) · [HayalSetupMascot](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/app/src/main/java/com/hayalos/launcher/HayalSetupMascot.kt)

| No | İş | Durum | Kanıt veya bekleyen kontrol |
|---|---|---|---|
| 26.1 | İlk kurulum ekranını modern ve animasyonlu hâle getir. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 26.2 | Kullanıcıya gerekli izinlerin neden istendiğini açıkla. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 26.3 | Varsayılan launcher ayarlarını cihaz bazında anlat. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 26.4 | TV kumandasıyla bütün kurulum adımlarının geçilebilmesini sağla. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 26.5 | İsteğe bağlı izinlerin atlanabilmesini sağla. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 26.6 | HayPlayer, HayCast, HayFeed ve HayBook için Türkçe kullanım kılavuzu oluştur. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 26.7 | Gerçek uygulama ekran görüntülerini kullan. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 26.8 | Uygulama içi yardım merkezini tamamla. | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 26.9 | README dosyasını güncel özelliklerle eşleştir. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 26.10 | Eski ve artık bulunmayan özelliklerin belgelerini kaldır. | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |

## 27. Derleme ve zorunlu testler

[.github/workflows](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/.github/workflows) · [verify_release_runtime.py](https://github.com/yataypak/HayalOS-Launcher/tree/5584bfedd1e85bcfa43012a04df0ae3ce3b09ad1/scripts/verify_release_runtime.py)

| No | İş | Durum | Kanıt veya bekleyen kontrol |
|---|---|---|---|
| 27.1 | PR Validation | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 27.2 | Android Tests | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 27.3 | HayalOS APK iş akışı | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 27.4 | Debug APK | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 27.5 | İmzalı Release APK | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 27.6 | R8/ProGuard doğrulaması | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 27.7 | Kotlin derleme kontrolü | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 27.8 | Android Lint | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 27.9 | JVM birim testleri | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 27.10 | Android instrumentation testleri | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 27.11 | Launcher regresyon testleri | Tamamlandı ve doğrulandı | 38 Launcher regresyon testi geçti. |
| 27.12 | HayCast kumanda regresyon testleri | Tamamlandı ve doğrulandı | 63 statik kontrol, relay, Chromium ve çift yönlü WebRTC geçti. |
| 27.13 | Android 8 uyumluluk testi | Harici izin veya yapılandırma gerekiyor | İzin, cihaz veya yapılandırma gerekli. |
| 27.14 | Android 9 Mi Box uyumluluk testi | Harici izin veya yapılandırma gerekiyor | İzin, cihaz veya yapılandırma gerekli. |
| 27.15 | İmzalı Android 13 çalışma zamanı testi | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 27.16 | Film fragmanı gerçek oynatma testi | Hatalı | #127 film ilerleme testi geçmedi. |
| 27.17 | Dizi fragmanı gerçek oynatma testi | Hatalı | #127 dizi ilerleme testi geçmedi. |
| 27.18 | HayPlayer video ve ses testi | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 27.19 | HayCast bağlantı ve çalışma zamanı testi | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 27.20 | TV ve radyo yayın testi | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
| 27.21 | Kumanda odak testi | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 27.22 | Menü ve Geri tuşu testi | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 27.23 | QuickJS gerçek çalışma testi | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 27.24 | PDF bileşen kurulum testi | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 27.25 | Güncelleme ve imza doğrulama testi | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 27.26 | Ayarların kalıcılık testi | Geliştirildi ancak cihaz testi bekliyor | Gerçek cihazda işlev testi bekliyor. |
| 27.27 | Bellek ve performans testi | Yarım kaldı | Tüm kabul koşulları doğrulanmadı. |
