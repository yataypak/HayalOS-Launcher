# HayalOS Launcher tanıtım paketi

![Kapak](assets/banners/kapak.png)

HayalOS Launcher, Android TV’de uygulamaları, film ve dizi raflarını, TV ve radyoyu bir araya getiren açık kaynaklı bir ana ekran uygulamasıdır. Kumandayla rafları düzenleyebilir, HayCast ile telefonunuzu kullanabilir ve HayBook’ta kendi kitaplarınızı okuyabilirsiniz.

- [Tanıtım sitesi](index.html) ve [site içeriği](WEBSITE_CONTENT_TR.md)
- Forum için [Markdown](FORUM_TR.md), [BBCode](FORUM_BBCODE.txt) ve [düz metin](FORUM_TR.txt)
- [Marka ve görsel kaynakları](BRAND_GUIDE.md) · [Tema galerisi](assets/themes/README.md)
- [Özellikler](FEATURES.md) · [Kurulum](INSTALLATION_GUIDE.md) · [SSS](FAQ.md)
- [Sürüm notları](RELEASE_NOTES.md) · [Bilinen sorunlar](KNOWN_ISSUES.md) · [APK özetleri](APK_SHA256.txt)

https://hayalos.tech · info@hayalos.tech

## Yeni tasarımlar ve gerçek görüntüler

**Güncel ana dal (`main`) — 23 Aralık 2026:** PR #8 ana dala birleştirildi. Kaynak kodundaki yenilikler ile yayımlanan APK sürümü farklı olabilir. Güncel imzalı paketler ve sürüm notları GitHub Releases sayfasındadır.

### 12 tema ve kişiselleştirme

12 seçilebilir tema: HayalOS, Doğa, İslami, Uzay, Aurora Glass, Obsidian Cinema, Solar Luxe, Nova Command, Mosaic Pro, Ivory Lounge, Hayal Aurora TV ve Hayal Gold Vista. Son beş tema ayırt edici ana ekran düzenleri ve tema uyumlu HayPlayer, HayBook, HayCast yüzeyleri sunar. Kaldırılan tema seçimi ana temaya güvenli biçimde taşınır; kişisel veriler silinmez. Üst menü, widget, kart, ikon, dock ve yüzeyler özelleştirilebilir; yedi rafın sırası ve görünürlüğü değiştirilebilir.

### HayPlayer

Ayarlar Merkezi’nde Klasik, Cinema Glass, Canlı Merkez, Atlas, Prism, Signature ve İçeriğe Özel seçilebilir; önceki tema düzenleri de korunur. İçeriğe Özel, canlı TV için EPG ve kanal listesi, film için zaman çizgisi ve içerik kartları, dizi için gerçek sezon/bölüm seçimini otomatik düzenler. Canlı Merkez geniş ekranlarda kanal şeridini altta, yayın akışını sağda gösterir. TV, film, dizi ve radyo, kaynak yönetimi, EPG, favoriler, kalite, ses dili, altyazı, hız, PIP, kontrol kilidi ve izinli yayınlarda kayıt seçenekleri ana dal kaynak kodundadır. Kaynak desteği gereklidir.

### HayBook

40 Türkçe çocuk hikâyesinin 29'u açık lisanslı çevrimdışı tam metin, 11'i kaynak bağlantısıyla erişilen eserdir.

Kişisel kitaplar, indirilenler, çocuk kitaplığı, sınav merkezi, okuma konumu, sesli okuma, kitap vitrini ve seçili kitap detayları. PDF/OCR ve çeviri için uygun bileşen gerekebilir.

### HayCast ve PWA v77 (kaynak)

QR ile eşleştirme, cihaz izinleri, ekran yansıtma, medya paylaşımı, klavye, dokunmatik alan ve fiziksel kumanda komutları. Dokuz seçilebilir kumanda görünümü: önceki altı seçenek ve Nova Command, Mosaic Pro, Ivory Lounge. Yeni temalarda eşleştirme QR kodu uygun görünümü önerir. Otomatik JPEG ekran karelerinde %35–85 kalite ve 1–8 sn yenileme; WebRTC ayrı çalışır.

### Ayarlar ve kumanda

419 katalog satırı hedeflenen otomatik denetim kapsamındadır; bu sayı doğrulanmış bağımsız özellik sayısı değildir. Kategoriler bileşene göre ayrılır; arama, kapsamlı uzun basma düzenleyicileri, geri alma, sıfırlama onayı, ayar kalıcılığı ve kumanda odak geçişleri desteklenir.

### Kurulum, sistem araçları ve Galeri

Gelişmiş 10 adımlı kurulum; tema uyumlu maskot, gerçek izin ve bileşen durumları. Sistem sağlık merkezi, son kullanım ile süreç kanıtlarını ayıran uygulama yönetimi, izinli telefondan TV'ye ve TV'den telefona dosya/ekran paylaşımı. Hayal Galeri, özgün yerel sanat, fotoğraf slaytları, çerçeve, parlaklık ve Android ekran koruyucu seçenekleri sunar. Uygulama kapatma, ekran paylaşımı ve sistem kurulumunda Android onayı ve donanım desteği gerekir.

### Modüler altyapı

PDF, OCR, çeviri ve ses tanıma gibi ihtiyaç duyulan imzalı bileşenler ayrı kurulur; HayCast/WebRTC temel APK'da korunur. Kullanıcı kaynakları ve kişisel verileri otomatik olarak silinmez.

Görseller daha önceki gerçek emülatör ve yerel Chromium çekimleridir; son tasarımların birebir ekran görüntüleri değildir. Film/kanal görselleri abonelik veya yayın hakkı anlamına gelmez.

![Doğa teması](assets/themes/skin-nature.webp)

![Ayarlar Merkezi](assets/themes/skin-nature-settings.webp)

![Sınav Merkezi](assets/screenshots/exam.webp)

![Telefon kumandası](assets/pwa/kumanda.png)

![Klavye ve touchpad](assets/pwa/klavye.png)

![Telefon ana ekranı](assets/screenshots/home.png)

[Premium PWA Chromium galeri arşivi](https://github.com/yataypak/HayalOS-Launcher/actions/runs/51333562708/artifacts/17662898654)
