# HayalOS Launcher sürüm notları

## 23 Aralık 2026 — PR #8 (main ile birleştirildi)

- **12 tema ve kişiselleştirme:** 12 seçilebilir tema: HayalOS, Doğa, İslami, Uzay, Aurora Glass, Obsidian Cinema, Solar Luxe, Nova Command, Mosaic Pro, Ivory Lounge, Hayal Aurora TV ve Hayal Gold Vista. Son beş tema ayırt edici ana ekran düzenleri ve tema uyumlu HayPlayer, HayBook, HayCast yüzeyleri sunar. Kaldırılan tema seçimi ana temaya güvenli biçimde taşınır; kişisel veriler silinmez. Üst menü, widget, kart, ikon, dock ve yüzeyler özelleştirilebilir; yedi rafın sırası ve görünürlüğü değiştirilebilir.
- **HayPlayer:** Ayarlar Merkezi’nde Klasik, Cinema Glass, Canlı Merkez, Atlas, Prism, Signature ve İçeriğe Özel seçilebilir; önceki tema düzenleri de korunur. İçeriğe Özel, canlı TV için EPG ve kanal listesi, film için zaman çizgisi ve içerik kartları, dizi için gerçek sezon/bölüm seçimini otomatik düzenler. Canlı Merkez geniş ekranlarda kanal şeridini altta, yayın akışını sağda gösterir. TV, film, dizi ve radyo, kaynak yönetimi, EPG, favoriler, kalite, ses dili, altyazı, hız, PIP, kontrol kilidi ve izinli yayınlarda kayıt seçenekleri ana dal kaynak kodundadır. Kaynak desteği gereklidir.
- **HayBook:** Kişisel kitaplar, indirilenler, çocuk kitaplığı, sınav merkezi, okuma konumu, sesli okuma, kitap vitrini ve seçili kitap detayları. PDF/OCR ve çeviri için uygun bileşen gerekebilir.
- **HayCast ve PWA v77 (kaynak):** QR ile eşleştirme, cihaz izinleri, ekran yansıtma, medya paylaşımı, klavye, dokunmatik alan ve fiziksel kumanda komutları. Dokuz seçilebilir kumanda görünümü: önceki altı seçenek ve Nova Command, Mosaic Pro, Ivory Lounge. Yeni temalarda eşleştirme QR kodu uygun görünümü önerir. Otomatik JPEG ekran karelerinde %35–85 kalite ve 1–8 sn yenileme; WebRTC ayrı çalışır.
- **Ayarlar ve kumanda:** 419 katalog satırı hedeflenen otomatik denetim kapsamındadır; bu sayı doğrulanmış bağımsız özellik sayısı değildir. Kategoriler bileşene göre ayrılır; arama, kapsamlı uzun basma düzenleyicileri, geri alma, sıfırlama onayı, ayar kalıcılığı ve kumanda odak geçişleri desteklenir.
- **Modüler altyapı:** PDF, OCR, çeviri ve ses tanıma gibi ihtiyaç duyulan imzalı bileşenler ayrı kurulur; HayCast/WebRTC temel APK'da korunur. Kullanıcı kaynakları ve kişisel verileri otomatik olarak silinmez.
- Fiziksel Menü/Geri olayları cihaz/tuş/tarama kodu ve basış zamanı ile ayrıştırıldı. Player menü tekrarları ve PIP reddinde kontrollerin geri yüklenmesi düzenlendi.
- 73 commit PR #8 üzerinden ana dala birleştirildi. Güncel APK ve test durumunu GitHub üzerinden izleyin.

Film/dizi fragmanlarında önceki Android 13 testlerinde YouTube 101/150 engeli görüldü. Mi Box/Mi Stick/Fire TV fiziksel doğrulaması, Google Drive OAuth, yayın kalitesi ve yeniden sunum izinleri, v76 canlı röle dağıtımı ve yeni temaların birebir görsel eşleşmesi açık işlerdir. Testler geçmeden kararlı sürüm yayınlanmaz.

## Yayımlanan paketler

[Resmî APK ve sürüm kayıtları](https://github.com/yataypak/HayalOS-Launcher/releases)

Android 8 ve üzeri için cihazınıza uygun imzalı paketi seçin. Universal, ARM64, ARMv7, x86 ve x86_64 seçeneklerini ilgili sürümün varlık listesinden kontrol edin. Paket boyutu, imza ve SHA-256 bilgileri yalnızca seçilen sürüme aittir.

[Bilinen sorunlar](KNOWN_ISSUES.md)
