# HayalOS Launcher • Android TV için kişiselleştirilebilir ana ekran

![HayalOS](https://raw.githubusercontent.com/yataypak/HayalOS-Launcher/main/docs/promotion/assets/logos/hayalos.png)

**Güncel ana dal (`main`) — 23 Aralık 2026:** PR #8 birleştirildi. Aşağıdaki özellikler ana dal kaynak kodunu anlatır; yayımlanan APK aynı sürümde olmayabilir.

Android 8 ve üzeri: Android TV, Google TV, Mi Box, Mi Stick, Fire TV Stick, telefon ve tablet hedeflenir.

### 23 tema ve kişiselleştirme

Aurora Glass, Obsidian Cinema ve Solar Luxe yeni düzen seçenekleridir. Önceki 20 tema korunur. Üst menü, widget, kart, ikon, dock ve yüzeyler özelleştirilebilir; yedi rafın sırası ve görünürlüğü değiştirilebilir.

### HayPlayer

Klasik ve Cinema Glass görünümü Ayarlar Merkezi'nden seçilir. TV, film, dizi ve radyo, kaynak yönetimi, EPG, favoriler, kalite, ses dili, altyazı, hız, PIP, kontrol kilidi ve izinli yayınlarda kayıt seçenekleri ana dal kaynak kodundadır. Kaynak desteği gereklidir.

### HayBook

Kişisel kitaplar, indirilenler, çocuk kitaplığı, sınav merkezi, okuma konumu, sesli okuma, kitap vitrini ve seçili kitap detayları. PDF/OCR ve çeviri için uygun bileşen gerekebilir.

### HayCast ve PWA v70

QR ile eşleştirme, cihaz izinleri, ekran yansıtma, medya paylaşımı, klavye, dokunmatik alan ve fiziksel kumanda komutları. Üç eski ve üç yeni kumanda görünümü: Aurora Yörünge, Mozaik Kontrol Merkezi ve Solar Buzlu Cam. Otomatik JPEG ekran karelerinde %35–85 kalite ve 1–8 sn yenileme; WebRTC ayrı çalışır.

### Ayarlar ve kumanda

463 katalog satırı hedeflenen otomatik denetim kapsamındadır; bu sayı doğrulanmış bağımsız özellik sayısı değildir. Kompakt kategoriler, arama, geri alma, ayar kalıcılığı, fiziksel Menü/Geri kodları ve odak geçişleri için geliştirmeler var.

### Modüler altyapı

PDF, OCR, çeviri ve QuickJS gibi ihtiyaç duyulan imzalı bileşenler ayrı kurulur; HayCast/WebRTC temel APK'da korunur. HayLife, HayFeed ve HayUniverse kaldırıldı; HayBook korunur. Kullanıcı kaynakları ve kişisel verileri otomatik olarak silinmez.

## APK ve kurulum

[Resmî APK ve sürüm kayıtları](https://github.com/yataypak/HayalOS-Launcher/releases)

Android 8 ve üzeri için cihazınıza uygun imzalı paketi seçin. Universal, ARM64, ARMv7, x86 ve x86_64 seçeneklerini ilgili sürümün varlık listesinden kontrol edin. Paket boyutu, imza ve SHA-256 bilgileri yalnızca seçilen sürüme aittir.

Yedek alın, uygun imzalı APK'yı indirin, Android kurulum ekranından onaylayın. İmza uyuşmazsa işlemi durdurun. HayCast için TV’de QR kodunu okutun ve cihazı onaylayın.

## Tema görselleri ve PWA galerisi

Korunan temaların renk örnekleri için görsel galeri yeniden düzenlendi. Kaldırılan eski arayüzler ve sabit APK sürüm bilgileri tanıtıma geri eklenmedi. 23 Aralık tarihli emülatör çekimleri, uygulamada korunan tema renklerini göstermek için kullanılır. Bunlar son APK'nın birebir ekran görüntüleri değildir. Yenilenen HayPlayer, HayBook, HayCast ve üç premium temanın güncel çekimleri ayrı doğrulanacaktır.

| Mistik | Light |
| --- | --- |
| ![Mistik tema renk örneği](https://raw.githubusercontent.com/yataypak/HayalOS-Launcher/main/docs/promotion/assets/themes/skin-mystic.webp) | ![Light tema renk örneği](https://raw.githubusercontent.com/yataypak/HayalOS-Launcher/main/docs/promotion/assets/themes/skin-light.webp) |

*Tema renk referansları — 23 Aralık emülatör çekimleri; son APK görüntüsü değildir.*

[Tüm tema görselleri](https://github.com/yataypak/HayalOS-Launcher/blob/main/docs/promotion/assets/themes/README.md)

[Android TV testleri](https://github.com/yataypak/HayalOS-Launcher/actions/workflows/android-tests.yml) · [PWA v70 Chromium test galerisi](https://github.com/yataypak/HayalOS-Launcher/actions/runs/51333562708/artifacts/17662898654) (süreli arşiv, ana daldaki PWA ile aynı kaynak)

[Bilinen sorunlar](https://github.com/yataypak/HayalOS-Launcher/blob/main/docs/promotion/KNOWN_ISSUES.md) · [hayalos.tech](https://hayalos.tech) · info@hayalos.tech
