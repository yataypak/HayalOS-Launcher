# Tema ve Player referans uyumu • 26 Aralık 2026

PR #37 test arşivindeki bazı ana ekran görüntüleri geçiş anından alınmış veya boş. Bu yüzden yalnızca dosya adını/CI başarısını birebir tasarım kanıtı saymıyoruz. Gallery capture gerçek çizim, semantik kimlik, platform sunumu bekleme ve renk çeşitliliği kontrolü ile sıkılaştırıldı.

| Tasarım | Canlı düzen |
|---|---|
| HayalOS, Doğa, İslami, Uzay | Korunan ana ekran düzenleri, bağımsız görünüm/widget tercihleri |
| Aurora Glass, Obsidian Cinema, Solar Luxe | Üst durum alanı, navigasyon, büyük vitrin/sağ modül kartları, devam et ve poster şeridi, uygulama rafı; farklı renk/işlev stili |
| Nova Command | Sol menü, vitrin, seçki, izlemeye devam ve varsayılan sağ dock |
| Mosaic Pro | Bento vitrin, TV/kitap modül kartları, devam et ve gerçek saat/hava kartı |
| Ivory Lounge | Sol devam/modüller, sağ vitrin ve uygulama dock |
| Hayal Aurora TV | Kuzey ışıkları, üst radyo keşif/oynatma, vitrin + poster, yatay raf ve navigasyon |
| Hayal Gold Vista | Özgün foto-gerçekçi altın vadi, yatay raflar ve sağ radyo paneli |
| Aurora Experience | Web tasarımındaki geniş manzara, ikonlu modül şeridi, medya ve uygulama rafları |
| Signature Studio | Web tasarımındaki sol gezinme, geniş altın vitrin, devam ve alt dock |

Yeni arka planlarda ses, video veya sahte arayüz yoktur. İçerik, kullanıcı kaynaklarından ve kurulu uygulamalardan gelir. Dış kaynak videoları/medya afişleri otomatik olarak varmış gibi gösterilmez. Kullanıcının kaydettiği tema/öğe tercihleri korunur ve önceki ortak yerleşim ayarları bir defa kopyalanır.

HayPlayer 7 seçilebilir ortak görünüm ve 3 temaya özel görünüm; düşük dp yatay ekranda adaptif raylar, tasarım seçilince başlangıçta kontrol gösterimi, özgün tam ekran istasyon sahnesi, Mini radyo düğmesi ve tema başına konum tercihleri. Fiziksel TV testi ve yeni APK galeri çekimi CI sonrası gerekir. PWA v78 kaynak olarak yerel, gömülü ve röle kopyalarında eşit; canlı Worker dağıtımı bu değişiklikte yapılmaz.

**Doğrulama:** Kaynak/yerel testler ayrı, imzalı APK ve ekran çekimleri ayrı. Önceki PR #37 emülatör ekranları sadece tarihsel test örnekleridir. Web konseptleri gerçek APK çekimi değildir.
