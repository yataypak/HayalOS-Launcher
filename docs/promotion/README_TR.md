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

**Geliştirme dalı — 23 Aralık 2026:** Aşağıdaki yenilikler PR #8 kaynak koduna eklenmiştir; 4.4.0-ci.45 ön sürümünün özellikleri olarak sunulmaz. Yeni imzalı APK ve fiziksel cihaz doğrulaması tamamlanmadı.

### 23 tema ve kişiselleştirme

Aurora Glass, Obsidian Cinema ve Solar Luxe yeni düzen seçenekleridir. Önceki 20 tema korunur. Üst menü, widget, kart, ikon, dock ve yüzeyler özelleştirilebilir; yedi rafın sırası ve görünürlüğü değiştirilebilir.

### HayPlayer

Klasik ve Cinema Glass görünümü Ayarlar Merkezi'nden seçilir. TV, film, dizi ve radyo, kaynak yönetimi, EPG, favoriler, kalite, ses dili, altyazı, hız, PIP, kontrol kilidi ve izinli yayınlarda kayıt seçenekleri geliştirme dalındadır. Kaynak desteği gereklidir.

### HayBook

Kişisel kitaplar, indirilenler, çocuk kitaplığı, sınav merkezi, okuma konumu, sesli okuma, kitap vitrini ve seçili kitap detayları. PDF/OCR ve çeviri için uygun bileşen gerekebilir.

### HayCast ve PWA v70

QR ile eşleştirme, cihaz izinleri, ekran yansıtma, medya paylaşımı, klavye, dokunmatik alan ve fiziksel kumanda komutları. Üç eski ve üç yeni kumanda görünümü: Aurora Yörünge, Mozaik Kontrol Merkezi ve Solar Buzlu Cam. Otomatik JPEG ekran karelerinde %35–85 kalite ve 1–8 sn yenileme; WebRTC ayrı çalışır.

### Ayarlar ve kumanda

463 katalog satırı hedeflenen otomatik denetim kapsamındadır; bu sayı doğrulanmış bağımsız özellik sayısı değildir. Kompakt kategoriler, arama, geri alma, ayar kalıcılığı, fiziksel Menü/Geri kodları ve odak geçişleri için geliştirmeler var.

### Modüler altyapı

PDF, OCR, çeviri ve QuickJS gibi ihtiyaç duyulan imzalı bileşenler ayrı kurulur; HayCast/WebRTC temel APK'da korunur. HayLife, HayFeed ve HayUniverse kaldırıldı; HayBook korunur. Kullanıcı kaynakları ve kişisel verileri otomatik olarak silinmez.

Görseller daha önceki gerçek emülatör ve yerel Chromium çekimleridir; son tasarımların birebir ekran görüntüleri değildir. Film/kanal görselleri abonelik veya yayın hakkı anlamına gelmez.

![TV ana ekranı](assets/screenshots/05-ana-ekran.webp)

![Mistik teması](assets/themes/skin-mystic.webp)

![Ayarlar Merkezi](assets/themes/skin-mystic-settings.webp)

![Canlı TV / HayPlayer](assets/screenshots/38-canli-tv.webp)

![HayBook kitaplığı](assets/screenshots/haybook.webp)

![Sınav Merkezi](assets/screenshots/exam.webp)

![Uygulama Merkezi](assets/screenshots/35-uygulama-merkezi.webp)

![Güncelleme Merkezi](assets/screenshots/guncelleme-merkezi.webp)

![Telefon kumandası](assets/pwa/kumanda.png)

![Klavye ve touchpad](assets/pwa/klavye.png)

![Telefon ana ekranı](assets/screenshots/home.png)

![Kurulum](assets/screenshots/kurulum-01.png)

[Premium PWA Chromium galeri arşivi](https://github.com/yataypak/HayalOS-Launcher/actions/runs/51333562708/artifacts/17662898654)
