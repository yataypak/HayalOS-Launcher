# HayalOS Launcher • görev takibi

[PR #8](https://github.com/yataypak/HayalOS-Launcher/pull/8) · [Önceki 365 maddelik kayıt](https://github.com/yataypak/HayalOS-Launcher/blob/cde6dfebf8c0dc3a01baa246ef96fcf21afbec84/docs/MASTER_GELISTIRME_TAKIBI.md) · [Bilinen sorunlar](promotion/KNOWN_ISSUES.md)

Yeni talimat 26 bölüm ve 105 başlık içeriyor. Satır numaraları kullanıcının metnindeki konumu gösterir. Liste girdileri, bağımsız talimatlar ve tekrarlanan kabul koşulları ayrı izlenir. Satır toplamı bağımsız özellik sayısı değildir. HayFeed, HayLife ve HayUniverse kaldırıldı. Eski gezinme hedefleri ana ekrana yönlenir. Kişisel dosya ve tercihler silinmedi.

**Kanıt düzeyi** • Başlık altında inceleme dosyaları ve ilgili değişiklik bağlantısı yer alır. Dosya listesi inceleme kapsamını gösterir. Gerçek kod farkı için [ilk değişiklik](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f) ve [ikinci değişiklik](https://github.com/yataypak/HayalOS-Launcher/commit/1c0b274602d95b8c76c31e7e3ab3baba8b171f70) kullanılmalıdır. Yeni işlem yapılmayan bir satır için bu bağlantı yeni özellik iddiası taşımaz. Yarım kaldı sınıfı kanıtı eksik konuları da kapsar. Harici izin gereken satırlarda gerekli erişim ayrıca belirtilir.

**Derleme** • Bu kaydın oluşturulduğu sırada [PR doğrulaması](https://github.com/yataypak/HayalOS-Launcher/actions/runs/51302803212) ilk değişiklikte geçti. Sonraki SHA için tüm iş akışlarının sonuçları ayrıdır. [Güncel GitHub kayıtları](https://github.com/yataypak/HayalOS-Launcher/actions) esas alınır. Önceki APK #128’in fragman hatası kapanana kadar yayın yok.

**Fiziksel cihaz** • Tüm maddelerde fiziksel TV, telefon ve tablet testi bekleniyor. Android emülatörü ve Chromium testleri ilgili kapsamla sınırlıdır. [Görsel kaynakları](promotion/BRAND_GUIDE.md) ve [tema galerisi](promotion/assets/themes/README.md).


## 1. Projenin tamamını incele

[PROJECT_STATUS.md](../PROJECT_STATUS.md) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

PR #8, önceki çalışma zamanı ve belgeler denetlendi.

Modül bazında kabul testleri devam ediyor.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 22 | Çalışmaya başlamadan önce GitHub deposunun güncel durumunu, bütün kaynak kodlarını, modüllerini, tasarımlarını, ayarlarını, servislerini, bağımlılıklarını, commitlerini, PR'larını, derlemelerini ve hata günlüklerini incele. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 26 | Aşağıdaki belgeleri oku — PROJECT_STATUS.md | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 27 | Aşağıdaki belgeleri oku — docs/ROADMAP_MASTER.md | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 28 | Aşağıdaki belgeleri oku — docs/MASTER_GELISTIRME_TAKIBI.md | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 30 | Aşağıdaki belgeleri oku — Güncel geliştirme dalını ve PR durumunu doğrula. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 32 | Aşağıdaki belgeleri oku — Bu master talimattaki bütün maddeleri mevcut kodla karşılaştır. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 34 | Aşağıdaki belgeleri oku — Tamamlanan, eksik, yarım kalan, hatalı, test edilmemiş ve henüz başlanmamış özellikleri belirle. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 2. Zorunlu çalışma kuralları

[PROJECT_STATUS.md](../PROJECT_STATUS.md) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

PR #8, önceki çalışma zamanı ve belgeler denetlendi.

Modül bazında kabul testleri devam ediyor.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 38 | Mevcut çalışan özellikleri bozma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 39 | Ana sayfanın mevcut tasarım kimliğini koru. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 40 | Tamamlanmış özellikleri gereksiz yere yeniden yazma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 41 | Kullanıcının mevcut verilerini ve ayarlarını koru. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 42 | İşlevsiz buton, boş ayar ve sahte özellik bırakma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 43 | Geçici çözümler yerine sorunların kök nedenlerini düzelt. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 44 | Bütün kullanıcı arayüzü Türkçe olsun. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 45 | Sürüm notları ve hata açıklamaları Türkçe olsun. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 46 | Kumanda, dokunmatik ekran, fare ve klavye desteğini eksiksiz sağla. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 47 | GitHub, GitLab, resmî Android belgeleri ve güvenilir açık kaynak projelerini araştır. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 48 | Kullanılacak kütüphanelerin lisanslarını, güvenliğini, performansını ve cihaz uyumluluğunu incele. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 49 | Sadece plan hazırlayıp bırakma; gerçek kod değişikliklerini gerçekleştir. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 50 | Her tamamlanan özelliği gerçek testlerle doğrula. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 51 | Testleri veya yayın korumalarını atlama. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 52 | Bu talimat, önceki çelişkili proje kararlarının yerine geçer. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 3. Korunacak modüller

[PROJECT_STATUS.md](../PROJECT_STATUS.md) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

PR #8, önceki çalışma zamanı ve belgeler denetlendi.

Modül bazında kabul testleri devam ediyor.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 58 | HayalOS Launcher | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 59 | HayPlayer | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 60 | HayCast | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 61 | HayCast PWA Kumanda | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 62 | HayBook | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 63 | Uygulama Yönetimi | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 64 | Tema ve Özelleştirme Merkezi | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 65 | Ayarlar Merkezi | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 66 | Güncelleme Merkezi | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 67 | Kaynak Merkezi | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 68 | Yayın Kayıt Sistemi | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 69 | Opsiyonel Bileşenler | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 4. Tamamen kaldırılacak modüller

[MainActivity.kt](../app/src/main/java/com/hayalos/launcher/MainActivity.kt) · [Pages.kt](../app/src/main/java/com/hayalos/launcher/Pages.kt) · [TopIconAppearance.kt](../app/src/main/java/com/hayalos/launcher/TopIconAppearance.kt) · [TvHome.kt](../app/src/main/java/com/hayalos/launcher/TvHome.kt) · [check_launcher_regressions.py](../scripts/check_launcher_regressions.py) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

FeedReader.kt, FeedScreen.kt ve okuyucuya özel test kaldırıldı. Eski adresler ana ekrana döner.

Eski yedekle gerçek yükseltme testi.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 73 | HayLife, HayFeed ve HayUniverse tamamen kaldırılacaktır. | Tamamlandı ve doğrulandı | Kaynak taraması, 38 Launcher kontrolü ve PWA denetimi geçti. |
| 75 | Bunların yerine HayBook kitap, okuma, eğitim ve sınav merkezi korunacak ve geliştirilecektir. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 77 | HayFeed yeniden geliştirilmemeli veya farklı bir isimle geri getirilmemelidir. | Tamamlandı ve doğrulandı | Kaynak taraması, 38 Launcher kontrolü ve PWA denetimi geçti. |
| 81 | HayFeed ve HayLife arayüzlerini kaldır. | Tamamlandı ve doğrulandı | Kaynak taraması, 38 Launcher kontrolü ve PWA denetimi geçti. |
| 82 | FeedReader.kt, FeedScreen.kt ve FeedReaderTest.kt dosyalarını incele; yalnızca kaldırılan modüllere ait kodları temizle. | Tamamlandı ve doğrulandı | Kaynak taraması, 38 Launcher kontrolü ve PWA denetimi geçti. |
| 83 | HayUniverse kalıntılarını temizle. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 84 | Kaldırılan modüllere ait servisleri ve arka plan görevlerini kaldır. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 85 | Kullanılmayan RSS, Atom ve haber akışı altyapısını temizle. | Tamamlandı ve doğrulandı | Kaynak taraması, 38 Launcher kontrolü ve PWA denetimi geçti. |
| 86 | Navigasyon bağlantılarını kaldır. | Tamamlandı ve doğrulandı | Kaynak taraması, 38 Launcher kontrolü ve PWA denetimi geçti. |
| 87 | Ana sayfa, dock, menü ve ayarlardaki bağlantıları kaldır. | Tamamlandı ve doğrulandı | Kaynak taraması, 38 Launcher kontrolü ve PWA denetimi geçti. |
| 88 | PWA kısayollarını kaldır. | Tamamlandı ve doğrulandı | Kaynak taraması, 38 Launcher kontrolü ve PWA denetimi geçti. |
| 89 | Kullanılmayan ikonları, görselleri ve metinleri temizle. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 90 | Eski yedeklerden bu modüllerin yeniden etkinleşmesini engelle. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 91 | Kaldırılan modüllere özel bağımlılıkları ve izinleri temizle. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 92 | README, site, forum tanıtımı ve kullanım kılavuzlarını güncelle. | Tamamlandı ve doğrulandı | Kaynak taraması, 38 Launcher kontrolü ve PWA denetimi geçti. |
| 93 | Diğer modüllerin kullandığı ortak HTTP, JSON, ağ ve dosya altyapılarını yanlışlıkla kaldırma. | Tamamlandı ve doğrulandı | Kaynak taraması, 38 Launcher kontrolü ve PWA denetimi geçti. |
| 94 | Kullanıcı verilerini izinsiz silme. | Tamamlandı ve doğrulandı | Kaynak taraması, 38 Launcher kontrolü ve PWA denetimi geçti. |

## 5. Diğer sistem temizlikleri

[MainActivity.kt](../app/src/main/java/com/hayalos/launcher/MainActivity.kt) · [ModuleSystem.kt](../app/src/main/java/com/hayalos/launcher/ModuleSystem.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

Uygulama kısayolları temizlendi. Ortak servisler korundu.

Çağrılmayan kod ve bağımlılık taraması tamamlanmadı.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 98 | Eski HayTv ve diğer oynatıcı kalıntılarını temizle. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 99 | Tek HayPlayer mimarisini koru. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 100 | Eski web tarayıcısı kalıntılarını kaldır. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 101 | Daha önce kaldırılması istenen VPN ve DNS sistemlerini geri getirme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 102 | Genel ses tanıma kalıntılarını temizle; HayBook'a özel sesli komutları koru. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 103 | Ağır HayStore ve HayGame altyapılarını incele. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 104 | Kullanılmayan servisleri, sınıfları, kaynakları ve bağımlılıkları temizle. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 105 | Oyun ve emülatör bileşenlerini opsiyonel tut. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 106 | Ana APK'da HayCast ve WebRTC altyapısını koru. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 6. Öncelikli çökmeler

[verify_release_runtime.py](../scripts/verify_release_runtime.py) · [release_ui.py](../scripts/release_ui.py) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

Önceki çökme UIAutomator ekran okuma işlemindeydi. #128’de tekrarlanmadı.

Düşük RAM, uzun oturum ve ANR ölçümü gerekiyor.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 112 | Android 13 FATAL EXCEPTION hatalarını incele. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 113 | Gerçek stack trace üzerinden kök nedeni belirle. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 114 | R8/ProGuard kaynaklı VerifyError sorunlarını gider. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 115 | Register türü uyuşmazlıklarını düzelt. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 116 | NullPointerException hatalarını gider. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 117 | HayPlayer ve HayCast çalışma zamanı çökmelerini düzelt. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 118 | ANR ve bellek sızıntılarını incele. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 119 | Arka planda istem dışı oynatma sorunlarını gider. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 120 | Uygulamanın açılışta veya birkaç saniye sonra kapanmasını engelle. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 121 | Düşük RAM'li Android TV cihazlarında kararlılığı doğrula. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 7. Film ve dizi fragmanları

[HayalDetailDiscovery.kt](../app/src/main/java/com/hayalos/launcher/HayalDetailDiscovery.kt) · [HayalMediaDetailDialog.kt](../app/src/main/java/com/hayalos/launcher/HayalMediaDetailDialog.kt) · [HayalTrailerSupport.kt](../app/src/main/java/com/hayalos/launcher/HayalTrailerSupport.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

Güvenilir kanal araması, kimlik eleme ve eski oynatıcı olayları güncellendi.

#128’de 11 aday engellendi. Oynatma ilerlemesi ve yayıncı onayı gerekli.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 125 | Film fragmanlarının açılmaması sorununu düzelt. | Hatalı | #128 çalışmasında oynatma ilerlemedi. |
| 126 | Dizi fragmanlarının açılmaması sorununu düzelt. | Hatalı | #128 çalışmasında oynatma ilerlemedi. |
| 127 | Fragmanın açılır açılmaz durmasını engelle. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 128 | VIDEO_NOT_PLAYABLE_IN_EMBEDDED_PLAYER hatasını doğru yönet. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 129 | YouTube 101/150 hatalarını platform kurallarına uygun şekilde çöz. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 130 | Gömülü oynatmaya izin verilen resmî fragmanları belirle. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 131 | Uygun alternatif fragman kaynaklarını destekle. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 132 | Fragmanları mümkün olduğunda HayalOS içinde oynat. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 133 | YouTube uygulamasına zorunlu yönlendirme yapma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 134 | İzinli fragman bulunmadığında kullanıcıya anlaşılır bilgi göster. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 135 | Fragmanın gerçekten oynadığını ve süresinin ilerlediğini test et. | Hatalı | #128 çalışmasında oynatma ilerlemedi. |
| 136 | DRM ve erişim kısıtlamalarını aşma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 8. Ana sayfa görünümü

[TvHome.kt](../app/src/main/java/com/hayalos/launcher/TvHome.kt) · [UnifiedHomeThemeTest.kt](../app/src/androidTest/java/com/hayalos/launcher/UnifiedHomeThemeTest.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

Önceki raf ve düzen altyapısı korundu.

Gerçek geçmiş, sağlayıcı ve ekran boyutu matrisi eksik.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 142 | Mevcut ana sayfa tasarımını bozmadan daha profesyonel, modern ve kurumsal hâle getir. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 144 | Üst menü yerleşimini koru. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 145 | Dock menüyü tam genişlikte kullan. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 146 | Sağ alttaki gereksiz ayarlar butonunu kaldır. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 147 | Gereksiz HayalOS yazılarını ve büyük marka alanlarını kullanma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 148 | Raf, kart, kategori ve menü hizalamalarını düzelt. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 149 | Orantısız boyutları ve boşlukları gider. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 150 | Yazıların kesilmesini engelle. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 151 | Cam efektlerini ve tema renklerini tutarlı kullan. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 152 | Gereksiz üç boyutlu efektler kullanma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 153 | TV ve mobil ekranlarda uygun ölçeklendirme yap. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 9. Raf sistemi

[TvHome.kt](../app/src/main/java/com/hayalos/launcher/TvHome.kt) · [UnifiedHomeThemeTest.kt](../app/src/androidTest/java/com/hayalos/launcher/UnifiedHomeThemeTest.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

Önceki raf ve düzen altyapısı korundu.

Gerçek geçmiş, sağlayıcı ve ekran boyutu matrisi eksik.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 159 | Varsayılan raf sırası — Film → Dizi → TV → Radyo | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 161 | Varsayılan raf sırası — Kullanıcı rafları taşıyabilsin. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 162 | Varsayılan raf sırası — Rafları gizleyebilsin, kaldırabilsin ve yeniden ekleyebilsin. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 163 | Varsayılan raf sırası — Rafların boyutunu ve görünümünü değiştirebilsin. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 164 | Varsayılan raf sırası — Film ve dizi içerik çekme sorunlarını gider. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 165 | Varsayılan raf sırası — TV ve radyo raflarının birbirine karışmasını engelle. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 166 | Varsayılan raf sırası — Radyo kaynağı eklendiğinde TV rafının boşalmasını engelle. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 167 | Varsayılan raf sırası — Raf içeriklerini ayarlanabilir aralıklarla arka planda yenile. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 168 | Varsayılan raf sırası — Varsayılan yenileme davranışını 2–3 dakika aralığında uygun şekilde yönet. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 169 | Varsayılan raf sırası — Ağ kullanımını ve önbelleği optimize et. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 170 | Varsayılan raf sırası — Kategori isimlerinin taşmasını engelle. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 171 | Varsayılan raf sırası — TV tür ve ülke kategorilerini yatay düzenle. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 172 | Varsayılan raf sırası — Aynı amaç için gereksiz çift kategori listesi kullanma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 10. İzlemeye Devam Et

[TvHome.kt](../app/src/main/java/com/hayalos/launcher/TvHome.kt) · [UnifiedHomeThemeTest.kt](../app/src/androidTest/java/com/hayalos/launcher/UnifiedHomeThemeTest.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

Önceki raf ve düzen altyapısı korundu.

Gerçek geçmiş, sağlayıcı ve ekran boyutu matrisi eksik.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 176 | Gerçek izleme geçmişini kullan. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 177 | Film ve dizinin kaldığı süreyi kaydet. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 178 | Sezon ve bölüm bilgilerini koru. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 179 | İzlenen içerikleri doğru kartlarda göster. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 180 | 3×2 kart düzenini destekle. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 181 | Kullanıcı kart sayısını ve boyutunu ayarlayabilsin. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 182 | İçeriği kaldığı yerden aç. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 183 | Kart kaldırma ve geçmiş temizleme işlevlerini tamamla. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 11. Film ve dizi kategorileri

[TvHome.kt](../app/src/main/java/com/hayalos/launcher/TvHome.kt) · [UnifiedHomeThemeTest.kt](../app/src/androidTest/java/com/hayalos/launcher/UnifiedHomeThemeTest.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

Önceki raf ve düzen altyapısı korundu.

Gerçek geçmiş, sağlayıcı ve ekran boyutu matrisi eksik.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 187 | Mevcut izinli içerik sağlayıcı entegrasyonlarını incele. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 191 | Film kategorileri — Aksiyon | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 192 | Film kategorileri — Macera | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 193 | Film kategorileri — Fantastik | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 194 | Film kategorileri — Bilim Kurgu | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 195 | Film kategorileri — Savaş | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 196 | Film kategorileri — Belgesel | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 197 | Film kategorileri — Çizgi Film | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 198 | Film kategorileri — Anime | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 199 | Film kategorileri — Animasyon | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 200 | Film kategorileri — Komedi | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 201 | Film kategorileri — Dram | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 202 | Film kategorileri — Diğer uygun türler | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 204 | Film kategorileri — Netflix, Disney+, Prime Video, YouTube, Exxen, Apple TV ve diğer desteklenen sağlayıcıların izinli entegrasyonlarını doğrula. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 206 | Film kategorileri — Kullanıcının sahip olmadığı aboneliklere veya erişim haklarına yetkisiz erişim sağlama. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 12. Film ve dizi bilgi pencereleri

[HayalMediaDetailDialog.kt](../app/src/main/java/com/hayalos/launcher/HayalMediaDetailDialog.kt) · [HayalMediaDetailMetadata.kt](../app/src/main/java/com/hayalos/launcher/HayalMediaDetailMetadata.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

Fragman kaynağı ve tekrar seçimi değişti.

Eksik metadata, odak ve fragman oynatımı bekliyor.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 210 | Mevcut orantısız bilgi pencerelerini yeniden tasarla. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 212 | Dengeli poster ve arka plan yerleşimi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 213 | İçerik adı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 214 | IMDb puanı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 215 | Tür, yıl ve süre. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 216 | Oyuncular ve yönetmen. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 217 | Açıklama. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 218 | Ses dili ve altyazı bilgileri. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 219 | Sezon ve bölüm seçimi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 220 | İçerik sağlayıcısı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 221 | İzle. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 222 | Devam Et. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 223 | Favoriye Ekle. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 224 | Fragman. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 225 | Uygun kalite bilgisi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 227 | Bütün butonlar kumandayla erişilebilir olmalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 229 | Fragman alanı pencere tasarımına uyumlu olmalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 231 | Eksik verilerde boş ve bozuk kartlar gösterme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 13. Üst menü

[Widgets.kt](../app/src/main/java/com/hayalos/launcher/Widgets.kt) · [ArtWidgetComponents.kt](../app/src/main/java/com/hayalos/launcher/ArtWidgetComponents.kt) · [TvHome.kt](../app/src/main/java/com/hayalos/launcher/TvHome.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

Üst menü tercihleri temizlendi. Widget altyapısı korundu.

Stil sayıları ve tüm konum, hava ve vakit senaryoları doğrulanmadı.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 239 | Saat | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 240 | Gün adı ve tarih | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 241 | Hava durumu | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 242 | Namaz vakitleri | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 243 | Bildirimler | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 244 | Wi-Fi | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 245 | Ses | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 247 | Üst menü geniş ve dengeli olmalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 249 | İkon halkaları kullanıcı tarafından açılıp kapatılabilmeli. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 251 | Daha önce kaldırılan döviz barını geri getirme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 14. Saat widget'ı

[Widgets.kt](../app/src/main/java/com/hayalos/launcher/Widgets.kt) · [ArtWidgetComponents.kt](../app/src/main/java/com/hayalos/launcher/ArtWidgetComponents.kt) · [TvHome.kt](../app/src/main/java/com/hayalos/launcher/TvHome.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

Üst menü tercihleri temizlendi. Widget altyapısı korundu.

Stil sayıları ve tüm konum, hava ve vakit senaryoları doğrulanmadı.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 255 | 50'den fazla kullanılabilir saat stili. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 256 | Analog ve dijital seçenekler. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 257 | Gün adı ve tarih. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 258 | Yazı tipi ve boyut ayarı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 259 | Renk ve arka plan ayarı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 260 | Uzun basarak stil değiştirme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 261 | Canlı ön izleme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 15. Hava durumu

[Widgets.kt](../app/src/main/java/com/hayalos/launcher/Widgets.kt) · [ArtWidgetComponents.kt](../app/src/main/java/com/hayalos/launcher/ArtWidgetComponents.kt) · [TvHome.kt](../app/src/main/java/com/hayalos/launcher/TvHome.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

Üst menü tercihleri temizlendi. Widget altyapısı korundu.

Stil sayıları ve tüm konum, hava ve vakit senaryoları doğrulanmadı.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 265 | Güneş, yağmur, kar, dolu, rüzgâr ve bulut animasyonları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 266 | Güncel hava bilgileri. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 267 | Konum seçimi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 268 | Renk ve stil ayarları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 269 | Uzun basarak özelleştirme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 270 | Düşük donanımlı cihazlarda hafif animasyon seçeneği. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 16. Namaz vakitleri

[Widgets.kt](../app/src/main/java/com/hayalos/launcher/Widgets.kt) · [ArtWidgetComponents.kt](../app/src/main/java/com/hayalos/launcher/ArtWidgetComponents.kt) · [TvHome.kt](../app/src/main/java/com/hayalos/launcher/TvHome.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

Üst menü tercihleri temizlendi. Widget altyapısı korundu.

Stil sayıları ve tüm konum, hava ve vakit senaryoları doğrulanmadı.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 274 | Bütün vakitlerin ekrana sığması. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 275 | Gereksiz başlıkların kaldırılması. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 276 | Ezan açma/kapatma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 277 | Bir dakika önce uyarı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 278 | Uygun yanıp sönme bildirimi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 279 | Konum ve vakit hesaplama ayarları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 280 | Ses ve bildirim kontrolü. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 17. Widget yönetimi

[Widgets.kt](../app/src/main/java/com/hayalos/launcher/Widgets.kt) · [ArtWidgetComponents.kt](../app/src/main/java/com/hayalos/launcher/ArtWidgetComponents.kt) · [TvHome.kt](../app/src/main/java/com/hayalos/launcher/TvHome.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

Üst menü tercihleri temizlendi. Widget altyapısı korundu.

Stil sayıları ve tüm konum, hava ve vakit senaryoları doğrulanmadı.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 284 | Widget ekleme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 285 | Kaldırma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 286 | Gizleme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 287 | Sıralama. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 288 | Boyutlandırma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 289 | Stil değiştirme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 290 | Uzun basarak düzenleme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 291 | Ayarları kalıcı saklama. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 292 | Eski yedeklerden kaldırılan widget'ların geri gelmesini engelleme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 18. Ana tema mimarisi

[Themes.kt](../app/src/main/java/com/hayalos/launcher/Themes.kt) · [SignatureBackdrop.kt](../app/src/main/java/com/hayalos/launcher/SignatureBackdrop.kt) · [ThemeElementAppearance.kt](../app/src/main/java/com/hayalos/launcher/ThemeElementAppearance.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

Mistik mevcut 19 seçeneğin sonuna eklendi.

Bileşen başına özelleştirme ve düşük donanım testi eksik.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 298 | Tek ana yerleşim mimarisi kullanılmalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 300 | Bütün tema varyantları aynı temel bileşen düzenini korumalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 302 | Tema değiştiğinde ana sayfa yapısı, raflar ve menüler bozulmamalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 304 | HayPlayer, HayCast, HayBook, Uygulamalar, Ayarlar ve diğer bölümler aynı tasarım dilini kullanmalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 19. Tema çeşitleri

[Themes.kt](../app/src/main/java/com/hayalos/launcher/Themes.kt) · [SignatureBackdrop.kt](../app/src/main/java/com/hayalos/launcher/SignatureBackdrop.kt) · [ThemeElementAppearance.kt](../app/src/main/java/com/hayalos/launcher/ThemeElementAppearance.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

Mistik mevcut 19 seçeneğin sonuna eklendi.

Bileşen başına özelleştirme ve düşük donanım testi eksik.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 308 | Ana tema | Geliştirildi, cihaz testi bekliyor | Bu satır için ayrı geçer sonuç yok. |
| 309 | Dark | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 310 | Light | Geliştirildi, cihaz testi bekliyor | Bu satır için ayrı geçer sonuç yok. |
| 311 | Doğa | Geliştirildi, cihaz testi bekliyor | Bu satır için ayrı geçer sonuç yok. |
| 312 | Aşk | Geliştirildi, cihaz testi bekliyor | Bu satır için ayrı geçer sonuç yok. |
| 313 | İslami | Geliştirildi, cihaz testi bekliyor | Bu satır için ayrı geçer sonuç yok. |
| 314 | Uzay | Geliştirildi, cihaz testi bekliyor | Bu satır için ayrı geçer sonuç yok. |
| 315 | Teknoloji | Geliştirildi, cihaz testi bekliyor | Bu satır için ayrı geçer sonuç yok. |
| 316 | Sanat | Geliştirildi, cihaz testi bekliyor | Bu satır için ayrı geçer sonuç yok. |
| 317 | Hayvanlar | Geliştirildi, cihaz testi bekliyor | Bu satır için ayrı geçer sonuç yok. |
| 318 | Takımlar | Geliştirildi, cihaz testi bekliyor | Bu satır için ayrı geçer sonuç yok. |
| 319 | Tarih | Geliştirildi, cihaz testi bekliyor | Bu satır için ayrı geçer sonuç yok. |
| 320 | Mistik | Geliştirildi, cihaz testi bekliyor | Bu satır için ayrı geçer sonuç yok. |
| 321 | Gün Batımı | Geliştirildi, cihaz testi bekliyor | Bu satır için ayrı geçer sonuç yok. |
| 322 | Sahil | Geliştirildi, cihaz testi bekliyor | Bu satır için ayrı geçer sonuç yok. |
| 324 | Her tema kendi renk paleti, arka planı, ikon stili ve görsel atmosferine sahip olmalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 326 | Tema tasarımları tam ekran olmalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 328 | Cam Etiket temasında kategori şeritleri, başlıklar ve butonlar dock renk paletiyle uyumlu olmalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 20. Bütün bileşenlere gelişmiş özelleştirme

[Themes.kt](../app/src/main/java/com/hayalos/launcher/Themes.kt) · [SignatureBackdrop.kt](../app/src/main/java/com/hayalos/launcher/SignatureBackdrop.kt) · [ThemeElementAppearance.kt](../app/src/main/java/com/hayalos/launcher/ThemeElementAppearance.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

Mistik mevcut 19 seçeneğin sonuna eklendi.

Bileşen başına özelleştirme ve düşük donanım testi eksik.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 334 | Aşağıdaki bütün alanlara uygun özelleştirme seçenekleri ekle — Üst menü | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 335 | Aşağıdaki bütün alanlara uygun özelleştirme seçenekleri ekle — Dock | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 336 | Aşağıdaki bütün alanlara uygun özelleştirme seçenekleri ekle — Widget'lar | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 337 | Aşağıdaki bütün alanlara uygun özelleştirme seçenekleri ekle — Raflar | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 338 | Aşağıdaki bütün alanlara uygun özelleştirme seçenekleri ekle — Kartlar | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 339 | Aşağıdaki bütün alanlara uygun özelleştirme seçenekleri ekle — Kategoriler | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 340 | Aşağıdaki bütün alanlara uygun özelleştirme seçenekleri ekle — İkonlar | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 341 | Aşağıdaki bütün alanlara uygun özelleştirme seçenekleri ekle — Butonlar | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 342 | Aşağıdaki bütün alanlara uygun özelleştirme seçenekleri ekle — Arka planlar | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 343 | Aşağıdaki bütün alanlara uygun özelleştirme seçenekleri ekle — Yazılar | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 344 | Aşağıdaki bütün alanlara uygun özelleştirme seçenekleri ekle — Açılır pencereler | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 345 | Aşağıdaki bütün alanlara uygun özelleştirme seçenekleri ekle — Odak çerçeveleri | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 349 | Desteklenecek ayarlar — Renk | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 350 | Desteklenecek ayarlar — Hazır renk paletleri | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 351 | Desteklenecek ayarlar — Şekil | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 352 | Desteklenecek ayarlar — Köşe yuvarlaklığı | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 353 | Desteklenecek ayarlar — Genişlik ve yükseklik | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 354 | Desteklenecek ayarlar — Boyut | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 355 | Desteklenecek ayarlar — İkon aralıkları | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 356 | Desteklenecek ayarlar — Saydamlık | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 357 | Desteklenecek ayarlar — Cam efekti | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 358 | Desteklenecek ayarlar — Bulanıklık | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 359 | Desteklenecek ayarlar — Gölge | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 360 | Desteklenecek ayarlar — Işık | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 361 | Desteklenecek ayarlar — Parlama | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 362 | Desteklenecek ayarlar — Kenarlık | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 363 | Desteklenecek ayarlar — Çerçeve | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 364 | Desteklenecek ayarlar — Animasyon türü | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 365 | Desteklenecek ayarlar — Animasyon hızı | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 366 | Desteklenecek ayarlar — Yazı tipi | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 367 | Desteklenecek ayarlar — Yazı boyutu | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 368 | Desteklenecek ayarlar — Yazı kalınlığı | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 369 | Desteklenecek ayarlar — Yazı rengi | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 370 | Desteklenecek ayarlar — Hazır ikon paketleri | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 371 | Desteklenecek ayarlar — Hazır arka planlar | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 372 | Desteklenecek ayarlar — Hazır çerçeveler | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 373 | Desteklenecek ayarlar — Odak görünümü | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 374 | Desteklenecek ayarlar — Canlı ön izleme | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 375 | Desteklenecek ayarlar — Varsayılana döndürme | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 376 | Desteklenecek ayarlar — Kaydetme ve geri yükleme | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 378 | Desteklenecek ayarlar — Boş kutular, görünmeyen fontlar ve sadece artı/eksi işaretinden ibaret ön izlemeler bırakma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 21. Uzun basma düzenleme sistemi

[Themes.kt](../app/src/main/java/com/hayalos/launcher/Themes.kt) · [SignatureBackdrop.kt](../app/src/main/java/com/hayalos/launcher/SignatureBackdrop.kt) · [ThemeElementAppearance.kt](../app/src/main/java/com/hayalos/launcher/ThemeElementAppearance.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

Mistik mevcut 19 seçeneğin sonuna eklendi.

Bileşen başına özelleştirme ve düşük donanım testi eksik.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 382 | Üst menüde ilgili bileşene uzun basınca ayarları açılsın. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 383 | Üst menünün genel ayarlarına uygun ilk butondan erişilebilsin. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 384 | Raf başlığına uzun basınca raf düzenleme açılsın. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 385 | Kartlara uzun basınca kart ayarları açılsın. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 386 | Dock genel ayarları Tüm Uygulamalar butonuna uzun basarak açılabilsin. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 387 | Boş alanlara kumandayla erişilemiyorsa ilk uygun ikon veya butondan bölüm düzenlemesi yapılabilsin. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 22. Birleşik düzenleme merkezi

[Themes.kt](../app/src/main/java/com/hayalos/launcher/Themes.kt) · [SignatureBackdrop.kt](../app/src/main/java/com/hayalos/launcher/SignatureBackdrop.kt) · [ThemeElementAppearance.kt](../app/src/main/java/com/hayalos/launcher/ThemeElementAppearance.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

Mistik mevcut 19 seçeneğin sonuna eklendi.

Bileşen başına özelleştirme ve düşük donanım testi eksik.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 391 | Tema, widget, ikon, yazı tipi ve duvar kâğıdı düzenleyicilerini tek sekmeli merkezde birleştir. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 393 | Gerçek zamanlı ön izleme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 394 | Hazır tasarım paketleri. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 395 | Kullanıcı profilleri. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 396 | Ayarları kaydetme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 397 | İçe ve dışa aktarma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 398 | Varsayılan tasarıma dönme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 399 | Değişiklikleri uygulamadan önce ön izleme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 23. Yeni Ayarlar Merkezi

[Pages.kt](../app/src/main/java/com/hayalos/launcher/Pages.kt) · [SettingsScreenAuditTest.kt](../app/src/androidTest/java/com/hayalos/launcher/SettingsScreenAuditTest.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

TV yan menüsü, kategori rozeti, dikey sayfa ve odak giriş noktası yenilendi.

7 ana gruptaki 18 sekme korunuyor. 29 başlığın bir kısmı başka modüllerde. Tüm ayarların gerçek cihazda tek tek işlev testi eksik.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 405 | Mevcut ayarlar bölümünün bütün görsel tasarımını baştan oluştur. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 407 | İşlevleri kaldırmadan daha modern, küçük, düzenli, anlaşılır ve kumandayla kolay kullanılabilir bir arayüz tasarla. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 409 | Küçük ve orantılı butonlar. | Geliştirildi, cihaz testi bekliyor | Bu satır için ayrı geçer sonuç yok. |
| 410 | Profesyonel ikonlar. | Geliştirildi, cihaz testi bekliyor | Bu satır için ayrı geçer sonuç yok. |
| 411 | Kompakt ayar satırları. | Geliştirildi, cihaz testi bekliyor | Bu satır için ayrı geçer sonuç yok. |
| 412 | Dengeli başlıklar. | Geliştirildi, cihaz testi bekliyor | Bu satır için ayrı geçer sonuç yok. |
| 413 | Gereksiz büyük kartların kaldırılması. | Geliştirildi, cihaz testi bekliyor | Bu satır için ayrı geçer sonuç yok. |
| 414 | Gereksiz boşlukların azaltılması. | Geliştirildi, cihaz testi bekliyor | Bu satır için ayrı geçer sonuç yok. |
| 415 | Okunaklı yazılar. | Geliştirildi, cihaz testi bekliyor | Bu satır için ayrı geçer sonuç yok. |
| 416 | HayalOS ana temasına uygun renkler. | Geliştirildi, cihaz testi bekliyor | Bu satır için ayrı geçer sonuç yok. |
| 417 | Hafif cam efektleri. | Geliştirildi, cihaz testi bekliyor | Bu satır için ayrı geçer sonuç yok. |
| 418 | Düşük donanımda akıcı çalışma. | Geliştirildi, cihaz testi bekliyor | Bu satır için ayrı geçer sonuç yok. |

## 24. TV ayarlar yerleşimi

[Pages.kt](../app/src/main/java/com/hayalos/launcher/Pages.kt) · [SettingsScreenAuditTest.kt](../app/src/androidTest/java/com/hayalos/launcher/SettingsScreenAuditTest.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

TV yan menüsü, kategori rozeti, dikey sayfa ve odak giriş noktası yenilendi.

7 ana gruptaki 18 sekme korunuyor. 29 başlığın bir kısmı başka modüllerde. Tüm ayarların gerçek cihazda tek tek işlev testi eksik.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 422 | Sol tarafta kompakt kategori menüsü, sağ tarafta seçili kategorinin ayarları bulunmalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 426 | Üst bölüm — Ayarlar başlığı. | Geliştirildi, cihaz testi bekliyor | Bu satır için ayrı geçer sonuç yok. |
| 427 | Üst bölüm — Arama. | Geliştirildi, cihaz testi bekliyor | Bu satır için ayrı geçer sonuç yok. |
| 428 | Üst bölüm — Cihaz bilgisi. | Geliştirildi, cihaz testi bekliyor | Bu satır için ayrı geçer sonuç yok. |
| 429 | Üst bölüm — Geri butonu. | Geliştirildi, cihaz testi bekliyor | Bu satır için ayrı geçer sonuç yok. |
| 433 | Sol bölüm — Küçük kategori ikonları. | Geliştirildi, cihaz testi bekliyor | Bu satır için ayrı geçer sonuç yok. |
| 434 | Sol bölüm — Kısa kategori adları. | Geliştirildi, cihaz testi bekliyor | Bu satır için ayrı geçer sonuç yok. |
| 435 | Sol bölüm — Belirgin odak görünümü. | Geliştirildi, cihaz testi bekliyor | Bu satır için ayrı geçer sonuç yok. |
| 439 | Sağ bölüm — Kategori başlığı. | Geliştirildi, cihaz testi bekliyor | Bu satır için ayrı geçer sonuç yok. |
| 440 | Sağ bölüm — Alt ayar grupları. | Geliştirildi, cihaz testi bekliyor | Bu satır için ayrı geçer sonuç yok. |
| 441 | Sağ bölüm — Kompakt ayar satırları. | Geliştirildi, cihaz testi bekliyor | Bu satır için ayrı geçer sonuç yok. |
| 442 | Sağ bölüm — Anahtarlar. | Geliştirildi, cihaz testi bekliyor | Bu satır için ayrı geçer sonuç yok. |
| 443 | Sağ bölüm — Değer seçiciler. | Geliştirildi, cihaz testi bekliyor | Bu satır için ayrı geçer sonuç yok. |
| 444 | Sağ bölüm — Gerektiğinde canlı ön izleme. | Geliştirildi, cihaz testi bekliyor | Bu satır için ayrı geçer sonuç yok. |
| 446 | Sağ bölüm — Alt bölümde uygun kumanda kullanım ipuçları gösterilebilir. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 25. Telefon ve tablet ayarları

[Pages.kt](../app/src/main/java/com/hayalos/launcher/Pages.kt) · [SettingsScreenAuditTest.kt](../app/src/androidTest/java/com/hayalos/launcher/SettingsScreenAuditTest.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

TV yan menüsü, kategori rozeti, dikey sayfa ve odak giriş noktası yenilendi.

7 ana gruptaki 18 sekme korunuyor. 29 başlığın bir kısmı başka modüllerde. Tüm ayarların gerçek cihazda tek tek işlev testi eksik.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 450 | Dikey ekranda kategori ve alt ayar sayfaları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 451 | Yatay ekranda uygun çift sütun. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 452 | Tabletlerde geniş ekranlı ayar merkezi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 453 | Yeterli dokunma alanları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 454 | Sistem çubuklarıyla uyumluluk. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 455 | Taşmayan ve kesilmeyen içerikler. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 26. Ayar kategorileri

[Pages.kt](../app/src/main/java/com/hayalos/launcher/Pages.kt) · [SettingsScreenAuditTest.kt](../app/src/androidTest/java/com/hayalos/launcher/SettingsScreenAuditTest.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

TV yan menüsü, kategori rozeti, dikey sayfa ve odak giriş noktası yenilendi.

7 ana gruptaki 18 sekme korunuyor. 29 başlığın bir kısmı başka modüllerde. Tüm ayarların gerçek cihazda tek tek işlev testi eksik.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 461 | Genel | Yarım kaldı | Mevcut karşılık • Sistem • temel Android tercihleri. Ayrı kategori ve davranış doğrulaması bekliyor. |
| 462 | Ana Sayfa | Yarım kaldı | Mevcut karşılık • Ana ekran. Ayrı kategori ve davranış doğrulaması bekliyor. |
| 463 | Tema ve Görünüm | Yarım kaldı | Mevcut karşılık • Görünüm ve Kişiselleştirme merkezi. Ayrı kategori ve davranış doğrulaması bekliyor. |
| 464 | Üst Menü | Yarım kaldı | Mevcut karşılık • Üst menü ve ikonlar. Ayrı kategori ve davranış doğrulaması bekliyor. |
| 465 | Dock Menü | Yarım kaldı | Mevcut karşılık • Dock. Ayrı kategori ve davranış doğrulaması bekliyor. |
| 466 | Widget'lar | Yarım kaldı | Mevcut karşılık • Widget'ler ve Widget Stüdyosu. Ayrı kategori ve davranış doğrulaması bekliyor. |
| 467 | Raflar ve Kartlar | Yarım kaldı | Mevcut karşılık • Raflar ve kartlar. Ayrı kategori ve davranış doğrulaması bekliyor. |
| 468 | İkonlar ve Yazı Tipleri | Yarım kaldı | Mevcut karşılık • Üst menü ve ikonlar, Icon Studio ve yazı tipi seçenekleri. Ayrı kategori ve davranış doğrulaması bekliyor. |
| 469 | Ekran ve Görüntü | Yarım kaldı | Mevcut karşılık • Sistem • Android görüntü ayarları. Ayrı kategori ve davranış doğrulaması bekliyor. |
| 470 | Ses | Yarım kaldı | Mevcut karşılık • Ses ve medya. Ayrı kategori ve davranış doğrulaması bekliyor. |
| 471 | HayPlayer | Yarım kaldı | Mevcut karşılık • HayPlayer ve oynatma. Ayrı kategori ve davranış doğrulaması bekliyor. |
| 472 | TV ve Radyo | Yarım kaldı | Mevcut karşılık • HayPlayer içinden TV ve radyo. Ayrı kategori ve davranış doğrulaması bekliyor. |
| 473 | Kaynak Merkezi | Yarım kaldı | Mevcut karşılık • HayPlayer içinden Kaynak Merkezi. Ayrı kategori ve davranış doğrulaması bekliyor. |
| 474 | Yayın Kayıtları | Yarım kaldı | Mevcut karşılık • HayPlayer içinden kayıt işlemleri. Ayrı kategori ve davranış doğrulaması bekliyor. |
| 475 | HayCast | Yarım kaldı | Mevcut karşılık • HayCast • Sistem Bağlantıları. Ayrı kategori ve davranış doğrulaması bekliyor. |
| 476 | PWA Kumanda | Yarım kaldı | Mevcut karşılık • HayCast ile eşleştirilen PWA içindeki ayarlar. Ayrı kategori ve davranış doğrulaması bekliyor. |
| 477 | HayBook | Yarım kaldı | Mevcut karşılık • HayBook içindeki okuma seçenekleri. Ayrı kategori ve davranış doğrulaması bekliyor. |
| 478 | Uygulamalar | Yarım kaldı | Mevcut karşılık • Uygulamalar. Ayrı kategori ve davranış doğrulaması bekliyor. |
| 479 | Kumanda ve Giriş Cihazları | Yarım kaldı | Mevcut karşılık • Kumanda ve Aksesuarlar. Ayrı kategori ve davranış doğrulaması bekliyor. |
| 480 | Ağ ve Bağlantı | Yarım kaldı | Mevcut karşılık • Sistem • Android ağ ayarları. Ayrı kategori ve davranış doğrulaması bekliyor. |
| 481 | Bildirimler | Yarım kaldı | Mevcut karşılık • Bildirim ve izin merkezi. Ayrı kategori ve davranış doğrulaması bekliyor. |
| 482 | Depolama | Yarım kaldı | Mevcut karşılık • Sistem • Depolama yönetimi. Ayrı kategori ve davranış doğrulaması bekliyor. |
| 483 | Opsiyonel Bileşenler | Yarım kaldı | Mevcut karşılık • Sistem • Modül ve bileşen merkezi. Ayrı kategori ve davranış doğrulaması bekliyor. |
| 484 | Performans | Yarım kaldı | Mevcut karşılık • Sistem • Performance Lab ve sistem durumu. Ayrı kategori ve davranış doğrulaması bekliyor. |
| 485 | Erişilebilirlik | Yarım kaldı | Mevcut karşılık • Aksesuarlar • Altyazı ve sistem erişilebilirlik tercihleri. Ayrı kategori ve davranış doğrulaması bekliyor. |
| 486 | Güvenlik ve Gizlilik | Yarım kaldı | Mevcut karşılık • Profiller ve güvenlik, Sistem • Gizlilik ve izin denetimi. Ayrı kategori ve davranış doğrulaması bekliyor. |
| 487 | Yedekleme ve Geri Yükleme | Yarım kaldı | Mevcut karşılık • Yedekleme. Ayrı kategori ve davranış doğrulaması bekliyor. |
| 488 | Güncelleme Merkezi | Yarım kaldı | Mevcut karşılık • Güncellemeler. Ayrı kategori ve davranış doğrulaması bekliyor. |
| 489 | Yardım ve Hakkımızda | Yarım kaldı | Mevcut karşılık • Sistem • HayalOS kullanım kılavuzu ve Hakkımızda. Ayrı kategori ve davranış doğrulaması bekliyor. |
| 491 | HayFeed, HayLife ve HayUniverse kategorileri bulunmamalı. | Tamamlandı ve doğrulandı | Ayar kategorileri ve eski rota adları tarandı. Kaldırılan kategori yok. |

## 27. Ayar bileşenleri

[Pages.kt](../app/src/main/java/com/hayalos/launcher/Pages.kt) · [SettingsScreenAuditTest.kt](../app/src/androidTest/java/com/hayalos/launcher/SettingsScreenAuditTest.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

TV yan menüsü, kategori rozeti, dikey sayfa ve odak giriş noktası yenilendi.

7 ana gruptaki 18 sekme korunuyor. 29 başlığın bir kısmı başka modüllerde. Tüm ayarların gerçek cihazda tek tek işlev testi eksik.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 497 | Kompakt açma/kapatma anahtarı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 498 | İkonlu ayar satırı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 499 | Açılır seçenek listesi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 500 | Renk seçici. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 501 | Hazır palet seçici. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 502 | Boyut ayarlayıcı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 503 | Saydamlık ayarlayıcı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 504 | Font seçici. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 505 | İkon paketi seçici. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 506 | Animasyon seçici. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 507 | Çerçeve seçici. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 508 | Arka plan seçici. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 509 | Canlı ön izleme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 510 | Onay penceresi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 511 | İzin durumu göstergesi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 512 | Depolama göstergesi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 513 | İndirme ilerleme göstergesi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 515 | Normal, odaklanmış, seçilmiş, basılmış ve devre dışı durumları belirgin olmalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 28. Ayarların işlevsel denetimi

[Pages.kt](../app/src/main/java/com/hayalos/launcher/Pages.kt) · [SettingsScreenAuditTest.kt](../app/src/androidTest/java/com/hayalos/launcher/SettingsScreenAuditTest.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/993b9809a0e2005853390484750f10ff8543b07d)

TV yan menüsü, kategori rozeti, dikey sayfa ve odak giriş noktası yenilendi.

7 ana gruptaki 18 sekme korunuyor. 29 başlığın bir kısmı başka modüllerde. Tüm ayarların gerçek cihazda tek tek işlev testi eksik.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 521 | Ayar arayüzü → Ayar değeri → Kalıcı depolama → İlgili bileşen → Gerçek davranış. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 523 | Karşılığı olmayan ayarları düzelt. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 524 | İşlevsiz butonları düzelt. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 525 | Eksik ayarları tamamla. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 526 | Ayarların yeniden başlatma sonrasında korunmasını sağla. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 527 | Değişiklikleri mümkün olduğunda anında uygula. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 528 | Eski ayarların uyumluluğunu koru. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 529 | Ayarlarda arama özelliğini tamamla. | Geliştirildi, cihaz testi bekliyor | Arama sonucuna basınca doğrudan işlem çalıştırma kaldırıldı. Sekmeye ve satıra geçiş için emülatör testi eklendi. |
| 530 | Arama sonucundan doğrudan ilgili ayara gidilebilsin. | Geliştirildi, cihaz testi bekliyor | Arama sonucuna basınca doğrudan işlem çalıştırma kaldırıldı. Sekmeye ve satıra geçiş için emülatör testi eklendi. |
| 531 | Desteklenmeyen cihaz özelliklerini doğru şekilde göster. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 532 | Ayarları dışa ve içe aktarma desteğini tamamla. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 29. HayPlayer arayüzü

[HayTvPlayer.kt](../app/src/main/java/com/hayalos/launcher/HayTvPlayer.kt) · [HayTvChannelNavigation.kt](../app/src/main/java/com/hayalos/launcher/HayTvChannelNavigation.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/1c0b274602d95b8c76c31e7e3ab3baba8b171f70)

Sayfa geçişinde kaynak ve kanal kimliği kullanılıyor.

Akış, cihaz ve fiziksel kumanda testi gerekiyor.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 538 | Tek ve tam ekran oynatıcı mimarisini koru. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 540 | Mevcut işlevleri eksiltmeden arayüzü daha şık hâle getir. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 542 | Üstte ince kategori şeridi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 543 | Altta yatay kanal logoları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 544 | Yarı saydam kontrol alanları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 545 | TV, Film, Dizi ve Radyo butonları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 546 | Favori TV ve Favori Radyo. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 547 | Araçlar ve Kütüphanem. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 548 | Üst sağ butonları sağ kenara hizala. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 549 | Sol üst logonun yüksekliğini yaklaşık %25 azalt. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 550 | Logo yatay oranını uygun şekilde artır. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 551 | Alt butonları simetrik ve düzenli yerleştir. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 552 | Mobil yatay ekranda taşmaları gider. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 553 | Kategori ve kanal listelerinin üst üste binmesini engelle. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 554 | Menülerin doğru açılıp kapanmasını sağla. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 30. Kanal ve kategori sistemi

[HayTvPlayer.kt](../app/src/main/java/com/hayalos/launcher/HayTvPlayer.kt) · [HayTvChannelNavigation.kt](../app/src/main/java/com/hayalos/launcher/HayTvChannelNavigation.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/1c0b274602d95b8c76c31e7e3ab3baba8b171f70)

Sayfa geçişinde kaynak ve kanal kimliği kullanılıyor.

Akış, cihaz ve fiziksel kumanda testi gerekiyor.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 558 | İlk açılışta ince yatay kanal şeridi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 559 | Kaydırılabilir kanal listesi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 560 | Kanal logoları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 561 | Tür ve ülke kategorileri. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 562 | Kanal arama. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 563 | Favoriler. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 564 | Son izlenen kanallar. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 565 | TV ve radyo listelerini ayrı tutma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 566 | Kanal değiştirme hızını artırma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 567 | İlk üç kanaldan sonra başa dönme hatasını giderme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 31. EPG

[HayTvPlayer.kt](../app/src/main/java/com/hayalos/launcher/HayTvPlayer.kt) · [HayTvChannelNavigation.kt](../app/src/main/java/com/hayalos/launcher/HayTvChannelNavigation.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/1c0b274602d95b8c76c31e7e3ab3baba8b171f70)

Sayfa geçişinde kaynak ve kanal kimliği kullanılıyor.

Akış, cihaz ve fiziksel kumanda testi gerekiyor.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 571 | Şık ve ince yarı saydam EPG penceresi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 572 | Kanal logosu. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 573 | Şu anki program. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 574 | Sonraki program. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 575 | Program başlangıç ve bitiş saatleri. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 576 | Program açıklaması. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 577 | EPG üzerinden kayıt planlama. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 578 | Saat dilimi ve tarih doğrulaması. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 579 | EPG butonunu PIP alanıyla uyumlu yerleştirme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 32. Oynatıcı kontrolleri

[HayTvPlayer.kt](../app/src/main/java/com/hayalos/launcher/HayTvPlayer.kt) · [HayTvChannelNavigation.kt](../app/src/main/java/com/hayalos/launcher/HayTvChannelNavigation.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/1c0b274602d95b8c76c31e7e3ab3baba8b171f70)

Sayfa geçişinde kaynak ve kanal kimliği kullanılıyor.

Akış, cihaz ve fiziksel kumanda testi gerekiyor.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 583 | Oynat ve duraklat. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 584 | Ses artır ve azalt. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 585 | Sessize al. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 586 | Kanal artır ve azalt. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 587 | İleri ve geri sar. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 588 | Oynatma hızı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 589 | Ses dili. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 590 | Altyazı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 591 | Görüntü kalitesi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 592 | Ekran oranı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 593 | PIP. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 594 | EPG. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 595 | Favori. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 596 | Kontrol kilidi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 597 | Kayıt. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 598 | Mini player. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 599 | Çoklu ekran. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 601 | Bütün butonlar gerçek işlevlere bağlı olmalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 33. Dokunmatik hareketler

[HayTvPlayer.kt](../app/src/main/java/com/hayalos/launcher/HayTvPlayer.kt) · [HayTvChannelNavigation.kt](../app/src/main/java/com/hayalos/launcher/HayTvChannelNavigation.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/1c0b274602d95b8c76c31e7e3ab3baba8b171f70)

Sayfa geçişinde kaynak ve kanal kimliği kullanılıyor.

Akış, cihaz ve fiziksel kumanda testi gerekiyor.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 605 | Sol dikey kaydırma: Parlaklık. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 606 | Sağ dikey kaydırma: Ses. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 607 | Çift dokunma: İleri veya geri sarma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 608 | Uygun kaydırma hareketi: Kanal değiştirme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 609 | Tek dokunma: Kontrolleri gösterme veya gizleme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 610 | Kontrol kilidi: Bütün oynatıcı hareketlerini kapsama. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 612 | Otomatik klavye açılmasını engelle. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 34. Yayın kalitesi ve oynatma motoru

[HayTvPlayer.kt](../app/src/main/java/com/hayalos/launcher/HayTvPlayer.kt) · [HayTvChannelNavigation.kt](../app/src/main/java/com/hayalos/launcher/HayTvChannelNavigation.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/1c0b274602d95b8c76c31e7e3ab3baba8b171f70)

Sayfa geçişinde kaynak ve kanal kimliği kullanılıyor.

Akış, cihaz ve fiziksel kumanda testi gerekiyor.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 616 | Media3/ExoPlayer altyapısını incele. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 617 | HLS, DASH, MP4 ve diğer desteklenen formatları doğrula. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 618 | Adaptif bitrate sistemi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 619 | Otomatik ve manuel kalite seçimi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 620 | Donanımsal kod çözme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 621 | Uygun yazılımsal yedek çözüm. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 622 | Ses ve görüntü senkronizasyonu. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 623 | HDR ve SDR uyumluluğu. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 624 | Ağ durumuna göre tamponlama. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 625 | Yayın açılış süresini azaltma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 626 | Donma ve bağlantı kopmalarını azaltma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 627 | Ses odağında kullanıcı ses seviyesini koruma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 628 | İkinci ekranın açılmama sorununu düzeltme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 629 | Yayın kapanınca kaynakları serbest bırakma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 35. Hazır yayın kataloğu

[audit_ready_catalog.py](../scripts/audit_ready_catalog.py) · [READY_TV_RADIO_AUDIT.md](../docs/READY_TV_RADIO_AUDIT.md) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

144 TV, 690 radyo, 914 adres. Yeni kaynak eklenmedi.

Yayıncı kanıtı yok. Güncel oynatma ve kalite ölçümleri eksik.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 635 | Türkiye'deki ve uluslararası resmî yayıncıları, izinli internet yayınlarını ve açık yayın altyapılarını araştır. | Harici izin veya yapılandırma gerekiyor | Bu satır için ayrı geçer sonuç yok. |
| 637 | Sadece kullanımı ve yeniden sunulması izinli kaynakları hazır kataloğa ekle. | Harici izin veya yapılandırma gerekiyor | Bu satır için ayrı geçer sonuç yok. |
| 639 | Mümkün olan en yüksek izinli görüntü ve ses kalitesini kullan. | Harici izin veya yapılandırma gerekiyor | Bu satır için ayrı geçer sonuç yok. |
| 641 | SD | Harici izin veya yapılandırma gerekiyor | Bu satır için ayrı geçer sonuç yok. |
| 642 | HD | Harici izin veya yapılandırma gerekiyor | Bu satır için ayrı geçer sonuç yok. |
| 643 | Full HD | Harici izin veya yapılandırma gerekiyor | Bu satır için ayrı geçer sonuç yok. |
| 644 | Desteklenen ve izinli 4K | Harici izin veya yapılandırma gerekiyor | Bu satır için ayrı geçer sonuç yok. |
| 646 | Hazır yayınlar yalnızca kullanıcı tarafından eklenen M3U listelerine bağımlı olmamalı. | Harici izin veya yapılandırma gerekiyor | Bu satır için ayrı geçer sonuç yok. |
| 648 | Resmî API, yayıncı altyapısı ve izinli doğrudan yayın yöntemlerini araştır. | Harici izin veya yapılandırma gerekiyor | Bu satır için ayrı geçer sonuç yok. |

## 36. TV kategorileri

[audit_ready_catalog.py](../scripts/audit_ready_catalog.py) · [READY_TV_RADIO_AUDIT.md](../docs/READY_TV_RADIO_AUDIT.md) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

144 TV, 690 radyo, 914 adres. Yeni kaynak eklenmedi.

Yayıncı kanıtı yok. Güncel oynatma ve kalite ölçümleri eksik.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 652 | Ulusal | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 653 | Yerel | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 654 | Spor | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 655 | Haber | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 656 | Belgesel | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 657 | Çocuk | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 658 | Müzik | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 659 | Kültür | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 660 | Uluslararası | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 661 | Ülke bazlı kategoriler | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 37. Radyo sistemi

[audit_ready_catalog.py](../scripts/audit_ready_catalog.py) · [READY_TV_RADIO_AUDIT.md](../docs/READY_TV_RADIO_AUDIT.md) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

144 TV, 690 radyo, 914 adres. Yeni kaynak eklenmedi.

Yayıncı kanıtı yok. Güncel oynatma ve kalite ölçümleri eksik.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 665 | Ulusal radyolar. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 666 | Yerel radyolar. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 667 | Müzik türlerine göre radyolar. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 668 | Haber radyoları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 669 | Kanal logoları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 670 | Favori Radyo. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 671 | Yüksek ses kalitesi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 672 | Radyo rafıyla doğru eşleşme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 38. Yayın sağlık kontrolü

[audit_ready_catalog.py](../scripts/audit_ready_catalog.py) · [READY_TV_RADIO_AUDIT.md](../docs/READY_TV_RADIO_AUDIT.md) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

144 TV, 690 radyo, 914 adres. Yeni kaynak eklenmedi.

Yayıncı kanıtı yok. Güncel oynatma ve kalite ölçümleri eksik.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 676 | Çalışmayan kaynakları tespit et. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 677 | Yayın açılış süresini ölç. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 678 | Tamponlama ve donma oranlarını incele. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 679 | İzinli alternatif kaynaklara geçiş sağla. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 680 | EPG eşleştirmesini doğrula. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 681 | Kataloğu önbellekten hızlı aç. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 682 | Arka planda güncelle. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 683 | Kullanıcı kaynaklarıyla hazır kaynakları ayrı tut. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 685 | Bir yayının internette açık olması yeniden dağıtım izni anlamına gelmez. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 687 | DRM, üyelik, coğrafi kısıtlama ve erişim kontrollerini aşma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 39. Kaynak türleri

[HayTvSourceCenter.kt](../app/src/main/java/com/hayalos/launcher/HayTvSourceCenter.kt) · [HayalOptionalComponentsTest.kt](../app/src/androidTest/java/com/hayalos/launcher/HayalOptionalComponentsTest.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

QuickJS için ağ kullanmayan gerçek betik testi eklendi.

Harici sağlayıcı onayı ve ağ sınırı incelemesi sürüyor.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 693 | M3U | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 694 | M3U8 | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 695 | JSON | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 696 | URL | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 697 | Yerel dosya | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 698 | Desteklenen Xtream kaynakları | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 699 | GitHub | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 700 | GitLab | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 701 | İzinli JavaScript kaynakları | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 702 | Uygun kısa kod ve katalog sistemleri | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 704 | Kaynak ekleme, düzenleme, silme, yenileme ve yedekleme işlevlerini tamamla. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 40. QuickJS

[HayTvSourceCenter.kt](../app/src/main/java/com/hayalos/launcher/HayTvSourceCenter.kt) · [HayalOptionalComponentsTest.kt](../app/src/androidTest/java/com/hayalos/launcher/HayalOptionalComponentsTest.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

QuickJS için ağ kullanmayan gerçek betik testi eklendi.

Harici sağlayıcı onayı ve ağ sınırı incelemesi sürüyor.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 708 | Manifest keşfini tamamla. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 709 | İmzalı opsiyonel bileşen kurulumunu doğrula. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 710 | Yerel JavaScript dosyası seçimini tamamla. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 711 | QuickJS IPC çalışma sistemini test et. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 712 | Film ve dizi kimliklerini eşleştir. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 713 | Sezon ve bölüm bilgilerini eşleştir. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 714 | Uygun HTTP(S) yayın adaylarını işle. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 715 | JavaScript kaynaklarını izole çalıştır. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 716 | Kullanıcı onayı olmadan kod çalıştırma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 717 | Dosya, ağ ve hassas veri erişimini sınırlandır. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 718 | Bellek ve işlem süresi sınırları koy. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 719 | Bozuk kaynakların uygulamayı çökertmesini engelle. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 41. Kaynak onay sistemi

[HayTvSourceCenter.kt](../app/src/main/java/com/hayalos/launcher/HayTvSourceCenter.kt) · [HayalOptionalComponentsTest.kt](../app/src/androidTest/java/com/hayalos/launcher/HayalOptionalComponentsTest.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

QuickJS için ağ kullanmayan gerçek betik testi eklendi.

Harici sağlayıcı onayı ve ağ sınırı incelemesi sürüyor.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 723 | Hazır kaynak ekleme ve kullanıcı kaynakları için şık bilgilendirme penceresi oluştur. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 725 | Kaynağın türü. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 726 | Kaynağın sağlayıcısı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 727 | Kullanım koşulları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 728 | Telif bilgisi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 729 | Kullanıcı sorumlulukları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 730 | Güvenlik uyarıları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 731 | Onay ve iptal. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 733 | Sorumluluk bildiriminin geliştiricinin bütün hukuki yükümlülüklerini otomatik olarak ortadan kaldırdığını iddia etme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 42. Anlık ve zamanlanmış kayıt

[HayTvRecordingStorage.kt](../app/src/main/java/com/hayalos/launcher/HayTvRecordingStorage.kt) · [HayTvScheduledRecording.kt](../app/src/main/java/com/hayalos/launcher/HayTvScheduledRecording.kt) · [HayTvDriveRecording.kt](../app/src/main/java/com/hayalos/launcher/HayTvDriveRecording.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

Mevcut kayıt yolları korundu.

Yayın hakkı, cihaz, depolama ve Drive OAuth gerekli.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 739 | Anlık TV kaydı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 740 | Uygun radyo kaydı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 741 | EPG üzerinden program seçerek kayıt. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 742 | Elle başlangıç ve bitiş saati belirleme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 743 | Kalıcı kayıt zamanlaması. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 744 | Cihaz yeniden başlatıldığında zamanlamayı koruma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 745 | Çakışan kayıtları doğru yönetme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 746 | Desteklenen Android sürümlerinde gerekli arka plan çalışma izinlerini yönetme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 43. Kayıt kontrol paneli

[HayTvRecordingStorage.kt](../app/src/main/java/com/hayalos/launcher/HayTvRecordingStorage.kt) · [HayTvScheduledRecording.kt](../app/src/main/java/com/hayalos/launcher/HayTvScheduledRecording.kt) · [HayTvDriveRecording.kt](../app/src/main/java/com/hayalos/launcher/HayTvDriveRecording.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

Mevcut kayıt yolları korundu.

Yayın hakkı, cihaz, depolama ve Drive OAuth gerekli.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 750 | Kayıt başlatıldığında sağ üstte küçük ve şık kontrol alanı göster. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 752 | Kayıt süresi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 753 | Duraklat. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 754 | Devam Et. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 755 | Sonlandır. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 756 | Depolama bilgisi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 758 | Duraklatma desteklenmeyen kayıt türlerinde doğru alternatif davranışı açıkla. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 44. Kayıt kütüphanesi

[HayTvRecordingStorage.kt](../app/src/main/java/com/hayalos/launcher/HayTvRecordingStorage.kt) · [HayTvScheduledRecording.kt](../app/src/main/java/com/hayalos/launcher/HayTvScheduledRecording.kt) · [HayTvDriveRecording.kt](../app/src/main/java/com/hayalos/launcher/HayTvDriveRecording.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

Mevcut kayıt yolları korundu.

Yayın hakkı, cihaz, depolama ve Drive OAuth gerekli.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 762 | Film, dizi ve program kayıtları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 763 | Sezon ve bölüm klasörleri. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 764 | Tarih ve kanal bilgisi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 765 | Kayıt oynatma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 766 | Kayıt silme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 767 | Silme butonunda kumanda odağı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 768 | ZIP dışa aktarma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 769 | Desteklenen kayıt formatları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 770 | Büyük dosya yönetimi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 771 | Kesilen kayıtların güvenli kurtarılması. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 45. Kayıt hedefleri

[HayTvRecordingStorage.kt](../app/src/main/java/com/hayalos/launcher/HayTvRecordingStorage.kt) · [HayTvScheduledRecording.kt](../app/src/main/java/com/hayalos/launcher/HayTvScheduledRecording.kt) · [HayTvDriveRecording.kt](../app/src/main/java/com/hayalos/launcher/HayTvDriveRecording.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

Mevcut kayıt yolları korundu.

Yayın hakkı, cihaz, depolama ve Drive OAuth gerekli.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 775 | Yerel depolama. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 776 | USB depolama. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 777 | Kullanıcı tarafından seçilen klasör. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 778 | Google Drive. | Harici izin veya yapılandırma gerekiyor | Bu satır için ayrı geçer sonuç yok. |
| 780 | Google Drive OAuth bağlantısını tamamla. | Harici izin veya yapılandırma gerekiyor | Bu satır için ayrı geçer sonuç yok. |
| 782 | Harici OAuth yapılandırması gerekiyorsa açıkça bildir. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 784 | Kimlik bilgilerini kaynak koduna gömme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 786 | Sadece kayıt izni bulunan yayınları kaydet. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 46. HayCast altyapısı

[HayCastWebRtcCaptureService.kt](../app/src/main/java/com/hayalos/launcher/HayCastWebRtcCaptureService.kt) · [PhoneEditCenter.kt](../app/src/main/java/com/hayalos/launcher/PhoneEditCenter.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

İletişim ve oturum denetimleri güncellendi.

Fiziksel telefon ve TV, ekran izni ve gecikme ölçümü eksik.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 792 | WebRTC bağlantısını doğrula. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 793 | Ekran aktarımını test et. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 794 | Telefon, tablet ve Android TV bağlantılarını doğrula. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 795 | Yerel ağ cihaz keşfini iyileştir. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 796 | Ses ve görüntü gecikmesini azalt. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 797 | Bitrate ve kalite seçeneklerini tamamla. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 798 | Bağlantı kopunca güvenli yeniden bağlanma sağla. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 799 | Kullanıcı onaylı eşleştirme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 800 | Yetkisiz bağlantıları engelleme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 801 | İmzalı Android 13 çalışma zamanı testi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 802 | HayCast ve WebRTC bileşenlerini ana APK'da koruma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 47. Yeni PWA görünümü

[haycast-pwa/index.html](../haycast-pwa/index.html) · [haycast-pwa/sw.js](../haycast-pwa/sw.js) · [test_haycast_browser.py](../scripts/test_haycast_browser.py) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

v68 kumanda, açık görünüm, bağlantı şeridi ve yerel çıkış uygulandı.

Chromium ile yerel sunucu kullanıldı. Mobil tarayıcı ve canlı Worker bekliyor.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 808 | PWA kumanda arayüzünü baştan tasarla. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 810 | Daha gelişmiş, profesyonel, şık, anlaşılır ve tek elle kullanılabilir olmalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 812 | Tam ekran görünüm. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 813 | Kompakt butonlar. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 814 | Dengeli boşluklar. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 815 | Mevcut tasarıma göre gereksiz büyük alanları küçült. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 816 | Mümkün olduğunca tek ekrana sığdır. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 817 | HayalOS tema renkleri. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 818 | Dark ve Light desteği. | Tamamlandı ve doğrulandı | Chromium senaryosu geçti. Yerel bağlantı ve tarayıcı kapsamı. [Görsel](promotion/assets/pwa/kumanda.png) |
| 819 | Küçük ekranlara uyum. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 820 | Kullanıcı tarafından düzenlenebilir butonlar. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 821 | Gereksiz büyük marka ve logo alanları kullanma. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |

## 48. PWA kumanda yerleşimi

[haycast-pwa/index.html](../haycast-pwa/index.html) · [haycast-pwa/sw.js](../haycast-pwa/sw.js) · [test_haycast_browser.py](../scripts/test_haycast_browser.py) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

v68 kumanda, açık görünüm, bağlantı şeridi ve yerel çıkış uygulandı.

Chromium ile yerel sunucu kullanıldı. Mobil tarayıcı ve canlı Worker bekliyor.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 827 | Üst ince bağlantı alanı — Yan menü. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 828 | Üst ince bağlantı alanı — Bağlı cihaz adı. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 829 | Üst ince bağlantı alanı — Bağlantı durumu. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 830 | Üst ince bağlantı alanı — Gecikme göstergesi. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 831 | Üst ince bağlantı alanı — Cihaz değiştirme. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 832 | Üst ince bağlantı alanı — Bağlantı kesme. | Tamamlandı ve doğrulandı | Chromium senaryosu geçti. Yerel bağlantı ve tarayıcı kapsamı. [Görsel](promotion/assets/pwa/kumanda.png) |
| 836 | Sistem kontrol alanı — Desteklenen güç ve uyku işlemleri. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 837 | Sistem kontrol alanı — Home. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 838 | Sistem kontrol alanı — Geri. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 839 | Sistem kontrol alanı — Menü. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 840 | Sistem kontrol alanı — Tüm Uygulamalar. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 841 | Sistem kontrol alanı — Ayarlar. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 845 | Merkez kontrol alanı — Yukarı. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 846 | Merkez kontrol alanı — Aşağı. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 847 | Merkez kontrol alanı — Sağ. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 848 | Merkez kontrol alanı — Sol. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 849 | Merkez kontrol alanı — Ortada OK. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 850 | Merkez kontrol alanı — Uzun basma desteği. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 854 | Ses ve kanal alanı — Ses artır. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 855 | Ses ve kanal alanı — Ses azalt. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 856 | Ses ve kanal alanı — Sessize al. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 857 | Ses ve kanal alanı — Kanal artır. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 858 | Ses ve kanal alanı — Kanal azalt. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 862 | Medya alanı — Önceki. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 863 | Medya alanı — Geri sar. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 864 | Medya alanı — Oynat/Duraklat. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 865 | Medya alanı — İleri sar. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 866 | Medya alanı — Sonraki. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 867 | Medya alanı — Durdur. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 871 | Alt araç alanı — Klavye. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 872 | Alt araç alanı — Touchpad. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 873 | Alt araç alanı — Sayısal tuş takımı. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 874 | Alt araç alanı — Gamepad. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 875 | Alt araç alanı — Uygulama kısayolları. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |

## 49. PWA klavye

[haycast-pwa/index.html](../haycast-pwa/index.html) · [haycast-pwa/sw.js](../haycast-pwa/sw.js) · [test_haycast_browser.py](../scripts/test_haycast_browser.py) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

v68 kumanda, açık görünüm, bağlantı şeridi ve yerel çıkış uygulandı.

Chromium ile yerel sunucu kullanıldı. Mobil tarayıcı ve canlı Worker bekliyor.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 879 | Türkçe Q ve F klavye. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 880 | Türkçe karakterler. | Tamamlandı ve doğrulandı | Chromium senaryosu geçti. Yerel bağlantı ve tarayıcı kapsamı. [Görsel](promotion/assets/pwa/kumanda.png) |
| 881 | Enter. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 882 | Escape. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 883 | Tab. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 884 | Silme. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 885 | Boşluk. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 886 | Yön tuşları. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 887 | Metin gönderme. | Tamamlandı ve doğrulandı | Chromium senaryosu geçti. Yerel bağlantı ve tarayıcı kapsamı. [Görsel](promotion/assets/pwa/kumanda.png) |
| 888 | TV ile senkronizasyon. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 889 | Fiziksel klavye desteği. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 890 | Klavye açılınca kontrollerin düzgün yeniden yerleşmesi. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |

## 50. PWA touchpad ve fare

[haycast-pwa/index.html](../haycast-pwa/index.html) · [haycast-pwa/sw.js](../haycast-pwa/sw.js) · [test_haycast_browser.py](../scripts/test_haycast_browser.py) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

v68 kumanda, açık görünüm, bağlantı şeridi ve yerel çıkış uygulandı.

Chromium ile yerel sunucu kullanıldı. Mobil tarayıcı ve canlı Worker bekliyor.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 894 | Klavye ve touchpad alanını tek butonla açıp kapatma. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 895 | Ayarlanabilir hassasiyet. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 896 | Tek dokunma. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 897 | Çift dokunma. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 898 | Uzun basma. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 899 | Kaydırma. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 900 | Sol ve sağ fare tıklaması. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 901 | Desteklenen sürükleme işlemleri. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 902 | Bağlantı gecikmesinde çift komutları engelleme. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |

## 51. PWA uygulama kısayolları

[haycast-pwa/index.html](../haycast-pwa/index.html) · [haycast-pwa/sw.js](../haycast-pwa/sw.js) · [test_haycast_browser.py](../scripts/test_haycast_browser.py) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

v68 kumanda, açık görünüm, bağlantı şeridi ve yerel çıkış uygulandı.

Chromium ile yerel sunucu kullanıldı. Mobil tarayıcı ve canlı Worker bekliyor.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 906 | Kullanıcı kısayolları değiştirebilmeli. | Tamamlandı ve doğrulandı | Chromium senaryosu geçti. Yerel bağlantı ve tarayıcı kapsamı. [Görsel](promotion/assets/pwa/kumanda.png) |
| 908 | YouTube | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 909 | Netflix | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 910 | Prime Video | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 911 | Disney+ | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 912 | Spotify | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 913 | Stremio | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 914 | HayPlayer | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 915 | HayBook | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 916 | Cihazdaki diğer uygulamalar | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 918 | Kurulu olmayan uygulamalar için doğru bilgi göster. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 920 | HayFeed ve HayLife kısayolları bulunmamalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 52. PWA gamepad

[haycast-pwa/index.html](../haycast-pwa/index.html) · [haycast-pwa/sw.js](../haycast-pwa/sw.js) · [test_haycast_browser.py](../scripts/test_haycast_browser.py) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

v68 kumanda, açık görünüm, bağlantı şeridi ve yerel çıkış uygulandı.

Chromium ile yerel sunucu kullanıldı. Mobil tarayıcı ve canlı Worker bekliyor.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 924 | Yatay tam ekran. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 925 | D-Pad. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 926 | A, B, X, Y. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 927 | Start ve Select. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 928 | L1, L2, R1, R2. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 929 | Desteklenen analog kontroller. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 930 | Buton konumu. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 931 | Buton boyutu. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 932 | Saydamlık. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 933 | Titreşim geri bildirimi. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 934 | Düşük gecikmeli kontrol. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 936 | Android'in izin vermediği sistem geneli oyun kontrolünü çalışıyormuş gibi gösterme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 53. PWA yan menüsü

[haycast-pwa/index.html](../haycast-pwa/index.html) · [haycast-pwa/sw.js](../haycast-pwa/sw.js) · [test_haycast_browser.py](../scripts/test_haycast_browser.py) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

v68 kumanda, açık görünüm, bağlantı şeridi ve yerel çıkış uygulandı.

Chromium ile yerel sunucu kullanıldı. Mobil tarayıcı ve canlı Worker bekliyor.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 940 | Kumanda | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 941 | Gamepad | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 942 | Klavye ve Touchpad | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 943 | Bağlı Cihazlar | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 944 | Uygulama Kısayolları | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 945 | Kumanda Özelleştirme | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 946 | PWA Ayarları | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 947 | Güncelleme Merkezi | Tamamlandı ve doğrulandı | Chromium senaryosu geçti. Yerel bağlantı ve tarayıcı kapsamı. [Görsel](promotion/assets/pwa/kumanda.png) |
| 948 | Yazılım Bilgileri | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 949 | Kullanım Kılavuzu | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 950 | İletişim | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 951 | Hakkımızda | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 953 | İletişim: info@hayalos.tech | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 955 | Site: https://hayalos.tech | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 957 | Bütün menüler gerçek işlevlere bağlı olmalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 54. PWA kurulum ve güncelleme

[haycast-pwa/index.html](../haycast-pwa/index.html) · [haycast-pwa/sw.js](../haycast-pwa/sw.js) · [test_haycast_browser.py](../scripts/test_haycast_browser.py) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

v68 kumanda, açık görünüm, bağlantı şeridi ve yerel çıkış uygulandı.

Chromium ile yerel sunucu kullanıldı. Mobil tarayıcı ve canlı Worker bekliyor.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 961 | QR kodla güvenli eşleştirme. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 962 | QR okutulunca desteklenen tarayıcılarda kurulum seçeneği. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 963 | PWA indirme butonu. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 964 | Kurulum desteği olmayan tarayıcılar için açıklama. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 965 | Doğru manifest. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 966 | Doğru uygulama ikonları. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 967 | Service Worker. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 968 | Önbellek yönetimi. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 969 | Yeni sürüm bildirimi. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 970 | Kullanıcı ayarlarını koruma. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 971 | Güvenli yeniden bağlanma. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |
| 972 | Eşleştirme oturumlarını sonlandırma. | Yarım kaldı | HayCast v68 yerel regresyon paketi geçti. Bu alt madde ayrıca sınanmadı. |

## 55. Kitap rafı tasarımı

[HayBookLibrary.kt](../app/src/main/java/com/hayalos/launcher/HayBookLibrary.kt) · [HayBookPage.kt](../app/src/main/java/com/hayalos/launcher/HayBookPage.kt) · [HayBookLibraryTest.kt](../app/src/test/java/com/hayalos/launcher/HayBookLibraryTest.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/1c0b274602d95b8c76c31e7e3ab3baba8b171f70)

İndirilenler ve devam rafı ayrıldı.

Kitap lisansları, sesler ve format matrisi eksik.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 978 | HayBook tam ekran, gerçekçi ve profesyonel kitap rafı görünümüne sahip olmalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 980 | Gerçekçi kitap kapakları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 981 | Dengeli raf dizilimi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 982 | Hafif üst üste veya yan yana kitap görünümü. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 983 | İnce üst arama alanı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 984 | Filtreler. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 985 | Açılıp kapanabilir yan menü. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 986 | Kütüphanem. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 987 | Favoriler. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 988 | Okunanlar. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 989 | En çok okunanlar. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 990 | İndirilenler. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 991 | Kaldığı yerden devam. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 56. Kitap kategorileri

[HayBookLibrary.kt](../app/src/main/java/com/hayalos/launcher/HayBookLibrary.kt) · [HayBookPage.kt](../app/src/main/java/com/hayalos/launcher/HayBookPage.kt) · [HayBookLibraryTest.kt](../app/src/test/java/com/hayalos/launcher/HayBookLibraryTest.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/1c0b274602d95b8c76c31e7e3ab3baba8b171f70)

İndirilenler ve devam rafı ayrıldı.

Kitap lisansları, sesler ve format matrisi eksik.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 995 | Türkçe içeriklere öncelik ver. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 997 | Kitapları yaş, dil ve türlerine göre ayır. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 999 | Çocuk | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1000 | Masal | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1001 | Hikâye | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1002 | Eğitici | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1003 | Tarih | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1004 | Dinî | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1005 | Bilim | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1006 | Edebiyat | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1007 | Roman | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1008 | Klasikler | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1009 | Kişisel gelişim | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1010 | Eğitim | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1011 | Sınav hazırlık | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1013 | Kamu malı ve açık lisanslı ücretsiz kitap kaynaklarını araştır. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1015 | Her uygun kategoride en az beş izinli hazır kitap sun. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1017 | Kataloğu zamanla genişlet. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1019 | Kısa özetleri tam kitap olarak sunma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 57. Kitap dosyaları

[HayBookLibrary.kt](../app/src/main/java/com/hayalos/launcher/HayBookLibrary.kt) · [HayBookPage.kt](../app/src/main/java/com/hayalos/launcher/HayBookPage.kt) · [HayBookLibraryTest.kt](../app/src/test/java/com/hayalos/launcher/HayBookLibraryTest.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/1c0b274602d95b8c76c31e7e3ab3baba8b171f70)

İndirilenler ve devam rafı ayrıldı.

Kitap lisansları, sesler ve format matrisi eksik.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 1023 | PDF. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1024 | EPUB. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1025 | Desteklenen diğer formatlar. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1026 | Kullanıcının kendi kitabını eklemesi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1027 | Dosya üzerinden içe aktarma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1028 | Kitap indirme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1029 | Telefona aktarma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1030 | Kaldığı yerden devam. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1031 | İzinli ücretli kitap sağlayıcı bağlantıları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1033 | Telifli kitapları izinsiz dağıtma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 58. Okuma ekranı

[HayBookLibrary.kt](../app/src/main/java/com/hayalos/launcher/HayBookLibrary.kt) · [HayBookPage.kt](../app/src/main/java/com/hayalos/launcher/HayBookPage.kt) · [HayBookLibraryTest.kt](../app/src/test/java/com/hayalos/launcher/HayBookLibraryTest.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/1c0b274602d95b8c76c31e7e3ab3baba8b171f70)

İndirilenler ve devam rafı ayrıldı.

Kitap lisansları, sesler ve format matrisi eksik.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 1037 | Tam ekran açık kitap görünümü. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1038 | Sayfa geçiş animasyonu. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1039 | Sayfa geçiş sesi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1040 | Kumandayla sayfa değiştirme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1041 | Dokunmatik sayfa geçişi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1042 | Yazı tipi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1043 | Yazı boyutu. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1044 | Satır aralığı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1045 | Okuma temaları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1046 | Gece modu. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1047 | Yer imi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1048 | Kaldığı yeri kaydetme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1049 | Kitap içi arama. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 59. Sesli okuma ve çeviri

[HayBookLibrary.kt](../app/src/main/java/com/hayalos/launcher/HayBookLibrary.kt) · [HayBookPage.kt](../app/src/main/java/com/hayalos/launcher/HayBookPage.kt) · [HayBookLibraryTest.kt](../app/src/test/java/com/hayalos/launcher/HayBookLibraryTest.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/1c0b274602d95b8c76c31e7e3ab3baba8b171f70)

İndirilenler ve devam rafı ayrıldı.

Kitap lisansları, sesler ve format matrisi eksik.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 1053 | Kaliteli Türkçe sesler. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1054 | Farklı anlatım seçenekleri. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1055 | Çocuk kitaplarına uygun anlatım. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1056 | Masal ve hikâye sesleri. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1057 | Okuma hızı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1058 | Duraklatma ve devam etme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1059 | Sesle sayfa değiştirme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1060 | İsteğe bağlı Türkçe çeviri. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1061 | Mikrofonun gereksiz yere sürekli açık kalmasını engelleme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1062 | Sesli komutları kullanıcı onayıyla çalıştırma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 60. PDF bileşeni

[HayalOptionalComponentsTest.kt](../app/src/androidTest/java/com/hayalos/launcher/HayalOptionalComponentsTest.kt) · [HayBookTextExtraction.kt](../app/src/main/java/com/hayalos/launcher/HayBookTextExtraction.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

Tek PDF belge oturumu testi korundu.

Büyük dosya ve fiziksel ABI kontrolü gerekiyor.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 1066 | İmzalı opsiyonel PDF bileşeni. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1067 | Tek PDF belge oturumu. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1068 | ABI uyumluluğu. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1069 | Güvenli indirme ve kurulum. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1070 | Büyük PDF dosyalarında bellek yönetimi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1071 | Bileşen kurulu değilken uygulamanın çökmemesi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 61. Eğitim ve ehliyet sınavı

[HayBookExamPage.kt](../app/src/main/java/com/hayalos/launcher/HayBookExamPage.kt) · [HayBookDrivingResources.kt](../app/src/main/java/com/hayalos/launcher/HayBookDrivingResources.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

Deneme ve eğitim ekranı korundu.

Resmî soru izinleri, ses ve medya kontrolü eksik.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 1075 | İzinli son 10 sınav veya güncel örnek soru setlerini araştır. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1076 | Ehliyet kaynak kitapları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1077 | Konu anlatımları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1078 | Deneme sınavları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1079 | Soru çözme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1080 | Resimli sorular. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1081 | Videolu sorular. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1082 | A, B, C, D ve gerektiğinde E şıkları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1083 | Sesle şık seçme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1084 | Sonraki Soru komutu. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1085 | Gerçek sınav süresi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1086 | Puanlama. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1087 | Doğru ve yanlış cevaplar. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1088 | Cevap açıklamaları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1089 | Sonuç geçmişi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1090 | Gelişim istatistikleri. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1091 | Yanlış yapılan soruları tekrar çözme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 62. Uygulamalar ekranı

[Pages.kt](../app/src/main/java/com/hayalos/launcher/Pages.kt) · [LauncherMenuRoutingPolicy.kt](../app/src/main/java/com/hayalos/launcher/LauncherMenuRoutingPolicy.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

Eski okuyucu kısayolu kaldırıldı.

OEM süreç görünürlüğü ve fiziksel Menü tuşu kontrolü eksik.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 1097 | Tam ekran düzenli uygulama listesi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1098 | Üstte yatay kategoriler. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1099 | Otomatik sınıflandırma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1100 | Kullanıcı kategorileri. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1101 | Klasörler. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1102 | Gruplama. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1103 | Arama. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1104 | Favoriler. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1105 | Gizleme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1106 | Sıralama. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1107 | İkon boyutu ve stil ayarları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 63. Açık uygulamalar

[Pages.kt](../app/src/main/java/com/hayalos/launcher/Pages.kt) · [LauncherMenuRoutingPolicy.kt](../app/src/main/java/com/hayalos/launcher/LauncherMenuRoutingPolicy.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

Eski okuyucu kısayolu kaldırıldı.

OEM süreç görünürlüğü ve fiziksel Menü tuşu kontrolü eksik.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 1111 | Menü tuşuna bir kez basınca Tüm Uygulamalar. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1112 | İki kez basınca desteklenen cihazlarda Açık Uygulamalar. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1113 | İzin uyarılarını düzelt. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1114 | Zorla durdurulan uygulamaların yanlışlıkla açık görünmesini engelle. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1115 | Android'in izin vermediği işlemleri doğru açıkla. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1116 | Kullanıcıya sahte işlem sonucu gösterme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 64. Opsiyonel oyun sistemi

[HayalComponents.kt](../app/src/main/java/com/hayalos/launcher/HayalComponents.kt) · [HayalOptionalComponentsTest.kt](../app/src/androidTest/java/com/hayalos/launcher/HayalOptionalComponentsTest.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

Opsiyonel bileşen sınırları korundu.

Oyun dağıtımı ve cihazda yükleme senaryoları eksik.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 1120 | Ana APK'yı gereksiz oyun dosyalarından arındır. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1121 | TV uyumlu retro ve arcade oyun altyapısını opsiyonel tut. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1122 | Kumanda ve telefon gamepad desteği. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1123 | Desteklenen oyunlarda çok oyunculu kullanım. | Henüz başlanmadı | Bu satır için ayrı geçer sonuç yok. |
| 1124 | İzinli oyun içerikleri. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1125 | Eski masa oyunu kalıntılarını geri getirme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 65. Opsiyonel bileşen yönetimi

[HayalComponents.kt](../app/src/main/java/com/hayalos/launcher/HayalComponents.kt) · [HayalOptionalComponentsTest.kt](../app/src/androidTest/java/com/hayalos/launcher/HayalOptionalComponentsTest.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

Opsiyonel bileşen sınırları korundu.

Oyun dağıtımı ve cihazda yükleme senaryoları eksik.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 1129 | PDF. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1130 | QuickJS. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1131 | Desteklenen emülatör bileşenleri. | Henüz başlanmadı | Bu satır için ayrı geçer sonuç yok. |
| 1132 | Uygun diğer opsiyonel motorlar. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1136 | Her bileşen için — Sürüm. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1137 | Her bileşen için — Dosya boyutu. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1138 | Her bileşen için — İmza. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1139 | Her bileşen için — SHA-256. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1140 | Her bileşen için — ABI uyumluluğu. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1141 | Her bileşen için — İndirme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1142 | Her bileşen için — Kurulum. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1143 | Her bileşen için — Güncelleme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1144 | Her bileşen için — Kaldırma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1145 | Her bileşen için — Güvenli geri dönüş. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1147 | Her bileşen için — Bileşen kurulu olmadığında ana uygulama çökmemeli. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 66. Bütün ekranların denetimi

[Ui.kt](../app/src/main/java/com/hayalos/launcher/Ui.kt) · [Pages.kt](../app/src/main/java/com/hayalos/launcher/Pages.kt) · [HayalCoreRuntime.kt](../app/src/main/java/com/hayalos/launcher/HayalCoreRuntime.kt) · [CentralFocusRestorationTest.kt](../app/src/androidTest/java/com/hayalos/launcher/CentralFocusRestorationTest.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/1c0b274602d95b8c76c31e7e3ab3baba8b171f70)

Kaydırılmış ayar listesine odak girişi ve ilgili test eklendi.

Tam ekran, pencere ve kumanda matrisi tamamlanmadı.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 1153 | HayalOS'un tamamındaki kumanda kontrolü, odak geçişleri, gezinme sıralaması ve ekranlar arası akışı baştan sona incele. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1157 | Denetlenecek bütün alanlar — Ana sayfa. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1158 | Denetlenecek bütün alanlar — Üst menü. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1159 | Denetlenecek bütün alanlar — Dock. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1160 | Denetlenecek bütün alanlar — Widget'lar. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1161 | Denetlenecek bütün alanlar — Bütün raflar. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1162 | Denetlenecek bütün alanlar — Bütün kartlar. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1163 | Denetlenecek bütün alanlar — Film ve dizi bilgi pencereleri. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1164 | Denetlenecek bütün alanlar — HayPlayer. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1165 | Denetlenecek bütün alanlar — Kanal ve kategori listeleri. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1166 | Denetlenecek bütün alanlar — EPG. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1167 | Denetlenecek bütün alanlar — Kayıt sistemi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1168 | Denetlenecek bütün alanlar — Kaynak Merkezi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1169 | Denetlenecek bütün alanlar — HayCast. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1170 | Denetlenecek bütün alanlar — PWA kumanda. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1171 | Denetlenecek bütün alanlar — PWA klavye, touchpad ve gamepad. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1172 | Denetlenecek bütün alanlar — HayBook. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1173 | Denetlenecek bütün alanlar — Kitap rafları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1174 | Denetlenecek bütün alanlar — Okuma ekranı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1175 | Denetlenecek bütün alanlar — Eğitim ve sınav merkezi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1176 | Denetlenecek bütün alanlar — Uygulamalar. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1177 | Denetlenecek bütün alanlar — Klasörler. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1178 | Denetlenecek bütün alanlar — Açık uygulamalar. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1179 | Denetlenecek bütün alanlar — Ayarlar. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1180 | Denetlenecek bütün alanlar — Tema düzenleyiciler. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1181 | Denetlenecek bütün alanlar — Widget düzenleyiciler. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1182 | Denetlenecek bütün alanlar — Renk ve font seçiciler. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1183 | Denetlenecek bütün alanlar — Güncelleme Merkezi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1184 | Denetlenecek bütün alanlar — Opsiyonel bileşenler. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1185 | Denetlenecek bütün alanlar — İlk kurulum. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1186 | Denetlenecek bütün alanlar — İzin pencereleri. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1187 | Denetlenecek bütün alanlar — Bildirimler. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1188 | Denetlenecek bütün alanlar — Bütün alt menüler. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1189 | Denetlenecek bütün alanlar — Bütün açılır pencereler. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1191 | Denetlenecek bütün alanlar — Kumandayla erişilemeyen işlevsel hiçbir bileşen kalmamalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 67. Ortak odak mimarisi

[Ui.kt](../app/src/main/java/com/hayalos/launcher/Ui.kt) · [Pages.kt](../app/src/main/java/com/hayalos/launcher/Pages.kt) · [HayalCoreRuntime.kt](../app/src/main/java/com/hayalos/launcher/HayalCoreRuntime.kt) · [CentralFocusRestorationTest.kt](../app/src/androidTest/java/com/hayalos/launcher/CentralFocusRestorationTest.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/1c0b274602d95b8c76c31e7e3ab3baba8b171f70)

Kaydırılmış ayar listesine odak girişi ve ilgili test eklendi.

Tam ekran, pencere ve kumanda matrisi tamamlanmadı.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 1195 | Android ve Jetpack Compose odak yönetimini incele. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1197 | Gerektiğinde ortak ve yeniden kullanılabilir odak altyapısı oluştur. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1201 | FocusRequester | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1202 | FocusProperties | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1203 | FocusRestorer | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1204 | FocusGroup | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1205 | onFocusChanged | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1206 | onPreviewKeyEvent | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1207 | onKeyEvent | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1208 | BringIntoViewRequester | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1209 | LazyRow | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1210 | LazyColumn | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1211 | Android View ve Compose odak geçişleri | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1213 | Çakışan kumanda olaylarını engelle. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1215 | Aynı tuşun birden fazla işlemi yanlışlıkla tetiklemesini engelle. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 68. Bütün kumanda tuşları

[Ui.kt](../app/src/main/java/com/hayalos/launcher/Ui.kt) · [Pages.kt](../app/src/main/java/com/hayalos/launcher/Pages.kt) · [HayalCoreRuntime.kt](../app/src/main/java/com/hayalos/launcher/HayalCoreRuntime.kt) · [CentralFocusRestorationTest.kt](../app/src/androidTest/java/com/hayalos/launcher/CentralFocusRestorationTest.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/1c0b274602d95b8c76c31e7e3ab3baba8b171f70)

Kaydırılmış ayar listesine odak girişi ve ilgili test eklendi.

Tam ekran, pencere ve kumanda matrisi tamamlanmadı.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 1219 | Yukarı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1220 | Aşağı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1221 | Sağ. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1222 | Sol. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1223 | OK. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1224 | Enter. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1225 | Geri. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1226 | Home. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1227 | Menü. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1228 | Ses artırma ve azaltma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1229 | Sessize alma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1230 | Kanal artırma ve azaltma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1231 | Oynatma ve duraklatma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1232 | Durdurma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1233 | İleri ve geri sarma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1234 | Önceki ve sonraki. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1235 | Sayısal tuşlar. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1236 | Uzun basma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1237 | Çift basma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1238 | Basılı tutma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1239 | Tuş tekrarlama. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1241 | Üreticilere göre farklı tuş kodlarını incele. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1243 | Mi Box ve Mi Stick Menü/Geri sorunlarını özellikle çöz. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1245 | Android tarafından uygulamaya iletilmeyen sistem tuşları için işletim sistemi kısıtlamalarını doğru yönet. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 69. Odak geçiş kuralları

[Ui.kt](../app/src/main/java/com/hayalos/launcher/Ui.kt) · [Pages.kt](../app/src/main/java/com/hayalos/launcher/Pages.kt) · [HayalCoreRuntime.kt](../app/src/main/java/com/hayalos/launcher/HayalCoreRuntime.kt) · [CentralFocusRestorationTest.kt](../app/src/androidTest/java/com/hayalos/launcher/CentralFocusRestorationTest.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/1c0b274602d95b8c76c31e7e3ab3baba8b171f70)

Kaydırılmış ayar listesine odak girişi ve ilgili test eklendi.

Tam ekran, pencere ve kumanda matrisi tamamlanmadı.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 1249 | Sağ tuş sağdaki uygun bileşene geçmeli. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1250 | Sol tuş soldaki uygun bileşene geçmeli. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1251 | Yukarı ve aşağı mantıklı sırayı takip etmeli. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1252 | Odak beklenmedik şekilde başka bölüme atlamamalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1253 | Gizli bileşenler odak almamalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1254 | Devre dışı bileşenler odak almamalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1255 | Ekran dışında kalan bileşenler gerektiğinde otomatik kaydırılmalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1256 | Odak görünmez alanda kalmamalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1257 | İlk açılışta doğru bileşen odaklanmalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1258 | Liste yenilendiğinde odak korunmalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1259 | Tema değiştiğinde odak korunmalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1260 | Ayar değiştiğinde odak korunmalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1261 | Kullanıcı bileşen kaldırınca uygun komşuya geçilmeli. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1262 | Listenin sonundan başına istem dışı atlama engellenmeli. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1263 | Odak döngüsünde sıkışma yaşanmamalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 70. Ana sayfa odak akışı

[Ui.kt](../app/src/main/java/com/hayalos/launcher/Ui.kt) · [Pages.kt](../app/src/main/java/com/hayalos/launcher/Pages.kt) · [HayalCoreRuntime.kt](../app/src/main/java/com/hayalos/launcher/HayalCoreRuntime.kt) · [CentralFocusRestorationTest.kt](../app/src/androidTest/java/com/hayalos/launcher/CentralFocusRestorationTest.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/1c0b274602d95b8c76c31e7e3ab3baba8b171f70)

Kaydırılmış ayar listesine odak girişi ve ilgili test eklendi.

Tam ekran, pencere ve kumanda matrisi tamamlanmadı.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 1267 | Üst Menü ↔ Widget'lar ↔ İzlemeye Devam Et ↔ Film ↔ Dizi ↔ TV ↔ Radyo ↔ Dock Menü | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1269 | Kullanıcı raf sıralamasını değiştirdiğinde odak sıralaması otomatik uyum sağlamalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1271 | Her raf kendi yatay odak konumunu hatırlamalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1273 | Bir raftan diğerine geçerken uygun sütundaki karta odaklanılmalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1275 | Kart bilgi penceresinden çıkınca aynı karta dönülmeli. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 71. Ayarlar Merkezi odak akışı

[Ui.kt](../app/src/main/java/com/hayalos/launcher/Ui.kt) · [Pages.kt](../app/src/main/java/com/hayalos/launcher/Pages.kt) · [HayalCoreRuntime.kt](../app/src/main/java/com/hayalos/launcher/HayalCoreRuntime.kt) · [CentralFocusRestorationTest.kt](../app/src/androidTest/java/com/hayalos/launcher/CentralFocusRestorationTest.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/1c0b274602d95b8c76c31e7e3ab3baba8b171f70)

Kaydırılmış ayar listesine odak girişi ve ilgili test eklendi.

Tam ekran, pencere ve kumanda matrisi tamamlanmadı.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 1279 | Sol kategori menüsünden sağ ayar alanına geçiş. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1280 | Sağ ayar alanından kategori menüsüne dönüş. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1281 | Alt ayarlar arasında geçiş. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1282 | Renk seçiciler. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1283 | Boyut seçiciler. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1284 | Font seçiciler. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1285 | İkon paketleri. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1286 | Canlı ön izleme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1287 | Kaydet. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1288 | İptal. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1289 | Sıfırla. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1290 | Arama sonuçları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1292 | Her kategori son odak konumunu hatırlamalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1294 | Ayar değiştiğinde liste başa dönmemeli. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1296 | Küçük buton tasarımı kumanda kullanımını zorlaştırmamalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 72. HayPlayer kumanda akışı

[Ui.kt](../app/src/main/java/com/hayalos/launcher/Ui.kt) · [Pages.kt](../app/src/main/java/com/hayalos/launcher/Pages.kt) · [HayalCoreRuntime.kt](../app/src/main/java/com/hayalos/launcher/HayalCoreRuntime.kt) · [CentralFocusRestorationTest.kt](../app/src/androidTest/java/com/hayalos/launcher/CentralFocusRestorationTest.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/1c0b274602d95b8c76c31e7e3ab3baba8b171f70)

Kaydırılmış ayar listesine odak girişi ve ilgili test eklendi.

Tam ekran, pencere ve kumanda matrisi tamamlanmadı.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 1302 | Menü kapalıyken — Yukarı/aşağı: Kanal değiştirme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1303 | Menü kapalıyken — Sağ/sol: Uygun içeriklerde ileri/geri sarma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1304 | Menü kapalıyken — OK: Kontrol menüsünü açma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1308 | Menü açıkken — Yön tuşları arayüzde gezinmeli. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1309 | Menü açıkken — OK seçili işlevi çalıştırmalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1310 | Menü açıkken — Geri önce açık pencereyi veya kontrol menüsünü kapatmalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1312 | Menü açıkken — Üst ve alt butonlar, kanal listeleri, kategoriler, EPG, kayıt, kalite, dil, altyazı, PIP ve diğer bütün kontroller arasında düzgün geçiş sağla. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1314 | Menü açıkken — İlk üç kanaldan sonra başa dönme sorununu gider. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1316 | Menü açıkken — Alt butonlarda görünmeyen odak çerçevelerini düzelt. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1318 | Menü açıkken — Menü yeniden açıldığında uygun önceki odak geri yüklenmeli. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 73. Açılır pencereler

[Ui.kt](../app/src/main/java/com/hayalos/launcher/Ui.kt) · [Pages.kt](../app/src/main/java/com/hayalos/launcher/Pages.kt) · [HayalCoreRuntime.kt](../app/src/main/java/com/hayalos/launcher/HayalCoreRuntime.kt) · [CentralFocusRestorationTest.kt](../app/src/androidTest/java/com/hayalos/launcher/CentralFocusRestorationTest.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/1c0b274602d95b8c76c31e7e3ab3baba8b171f70)

Kaydırılmış ayar listesine odak girişi ve ilgili test eklendi.

Tam ekran, pencere ve kumanda matrisi tamamlanmadı.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 1322 | Pencere açıldığında odak içine alınmalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1323 | Arka plandaki bileşenler odak almamalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1324 | Bütün butonlara erişilebilmeli. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1325 | Geri doğru pencereyi kapatmalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1326 | Kapanınca önceki bileşene dönülmeli. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1327 | İç içe pencerelerde doğru geri dönüş sırası korunmalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1328 | Çift kapanma engellenmeli. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1329 | Klavye yalnızca gerekli olduğunda açılmalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 74. Odak görünümü

[Ui.kt](../app/src/main/java/com/hayalos/launcher/Ui.kt) · [Pages.kt](../app/src/main/java/com/hayalos/launcher/Pages.kt) · [HayalCoreRuntime.kt](../app/src/main/java/com/hayalos/launcher/HayalCoreRuntime.kt) · [CentralFocusRestorationTest.kt](../app/src/androidTest/java/com/hayalos/launcher/CentralFocusRestorationTest.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/1c0b274602d95b8c76c31e7e3ab3baba8b171f70)

Kaydırılmış ayar listesine odak girişi ve ilgili test eklendi.

Tam ekran, pencere ve kumanda matrisi tamamlanmadı.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 1333 | Bütün temalarda tutarlı ve şık odak görünümü oluştur. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1335 | İnce çerçeve. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1336 | Tema paletine uygun renk. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1337 | İsteğe bağlı parlama. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1338 | Hafif gölge. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1339 | Kontrollü büyütme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1340 | Akıcı animasyon. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1341 | Seçili ve odaklanmış durumların ayrılması. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1343 | Kullanıcı odak rengi, çerçeve kalınlığı, köşe yuvarlaklığı, parlama, büyütme, animasyon hızı ve gölgeyi ayarlayabilmeli. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1345 | Odak animasyonları komşu kartların yerini değiştirmemeli. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 75. Fiziksel kumanda ve PWA uyumluluğu

[Ui.kt](../app/src/main/java/com/hayalos/launcher/Ui.kt) · [Pages.kt](../app/src/main/java/com/hayalos/launcher/Pages.kt) · [HayalCoreRuntime.kt](../app/src/main/java/com/hayalos/launcher/HayalCoreRuntime.kt) · [CentralFocusRestorationTest.kt](../app/src/androidTest/java/com/hayalos/launcher/CentralFocusRestorationTest.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/1c0b274602d95b8c76c31e7e3ab3baba8b171f70)

Kaydırılmış ayar listesine odak girişi ve ilgili test eklendi.

Tam ekran, pencere ve kumanda matrisi tamamlanmadı.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 1349 | Aynı navigasyon kurallarını kullan. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1350 | Yön tuşlarını doğru eşleştir. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1351 | OK, Geri, Home ve Menü komutlarını doğrula. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1352 | Uzun basma ve tuş bırakma olaylarını doğru ilet. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1353 | Çift komut gönderilmesini engelle. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1354 | Bağlantı kopunca basılı tuş durumunu temizle. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1355 | Klavye ve touchpad odak sistemini bozmamalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1356 | Gamepad komutları kumandayla karışmamalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1357 | Fiziksel kumandaya geçildiğinde odak kaybolmamalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 76. HayBook kumanda akışı

[Ui.kt](../app/src/main/java/com/hayalos/launcher/Ui.kt) · [Pages.kt](../app/src/main/java/com/hayalos/launcher/Pages.kt) · [HayalCoreRuntime.kt](../app/src/main/java/com/hayalos/launcher/HayalCoreRuntime.kt) · [CentralFocusRestorationTest.kt](../app/src/androidTest/java/com/hayalos/launcher/CentralFocusRestorationTest.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/1c0b274602d95b8c76c31e7e3ab3baba8b171f70)

Kaydırılmış ayar listesine odak girişi ve ilgili test eklendi.

Tam ekran, pencere ve kumanda matrisi tamamlanmadı.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 1361 | Kitap rafları arasında geçiş. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1362 | Kitap seçme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1363 | Kitap açma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1364 | Sayfa ileri ve geri. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1365 | Okuma ayarları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1366 | Sesli okuma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1367 | Yer imi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1368 | Kitabı kapatma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1369 | Rafa geri dönme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1370 | Sınav soruları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1371 | Cevap şıkları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1372 | Sonraki soru. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1373 | Resimli ve videolu sorular. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1374 | Sınav bitirme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1375 | Sonuç ekranı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1377 | Kitap kapatılınca önceki kitap odaklanmalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 77. Otomatik odak testleri

[Ui.kt](../app/src/main/java/com/hayalos/launcher/Ui.kt) · [Pages.kt](../app/src/main/java/com/hayalos/launcher/Pages.kt) · [HayalCoreRuntime.kt](../app/src/main/java/com/hayalos/launcher/HayalCoreRuntime.kt) · [CentralFocusRestorationTest.kt](../app/src/androidTest/java/com/hayalos/launcher/CentralFocusRestorationTest.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/1c0b274602d95b8c76c31e7e3ab3baba8b171f70)

Kaydırılmış ayar listesine odak girişi ve ilgili test eklendi.

Tam ekran, pencere ve kumanda matrisi tamamlanmadı.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 1381 | Her kritik ekran için UI ve regresyon testleri oluştur. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1383 | İlk odak. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1384 | Bütün butonlara erişim. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1385 | Yön tuşları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1386 | OK. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1387 | Geri. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1388 | Odak görünürlüğü. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1389 | Otomatik kaydırma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1390 | Açılır pencere odağı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1391 | Ekran yenileme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1392 | Tema değiştirme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1393 | Uzun basma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1394 | Hızlı tuş kullanımı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1395 | Fiziksel kumanda ve PWA geçişi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1396 | Ekranlar arası geri dönüş. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1398 | Gerçek cihaz testlerini mümkün olduğu ölçüde tamamla. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1400 | Test edilmemiş cihazları başarılı olarak işaretleme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 78. Varsayılan Launcher

[MainActivity.kt](../app/src/main/java/com/hayalos/launcher/MainActivity.kt) · [SystemAccessHelper.kt](../app/src/main/java/com/hayalos/launcher/SystemAccessHelper.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

Üreticiye bağlı HOME davranışı korundu.

Fiziksel cihaz ve kullanıcı onayı gerekli.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 1406 | Android TV, Google TV, Mi Box, Mi Stick ve Fire TV Stick cihazlarında desteklenen yöntemlerle HayalOS'un varsayılan launcher olarak çalışmasını sağla. | Harici izin veya yapılandırma gerekiyor | Bu satır için ayrı geçer sonuç yok. |
| 1408 | Home tuşu. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1409 | Cihaz açılışı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1410 | Varsayılan launcher seçimi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1411 | Üretici kısıtlamaları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1412 | Android sürüm farklılıkları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1413 | İzin yönetimi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1414 | Menü ve Geri tuşları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1416 | Android veya üretici tarafından engellenen davranışları destekleniyormuş gibi gösterme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 79. Ekran ve giriş cihazları

[MainActivity.kt](../app/src/main/java/com/hayalos/launcher/MainActivity.kt) · [SystemAccessHelper.kt](../app/src/main/java/com/hayalos/launcher/SystemAccessHelper.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

Üreticiye bağlı HOME davranışı korundu.

Fiziksel cihaz ve kullanıcı onayı gerekli.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 1420 | Android 8 ve üzeri. | Harici izin veya yapılandırma gerekiyor | Bu satır için ayrı geçer sonuç yok. |
| 1421 | Android 9 Mi Box. | Harici izin veya yapılandırma gerekiyor | Bu satır için ayrı geçer sonuç yok. |
| 1422 | Android 13. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1423 | Diğer desteklenen Android sürümleri. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1424 | 720p. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1425 | 1080p. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1426 | 4K. | Harici izin veya yapılandırma gerekiyor | Bu satır için ayrı geçer sonuç yok. |
| 1427 | Telefon dikey ekran. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1428 | Telefon yatay ekran. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1429 | Tablet. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1430 | Fiziksel kumanda. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1431 | Bluetooth kumanda. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1432 | USB kumanda. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1433 | Fare. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1434 | Klavye. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1435 | Gamepad. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1436 | PWA kumanda. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 80. Güncelleme sistemi

[UpdateCenter.kt](../app/src/main/java/com/hayalos/launcher/UpdateCenter.kt) · [HayalUpdaterEngine.kt](../app/src/main/java/com/hayalos/launcher/HayalUpdaterEngine.kt) · [generate-release-notes.sh](../scripts/generate-release-notes.sh) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/1c0b274602d95b8c76c31e7e3ab3baba8b171f70)

Resmî destek kanalı ve Türkçe sürüm notları eklendi.

Yükseltme, imza uyuşmazlığı ve yarıda kalma testi eksik.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 1442 | GitHub sürüm algılama. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1443 | Doğru versionCode karşılaştırması. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1444 | HTTP 404 hataları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1445 | Yanlış APK bağlantıları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1446 | Yavaş indirme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1447 | Kesilen indirmeyi devam ettirme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1448 | INSTALL_FAILED_INTERNAL_ERROR. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1449 | Session files in use. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1450 | İmza uyuşmazlığı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1451 | Kurulum onayı döngüsü. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1452 | Mi Box kurulum sorunları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1453 | Manuel güncelleme kontrolü. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1454 | Güncelleme bildirimleri. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1455 | Kullanıcı verilerini koruma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1457 | Desteklenen Android kurulum yöntemleriyle uygulama içi güncelleme deneyimini iyileştir. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1459 | Gerekli sistem kurulum onaylarını atlama. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 81. Sürüm notları

[UpdateCenter.kt](../app/src/main/java/com/hayalos/launcher/UpdateCenter.kt) · [HayalUpdaterEngine.kt](../app/src/main/java/com/hayalos/launcher/HayalUpdaterEngine.kt) · [generate-release-notes.sh](../scripts/generate-release-notes.sh) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/1c0b274602d95b8c76c31e7e3ab3baba8b171f70)

Resmî destek kanalı ve Türkçe sürüm notları eklendi.

Yükseltme, imza uyuşmazlığı ve yarıda kalma testi eksik.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 1463 | Tamamen Türkçe. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1464 | Yeni özellikler. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1465 | Hata düzeltmeleri. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1466 | Tasarım değişiklikleri. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1467 | Performans iyileştirmeleri. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1468 | Güvenlik güncellemeleri. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1469 | Bilinen sorunlar. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1471 | İngilizce commit başlıklarını doğrudan kullanıcıya gösterme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 82. Sistem performansı

[HayalCoreRuntime.kt](../app/src/main/java/com/hayalos/launcher/HayalCoreRuntime.kt) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

Hatalı boş fragman aramasının uzun süre saklanması önlendi.

Performans karşılaştırması yapılmadı.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 1477 | Ana sayfa açılış süresini azalt. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1478 | Raf yükleme hızını artır. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1479 | Kaydırma performansını iyileştir. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1480 | Bellek tüketimini azalt. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1481 | Poster ve logo önbelleğini optimize et. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1482 | Kitap kapağı önbelleğini optimize et. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1483 | Gereksiz ağ isteklerini azalt. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1484 | Arka plan servislerini denetle. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1485 | Çift çalışan görevleri kaldır. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1486 | Pil ve işlemci tüketimini azalt. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1487 | Düşük RAM'li cihazlar için performans profili oluştur. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1488 | APK boyutunu opsiyonel bileşenlerle küçült. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1489 | R8 optimizasyonlarını gerçek testlerle doğrula. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1490 | Çalışan özellikleri yanlışlıkla kaldırma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 83. Güvenlik denetimi

[HayCastMediaResolver.kt](../app/src/main/java/com/hayalos/launcher/HayCastMediaResolver.kt) · [haycast-pwa/index.html](../haycast-pwa/index.html) · [WEBSITE_CONTENT_TR.md](../docs/promotion/WEBSITE_CONTENT_TR.md) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

Kayıtlı anahtar formdan kaldırıldı. APK imzaları ve Cloudflare hesabı incelendi.

Gerçek OAuth, kapsamlı izin denetimi ve hukuki inceleme gerekli.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 1496 | Gereksiz Android izinlerini kaldır. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1497 | Gerekli izinlerin nedenini açıkla. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1498 | Kullanıcı onayı olmadan hassas işlemler yapma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1499 | API anahtarlarını APK veya GitHub içine gömme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1500 | OAuth bilgilerini güvenli yönet. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1501 | Hata günlüklerinde hassas bilgileri gizle. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1502 | QuickJS izolasyonunu denetle. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1503 | PWA eşleştirme güvenliğini doğrula. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1504 | Yetkisiz uzaktan kontrolü engelle. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1505 | İmzalı APK ve bileşen bütünlüğünü doğrula. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1506 | Üçüncü taraf kütüphane lisanslarını kontrol et. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1507 | Cloudflare yapılandırmasını incele. | Tamamlandı ve doğrulandı | Bağlı hesapta haycast-relay görüldü. Alan adı ve Pages eşleşmesi bulunamadı. |

## 84. Hukuki bilgilendirme

[HayCastMediaResolver.kt](../app/src/main/java/com/hayalos/launcher/HayCastMediaResolver.kt) · [haycast-pwa/index.html](../haycast-pwa/index.html) · [WEBSITE_CONTENT_TR.md](../docs/promotion/WEBSITE_CONTENT_TR.md) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

Kayıtlı anahtar formdan kaldırıldı. APK imzaları ve Cloudflare hesabı incelendi.

Gerçek OAuth, kapsamlı izin denetimi ve hukuki inceleme gerekli.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 1511 | Gizlilik politikası. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1512 | Kullanım koşulları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1513 | Hazır kaynakların kullanım şartları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1514 | Kullanıcı tarafından eklenen kaynakların sorumlulukları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1515 | Telif hakkı bildirimi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1516 | İletişim ve hak ihlali bildirim kanalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1518 | İletişim: info@hayalos.tech | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1520 | Gerçek hukuki yükümlülükleri ortadan kaldırdığı iddia edilen yanıltıcı açıklamalar kullanma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 85. İlk kurulum

[HayalSetup.kt](../app/src/main/java/com/hayalos/launcher/HayalSetup.kt) · [Pages.kt](../app/src/main/java/com/hayalos/launcher/Pages.kt) · [BRAND_GUIDE.md](../docs/promotion/BRAND_GUIDE.md) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/1c0b274602d95b8c76c31e7e3ab3baba8b171f70)

Resmî logo korundu. Uygulama ve tanıtımda site ve e-posta güncellendi.

Fiziksel kurulum, logo varyantları ve destek bağlantıları doğrulanmalı.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 1526 | Modern animasyonlu kurulum ekranı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1527 | Cihaz türü algılama. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1528 | Gerekli izinlerin açıklanması. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1529 | Varsayılan launcher ayarları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1530 | Kumanda ile bütün adımlara erişim. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1531 | İsteğe bağlı izinleri atlama. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1532 | Kurulum tamamlandığında doğru ana sayfa odağı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1533 | Eski kurulum ekranı kalıntılarını temizleme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 86. Kullanım kılavuzu

[HayalSetup.kt](../app/src/main/java/com/hayalos/launcher/HayalSetup.kt) · [Pages.kt](../app/src/main/java/com/hayalos/launcher/Pages.kt) · [BRAND_GUIDE.md](../docs/promotion/BRAND_GUIDE.md) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/1c0b274602d95b8c76c31e7e3ab3baba8b171f70)

Resmî logo korundu. Uygulama ve tanıtımda site ve e-posta güncellendi.

Fiziksel kurulum, logo varyantları ve destek bağlantıları doğrulanmalı.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 1537 | Türkçe ve gerçek ekran görüntüleriyle hazırla. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1539 | HayalOS kullanımı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1540 | Ana sayfa. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1541 | Tema ve özelleştirme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1542 | Ayarlar Merkezi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1543 | HayPlayer. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1544 | TV ve radyo. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1545 | Yayın kayıtları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1546 | Kaynak Merkezi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1547 | HayCast. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1548 | PWA kumanda. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1549 | HayBook. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1550 | Uygulamalar. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1551 | Güncelleme Merkezi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1552 | Sorun giderme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1554 | Uygulama içi yardım merkezi, GitHub ve site içerikleri tutarlı olmalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 87. Resmî marka bilgileri

[HayalSetup.kt](../app/src/main/java/com/hayalos/launcher/HayalSetup.kt) · [Pages.kt](../app/src/main/java/com/hayalos/launcher/Pages.kt) · [BRAND_GUIDE.md](../docs/promotion/BRAND_GUIDE.md) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/1c0b274602d95b8c76c31e7e3ab3baba8b171f70)

Resmî logo korundu. Uygulama ve tanıtımda site ve e-posta güncellendi.

Fiziksel kurulum, logo varyantları ve destek bağlantıları doğrulanmalı.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 1562 | HayalOS Launcher | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1564 | https://hayalos.tech | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1566 | info@hayalos.tech | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1570 | Bu bilgileri güncelle — Hakkımızda. | Geliştirildi, cihaz testi bekliyor | Bu satır için ayrı geçer sonuç yok. |
| 1571 | Bu bilgileri güncelle — İlk kurulum. | Geliştirildi, cihaz testi bekliyor | Bu satır için ayrı geçer sonuç yok. |
| 1572 | Bu bilgileri güncelle — Güncelleme Merkezi. | Geliştirildi, cihaz testi bekliyor | Bu satır için ayrı geçer sonuç yok. |
| 1573 | Bu bilgileri güncelle — Yardım Merkezi. | Geliştirildi, cihaz testi bekliyor | Bu satır için ayrı geçer sonuç yok. |
| 1574 | Bu bilgileri güncelle — Kullanım kılavuzu. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1575 | Bu bilgileri güncelle — PWA. | Geliştirildi, cihaz testi bekliyor | Bu satır için ayrı geçer sonuç yok. |
| 1576 | Bu bilgileri güncelle — HayCast. | Geliştirildi, cihaz testi bekliyor | Bu satır için ayrı geçer sonuç yok. |
| 1577 | Bu bilgileri güncelle — Hata bildirimi. | Geliştirildi, cihaz testi bekliyor | Bu satır için ayrı geçer sonuç yok. |
| 1578 | Bu bilgileri güncelle — Geri bildirim. | Geliştirildi, cihaz testi bekliyor | Bu satır için ayrı geçer sonuç yok. |
| 1579 | Bu bilgileri güncelle — İletişim. | Geliştirildi, cihaz testi bekliyor | Bu satır için ayrı geçer sonuç yok. |
| 1580 | Bu bilgileri güncelle — GitHub README. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1581 | Bu bilgileri güncelle — Sürüm açıklamaları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1582 | Bu bilgileri güncelle — Tanıtım materyalleri. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1583 | Bu bilgileri güncelle — Gizlilik politikası. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1584 | Bu bilgileri güncelle — Kullanım koşulları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1585 | Bu bilgileri güncelle — Uygun uygulama metadata alanları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1586 | Bu bilgileri güncelle — PWA manifesti. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1587 | Bu bilgileri güncelle — Site metadata bilgileri. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1589 | Bu bilgileri güncelle — Eski iletişim adreslerini ve geçersiz site bağlantılarını temizle. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 88. Logo ve görsel kimlik

[HayalSetup.kt](../app/src/main/java/com/hayalos/launcher/HayalSetup.kt) · [Pages.kt](../app/src/main/java/com/hayalos/launcher/Pages.kt) · [BRAND_GUIDE.md](../docs/promotion/BRAND_GUIDE.md) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/78a4849e3ef315f7a5885e4d098c5e2ef7d3e84f)

Resmî logo korundu. Uygulama ve tanıtımda site ve e-posta güncellendi.

Fiziksel kurulum, logo varyantları ve destek bağlantıları doğrulanmalı.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 1593 | Depodaki en güncel HayalOS logosunu kullan. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1595 | Kullanıcı onayı olmadan mevcut resmî logoyu değiştirme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1599 | Hazırla veya doğrula — Ana logo. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1600 | Hazırla veya doğrula — Yatay logo. | Henüz başlanmadı | Bu satır için ayrı geçer sonuç yok. |
| 1601 | Hazırla veya doğrula — Kare uygulama ikonu. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1602 | Hazırla veya doğrula — Android adaptive icon. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1603 | Hazırla veya doğrula — Android TV banner. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1604 | Hazırla veya doğrula — PWA ikonları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1605 | Hazırla veya doğrula — Favicon. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1606 | Hazırla veya doğrula — Açık arka plan logo varyantı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1607 | Hazırla veya doğrula — Koyu arka plan logo varyantı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1608 | Hazırla veya doğrula — Şeffaf logo. | Henüz başlanmadı | Bu satır için ayrı geçer sonuç yok. |
| 1609 | Hazırla veya doğrula — Sosyal medya paylaşım görseli. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1610 | Hazırla veya doğrula — GitHub sosyal ön izleme görseli. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1612 | Hazırla veya doğrula — Vektörel ve yüksek çözünürlüklü kaynak dosyalarını düzenli sakla. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 89. Genel tanıtım

[README.md](../README.md) · [docs/promotion/index.html](../docs/promotion/index.html) · [README_TR.md](../docs/promotion/README_TR.md) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/876d103a9de3e305755432c34e0450e86486828c)

Statik site, APK kayıtları, rehber, forum metinleri ve görseller hazırlandı.

Canlı yayın yapılmadı. Görsel ve bağlantı kapsamı dosyalarda belirtilir.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 1618 | HayalOS Launcher için kapsamlı, profesyonel, görsel ağırlıklı ve şık tanıtım paketi oluştur. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1622 | GitHub README. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1623 | Forum tanıtım konusu. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1624 | https://hayalos.tech resmî internet sitesi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1626 | Tanıtım dili Türkçe olmalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1628 | İsteğe bağlı İngilizce sürüm ayrıca hazırlanabilir. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 90. Tanıtım içeriği

[README.md](../README.md) · [docs/promotion/index.html](../docs/promotion/index.html) · [README_TR.md](../docs/promotion/README_TR.md) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/876d103a9de3e305755432c34e0450e86486828c)

Statik site, APK kayıtları, rehber, forum metinleri ve görseller hazırlandı.

Canlı yayın yapılmadı. Görsel ve bağlantı kapsamı dosyalarda belirtilir.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 1632 | HayalOS nedir? | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1633 | Projenin amacı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1634 | Desteklenen cihazlar. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1635 | Ana sayfa. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1636 | Tema sistemi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1637 | Film ve dizi rafları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1638 | TV ve radyo. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1639 | HayPlayer. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1640 | HayCast. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1641 | PWA kumanda. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1642 | HayBook. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1643 | Uygulama yönetimi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1644 | Gelişmiş özelleştirme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1645 | Widget'lar. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1646 | Saat. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1647 | Hava durumu. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1648 | Namaz vakitleri. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1649 | Yayın kayıtları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1650 | Opsiyonel bileşenler. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1651 | Performans avantajları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1652 | Güncelleme Merkezi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1653 | APK seçenekleri. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1654 | Kurulum. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1655 | Kumanda kullanımı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1656 | Telefon ve tablet desteği. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1657 | Gizlilik ve güvenlik. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1658 | Lisans bilgileri. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1659 | Sık sorulan sorular. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1660 | Bilinen sorunlar. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1661 | Yol haritası. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1662 | Destek ve iletişim. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1664 | Henüz tamamlanmamış özellikleri tamamlanmış gibi tanıtma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1666 | HayFeed, HayLife ve HayUniverse tanıtımda bulunmamalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 91. Profesyonel tanıtım görselleri

[README.md](../README.md) · [docs/promotion/index.html](../docs/promotion/index.html) · [README_TR.md](../docs/promotion/README_TR.md) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/876d103a9de3e305755432c34e0450e86486828c)

Statik site, APK kayıtları, rehber, forum metinleri ve görseller hazırlandı.

Canlı yayın yapılmadı. Görsel ve bağlantı kapsamı dosyalarda belirtilir.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 1672 | Ana tanıtım kapağı. | Tamamlandı ve doğrulandı | Dosya mevcut. Görsel kaynağı BRAND_GUIDE.md içinde. [Görsel](promotion/assets/banners/kapak.png) |
| 1673 | HayalOS TV ana sayfası. | Tamamlandı ve doğrulandı | Dosya mevcut. Görsel kaynağı BRAND_GUIDE.md içinde. [Görsel](promotion/assets/themes/midnight.webp) |
| 1674 | Film ve dizi rafları. | Henüz başlanmadı | Bu satır için ayrı geçer sonuç yok. |
| 1675 | Film bilgi penceresi. | Henüz başlanmadı | Bu satır için ayrı geçer sonuç yok. |
| 1676 | Dizi bilgi penceresi. | Henüz başlanmadı | Bu satır için ayrı geçer sonuç yok. |
| 1677 | HayPlayer canlı TV. | Tamamlandı ve doğrulandı | Dosya mevcut. Görsel kaynağı BRAND_GUIDE.md içinde. [Görsel](promotion/assets/screenshots/38-canli-tv.webp) |
| 1678 | HayPlayer radyo. | Henüz başlanmadı | Bu satır için ayrı geçer sonuç yok. |
| 1679 | EPG. | Henüz başlanmadı | Bu satır için ayrı geçer sonuç yok. |
| 1680 | Yayın kayıt sistemi. | Henüz başlanmadı | Bu satır için ayrı geçer sonuç yok. |
| 1681 | Kaynak Merkezi. | Henüz başlanmadı | Bu satır için ayrı geçer sonuç yok. |
| 1682 | HayCast. | Henüz başlanmadı | Bu satır için ayrı geçer sonuç yok. |
| 1683 | PWA kumanda. | Tamamlandı ve doğrulandı | Dosya mevcut. Görsel kaynağı BRAND_GUIDE.md içinde. [Görsel](promotion/assets/pwa/kumanda.png) |
| 1684 | PWA klavye. | Tamamlandı ve doğrulandı | Dosya mevcut. Görsel kaynağı BRAND_GUIDE.md içinde. [Görsel](promotion/assets/pwa/klavye.png) |
| 1685 | PWA touchpad. | Tamamlandı ve doğrulandı | Dosya mevcut. Görsel kaynağı BRAND_GUIDE.md içinde. [Görsel](promotion/assets/pwa/klavye.png) |
| 1686 | PWA gamepad. | Tamamlandı ve doğrulandı | Dosya mevcut. Görsel kaynağı BRAND_GUIDE.md içinde. [Görsel](promotion/assets/pwa/gamepad.png) |
| 1687 | Yeni Ayarlar Merkezi. | Tamamlandı ve doğrulandı | Dosya mevcut. Görsel kaynağı BRAND_GUIDE.md içinde. [Görsel](promotion/assets/themes/midnight-settings.webp) |
| 1688 | Tema düzenleme merkezi. | Henüz başlanmadı | Bu satır için ayrı geçer sonuç yok. |
| 1689 | Widget düzenleme merkezi. | Henüz başlanmadı | Bu satır için ayrı geçer sonuç yok. |
| 1690 | İkon ve duvar kâğıdı düzenleme. | Henüz başlanmadı | Bu satır için ayrı geçer sonuç yok. |
| 1691 | HayBook kitap rafı. | Tamamlandı ve doğrulandı | Dosya mevcut. Görsel kaynağı BRAND_GUIDE.md içinde. [Görsel](promotion/assets/screenshots/haybook.webp) |
| 1692 | HayBook okuma ekranı. | Henüz başlanmadı | Bu satır için ayrı geçer sonuç yok. |
| 1693 | HayBook sınav merkezi. | Tamamlandı ve doğrulandı | Dosya mevcut. Görsel kaynağı BRAND_GUIDE.md içinde. [Görsel](promotion/assets/screenshots/exam.webp) |
| 1694 | Uygulamalar ekranı. | Tamamlandı ve doğrulandı | Dosya mevcut. Görsel kaynağı BRAND_GUIDE.md içinde. [Görsel](promotion/assets/screenshots/35-uygulama-merkezi.webp) |
| 1695 | Güncelleme Merkezi. | Tamamlandı ve doğrulandı | Dosya mevcut. Görsel kaynağı BRAND_GUIDE.md içinde. [Görsel](promotion/assets/screenshots/guncelleme-merkezi.webp) |
| 1696 | İlk kurulum. | Tamamlandı ve doğrulandı | Dosya mevcut. Görsel kaynağı BRAND_GUIDE.md içinde. [Görsel](promotion/assets/screenshots/kurulum-01.png) |
| 1697 | Telefon görünümü. | Tamamlandı ve doğrulandı | Dosya mevcut. Görsel kaynağı BRAND_GUIDE.md içinde. [Görsel](promotion/assets/screenshots/home.png) |
| 1698 | Tablet görünümü. | Henüz başlanmadı | Bu satır için ayrı geçer sonuç yok. |
| 1699 | TV görünümü. | Tamamlandı ve doğrulandı | Dosya mevcut. Görsel kaynağı BRAND_GUIDE.md içinde. [Görsel](promotion/assets/themes/midnight.webp) |
| 1701 | TV ekran görüntülerini öncelikle 1920×1080 çözünürlükte al. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1703 | Mobil görseller gerçek telefon ekran oranında olmalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1705 | Konsept tasarımları gerçek uygulama ekran görüntüsü gibi sunma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 92. Tema tanıtım galerisi

[README.md](../README.md) · [docs/promotion/index.html](../docs/promotion/index.html) · [README_TR.md](../docs/promotion/README_TR.md) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/876d103a9de3e305755432c34e0450e86486828c)

Statik site, APK kayıtları, rehber, forum metinleri ve görseller hazırlandı.

Canlı yayın yapılmadı. Görsel ve bağlantı kapsamı dosyalarda belirtilir.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 1709 | Bütün mevcut tema varyantları için ayrı tanıtım görselleri hazırla. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1711 | Ana tema. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1712 | Dark. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1713 | Light. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1714 | Doğa. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1715 | Aşk. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1716 | İslami. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1717 | Uzay. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1718 | Teknoloji. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1719 | Sanat. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1720 | Hayvanlar. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1721 | Takımlar. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1722 | Tarih. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1723 | Mistik. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1724 | Gün Batımı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1725 | Sahil. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1729 | Her tema için — Tam ekran ana sayfa. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1730 | Her tema için — Renk paleti. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1731 | Her tema için — Widget görünümü. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1732 | Her tema için — Dock görünümü. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1733 | Her tema için — Kart görünümü. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1734 | Her tema için — Ayarlar görünümü. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1735 | Her tema için — Kısa açıklama. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1737 | Her tema için — Henüz mevcut olmayan temaları geliştirme aşamasında olarak belirt. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 93. GitHub README

[README.md](../README.md) · [docs/promotion/index.html](../docs/promotion/index.html) · [README_TR.md](../docs/promotion/README_TR.md) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/876d103a9de3e305755432c34e0450e86486828c)

Statik site, APK kayıtları, rehber, forum metinleri ve görseller hazırlandı.

Canlı yayın yapılmadı. Görsel ve bağlantı kapsamı dosyalarda belirtilir.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 1741 | README dosyasını profesyonel açık kaynak proje sayfasına dönüştür. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1745 | Sıralama — Logo. | Tamamlandı ve doğrulandı | Tanıtım dosyası ve ilgili içerik mevcut. |
| 1746 | Sıralama — Geniş tanıtım kapağı. | Tamamlandı ve doğrulandı | Tanıtım dosyası ve ilgili içerik mevcut. |
| 1747 | Sıralama — Proje açıklaması. | Tamamlandı ve doğrulandı | Tanıtım dosyası ve ilgili içerik mevcut. |
| 1748 | Sıralama — Gerçek sürüm ve derleme rozetleri. | Tamamlandı ve doğrulandı | Tanıtım dosyası ve ilgili içerik mevcut. |
| 1749 | Sıralama — Resmî site. | Tamamlandı ve doğrulandı | Tanıtım dosyası ve ilgili içerik mevcut. |
| 1750 | Sıralama — APK indirme bağlantıları. | Tamamlandı ve doğrulandı | Tanıtım dosyası ve ilgili içerik mevcut. |
| 1751 | Sıralama — Desteklenen cihazlar. | Tamamlandı ve doğrulandı | Tanıtım dosyası ve ilgili içerik mevcut. |
| 1752 | Sıralama — Özellikler. | Tamamlandı ve doğrulandı | Tanıtım dosyası ve ilgili içerik mevcut. |
| 1753 | Sıralama — Tema galerisi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1754 | Sıralama — HayPlayer. | Tamamlandı ve doğrulandı | Tanıtım dosyası ve ilgili içerik mevcut. |
| 1755 | Sıralama — HayCast ve PWA. | Tamamlandı ve doğrulandı | Tanıtım dosyası ve ilgili içerik mevcut. |
| 1756 | Sıralama — HayBook. | Tamamlandı ve doğrulandı | Tanıtım dosyası ve ilgili içerik mevcut. |
| 1757 | Sıralama — Gelişmiş ayarlar. | Tamamlandı ve doğrulandı | Tanıtım dosyası ve ilgili içerik mevcut. |
| 1758 | Sıralama — Kurulum. | Tamamlandı ve doğrulandı | Tanıtım dosyası ve ilgili içerik mevcut. |
| 1759 | Sıralama — Kullanım. | Tamamlandı ve doğrulandı | Tanıtım dosyası ve ilgili içerik mevcut. |
| 1760 | Sıralama — Bilinen sorunlar. | Tamamlandı ve doğrulandı | Tanıtım dosyası ve ilgili içerik mevcut. |
| 1761 | Sıralama — Yol haritası. | Tamamlandı ve doğrulandı | Tanıtım dosyası ve ilgili içerik mevcut. |
| 1762 | Sıralama — Lisanslar. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1763 | Sıralama — İletişim. | Tamamlandı ve doğrulandı | Tanıtım dosyası ve ilgili içerik mevcut. |
| 1765 | Sıralama — Sahte indirme sayısı, kullanıcı sayısı, puan veya başarı rozeti oluşturma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 94. Forum tanıtımı

[README.md](../README.md) · [docs/promotion/index.html](../docs/promotion/index.html) · [README_TR.md](../docs/promotion/README_TR.md) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/876d103a9de3e305755432c34e0450e86486828c)

Statik site, APK kayıtları, rehber, forum metinleri ve görseller hazırlandı.

Canlı yayın yapılmadı. Görsel ve bağlantı kapsamı dosyalarda belirtilir.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 1769 | Forumlarda doğrudan paylaşılabilecek profesyonel tanıtım konusu oluştur. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1771 | Etkileyici ama doğru konu başlığı. | Tamamlandı ve doğrulandı | Tanıtım dosyası ve ilgili içerik mevcut. |
| 1772 | Geniş kapak görseli. | Tamamlandı ve doğrulandı | Tanıtım dosyası ve ilgili içerik mevcut. |
| 1773 | Düzenli özellik açıklamaları. | Tamamlandı ve doğrulandı | Tanıtım dosyası ve ilgili içerik mevcut. |
| 1774 | Tema ekran görüntüleri. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1775 | PWA görselleri. | Tamamlandı ve doğrulandı | Tanıtım dosyası ve ilgili içerik mevcut. |
| 1776 | APK seçenekleri. | Tamamlandı ve doğrulandı | Tanıtım dosyası ve ilgili içerik mevcut. |
| 1777 | Desteklenen cihazlar. | Tamamlandı ve doğrulandı | Tanıtım dosyası ve ilgili içerik mevcut. |
| 1778 | Kurulum rehberi. | Tamamlandı ve doğrulandı | Tanıtım dosyası ve ilgili içerik mevcut. |
| 1779 | Kullanım avantajları. | Tamamlandı ve doğrulandı | Tanıtım dosyası ve ilgili içerik mevcut. |
| 1780 | Sürüm notları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1781 | Bilinen sorunlar. | Tamamlandı ve doğrulandı | Tanıtım dosyası ve ilgili içerik mevcut. |
| 1782 | Resmî indirme bağlantıları. | Tamamlandı ve doğrulandı | Tanıtım dosyası ve ilgili içerik mevcut. |
| 1783 | GitHub. | Tamamlandı ve doğrulandı | Tanıtım dosyası ve ilgili içerik mevcut. |
| 1784 | Site. | Tamamlandı ve doğrulandı | Tanıtım dosyası ve ilgili içerik mevcut. |
| 1785 | İletişim. | Tamamlandı ve doğrulandı | Tanıtım dosyası ve ilgili içerik mevcut. |
| 1787 | Markdown, BBCode ve düz metin sürümlerini hazırla. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 95. Resmî internet sitesi

[README.md](../README.md) · [docs/promotion/index.html](../docs/promotion/index.html) · [README_TR.md](../docs/promotion/README_TR.md) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/876d103a9de3e305755432c34e0450e86486828c)

Statik site, APK kayıtları, rehber, forum metinleri ve görseller hazırlandı.

Canlı yayın yapılmadı. Görsel ve bağlantı kapsamı dosyalarda belirtilir.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 1791 | https://hayalos.tech adresi için profesyonel ve responsive tanıtım sitesi oluştur veya mevcut siteyi geliştir. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1795 | Site bölümleri — Logo ve üst menü. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1796 | Site bölümleri — Büyük tanıtım alanı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1797 | Site bölümleri — TV ve mobil ekran görüntüleri. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1798 | Site bölümleri — APK indirme merkezi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1799 | Site bölümleri — Özellikler. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1800 | Site bölümleri — Tema galerisi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1801 | Site bölümleri — HayPlayer. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1802 | Site bölümleri — HayCast. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1803 | Site bölümleri — PWA kumanda. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1804 | Site bölümleri — HayBook. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1805 | Site bölümleri — Gelişmiş ayarlar. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1806 | Site bölümleri — Desteklenen cihazlar. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1807 | Site bölümleri — Kurulum rehberi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1808 | Site bölümleri — Sık sorulan sorular. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1809 | Site bölümleri — Sürüm geçmişi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1810 | Site bölümleri — İletişim ve destek. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1811 | Site bölümleri — Gizlilik. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1812 | Site bölümleri — Kullanım koşulları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1816 | Tasarım — Modern ve kurumsal. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1817 | Tasarım — HayalOS renk paleti. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1818 | Tasarım — Dark ve Light desteği. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1819 | Tasarım — Mobil, tablet ve masaüstü uyumu. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1820 | Tasarım — Hızlı açılış. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1821 | Tasarım — Optimize edilmiş görseller. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1822 | Tasarım — Hafif animasyonlar. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1823 | Tasarım — SEO. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1824 | Tasarım — Sosyal medya ön izleme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1825 | Tasarım — Erişilebilirlik. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1827 | Tasarım — Cloudflare ve mevcut alan adı yapılandırmasını incele. | Harici izin veya yapılandırma gerekiyor | Bu satır için ayrı geçer sonuç yok. |
| 1829 | Tasarım — Yetkisiz DNS değişikliği yapma veya çalışan siteyi bozma. | Harici izin veya yapılandırma gerekiyor | Bu satır için ayrı geçer sonuç yok. |

## 96. APK indirme merkezi

[README.md](../README.md) · [docs/promotion/index.html](../docs/promotion/index.html) · [README_TR.md](../docs/promotion/README_TR.md) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/876d103a9de3e305755432c34e0450e86486828c)

Statik site, APK kayıtları, rehber, forum metinleri ve görseller hazırlandı.

Canlı yayın yapılmadı. Görsel ve bağlantı kapsamı dosyalarda belirtilir.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 1833 | Sadece gerçekten üretilen ve doğrulanan APK seçeneklerini göster. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1837 | Universal APK. | Tamamlandı ve doğrulandı | ci.45 ön sürümündeki beş dosyada SHA-256, boyut ve apksig v2 imza doğrulaması geçti. |
| 1838 | ARM64 APK. | Tamamlandı ve doğrulandı | ci.45 ön sürümündeki beş dosyada SHA-256, boyut ve apksig v2 imza doğrulaması geçti. |
| 1839 | ARMv7 APK. | Tamamlandı ve doğrulandı | ci.45 ön sürümündeki beş dosyada SHA-256, boyut ve apksig v2 imza doğrulaması geçti. |
| 1840 | Diğer gerçek APK seçenekleri. | Tamamlandı ve doğrulandı | ci.45 ön sürümündeki beş dosyada SHA-256, boyut ve apksig v2 imza doğrulaması geçti. |
| 1844 | Her APK için — Sürüm. | Tamamlandı ve doğrulandı | ci.45 ön sürümündeki beş dosyada SHA-256, boyut ve apksig v2 imza doğrulaması geçti. |
| 1845 | Her APK için — Derleme numarası. | Tamamlandı ve doğrulandı | ci.45 ön sürümündeki beş dosyada SHA-256, boyut ve apksig v2 imza doğrulaması geçti. |
| 1846 | Her APK için — Dosya boyutu. | Tamamlandı ve doğrulandı | ci.45 ön sürümündeki beş dosyada SHA-256, boyut ve apksig v2 imza doğrulaması geçti. |
| 1847 | Her APK için — Yayın tarihi. | Tamamlandı ve doğrulandı | ci.45 ön sürümündeki beş dosyada SHA-256, boyut ve apksig v2 imza doğrulaması geçti. |
| 1848 | Her APK için — Minimum Android sürümü. | Tamamlandı ve doğrulandı | ci.45 ön sürümündeki beş dosyada SHA-256, boyut ve apksig v2 imza doğrulaması geçti. |
| 1849 | Her APK için — İşlemci mimarisi. | Tamamlandı ve doğrulandı | ci.45 ön sürümündeki beş dosyada SHA-256, boyut ve apksig v2 imza doğrulaması geçti. |
| 1850 | Her APK için — İmza durumu. | Tamamlandı ve doğrulandı | ci.45 ön sürümündeki beş dosyada SHA-256, boyut ve apksig v2 imza doğrulaması geçti. |
| 1851 | Her APK için — SHA-256. | Tamamlandı ve doğrulandı | ci.45 ön sürümündeki beş dosyada SHA-256, boyut ve apksig v2 imza doğrulaması geçti. |
| 1852 | Her APK için — Türkçe sürüm notları. | Tamamlandı ve doğrulandı | ci.45 ön sürümündeki beş dosyada SHA-256, boyut ve apksig v2 imza doğrulaması geçti. |
| 1853 | Her APK için — Gerçek indirme bağlantısı. | Tamamlandı ve doğrulandı | ci.45 ön sürümündeki beş dosyada SHA-256, boyut ve apksig v2 imza doğrulaması geçti. |
| 1855 | Her APK için — Başarısız çalışma zamanı testi bulunan APK'yı kararlı sürüm olarak yayınlama. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 97. Tanıtım dosyaları

[README.md](../README.md) · [docs/promotion/index.html](../docs/promotion/index.html) · [README_TR.md](../docs/promotion/README_TR.md) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/876d103a9de3e305755432c34e0450e86486828c)

Statik site, APK kayıtları, rehber, forum metinleri ve görseller hazırlandı.

Canlı yayın yapılmadı. Görsel ve bağlantı kapsamı dosyalarda belirtilir.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 1861 | docs/promotion/README_TR.md | Tamamlandı ve doğrulandı | Tanıtım dosyası ve ilgili içerik mevcut. |
| 1862 | docs/promotion/FORUM_TR.md | Tamamlandı ve doğrulandı | Tanıtım dosyası ve ilgili içerik mevcut. |
| 1863 | docs/promotion/FORUM_BBCODE.txt | Tamamlandı ve doğrulandı | Tanıtım dosyası ve ilgili içerik mevcut. |
| 1864 | docs/promotion/WEBSITE_CONTENT_TR.md | Tamamlandı ve doğrulandı | Tanıtım dosyası ve ilgili içerik mevcut. |
| 1865 | docs/promotion/BRAND_GUIDE.md | Tamamlandı ve doğrulandı | Tanıtım dosyası ve ilgili içerik mevcut. |
| 1866 | docs/promotion/INSTALLATION_GUIDE.md | Tamamlandı ve doğrulandı | Tanıtım dosyası ve ilgili içerik mevcut. |
| 1867 | docs/promotion/FEATURES.md | Tamamlandı ve doğrulandı | Tanıtım dosyası ve ilgili içerik mevcut. |
| 1868 | docs/promotion/FAQ.md | Tamamlandı ve doğrulandı | Tanıtım dosyası ve ilgili içerik mevcut. |
| 1869 | docs/promotion/assets/logos/ | Tamamlandı ve doğrulandı | Tanıtım dosyası ve ilgili içerik mevcut. |
| 1870 | docs/promotion/assets/screenshots/ | Tamamlandı ve doğrulandı | Tanıtım dosyası ve ilgili içerik mevcut. |
| 1871 | docs/promotion/assets/themes/ | Tamamlandı ve doğrulandı | Tanıtım dosyası ve ilgili içerik mevcut. |
| 1872 | docs/promotion/assets/pwa/ | Tamamlandı ve doğrulandı | Tanıtım dosyası ve ilgili içerik mevcut. |
| 1873 | docs/promotion/assets/banners/ | Tamamlandı ve doğrulandı | Tanıtım dosyası ve ilgili içerik mevcut. |
| 1875 | Mevcut uygun klasörler varsa gereksiz ikinci klasör yapısı oluşturma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1877 | Görsellerin düzenlenebilir kaynak dosyalarını koru. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 98. Derleme ve otomatik testler

[verify_release_runtime.py](../scripts/verify_release_runtime.py) · [.github/workflows/android.yml](../.github/workflows/android.yml) · [.github/workflows/android-tests.yml](../.github/workflows/android-tests.yml) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/876d103a9de3e305755432c34e0450e86486828c)

Testler ve yayın engelleri korunuyor.

Aynı SHA için tüm zorunlu testler geçmeli.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 1885 | PR Validation. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1886 | Android Tests. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1887 | HayalOS APK. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1888 | Debug APK. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1889 | İmzalı Release APK. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1890 | R8/ProGuard. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1891 | Kotlin derleme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1892 | Android Lint. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1893 | JVM birim testleri. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1894 | Instrumentation testleri. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1895 | Launcher regresyon testleri. | Tamamlandı ve doğrulandı | Yerel regresyon paketi ve Chromium test sunucusu. Fiziksel uçlar kapsam dışı. |
| 1896 | HayCast regresyon testleri. | Tamamlandı ve doğrulandı | Yerel regresyon paketi ve Chromium test sunucusu. Fiziksel uçlar kapsam dışı. |
| 1897 | PWA testleri. | Tamamlandı ve doğrulandı | Yerel regresyon paketi ve Chromium test sunucusu. Fiziksel uçlar kapsam dışı. |
| 1898 | Ayar kalıcılığı testleri. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1899 | Odak ve navigasyon testleri. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1900 | Kaynak ayrıştırma testleri. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1901 | EPG testleri. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1902 | QuickJS testleri. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1903 | PDF testleri. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1904 | Kaldırılan modül kalıntısı testleri. | Tamamlandı ve doğrulandı | Yerel regresyon paketi ve Chromium test sunucusu. Fiziksel uçlar kapsam dışı. |

## 99. Çalışma zamanı testleri

[verify_release_runtime.py](../scripts/verify_release_runtime.py) · [.github/workflows/android.yml](../.github/workflows/android.yml) · [.github/workflows/android-tests.yml](../.github/workflows/android-tests.yml) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/876d103a9de3e305755432c34e0450e86486828c)

Testler ve yayın engelleri korunuyor.

Aynı SHA için tüm zorunlu testler geçmeli.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 1908 | İmzalı Android 13 APK. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1909 | Film fragmanı. | Hatalı | #128 fragman ilerlemesi doğrulanmadı. |
| 1910 | Dizi fragmanı. | Hatalı | #128 fragman ilerlemesi doğrulanmadı. |
| 1911 | HayPlayer video. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1912 | HayPlayer ses. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1913 | TV yayını. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1914 | Radyo yayını. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1915 | HayCast bağlantısı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1916 | WebRTC. | Tamamlandı ve doğrulandı | Yerel regresyon paketi ve Chromium test sunucusu. Fiziksel uçlar kapsam dışı. |
| 1917 | PWA kumanda. | Tamamlandı ve doğrulandı | Yerel regresyon paketi ve Chromium test sunucusu. Fiziksel uçlar kapsam dışı. |
| 1918 | PWA klavye. | Tamamlandı ve doğrulandı | Yerel regresyon paketi ve Chromium test sunucusu. Fiziksel uçlar kapsam dışı. |
| 1919 | PWA touchpad. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1920 | PWA gamepad. | Tamamlandı ve doğrulandı | Yerel regresyon paketi ve Chromium test sunucusu. Fiziksel uçlar kapsam dışı. |
| 1921 | HayBook. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1922 | PDF. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1923 | QuickJS. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1924 | Yayın kaydı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1925 | Güncelleme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1926 | Kumanda odağı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1927 | Menü ve Geri tuşları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1928 | Tema değişimi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1929 | Ayarların kalıcılığı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 100. Cihaz ve görsel testler

[verify_release_runtime.py](../scripts/verify_release_runtime.py) · [.github/workflows/android.yml](../.github/workflows/android.yml) · [.github/workflows/android-tests.yml](../.github/workflows/android-tests.yml) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/876d103a9de3e305755432c34e0450e86486828c)

Testler ve yayın engelleri korunuyor.

Aynı SHA için tüm zorunlu testler geçmeli.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 1933 | Android 8. | Harici izin veya yapılandırma gerekiyor | Bu satır için ayrı geçer sonuç yok. |
| 1934 | Android 9 Mi Box. | Harici izin veya yapılandırma gerekiyor | Bu satır için ayrı geçer sonuç yok. |
| 1935 | Android 13. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1936 | Diğer desteklenen Android sürümleri. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1937 | Android TV. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1938 | Google TV. | Harici izin veya yapılandırma gerekiyor | Bu satır için ayrı geçer sonuç yok. |
| 1939 | Fire TV Stick. | Harici izin veya yapılandırma gerekiyor | Bu satır için ayrı geçer sonuç yok. |
| 1940 | Telefon. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1941 | Tablet. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1942 | 720p. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1943 | 1080p. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1944 | 4K. | Harici izin veya yapılandırma gerekiyor | Bu satır için ayrı geçer sonuç yok. |
| 1945 | Dikey ekran. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1946 | Yatay ekran. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1948 | Bütün ekranlarda taşma, kesilme, yanlış ikon, orantısız buton, okunamayan yazı ve odak sorunlarını incele. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1950 | Yeni Ayarlar Merkezi, PWA kumanda, HayPlayer, HayBook ve tema ekranlarının gerçek görüntülerini al. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1952 | Fiziksel cihaz bulunmuyorsa bu sınırlamayı açıkça belirt. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 101. PR #8 doğrulaması

[verify_release_runtime.py](../scripts/verify_release_runtime.py) · [.github/workflows/android.yml](../.github/workflows/android.yml) · [.github/workflows/android-tests.yml](../.github/workflows/android-tests.yml) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/876d103a9de3e305755432c34e0450e86486828c)

Testler ve yayın engelleri korunuyor.

Aynı SHA için tüm zorunlu testler geçmeli.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 1958 | PR #8 hâlâ aktifse güncel durumunu ve head SHA değerini doğrula. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1962 | PR Validation. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1963 | Android Tests. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1964 | HayalOS APK. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1965 | İmzalı Android 13 çalışma zamanı testi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1966 | Film fragmanı. | Hatalı | #128 fragman ilerlemesi doğrulanmadı. |
| 1967 | Dizi fragmanı. | Hatalı | #128 fragman ilerlemesi doğrulanmadı. |
| 1968 | HayPlayer. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1969 | HayCast. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1971 | PR birleştirilebilir ve çakışmasız olmalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1973 | Başarısız, atlanmış, iptal edilmiş veya devam eden zorunlu test varsa birleştirme yapma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1975 | Bütün koşullar sağlandığında yetkilendirilmiş birleştirme sürecini kullan. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1977 | Beklenen güncel SHA ile main dalına birleştir. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1979 | Başka PR veya dal üzerinde izinsiz işlem yapma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1981 | PR zaten birleştirilmişse durumu doğrula ve eski dal üzerinde gereksiz işlem yapma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 102. Yayın korumaları

[verify_release_runtime.py](../scripts/verify_release_runtime.py) · [.github/workflows/android.yml](../.github/workflows/android.yml) · [.github/workflows/android-tests.yml](../.github/workflows/android-tests.yml) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/876d103a9de3e305755432c34e0450e86486828c)

Testler ve yayın engelleri korunuyor.

Aynı SHA için tüm zorunlu testler geçmeli.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 1985 | Testleri atlama. | Tamamlandı ve doğrulandı | Koruma koşulları etkin. Başarısız paket yayımlanmadı. |
| 1986 | Testleri başarılı göstermek için kaldırma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1987 | Test koşullarını yapay şekilde gevşetme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1988 | Sahte çalışma zamanı sonucu üretme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 1989 | İmzasız APK yayınlama. | Tamamlandı ve doğrulandı | Koruma koşulları etkin. Başarısız paket yayımlanmadı. |
| 1990 | Doğrulanmamış APK'yı kararlı sürüm olarak gösterme. | Tamamlandı ve doğrulandı | Koruma koşulları etkin. Başarısız paket yayımlanmadı. |
| 1991 | Yayın korumalarını devre dışı bırakma. | Tamamlandı ve doğrulandı | Koruma koşulları etkin. Başarısız paket yayımlanmadı. |
| 1992 | Gizli anahtarları paylaşma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 103. Master görev takibi

[PROJECT_STATUS.md](../PROJECT_STATUS.md) · [ROADMAP_MASTER.md](../docs/ROADMAP_MASTER.md) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/876d103a9de3e305755432c34e0450e86486828c)

Görevler kaynak satırlarıyla eşleştirildi.

Açık maddeler için ayrı kabul kanıtı gerekiyor.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 1998 | Bu belgedeki bütün görevleri tek tek takip et. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 2002 | Durumlar — Tamamlandı ve doğrulandı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 2003 | Durumlar — Geliştirildi, cihaz testi bekliyor. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 2004 | Durumlar — Yarım kaldı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 2005 | Durumlar — Hatalı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 2006 | Durumlar — Henüz başlanmadı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 2007 | Durumlar — Harici izin veya yapılandırma gerekiyor. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 2011 | Her görev için — Görev adı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 2012 | Her görev için — Mevcut durum. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 2013 | Her görev için — Tespit edilen sorun. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 2014 | Her görev için — Yapılan geliştirme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 2015 | Her görev için — Değiştirilen dosyalar. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 2016 | Her görev için — Commit bağlantısı. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 2017 | Her görev için — Derleme sonucu. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 2018 | Her görev için — Test sonucu. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 2019 | Her görev için — Gerçek cihaz sonucu. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 2020 | Her görev için — Varsa ekran görüntüsü. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 2021 | Her görev için — Kalan eksikler. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 2022 | Her görev için — Harici gereksinimler. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 104. Proje belgeleri

[PROJECT_STATUS.md](../PROJECT_STATUS.md) · [ROADMAP_MASTER.md](../docs/ROADMAP_MASTER.md) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/876d103a9de3e305755432c34e0450e86486828c)

Görevler kaynak satırlarıyla eşleştirildi.

Açık maddeler için ayrı kabul kanıtı gerekiyor.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 2028 | PROJECT_STATUS.md | Tamamlandı ve doğrulandı | Belge güncellendi. |
| 2029 | docs/ROADMAP_MASTER.md | Tamamlandı ve doğrulandı | Belge güncellendi. |
| 2030 | docs/MASTER_GELISTIRME_TAKIBI.md | Tamamlandı ve doğrulandı | Belge güncellendi. |
| 2031 | README.md | Tamamlandı ve doğrulandı | Belge güncellendi. |
| 2032 | Kullanım kılavuzları. | Tamamlandı ve doğrulandı | Belge güncellendi. |
| 2033 | Tanıtım belgeleri. | Tamamlandı ve doğrulandı | Belge güncellendi. |
| 2034 | Bilinen sorunlar. | Tamamlandı ve doğrulandı | Belge güncellendi. |
| 2035 | Sürüm notları. | Tamamlandı ve doğrulandı | Belge güncellendi. |
| 2037 | Eski ve çelişkili proje kararlarını temizle. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 2039 | HayFeed, HayLife ve HayUniverse kaldırılmış modüller olarak işaretlenmeli. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |

## 105. Çalışma önceliği

[PROJECT_STATUS.md](../PROJECT_STATUS.md) · [ROADMAP_MASTER.md](../docs/ROADMAP_MASTER.md) · [Bağlam](https://github.com/yataypak/HayalOS-Launcher/commit/876d103a9de3e305755432c34e0450e86486828c)

Görevler kaynak satırlarıyla eşleştirildi.

Açık maddeler için ayrı kabul kanıtı gerekiyor.

| Satır | Talimat | Durum | Test ve kanıt |
|---:|---|---|---|
| 2044 | Aşama 1 — Kritik çökmeler, fragmanlar, çalışma zamanı ve derleme hataları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 2047 | Aşama 2 — HayLife, HayFeed, HayUniverse ve diğer kullanılmayan sistemlerin temizliği. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 2050 | Aşama 3 — Sistem genelinde kumanda, odak ve navigasyon hatalarının düzeltilmesi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 2053 | Aşama 4 — Yeni Ayarlar Merkezi ve bütün ayarların işlevsel denetimi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 2056 | Aşama 5 — Yeni PWA kumanda, klavye, touchpad ve gamepad. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 2059 | Aşama 6 — HayPlayer, hazır TV/radyo kaynakları ve yayın kalitesi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 2062 | Aşama 7 — Ana sayfa, temalar, widget'lar ve gelişmiş özelleştirme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 2065 | Aşama 8 — HayBook, kitaplar, sesli okuma, eğitim ve sınav sistemi. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 2068 | Aşama 9 — HayCast, QuickJS, PDF, kayıt sistemi ve Google Drive. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 2071 | Aşama 10 — Uygulamalar, güncelleme merkezi, izinler ve performans. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 2074 | Aşama 11 — HayalOS marka kimliği, GitHub, forum ve resmî site tanıtımları. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 2077 | Aşama 12 — Bütün zorunlu testler, gerçek cihaz doğrulaması ve güvenli yayın. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 2081 | SON VE KESİN TALİMAT — Sadece analiz, plan, öneri veya örnek kod hazırlayıp bırakma. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 2083 | SON VE KESİN TALİMAT — Gerçek kaynak kod değişikliklerini gerçekleştir. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 2085 | SON VE KESİN TALİMAT — Bütün ayarları, görünümleri, tasarımları, özellikleri, sistemleri, kumanda geçişlerini ve eksik işlevleri tek tek incele. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 2087 | SON VE KESİN TALİMAT — Hataları kök nedenlerinden düzelt. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 2089 | SON VE KESİN TALİMAT — HayalOS'un mevcut ana tasarımını ve çalışan özelliklerini koru. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 2091 | SON VE KESİN TALİMAT — HayLife, HayFeed ve HayUniverse sistemlerini geri getirme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 2093 | SON VE KESİN TALİMAT — HayBook'u eksiksiz geliştir. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 2095 | SON VE KESİN TALİMAT — Yeni Ayarlar Merkezi ve PWA kumandayı profesyonel şekilde tamamla. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 2097 | SON VE KESİN TALİMAT — Resmî marka bilgilerini bütün sisteme uygula. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 2099 | SON VE KESİN TALİMAT — GitHub, forum ve site için gerçek ekran görüntülerine dayalı profesyonel tanıtım paketlerini oluştur. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 2101 | SON VE KESİN TALİMAT — Test edilmemiş hiçbir özelliği tamamlanmış olarak işaretleme. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 2103 | SON VE KESİN TALİMAT — Harici OAuth bilgileri, imzalama anahtarları, fiziksel cihazlar veya erişim izinleri gerekiyorsa bunları açıkça raporla. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
| 2105 | SON VE KESİN TALİMAT — Bütün geliştirmeleri mümkün olan en kaliteli, güvenli, düzenli, profesyonel ve eksiksiz şekilde gerçekleştir. | Yarım kaldı | Bu satır için ayrı geçer sonuç yok. |
