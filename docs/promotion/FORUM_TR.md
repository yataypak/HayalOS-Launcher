# HayalOS Launcher • Android TV’de kendi raflarınız, telefonda kumandanız

![HayalOS](https://raw.githubusercontent.com/yataypak/HayalOS-Launcher/fix/optional-components-integration/docs/promotion/assets/banners/kapak.png)

HayalOS Launcher, Android TV’de uygulamaları, film ve dizi raflarını, TV ve radyoyu bir araya getiren açık kaynaklı bir ana ekran uygulamasıdır. Kumandayla rafları düzenleyebilir, HayCast ile telefonunuzu kullanabilir ve HayBook’ta kendi kitaplarınızı okuyabilirsiniz.

## Hangi cihazlarda?

Android 8 ve üstü. Android TV, Google TV, Xiaomi Mi Box, Mi Stick, Fire TV Stick, telefon ve tablet hedeflenir. Bazı üreticiler varsayılan ana ekran değişimini kısıtlar.

## Geliştirme sürümünden

**Filmden radyoya** — Film, dizi, TV ve radyoyu ayrı raflarda tutun. Rafların sırasını ve görünürlüğünü değiştirin. İzleme geçmişi olan içeriklere kaldığınız yerden dönün.

**HayPlayer** — Kanal listeleri ve program rehberini açın. Kaynak sağlıyorsa kalite, altyazı ve ses parçası seçin. İzinli yayınlar için kayıt zamanlayın.

**HayBook** — Kendi kitaplarınızı açın. Sayfanızı ve notlarınızı saklayın. Sesli okuma, çocuk kitaplığı ve deneme sınavlarını keşfedin.

**Ayarlar Merkezi** — Geniş ekranlarda soldan bir kategori seçip sağda ayarları değiştirin. Arama ile bir ayara ulaşın. Dikey telefonda kategoriler ayrı sayfada açılır.

**Saat ve widget’lar** — Saat, hava durumu ve namaz vakitlerini düzenleyin. Görünüm ayarlarıyla kartları, simgeleri ve alt menüyü kişiselleştirin.

**Uygulamalar** — Favorileri seçin, uygulamaları klasörlere ayırın. OCR, çeviri, PDF ve QuickJS gibi ayrı bileşenleri ihtiyaç halinde kurun.

![Tema](https://raw.githubusercontent.com/yataypak/HayalOS-Launcher/fix/optional-components-integration/docs/promotion/assets/themes/skin-mystic.webp)

HayCast’te QR koduyla TV’yi eşleyin. Dokunmatik alan veya Türkçe klavye ile giriş yapın. Görsel, yerel test sunucusuna bağlı mobil tarayıcıdan alınmıştır.

![HayCast kumanda](https://raw.githubusercontent.com/yataypak/HayalOS-Launcher/fix/optional-components-integration/docs/promotion/assets/pwa/kumanda.png)

## Kurulum ve APK

GitHub’daki 4.4.0-ci.45 bir ön sürümdür. Yeni özelliklerin tümünü içermeyebilir.

[Universal](https://github.com/yataypak/HayalOS-Launcher/releases/download/v4.4.0-ci.45/HayalOS-4.4.0-ci.45.apk) · [x86_64](https://github.com/yataypak/HayalOS-Launcher/releases/download/v4.4.0-ci.45/HayalOS-4.4.0-ci.45-x86_64.apk) · [ARM64](https://github.com/yataypak/HayalOS-Launcher/releases/download/v4.4.0-ci.45/HayalOS-4.4.0-ci.45-arm64-v8a.apk) · [x86](https://github.com/yataypak/HayalOS-Launcher/releases/download/v4.4.0-ci.45/HayalOS-4.4.0-ci.45-x86.apk) · [ARMv7](https://github.com/yataypak/HayalOS-Launcher/releases/download/v4.4.0-ci.45/HayalOS-4.4.0-ci.45-armeabi-v7a.apk)

1. Ayarlarınızın ve kişisel dosyalarınızın yedeğini alın. Android 8 veya üstünü kullandığınızı doğrulayın.
2. [GitHub sürümlerinden](https://github.com/yataypak/HayalOS-Launcher/releases) cihazınızın Android mimarisine uyan imzalı paketi indirin. Emin değilseniz Universal seçin. Ön sürüm etiketine dikkat edin.
3. APK dosya özetini ilgili kayıttaki SHA-256 ile karşılaştırın. Mevcut kurulumla imza uyuşmuyorsa işlemi durdurun. Uygulamayı silmek verilerinizi kaybettirebilir.
4. Sistem kurulum ekranından onay verin. Sadece kullandığınız dosya yöneticisine geçici yükleme izni tanıyın. İşlem bitince izni kapatın.
5. İlk açılışta temayı ve gerekli izinleri seçin. Varsayılan ana ekran seçimi üreticiye bağlıdır. Seçim yoksa uygulamayı normal yoldan başlatın.
6. Yön tuşları ile gezinin, OK ile açın ve Geri ile bir önceki ekrana dönün. HayCast için TV’de görünen QR kodunu okutun ve tanıdığınız cihazı onaylayın.

## Geliştirme dalı

- Mistik teması, ay ve safir tonlarıyla mevcut temaların sonuna eklendi.
- Ayarlar Merkezi’nde kategori simgeleri ve sayı rozetleri ayrıldı. Dikey telefonda kategori seçimi ayrı sayfaya taşındı.
- HayCast v68 açık ve koyu görünümler, bağlantı süresi ve yerel oturum kapatma sunuyor. Kayıtlı eşleştirme anahtarı bağlantı formunda gösterilmiyor.
- HayBook’ta indirilen kitapların filtresi ve devam rafının sıralaması düzeltildi. HayPlayer’da kanal sayfası artık yayın adresi değişse de kanal ve kaynak kimliğini kullanıyor.
- Fragman aramasında güvenilir kanallar ve yayıncı bilgileri dikkate alınıyor. Hız ve bellek için fiziksel cihaz ölçümü henüz yok.

## 4.4.0-ci.45 ön sürümü

GitHub kaydında ayrıntılı Türkçe değişiklik açıklaması bulunmuyor. Geliştirme dalındaki yenilikler bu eski pakete atfedilmez.

## Bilinen sorunlar

- İmzalı Android 13 testinde film ve dizi fragmanları için YouTube 101/150 engeli görüldü. Gerçek oynatma doğrulanmadan kararlı yayın yapılmaz.
- Bazı TV modelleri Home, Menü ve Geri tuşlarını işletim sisteminde yakalar. Fiziksel Mi Box, Mi Stick, Fire TV ve telefon doğrulamaları eksik.
- Kanal ve radyo listelerinin ulaşılabilirliği, kalitesi ve yeniden sunum izinleri sağlayıcıya bağlıdır. Bağlantı kontrolü bir izin belgesi değildir.
- Mobil tarayıcılarda ekran aktarımı, mikrofon ve kurulum desteği değişir. HayCast v68 yerel test paketidir. Canlı dağıtım doğrulanmadı.
- Google Drive için Android OAuth istemcisi ve ilgili imza kaydı gerekir. PDF, OCR ve QuickJS bileşenleri uygun sürüm ve mimari gerektirir.

## Destek

[GitHub](https://github.com/yataypak/HayalOS-Launcher) · [Resmî site](https://hayalos.tech) · info@hayalos.tech
