# hayalos.tech

HayalOS Launcher, Android TV’de uygulamaları, film ve dizi raflarını, TV ve radyoyu bir araya getiren açık kaynaklı bir ana ekran uygulamasıdır. Kumandayla rafları düzenleyebilir, HayCast ile telefonunuzu kullanabilir ve HayBook’ta kendi kitaplarınızı okuyabilirsiniz.

[Çalışan sayfa](index.html) · [Özellik metinleri](FEATURES.md) · [Sık sorulan sorular](FAQ.md) · [Kurulum](INSTALLATION_GUIDE.md) · [Sürüm notları](RELEASE_NOTES.md)

Sayfa statik olarak açılır. index.html, site.js, style.css ve assets dizini birlikte tutulur. İndirme merkezi resmî GitHub Releases sayfasına yönlendirir. Boyut, imza ve SHA-256 seçilen paketin kendi kaydından kontrol edilir.

## Gizlilik ve destek

Tercih ve eşleştirme anahtarları cihazda tutulabilir. Ağ özellikleri seçildiğinde ilgili katalog, medya sağlayıcısı veya röle sunucusuna istek gider. Ekran paylaşımı ve kayıt için ilgili Android izinleri gerekir. Kişisel bilgileri, kaynak adreslerindeki erişim anahtarlarını ve QR kodlarını hata raporlarından çıkarın.

## Kullanım koşulları

İçeriği yalnızca izleme, yeniden sunma ve kayıt haklarınız kapsamında kullanın. Hak ihlali bildirimleri için kaynak adı, URL ve ilgili hakkı info@hayalos.tech adresine iletin. Yayın öncesinde yasal metinler işletmeci tarafından gözden geçirilmelidir.


## Geliştirme sürümü ve görsel galeri

**Güncel ana dal:** PR #8 birleştirildi; yayımlanmış APK aynı sürümde olmayabilir.

### 20 tema ve kişiselleştirme

14 seçilebilir tema: HayalOS, Doğa, İslami, Uzay, Kuzey Işığı Camı, Obsidyen Sinema, Güneş Işıltısı, Yıldız Komuta, Mozaik, Fildişi Salonu, Kuzey Işığı TV, Altın Manzara, Kuzey Işığı Deneyimi ve İmza Stüdyosu. On referans odaklı tema ayırt edici ana ekran düzenleri ve tema uyumlu HayPlayer, HayBook, HayCast yüzeyleri sunar. Kaldırılan tema seçimi ana temaya güvenli biçimde taşınır; kişisel veriler silinmez. Üst menü, widget, kart, ikon, dock ve yüzeyler özelleştirilebilir; yedi rafın sırası ve görünürlüğü değiştirilebilir.

### HayPlayer

Ayarlar Merkezi’nde Klasik, Cinema Glass, Canlı Merkez, Atlas, Prism, Signature ve İçeriğe Özel seçilebilir; önceki tema düzenleri de korunur. İçeriğe Özel, canlı TV için EPG ve kanal listesi, film için zaman çizgisi ve içerik kartları, dizi için gerçek sezon/bölüm seçimini otomatik düzenler. Canlı Merkez geniş ekranlarda kanal şeridini altta, yayın akışını sağda gösterir. TV, film, dizi ve radyo, kaynak yönetimi, EPG, favoriler, kalite, ses dili, altyazı, hız, PIP, kontrol kilidi ve izinli yayınlarda kayıt seçenekleri ana dalndadır. Kaynak desteği gereklidir.

### HayBook

40 Türkçe çocuk hikâyesinin 29'u açık lisanslı çevrimdışı tam metin, 11'i kaynak bağlantısıyla erişilen eserdir.

Kişisel kitaplar, indirilenler, çocuk kitaplığı, sınav merkezi, okuma konumu, sesli okuma, kitap vitrini ve seçili kitap detayları. PDF/OCR ve çeviri için uygun bileşen gerekebilir.

### HayCast ve PWA v79 (kaynak)

QR ile eşleştirme, cihaz izinleri, ekran yansıtma, medya paylaşımı, klavye, dokunmatik alan ve fiziksel kumanda komutları. Dokuz seçilebilir kumanda görünümü: önceki altı seçenek ve Yıldız Komuta, Mozaik, Fildişi Salonu. Yeni temalarda eşleştirme QR kodu uygun görünümü önerir. Otomatik JPEG ekran karelerinde %35–85 kalite ve 1–8 sn yenileme; WebRTC ayrı çalışır.

### Ayarlar ve kumanda

419 katalog satırı hedeflenen otomatik denetim kapsamındadır; bu sayı doğrulanmış bağımsız özellik sayısı değildir. Kategoriler bileşene göre ayrılır; arama, kapsamlı uzun basma düzenleyicileri, geri alma, sıfırlama onayı, ayar kalıcılığı ve kumanda odak geçişleri desteklenir.

### Kurulum, sistem araçları ve Galeri

Gelişmiş 10 adımlı kurulum; tema uyumlu maskot, gerçek izin ve bileşen durumları. Sistem sağlık merkezi, son kullanım ile süreç kanıtlarını ayıran uygulama yönetimi, izinli telefondan TV'ye ve TV'den telefona dosya/ekran paylaşımı. Hayal Galeri, özgün yerel sanat, fotoğraf slaytları, çerçeve, parlaklık ve Android ekran koruyucu seçenekleri sunar. Uygulama kapatma, ekran paylaşımı ve sistem kurulumunda Android onayı ve donanım desteği gerekir.

### Modüler altyapı

PDF, OCR, çeviri ve ses tanıma gibi ihtiyaç duyulan imzalı bileşenler ayrı kurulur; HayCast/WebRTC temel APK'da korunur. Kullanıcı kaynakları ve kişisel verileri otomatik olarak silinmez.

Görseller daha önceki gerçek emülatör ve yerel Chromium çekimleridir; son tasarımların birebir ekran görüntüleri değildir. Film/kanal görselleri abonelik veya yayın hakkı anlamına gelmez.

Film/dizi fragmanlarında önceki Android 13 testlerinde YouTube 101/150 engeli görüldü. Mi Box/Mi Stick/Fire TV fiziksel doğrulaması, Google Drive OAuth, yayın kalitesi ve yeniden sunum izinleri, v76 gerçek cihaz bağlantı doğrulaması ve yeni temaların birebir görsel eşleşmesi açık işlerdir. Testler geçmeden kararlı sürüm yayınlanmaz.

[Gerçek ekran görüntüleri](README_TR.md#yeni-tasarımlar-ve-gerçek-görüntüler) · [Premium PWA Chromium arşivi](https://github.com/yataypak/HayalOS-Launcher/actions/runs/51333562708/artifacts/17662898654)


## Güncel ana dal

20 tema, 9 PWA görünümü, 3 ortak + 3 temaya özel Player görünümü ve 419 ayar katalog satırı için kaynak kapsamı. [Özellikler](FEATURES.md) · [Sürümler](https://github.com/yataypak/HayalOS-Launcher/releases)

Korunan temaların renk örnekleri için görsel galeri yeniden düzenlendi. Kaldırılan eski arayüzler ve sabit APK sürüm bilgileri tanıtıma geri eklenmedi. 23 Aralık tarihli emülatör çekimleri, uygulamada korunan tema renklerini göstermek için kullanılır. Bunlar son APK'nın birebir ekran görüntüleri değildir. Yenilenen HayPlayer, HayBook, HayCast ve üç premium temanın güncel çekimleri ayrı doğrulanacaktır.

[Android TV testleri](https://github.com/yataypak/HayalOS-Launcher/actions/workflows/android-tests.yml) · [PWA v70 Chromium test galerisi](https://github.com/yataypak/HayalOS-Launcher/actions/runs/51333562708/artifacts/17662898654) (süreli önceki arşiv; güncel yerel PWA kaynağı `v79`, canlı dağıtım bekliyor; yeni ekran görüntüleri bekliyor)
