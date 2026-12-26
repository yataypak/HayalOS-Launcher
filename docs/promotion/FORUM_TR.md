# HayalOS Launcher • Android TV’de kendi raflarınız, telefonda kumandanız

![HayalOS](https://raw.githubusercontent.com/yataypak/HayalOS-Launcher/main/docs/promotion/assets/banners/kapak.png)

HayalOS Launcher, Android TV’de uygulamaları, film ve dizi raflarını, TV ve radyoyu bir araya getiren açık kaynaklı bir ana ekran uygulamasıdır. Kumandayla rafları düzenleyebilir, HayCast ile telefonunuzu kullanabilir ve HayBook’ta kendi kitaplarınızı okuyabilirsiniz.

## Hangi cihazlarda?

Android 8 ve üstü. Android TV, Google TV, Xiaomi Mi Box, Mi Stick, Fire TV Stick, telefon ve tablet hedeflenir. Bazı üreticiler varsayılan ana ekran değişimini kısıtlar.

## Geliştirme sürümünden

**Filmden radyoya** — Film, dizi, TV ve radyoyu ayrı raflarda tutun. Rafların sırasını ve görünürlüğünü değiştirin. İzleme geçmişi olan içeriklere kaldığınız yerden dönün.

**HayPlayer** — Kanal listeleri ve program rehberini açın. Kaynak sağlıyorsa kalite, altyazı ve ses parçası seçin. İzinli yayınlar için kayıt zamanlayın.

**HayBook** — Kendi kitaplarınızı açın. Sayfanızı ve notlarınızı saklayın. Sesli okuma, çocuk kitaplığı ve deneme sınavlarını keşfedin.

**Ayarlar Merkezi** — Geniş ekranlarda soldan bir kategori seçip sağda ayarları değiştirin. Arama ile bir ayara ulaşın. Dikey telefonda kategoriler ayrı sayfada açılır.

**Saat ve widget’lar** — Saat, hava durumu ve namaz vakitlerini düzenleyin. Görünüm ayarlarıyla kartları, simgeleri ve alt menüyü kişiselleştirin.

**Uygulamalar** — Favorileri seçin, uygulamaları klasörlere ayırın. OCR, çeviri, PDF ve ses tanıma gibi ayrı bileşenleri ihtiyaç halinde kurun.

![Tema](https://raw.githubusercontent.com/yataypak/HayalOS-Launcher/main/docs/promotion/assets/themes/skin-nature.webp)

HayCast’te QR koduyla TV’yi eşleyin. Dokunmatik alan veya Türkçe klavye ile giriş yapın. Görsel, yerel test sunucusuna bağlı mobil tarayıcıdan alınmıştır.

![HayCast kumanda](https://raw.githubusercontent.com/yataypak/HayalOS-Launcher/main/docs/promotion/assets/pwa/kumanda.png)

## Kurulum ve APK

[Güncel APK ve sürüm kayıtları](https://github.com/yataypak/HayalOS-Launcher/releases) — Universal, ARM64, ARMv7, x86 ve x86_64 seçeneklerini yayımlanan sürümün kendi dosya listesinden seçin. APK imzası, boyutu ve SHA-256 bilgisi varsa seçilen paketin kaydından kontrol edin.

[Güncel APK ve sürüm kayıtları](https://github.com/yataypak/HayalOS-Launcher/releases) — Universal, ARM64, ARMv7, x86 ve x86_64 seçeneklerini yayımlanan sürümün kendi dosya listesinden seçin. APK imzası, boyutu ve SHA-256 bilgisi varsa seçilen paketin kaydından kontrol edin.

1. Ayarlarınızın ve kişisel dosyalarınızın yedeğini alın. Android 8 veya üstünü kullandığınızı doğrulayın.
2. [GitHub sürümlerinden](https://github.com/yataypak/HayalOS-Launcher/releases) cihazınızın Android mimarisine uyan imzalı paketi indirin. Emin değilseniz Universal seçin. Ön sürüm etiketine dikkat edin.
3. APK dosya özetini ilgili kayıttaki SHA-256 ile karşılaştırın. Mevcut kurulumla imza uyuşmuyorsa işlemi durdurun. Uygulamayı silmek verilerinizi kaybettirebilir.
4. Sistem kurulum ekranından onay verin. Sadece kullandığınız dosya yöneticisine geçici yükleme izni tanıyın. İşlem bitince izni kapatın.
5. İlk açılışta temayı ve gerekli izinleri seçin. Varsayılan ana ekran seçimi üreticiye bağlıdır. Seçim yoksa uygulamayı normal yoldan başlatın.
6. Yön tuşları ile gezinin, OK ile açın ve Geri ile bir önceki ekrana dönün. HayCast için TV’de görünen QR kodunu okutun ve tanıdığınız cihazı onaylayın.

## Ana dal

- Doğa teması, ay ve safir tonlarıyla mevcut temaların sonuna eklendi.
- Ayarlar Merkezi’nde kategori simgeleri ve sayı rozetleri ayrıldı. Dikey telefonda kategori seçimi ayrı sayfaya taşındı.
- HayCast v73 kaynak kodu, açık ve koyu görünümler, bağlantı süresi ve yerel oturum kapatma sunuyor. Kayıtlı eşleştirme anahtarı bağlantı formunda gösterilmiyor.
- HayBook’ta indirilen kitapların filtresi ve devam rafının sıralaması düzeltildi. HayPlayer’da kanal sayfası artık yayın adresi değişse de kanal ve kaynak kimliğini kullanıyor.
- Fragman aramasında güvenilir kanallar ve yayıncı bilgileri dikkate alınıyor. Hız ve bellek için fiziksel cihaz ölçümü henüz yok.

[Güncel APK ve sürüm kayıtları](https://github.com/yataypak/HayalOS-Launcher/releases) — Universal, ARM64, ARMv7, x86 ve x86_64 seçeneklerini yayımlanan sürümün kendi dosya listesinden seçin. APK imzası, boyutu ve SHA-256 bilgisi varsa seçilen paketin kaydından kontrol edin.

GitHub kaydında ayrıntılı Türkçe değişiklik açıklaması bulunmuyor. Ana daldaki yenilikler bu eski pakete atfedilmez.

## Bilinen sorunlar

- İmzalı Android 13 testinde film ve dizi fragmanları için YouTube 101/150 engeli görüldü. Fragman testi ayrı raporlanır; temel çalışma zamanı ve Android testleri yayın için zorunludur.
- Bazı TV modelleri Home, Menü ve Geri tuşlarını işletim sisteminde yakalar. Fiziksel Mi Box, Mi Stick, Fire TV ve telefon doğrulamaları eksik.
- Kanal ve radyo listelerinin ulaşılabilirliği, kalitesi ve yeniden sunum izinleri sağlayıcıya bağlıdır. Bağlantı kontrolü bir izin belgesi değildir.
- Mobil tarayıcılarda ekran aktarımı, mikrofon ve kurulum desteği değişir. HayCast v72, 24 Aralık 2026 tarihinde Cloudflare üzerinde canlıya alındı; v76 güncel kaynak sürümüdür; canlı dağıtımı ve gerçek TV/telefon bağlantı testi bekliyor.
- Google Drive için Android OAuth istemcisi ve ilgili imza kaydı gerekir. PDF, OCR ve çeviri bileşenleri uygun sürüm ve mimari gerektirir.

## Destek

[GitHub](https://github.com/yataypak/HayalOS-Launcher) · [Resmî site](https://hayalos.tech) · info@hayalos.tech

## Yeni tasarımlar ve görsel galeri

**Güncel ana dal (`main`) — 23 Aralık 2026:** PR #8 ana dala birleştirildi. Kaynak kodundaki yenilikler ile yayımlanan APK sürümü farklı olabilir. Güncel imzalı paketler ve sürüm notları GitHub Releases sayfasındadır.

### 20 tema ve kişiselleştirme

14 seçilebilir tema: HayalOS, Doğa, İslami, Uzay, Kuzey Işığı Camı, Obsidyen Sinema, Güneş Işıltısı, Yıldız Komuta, Mozaik, Fildişi Salonu, Kuzey Işığı TV, Altın Manzara, Kuzey Işığı Deneyimi ve İmza Stüdyosu. On referans odaklı tema ayırt edici ana ekran düzenleri ve tema uyumlu HayPlayer, HayBook, HayCast yüzeyleri sunar. Kaldırılan tema seçimi ana temaya güvenli biçimde taşınır; kişisel veriler silinmez. Üst menü, widget, kart, ikon, dock ve yüzeyler özelleştirilebilir; yedi rafın sırası ve görünürlüğü değiştirilebilir.

### HayPlayer

Ayarlar Merkezi’nde Klasik, Cinema Glass, Canlı Merkez, Atlas, Prism, Signature ve İçeriğe Özel seçilebilir; önceki tema düzenleri de korunur. İçeriğe Özel, canlı TV için EPG ve kanal listesi, film için zaman çizgisi ve içerik kartları, dizi için gerçek sezon/bölüm seçimini otomatik düzenler. Canlı Merkez geniş ekranlarda kanal şeridini altta, yayın akışını sağda gösterir. TV, film, dizi ve radyo, kaynak yönetimi, EPG, favoriler, kalite, ses dili, altyazı, hız, PIP, kontrol kilidi ve izinli yayınlarda kayıt seçenekleri ana dal kaynak kodundadır. Kaynak desteği gereklidir.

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

**Doğa teması**

![Doğa teması](https://raw.githubusercontent.com/yataypak/HayalOS-Launcher/d76b746859d30b81fabf9dc7bf56900e7a392c6e/docs/promotion/assets/themes/skin-nature.webp)

**Ayarlar Merkezi**

![Ayarlar Merkezi](https://raw.githubusercontent.com/yataypak/HayalOS-Launcher/d76b746859d30b81fabf9dc7bf56900e7a392c6e/docs/promotion/assets/themes/skin-nature-settings.webp)

**Sınav Merkezi**

![Sınav Merkezi](https://raw.githubusercontent.com/yataypak/HayalOS-Launcher/d76b746859d30b81fabf9dc7bf56900e7a392c6e/docs/promotion/assets/screenshots/exam.webp)

**Telefon kumandası**

![Telefon kumandası](https://raw.githubusercontent.com/yataypak/HayalOS-Launcher/d76b746859d30b81fabf9dc7bf56900e7a392c6e/docs/promotion/assets/pwa/kumanda.png)

**Klavye ve touchpad**

![Klavye ve touchpad](https://raw.githubusercontent.com/yataypak/HayalOS-Launcher/d76b746859d30b81fabf9dc7bf56900e7a392c6e/docs/promotion/assets/pwa/klavye.png)

**Telefon ana ekranı**

![Telefon ana ekranı](https://raw.githubusercontent.com/yataypak/HayalOS-Launcher/d76b746859d30b81fabf9dc7bf56900e7a392c6e/docs/promotion/assets/screenshots/home.png)

[Tüm tema galerisi](https://github.com/yataypak/HayalOS-Launcher/blob/d76b746859d30b81fabf9dc7bf56900e7a392c6e/docs/promotion/assets/themes/README.md) · [Premium PWA Chromium arşivi](https://github.com/yataypak/HayalOS-Launcher/actions/runs/51333562708/artifacts/17662898654)

Film/dizi fragmanlarında önceki Android 13 testlerinde YouTube 101/150 engeli görüldü. Mi Box/Mi Stick/Fire TV fiziksel doğrulaması, Google Drive OAuth, yayın kalitesi ve yeniden sunum izinleri, v76 gerçek cihaz bağlantı doğrulaması ve yeni temaların birebir görsel eşleşmesi açık işlerdir. Testler geçmeden kararlı sürüm yayınlanmaz.
