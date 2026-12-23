# HayalOS Launcher sürüm notları

## 23 Aralık 2026 — PR #8 (geliştirme, henüz yayınlanmadı)

- **23 tema ve kişiselleştirme:** Aurora Glass, Obsidian Cinema ve Solar Luxe yeni düzen seçenekleridir. Önceki 20 tema korunur. Üst menü, widget, kart, ikon, dock ve yüzeyler özelleştirilebilir; yedi rafın sırası ve görünürlüğü değiştirilebilir.
- **HayPlayer:** Klasik ve Cinema Glass görünümü Ayarlar Merkezi'nden seçilir. TV, film, dizi ve radyo, kaynak yönetimi, EPG, favoriler, kalite, ses dili, altyazı, hız, PIP, kontrol kilidi ve izinli yayınlarda kayıt seçenekleri geliştirme dalındadır. Kaynak desteği gereklidir.
- **HayBook:** Kişisel kitaplar, indirilenler, çocuk kitaplığı, sınav merkezi, okuma konumu, sesli okuma, kitap vitrini ve seçili kitap detayları. PDF/OCR ve çeviri için uygun bileşen gerekebilir.
- **HayCast ve PWA v70:** QR ile eşleştirme, cihaz izinleri, ekran yansıtma, medya paylaşımı, klavye, dokunmatik alan ve fiziksel kumanda komutları. Üç eski ve üç yeni kumanda görünümü: Aurora Yörünge, Mozaik Kontrol Merkezi ve Solar Buzlu Cam. Otomatik JPEG ekran karelerinde %35–85 kalite ve 1–8 sn yenileme; WebRTC ayrı çalışır.
- **Ayarlar ve kumanda:** 463 katalog satırı hedeflenen otomatik denetim kapsamındadır; bu sayı doğrulanmış bağımsız özellik sayısı değildir. Kompakt kategoriler, arama, geri alma, ayar kalıcılığı, fiziksel Menü/Geri kodları ve odak geçişleri için geliştirmeler var.
- **Modüler altyapı:** PDF, OCR, çeviri ve QuickJS gibi ihtiyaç duyulan imzalı bileşenler ayrı kurulur; HayCast/WebRTC temel APK'da korunur. HayLife, HayFeed ve HayUniverse kaldırıldı; HayBook korunur. Kullanıcı kaynakları ve kişisel verileri otomatik olarak silinmez.
- Fiziksel Menü/Geri olayları cihaz/tuş/tarama kodu ve basış zamanı ile ayrıştırıldı. Player menü tekrarları ve PIP reddinde kontrollerin geri yüklenmesi düzenlendi.
- 71. commit için PR Validation #70 başarılı; daha sonraki 72. commit için üç iş akışı bu kayıt hazırlanırken devam ediyordu.

Film/dizi fragmanlarında önceki Android 13 testlerinde YouTube 101/150 engeli görüldü. Mi Box/Mi Stick/Fire TV fiziksel doğrulaması, Google Drive OAuth, yayın kalitesi ve yeniden sunum izinleri, v70 canlı röle dağıtımı ve yeni temaların birebir görsel eşleşmesi açık işlerdir. Testler geçmeden kararlı sürüm yayınlanmaz.

## Önceki geliştirme değişiklikleri

- Mistik teması, ay ve safir tonlarıyla mevcut temaların sonuna eklendi.
- Ayarlar Merkezi’nde kategori simgeleri ve sayı rozetleri ayrıldı. Dikey telefonda kategori seçimi ayrı sayfaya taşındı.
- HayCast v70 kaynak kodu, açık ve koyu görünümler, bağlantı süresi ve yerel oturum kapatma sunuyor. Kayıtlı eşleştirme anahtarı bağlantı formunda gösterilmiyor.
- HayBook’ta indirilen kitapların filtresi ve devam rafının sıralaması düzeltildi. HayPlayer’da kanal sayfası artık yayın adresi değişse de kanal ve kaynak kimliğini kullanıyor.
- Fragman aramasında güvenilir kanallar ve yayıncı bilgileri dikkate alınıyor. Hız ve bellek için fiziksel cihaz ölçümü henüz yok.

## 4.4.0-ci.45 ön sürümü

GitHub kaydında ayrıntılı Türkçe değişiklik açıklaması bulunmuyor. Geliştirme dalındaki yenilikler bu eski pakete atfedilmez.

[Bilinen sorunlar](KNOWN_ISSUES.md)

[HayalOS](https://hayalos.tech) · [info@hayalos.tech](mailto:info@hayalos.tech)
