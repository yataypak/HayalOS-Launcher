# hayalos.tech

HayalOS Launcher, Android TV’de uygulamaları, film ve dizi raflarını, TV ve radyoyu bir araya getiren açık kaynaklı bir ana ekran uygulamasıdır. Kumandayla rafları düzenleyebilir, HayCast ile telefonunuzu kullanabilir ve HayBook’ta kendi kitaplarınızı okuyabilirsiniz.

[Çalışan sayfa](index.html) · [Özellik metinleri](FEATURES.md) · [Sık sorulan sorular](FAQ.md) · [Kurulum](INSTALLATION_GUIDE.md) · [Sürüm notları](RELEASE_NOTES.md)

Sayfa statik olarak açılır. index.html, site.js, style.css, APK_SHA256.txt ve assets dizini birlikte tutulur. Dosya bağlantıları GitHub sürüm etiketine sabitlenmiştir. Her yeni yayında boyut, imza ve SHA-256 yeniden doğrulanmalıdır.

## Gizlilik ve destek

Tercih ve eşleştirme anahtarları cihazda tutulabilir. Ağ özellikleri seçildiğinde ilgili katalog, medya sağlayıcısı veya röle sunucusuna istek gider. Ekran paylaşımı ve kayıt için ilgili Android izinleri gerekir. Kişisel bilgileri, kaynak adreslerindeki erişim anahtarlarını ve QR kodlarını hata raporlarından çıkarın.

## Kullanım koşulları

İçeriği yalnızca izleme, yeniden sunma ve kayıt haklarınız kapsamında kullanın. Hak ihlali bildirimleri için kaynak adı, URL ve ilgili hakkı info@hayalos.tech adresine iletin. Yayın öncesinde yasal metinler işletmeci tarafından gözden geçirilmelidir.


## Geliştirme sürümü ve görsel galeri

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

Film/dizi fragmanlarında önceki Android 13 testlerinde YouTube 101/150 engeli görüldü. Mi Box/Mi Stick/Fire TV fiziksel doğrulaması, Google Drive OAuth, yayın kalitesi ve yeniden sunum izinleri, v70 canlı röle dağıtımı ve yeni temaların birebir görsel eşleşmesi açık işlerdir. Testler geçmeden kararlı sürüm yayınlanmaz.

[Gerçek ekran görüntüleri](README_TR.md#yeni-tasarımlar-ve-gerçek-görüntüler) · [Premium PWA Chromium arşivi](https://github.com/yataypak/HayalOS-Launcher/actions/runs/51333562708/artifacts/17662898654)
