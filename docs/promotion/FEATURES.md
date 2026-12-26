# HayalOS Launcher • Özellikler

**Güncel geliştirme kaynağı — 26 Aralık 2026:** Yeni özelliklerin cihazınıza ulaşması için derleme, test ve imzalı yayın tamamlanmalıdır.

### 20 tema ve kişiselleştirme

14 seçilebilir tema: HayalOS, Doğa, İslami, Uzay, Kuzey Işığı Camı, Obsidyen Sinema, Güneş Işıltısı, Yıldız Komuta, Mozaik, Fildişi Salonu, Kuzey Işığı TV, Altın Manzara, Kuzey Işığı Deneyimi ve İmza Stüdyosu. On referans odaklı tema ayırt edici ana ekran düzenleri ve tema uyumlu HayPlayer, HayBook, HayCast yüzeyleri sunar. Kaldırılan tema seçimi ana temaya güvenli biçimde taşınır; kişisel veriler silinmez. Üst menü, widget, kart, ikon, dock ve yüzeyler özelleştirilebilir; yedi rafın sırası ve görünürlüğü değiştirilebilir.

### HayPlayer

Ayarlar Merkezi’nde Klasik, Cinema Glass, Canlı Merkez, Atlas, Prism, Signature ve İçeriğe Özel seçilebilir; önceki tema düzenleri de korunur. İçeriğe Özel, canlı TV için EPG ve kanal listesi, film için zaman çizgisi ve içerik kartları, dizi için gerçek sezon/bölüm seçimini otomatik düzenler. Canlı Merkez geniş ekranlarda kanal şeridini altta, yayın akışını sağda gösterir. TV, film, dizi ve radyo, kaynak yönetimi, EPG, favoriler, kalite, ses dili, altyazı, hız, PIP, kontrol kilidi ve izinli yayınlarda kayıt seçenekleri ana dal kaynak kodundadır. Kaynak desteği gereklidir.

### HayBook

Kişisel kitaplar, indirilenler, çocuk kitaplığı, sınav merkezi, okuma konumu, sesli okuma, kitap vitrini ve seçili kitap detayları. PDF/OCR ve çeviri için uygun bileşen gerekebilir.

### HayCast ve PWA v79 (kaynak)

QR ile eşleştirme, cihaz izinleri, ekran yansıtma, medya paylaşımı, klavye, dokunmatik alan ve fiziksel kumanda komutları. Dokuz seçilebilir kumanda görünümü: önceki altı seçenek ve Yıldız Komuta, Mozaik, Fildişi Salonu. Yeni temalarda eşleştirme QR kodu uygun görünümü önerir. Otomatik JPEG ekran karelerinde %35–85 kalite ve 1–8 sn yenileme; WebRTC ayrı çalışır.

### Ayarlar ve kumanda

419 katalog satırı hedeflenen otomatik denetim kapsamındadır; bu sayı doğrulanmış bağımsız özellik sayısı değildir. Kategoriler bileşene göre ayrılır; arama, kapsamlı uzun basma düzenleyicileri, geri alma, sıfırlama onayı, ayar kalıcılığı ve kumanda odak geçişleri desteklenir.

### Kurulum, sistem araçları ve Galeri

Gelişmiş 10 adımlı kurulum; tema uyumlu maskot, gerçek izin ve bileşen durumları. Sistem sağlık merkezi, son kullanım ile süreç kanıtlarını ayıran uygulama yönetimi, izinli telefondan TV'ye ve TV'den telefona dosya/ekran paylaşımı. Hayal Galeri, özgün yerel sanat, fotoğraf slaytları, çerçeve, parlaklık ve Android ekran koruyucu seçenekleri sunar. Uygulama kapatma, ekran paylaşımı ve sistem kurulumunda Android onayı ve donanım desteği gerekir.

### Modüler altyapı

PDF, OCR, çeviri ve ses tanıma gibi ihtiyaç duyulan imzalı bileşenler ayrı kurulur; HayCast/WebRTC temel APK'da korunur. Kullanıcı kaynakları ve kişisel verileri otomatik olarak silinmez.

## Desteklenen cihaz hedefleri

Android 8 ve üzeri; Android TV, Google TV, Mi Box, Mi Stick, Fire TV Stick, telefon ve tablet. Varsayılan launcher yetkisi ve medya desteği üreticiye göre değişir.

## Güncel görüntüler ve indirme

Korunan temaların renk örnekleri için görsel galeri yeniden düzenlendi. Kaldırılan eski arayüzler ve sabit APK sürüm bilgileri tanıtıma geri eklenmedi. 23 Aralık tarihli emülatör çekimleri, uygulamada korunan tema renklerini göstermek için kullanılır. Bunlar son APK'nın birebir ekran görüntüleri değildir. Yenilenen HayPlayer, HayBook, HayCast ve üç premium temanın güncel çekimleri ayrı doğrulanacaktır.

| Doğa | İslami |
| --- | --- |
| ![Doğa tema renk örneği](assets/themes/skin-nature.webp) | ![İslami tema renk örneği](assets/themes/skin-islamic.webp) |

*Tema renk referansları — 23 Aralık emülatör çekimleri; son APK görüntüsü değildir.*

[Tema galerisi](assets/themes/README.md)

[Android TV testleri](https://github.com/yataypak/HayalOS-Launcher/actions/workflows/android-tests.yml) · [PWA v70 Chromium test galerisi](https://github.com/yataypak/HayalOS-Launcher/actions/runs/51333562708/artifacts/17662898654) (süreli önceki arşiv; güncel yerel PWA kaynağı `v79`, canlı dağıtım ve yeni ekran görüntüleri bekliyor)

[Resmî APK ve sürüm kayıtları](https://github.com/yataypak/HayalOS-Launcher/releases)

Android 8 ve üzeri için cihazınıza uygun imzalı paketi seçin. Universal, ARM64, ARMv7, x86 ve x86_64 seçeneklerini ilgili sürümün varlık listesinden kontrol edin. Paket boyutu, imza ve SHA-256 bilgileri yalnızca seçilen sürüme aittir.

[Kurulum](INSTALLATION_GUIDE.md) · [Bilinen sorunlar](KNOWN_ISSUES.md)
