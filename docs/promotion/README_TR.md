# HayalOS Launcher tanıtım paketi

![HayalOS](assets/logos/hayalos.png)

**Güncel ana dal (`main`) — 23 Aralık 2026:** PR #8 birleştirildi. Aşağıdaki özellikler ana dal kaynak kodunu anlatır; yayımlanan APK aynı sürümde olmayabilir.

[Tanıtım sitesi](index.html) · [Forum](FORUM_TR.md) · [BBCode](FORUM_BBCODE.txt) · [Düz metin](FORUM_TR.txt) · [23 tema](assets/themes/README.md) · [Özellikler](FEATURES.md) · [Kurulum](INSTALLATION_GUIDE.md) · [Sürüm notları](RELEASE_NOTES.md) · [Bilinen sorunlar](KNOWN_ISSUES.md)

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

## Ekran galerisi

Korunan temaların renk örnekleri için görsel galeri yeniden düzenlendi. Kaldırılan eski arayüzler ve sabit APK sürüm bilgileri tanıtıma geri eklenmedi. 23 Aralık tarihli emülatör çekimleri, uygulamada korunan tema renklerini göstermek için kullanılır. Bunlar son APK'nın birebir ekran görüntüleri değildir. Yenilenen HayPlayer, HayBook, HayCast ve üç premium temanın güncel çekimleri ayrı doğrulanacaktır.

| Mistik | Light |
| --- | --- |
| ![Mistik tema renk örneği](assets/themes/skin-mystic.webp) | ![Light tema renk örneği](assets/themes/skin-light.webp) |

*Tema renk referansları — 23 Aralık emülatör çekimleri; son APK görüntüsü değildir.*

[Tüm tema görselleri](assets/themes/README.md)

[Android TV testleri](https://github.com/yataypak/HayalOS-Launcher/actions/workflows/android-tests.yml) · [PWA v70 Chromium test galerisi](https://github.com/yataypak/HayalOS-Launcher/actions/runs/51333562708/artifacts/17662898654) (süreli arşiv, ana daldaki PWA ile aynı kaynak)

## APK

[Resmî APK ve sürüm kayıtları](https://github.com/yataypak/HayalOS-Launcher/releases)

Android 8 ve üzeri için cihazınıza uygun imzalı paketi seçin. Universal, ARM64, ARMv7, x86 ve x86_64 seçeneklerini ilgili sürümün varlık listesinden kontrol edin. Paket boyutu, imza ve SHA-256 bilgileri yalnızca seçilen sürüme aittir.

https://hayalos.tech · info@hayalos.tech
