# HayalOS Launcher · Kurulum ve kullanım kılavuzu

[APK sürümleri](https://github.com/yataypak/HayalOS-Launcher/releases) · [HayCast PWA paketi](https://github.com/yataypak/HayalOS-Launcher/releases/tag/latest-pwa) · [Proje sitesi](https://hayalos.tech) · [Destek ve hata bildirimi](https://github.com/yataypak/HayalOS-Launcher/issues) · [info@hayalos.tech](mailto:info@hayalos.tech)

**Sürüm bilgisi:** Bu belge güncel kaynak kodu anlatır. Kullanılan APK'nın sürümünü uygulamada **Ayarlar → Sistem → Hakkımızda** bölümünden kontrol edin. Yeni özellikler ancak imzalı derleme yayımlandığında cihazınıza ulaşır. Android ve üretici kısıtlamaları geçerlidir. [Doğrulanmış ekran görüntülerinin yayımlandığı galeri](../README.md#gerçek-ekran-görüntüleri).

## 1. HayalOS nedir?

Android TV ve Google TV için kumanda odaklı açık kaynaklı bir başlatıcıdır. Android 8 (API 26) ve üzeri TV, Box, Mi Stick, Fire TV, telefon ve tablet hedeflenir; her üreticiye ait özellikler aynı olmayabilir. İçerik aboneliği, yayın hakları ve ücretli uygulama erişimi dahil değildir.

| Bölüm | İşlev |
| --- | --- |
| Ana ekran | Uygulamalar, raflar, widget'ler, dock, saat, hava ve kullanıcı görünümü |
| HayPlayer | Yetkili TV, radyo, film ve dizi kaynakları, EPG, kayıt ve oynatma ayarları |
| HayBook | Kendi kitaplığınız, okuma, sesli okuma, çalışma materyalleri ve sınav araçları |
| HayCast | Telefon kumandası, klavye, dokunmatik alan, dosya ve ekran paylaşımı |
| Cihaz yönetimi | Uygulama merkezi, süreç kanıtları, son kullanım ve sistem izinleri |
| Galeri ve uyku | Yerel dijital sanat, fotoğraf slaytları, Android ekran koruyucu |
| Sistem ve bakım | Kurulum, sağlık merkezi, bileşenler, yedekleme, güncelleme ve yardım |

## 2. Güvenli indirme ve ilk kurulum

1. [GitHub Releases](https://github.com/yataypak/HayalOS-Launcher/releases) sayfasından yayımlanmış imzalı APK'yı seçin. Cihaz ABI'sini biliyorsanız uygun mimariyi, bilmiyorsanız yayımlanmış Universal paketi seçin.
2. Sürüm notlarını ve varsa APK SHA-256 değerini kontrol edin. Sadece güvendiğiniz resmi depo bağlantılarıyla ilerleyin. Actions test paketleri günlük kullanım sürümü değildir.
3. İndirilen APK'yı Android paket yükleyicisi ile açın. Gerekirse yalnızca dosyayı açtığınız uygulamaya geçici yükleme izni verin. Kurulum sonrası bu izni kapatabilirsiniz.
4. Önceki HayalOS kurulumu farklı imzalıysa Android yerinde güncellemeye izin vermeyebilir. Kişisel yedeğinizi almadan kaldırma yapmayın.
5. HayalOS'u başlatın. İlk kurulumda adımlar, izinler ve bileşen durumları ayrı gösterilir. Zorunlu olmayan izinleri atlayabilirsiniz. İnternet isteyen modüller bağlantı olmadan tamamlanmayabilir.
6. Tema ve giriş yöntemi seçin. Bileşen indirimi ile Android'de kurulmuş olma aynı şey değildir; kurulum ekranı gerçek durumunu gösterir.
7. Varsayılan ana ekran seçeneği sunuluyorsa Android'in kendi HOME seçimini onaylayın. Android TV / Fire TV üretici kısıtlaması nedeniyle bu seçenek yoksa normal uygulama olarak açılabilir.

Kurulum daha sonra **Ayarlar → Sistem → İlk kurulum sihirbazı** üzerinden yeniden açılır.

## 3. Kumanda ve gezinme

- **Yukarı/aşağı, sol/sağ:** Odaklı kartlar ve menüler arasında gezinir.
- **OK / Enter:** Seçilen öğeyi açar. Metin alanında OK düzenlemeyi başlatır.
- **Geri:** Önce açık pencereyi veya aramayı kapatır, ardından önceki sayfaya döner.
- **HOME:** Ana ekranı açar; sistem HOME davranışı cihaz ayarına bağlıdır.
- **Menü:** Launcher içinde uygulamalar; çift basma tercihinde son/açık uygulamalar. HayPlayer açıkken Player menüsü ve tanımlı tuş davranışları geçerlidir.
- Eşleme, uzun basma, tekrar, çift basma, gamepad ve fiziksel klavye ayarlarını **Ayarlar → Kumanda** bölümünden düzenleyebilirsiniz.
- Android'in diğer uygulamalarında telefonla metin/tap veya sistem pencereleri için farklı izinler gerekebilir. Bunları yalnız kullanacağınız özellik için verin.

## 4. Ana ekran, temalar ve kişiselleştirme

**Ayarlar → Görünüm → Kişiselleştirme merkezi → Temalar**.

| Tema | Karakter |
| --- | --- |
| HayalOS | Mat lacivert ana görünüm |
| Doğa | Orman ve toprak |
| İslami | Zümrüt ve altın |
| Uzay | Yörünge ve gece mavisi |
| Aurora Glass | Mor ve turkuaz |
| Obsidian Cinema | Sinematik siyah ve amber |
| Solar Luxe | Aydınlık mavi ve mercan |
| Nova Command | Sol gezinme, merkez medya, sağ uygulama dock'u |
| Mosaic Pro | Modüler bento kartları, alt uygulama görünümü |
| Ivory Lounge | Fildişi ve bordo, içerik ve vitrin düzeni |
| Hayal Aurora TV | Gece mavisi ve turkuaz, sinematik vitrin + poster şeridi, izlemeye devam |
| Hayal Gold Vista | Siyah ve altın, dağ manzarası ve yatay medya/uygulama rafları |
| Aurora Experience | Kuzey ışıkları, üst durum alanı, ikonlu modül dock’u ve raflar |
| Signature Studio | Şampanya altını, sol menü, sinematik sahne ve alt uygulama dock’u |

On referans odaklı temada özgün ana ekran düzenleri ve tema uyumlu HayPlayer, HayBook ve HayCast yüzeyleri vardır. Hayal Aurora TV ile üst, Hayal Gold Vista ile sağ mini radyo görünümü önerilir; önceki kişisel radyo konum tercihi korunur. Dar ekran ve düşük donanım durumunda uyumlu düzen tercih edilir. Önceki kaldırılmış tema seçimi ana temaya taşınır; kişisel kaynaklar silinmez.

- **Ana ekran:** Rafları ve kartları ihtiyacınıza göre düzenleyin. Kullanılabilir kategori ve içerikler kaynaklara bağlıdır.
- **Üst menü ve ikonlar / Raflar ve kartlar / Dock:** Görünüm, ölçü, simgeler, çerçeve, animasyon ve ilgili seçenekleri bölümüne göre değiştirin.
- **Uzun basma:** Birçok buton, ikon, raf veya kart kendi görünüm düzenleyicisini açar. Kumandada erişilemeyen bölümler Ayarlar Merkezi'nden düzenlenebilir.
- **Kişiselleştirme merkezi:** Tema galerisi, Widget ve yerleşim, Simgeler, Duvar kâğıdı ve Galeri ve uyku.
- **Widget'ler:** Saat, hava, namaz, Kur'an, medya ve desteklenen yerel kartlar. Haber/spor/döviz için kaldırılmış kartlar aranmaz.
- **Akıllı sahneler:** Görünen hazır profiller hızlı tercih değişikliği yapar. Şahsi tercihlerinizi değiştirmeden önce mevcut düzeni not edebilirsiniz.

Ayar ekranında arama, kategoriler, favoriler ve desteklenen geri alma işlevleri bulunur. Sıfırlama işlemlerinde onay metnini okuyun.

## 5. Uygulamalar, son kullanım ve açık süreçler

**Uygulamalar** ekranından kurulu uygulamaları arayın, kategorileri ve favorileri kullanın. Uygulama menüsünde uzun basma ile uygun uygulama özelliklerine ulaşın. Uygulama görünümünü gizlemek uygulamanın Android'de kaldırıldığı anlamına gelmez.

**Açık pencereler ve uygulamalar** ekranı ayrı bilgi türlerini gösterir:

- Gerçek süreç kanıtı alınan uygulamalar.
- Bildirim/medya oturumu kanıtı bulunan uygulamalar.
- Son kullanım geçmişi, durdurulmuş veya durumu belirsiz uygulamalar.
- Android'in kendi uygulama değiştiricisi (destek ve izin varsa).

Android 8+ normal uygulamalara tüm süreç/pencere ayrıntılarını vermez. Son kullanım, o anda çalışan süreç demek değildir. Kullanım erişimi geçmişe yardımcı olur; sistemin kendisi de süreç görünürlüğünü sınırlayabilir.

Ana kullanıcı, uygun bir uygulamanın Android uygulama bilgisi ekranını açabilir ve sistemin **Zorla durdur** onayını kendisi verebilir. Kullanıcı açıkça yetkilendirdiği Shizuku köprüsü hazırsa uygun süreçler için doğrulamalı tekli/toplu kapatma seçenekleri sunulabilir. Korumalı sistem uygulamaları, aktif launcher ve diğer korunan paketler dışarıda tutulur. Kaydedilmemiş veriler kapanınca kaybolabilir. Çocuk ve misafir profilleri yönetim ve kişisel geçmiş erişimini sınırlar.

## 6. HayPlayer · Kendi kaynaklarınız

**Ana ekran → HayPlayer**. TV, film, dizi ve radyo kategorileri, seçenekler, favoriler ve kaynaklar Player üzerinden yönetilir.

**Player Ayarları → Görünüm:** Klasik, Cinema Glass, Canlı Merkez, Atlas, Prism, Signature ve İçeriğe Özel. Yeni İçeriğe Özel düzeninde canlı TV EPG ve kanal listesi, film içerik ve sarma, dizi gerçek sezon/bölüm öğelerini gösterir. Verisi bulunmayan bilgiler uydurulmaz. [Ayrıntılı yerleşim rehberi](HAYPLAYER_ADAPTIVE_LAYOUTS.md).

**HayRadio Mini:** Desteklenen radyo çalarken Player mini ekran seçeneğiyle veya çıkışla ana ekrana taşı. Üst/alt/sol/sağ konumu, ses, favori, mikrofon ve uyku ayarları panelden yönetilir. Günlük alarm bildirimle açılır; uygulama dışı gizli yayın yoktur. [Radyo kullanım rehberi](HAYRADIO_MINI.md).

Kaynak Merkezi Kaynaklar, Hazır kaynaklar, Kaynak ekle ve Sağlık sekmelerinde arama ve filtreleme, katalog sayımı, sunucu TCP erişim testi ve son kişisel kaynağı geri alma sunar. TCP erişimi yayın oynatma izni veya çalışır yayın garantisi değildir. Favoriler profil bazlıdır; EPG hatırlatıcıları bildirim iznine bağlıdır.

Kaynak eklerken yalnız erişim/yayın hakkınız bulunan kaynakları kullanın. Kaynak merkezinde desteklenen URL, dosya, M3U/M3U8, Xtream ve yapılandırma seçeneklerini seçin. XMLTV/EPG kaynağı sağlandıysa program akışı kanal kimliğine göre eşleştirilir. Kaynağın kendi kullanıcı adı/parolası gerekiyorsa yalnız ilgili güvenli alana girin; paylaşım ve hata raporuna eklemeyin.

### Kaynak ekleme
1. Player → Kaynaklar → kaynak ekle.
2. İlgili kaynak türünü seçin.
3. URL veya dosyayı seçin. Xtream için yetkili sunucu bilgilerini girin. XMLTV varsa rehber adresini ekleyin.
4. Kaynağın yüklenip kategorilerin geldiğini kontrol edin. Kaynak geçersizse bağlantı, biçim, erişim izni ve hizmet durumunu kontrol edin.
5. İstediğiniz kanalı veya içeriği açın. Favori, filtre ve arama ile kütüphaneyi düzenleyin.

### Oynatma
- Kontroller gizliyken canlı TV yön tuşları kanal/sarma davranışını, kontroller açıkken odak geçişini kullanır.
- OK kontrolleri; Menü araçları; Geri açık paneli kapatır.
- Kalite, ses dili, altyazı, hız, ekran biçimi, favori, EPG, kayıt ve desteklenen cihazlarda PIP seçenekleri kaynağa/cihaza bağlıdır.
- İçerik kartı bilgi penceresi gerçek oynatma kaynağını ve varsa izlemeye devam durumunu gösterir. Salt metadata veya yetkisiz fragman için oynatma garanti edilmez.
- Fragman bir harici sağlayıcı tarafından gömülü oynatmaya kapatılmış olabilir. Bu durum HayalOS tarafından aşılmaz.

### Kayıt ve program akışı
Uygun, kayıt izni bulunan yayında Player kayıt merkezini açın. Anlık veya desteklenen zaman/EPG planını seçin. Hedef olarak uygulama depolaması veya Android belge seçicinin sunduğu izinli hedefleri kullanın. Cihaz uykuya geçtiğinde, ağ veya yayın kesildiğinde kayıt başarısı değişebilir. Tamamlanan kayıtların gerçek durumunu kayıt merkezinden kontrol edin. DRM ve lisans kısıtlamaları geçerlidir.

## 7. HayBook · Kitap, okuma ve çalışma

**HayBook** → ilgili kategori veya kişisel kitaplık. Android dosya seçiciden e-kitap/PDF seçin; erişim hakkınız olan dosyalara izin verin. Okuma konumu, favoriler, kitap detayları ve desteklenen yer işareti/not seçeneklerini kullanın.

Sesli okuma cihazın Türkçe ses motoruna; PDF, OCR, çeviri ve ses tanıma ise kurulu uygun bileşenlere ve kaynağa bağlıdır. **Ayarlar → Modüller** üzerinden bileşen durumunu doğrulayın. Sınav ve çalışma ekranları mevcut veri ve kaynakların kapsamına bağlıdır. Resim/video desteklenmiyorsa soru içeriği açıkça metin veya mevcut biçimde gösterilir.

## 8. HayCast · Telefonu TV'ye bağlama

1. TV'de HayCast bağlantı merkezini açın. Yerel ağ veya HTTPS internet rölesi durumunu kontrol edin.
2. Telefonunuzla TV'deki QR kodunu okutun. Telefon ve TV'nin aynı güvenilir yerel ağda bulunması yerel bağlantıyı kolaylaştırır. Yerel HTTP genel ağlarda şifreli değildir; güvenilir özel ağ veya HTTPS rölesi kullanın.
3. TV'deki eşleştirme isteğini ve gereken izinleri ayrı ayrı onaylayın.
4. Kumanda, Player, ekran paylaşımı, uygulama listesi, içerik ve medya aktarımı izinlerini sadece ihtiyaç duyduğunuz cihazlara verin.
5. PWA'ya kurulum desteği olan tarayıcıda ana ekrana ekleme seçeneğini kullanın; desteklenmiyorsa tarayıcıdan çalıştırın.
6. TV çevrimdışıysa izin kaydının bulunması canlı bağlantı olduğu anlamına gelmez. Yeniden bağlanmayı bekleyin veya yeniden eşleştirin. Oturum kapatma ve yetki kaldırma farklı işlemlerdir.

PWA görünümünde TV temasını otomatik izleyebilir veya bağımsız kumanda stili kullanabilirsiniz. QR kodu ve oturum anahtarlarını üçüncü kişilere göndermeyin.

### Telefon kumandası
Yön, OK, Geri, HOME, ses, kanal ve medya tuşlarını kullanın. Klavye/dokunmatik alan düğmesi giriş bölümünü açar veya kapatır. Uygulama kısayollarını TV'de gerçekten kurulu, izinli uygulamalara bağlayın. Çocuk profili engelleri telefondan aşılamaz. Gamepad işlevleri cihaz ve tarayıcıya bağlıdır; her Android uygulamasına sistem çapında analog giriş garanti edilmez.

### TV'den telefona ve telefondan TV'ye dosya
- Telefonda dosya aktarım alanını açın, dosya veya bağlantı seçin.
- TV'den paylaşırken HayCast dosya paylaşımı alanından yetkili hedef telefonu ve Android dosya seçiciden dosyayı seçin.
- Film, ses, resim, belge, APK ve bağlantı gibi izinli içerikleri aktarın. Dosya başına sınır 512 MB; depolama, ağ ve tarayıcı desteği ayrıca sınırlayabilir.
- Sadece seçili, yetkili cihazın dosyası görünür. Aktarım ilerlemesini, iptal ve indirme seçeneklerini kullanın.
- Büyük dosyada tarayıcı kendi indirme yöneticisini kullanabilir. İndirmenin bitmesini cihazda doğrulayın.
- APK paylaşımı APK'nın otomatik kurulması demek değildir. TV Android yükleyicisi ve kullanıcı onayı gerekir; bilinmeyen paketleri açmayın.

### İki yönlü ekran paylaşımı
- TV ekranı → telefon: PWA ekran/yansıtma alanından başlatın; TV'de Android ekran yakalama iznini verin.
- Telefon ekranı → TV: telefon taraftaki ekran paylaşımı özelliği destekliyorsa ekranı seçin, TV'deki isteği onaylayın.
- Kalite, yön ve tam ekran seçenekleri cihaz desteğine göre çalışır. Korumalı uygulamalar siyah görüntü verebilir. iOS ve bazı mobil tarayıcılar web ekran yakalamayı desteklemeyebilir. WebRTC başarısı ağ, izinler ve iki cihazın yeteneklerine bağlıdır.
- İşiniz bitince aktarımı durdurun ve gerekirse TV'den cihaz kapsamını kaldırın. Aktif ekran kaydı/akışı için belirgin durum göstergelerini kullanın.

## 9. Hayal Galeri ve Uyku

**Kişiselleştirme merkezi → Galeri ve uyku** veya **Kontrol Merkezi → Hayal Galeri**. Özgün yerel dijital sanat, renk, çerçeve ve kişisel fotoğraf slaytını seçin. Fotoğraf ekleme Android belge seçicisiyle verdiğiniz erişimle çalışır; dosyalar internete yüklenmez.

- **Galeriyi başlat:** Tam ekran yerel önizleme. Kumanda yön/Geri veya dokunma ile çıkın.
- **Ana ekran arka planı yap:** Desteklenen sanat ve yoğunluğu Launcher arka planına uygular.
- Saat, tarih, slayt süresi, parlaklık, piksel kaydırma ve karartma seçeneklerini ihtiyacınıza göre ayarlayın.
- **Android ekran koruyucu:** Sistem Dream ayarında Hayal Galeri'yi cihazınız destekliyorsa kendiniz seçin.
- Piksel kaydırma/karartma yanma riskini azaltmaya yardımcı olabilir; yanmayı kesin önlemez. Siyah ekran TV'yi fiziksel olarak kapatmaz ve sistem uyku zamanını değiştirmez.

## 10. Ayarlar, izinler ve sistem sağlık merkezi

Ayarlar kategorileri görünüm, ana ekran, üst menü, raflar, widget, uygulama, dock, sahneler, güvenlik, kumanda/medya, HayPlayer, bildirim/izin, güncelleme, yedekleme, sistem, aksesuar ve HayCast içerir. Menü isimleri ekran genişliğine göre farklı konumda olabilir.

**Sistem → Sistem sağlık merkezi / Performance Lab** cihaz bağlantısı, kayıtlı yetkili cihazlar, medya ve ekran izinleri, sistem köprüsü ve APK yükleme erişimi, bellek, açılış ve performans ölçümlerini gösterir. Bağlantı hazır, izin gerekli ve gerçek aktif aktarım durumları farklıdır.

**İzin ve erişim merkezi** her Android izninin ne için kullanıldığını açıklar. Android'in kendi izin ekranında karar verin. Erişilebilirlik, kullanım geçmişi, ekran yakalama, bildirim erişimi, bilinmeyen APK yükleme, kesin alarm ve pil ayarları yalnız ihtiyaç için açılmalıdır. İzinleri daha sonra Android ayarından kaldırabilirsiniz. Root/Shizuku gerekli olmayan özellikler için yetki vermeniz gerekmez.

## 11. Bildirim, namaz ve hava

Saat ve tarih, hava durumu ve namaz vakti widget'leri desteklenir. Şehir, bildirim ve ilgili zamanlama ayarlarını ayrı düzenleyin. Android kesin alarm ve pil tasarrufu kısıtları zamanında bildirimi etkileyebilir. Konum izni yoksa desteklenen manuel şehir seçimini kullanın.

## 12. Yedekleme, bileşenler ve güncelleme

- **Yedekleme:** JSON tercihleri ve seçilen alanları izinli konuma dışa aktarabilirsiniz. Parolalı yedek veya Drive bağlantısı için gerçek belge sağlayıcısı/OAuth yapılandırması gerekir. Yedekler tüm üçüncü taraf uygulama dosyalarını içermez. Geri yüklemeden önce kapsamı okuyun.
- **Modüller:** Kullanılan ses tanıma, PDF, çeviri, OCR bileşenlerinin mevcut durumunu kontrol edin. Uyumsuz paket veya imza için Android kurulumunu zorlamayın.
- **Güncelleme Merkezi:** Yeni sürümü kontrol edin. Mevcut ve yayımlanmış sürüm bilgisi ayrı gösterilir. İndirme bütünlük ve imza doğrulaması sonrasında Android paket yükleyicisine gider; kullanıcı onayı gerekebilir. Bu işlem Play Store arka plan güncellemesi değildir.
- İndirme yavaşsa bağlantıyı ve boş depolamayı kontrol edin. İndirmeyi iptal edebilirsiniz. İmza uyumsuzluğunda veri kaybına neden olacak kaldırma işlemini nelerin korunacağını bilmeden yapmayın.
- Kullanılabilir sürümler ve değişiklik notları [GitHub Releases](https://github.com/yataypak/HayalOS-Launcher/releases) sayfasındadır.

## 13. Sorun giderme ve destek

| Belirti | Kontrol edilecekler |
| --- | --- |
| TV'de HayalOS açılmıyor | Android HOME seçimi, uygulama sürümü ve üretici kısıtlaması; normal uygulama olarak başlatmayı deneyin |
| Eşleştirme başarısız | QR süresi, ağ, TV'de onay, röle durumu |
| Kumanda bazı uygulamalarda çalışmıyor | Kumanda kapsamı, erişilebilirlik/sistem köprüsü ve hedef uygulama üretici sınırı |
| Ekran paylaşımı siyah | Korumalı içerik, ekran onayı veya tarayıcı desteği; DRM engelini aşmaya çalışmayın |
| Dosya aktarımı durdu | Kapsam, hedef telefon, dosya boyutu, depolama, ağ ve aktarım durumu |
| IPTV kaynağı boş/hatalı | Yetkili kaynak URL'si, doğru tür, ağ, kullanıcı oturumu ve yayın hizmeti |
| Ses/altyazı/kalite seçeneği yok | Kaynağın gerçekten sunduğu izler ve cihazın codec desteği |
| Uygulama kapatılamıyor | Ana kullanıcı, korunmuş paket ve Android/Shizuku yetki durumu; manuel uygulama bilgisi |
| Kitap okunmuyor | Dosya biçimi, belge okuma izni, uygun motor veya bileşen |
| APK indiriliyor ama kurulmuyor | Mimari, Android sürümü, imza, depolama ve yükleme izni |
| Çökme veya ANR | Uygulamayı tekrar başlatın, güvenli mod uyarısını okuyun, güncelleme ve tanılama merkezinden gerçek raporu kontrol edin |

**Hata bildirirken:** cihaz modeli, Android sürümü, gerçek uygulama sürümü, adımlar, beklenen ve gerçekleşen davranışı yazın. Ekran görüntüsü paylaşmadan önce kişisel bilgileri, QR, parola, token, IPTV adreslerini ve diğer kimlik bilgilerini kapatın.

**Çökme ve tanılama:** Ayarlar → Sistem'deki rapor alanı önce yerel kayıtları gösterir. Rapor ancak kullanıcı paylaşmayı seçtiğinde Android paylaşım ekranına gönderilir. Paylaşmadan önce içeriğini inceleyin. Güvenli başlangıç modu kişisel kaynakları silmeden ağır görünüm seçeneklerini geçici devre dışı bırakabilir.

## 14. İletişim, lisans ve yasal kullanım

- Resmî proje: [HayalOS Launcher GitHub](https://github.com/yataypak/HayalOS-Launcher)
- İndirme: [Releases](https://github.com/yataypak/HayalOS-Launcher/releases)
- Destek, özellik isteği ve hata bildirimi: [Issues](https://github.com/yataypak/HayalOS-Launcher/issues)
- İletişim: [info@hayalos.tech](mailto:info@hayalos.tech), [hayalos.tech](https://hayalos.tech)
- Kaynak kod lisansı: [LICENSE](../LICENSE)

HayalOS medya oynatıcı/başlatıcı sağlayan yazılımdır; abonelik veya yayın hakkı satmaz. Kendi yetkili içeriklerinizi ekleyin ve ilgili haklara, hizmet koşullarına ve yerel hukuka uyun. Belirli bir üçüncü taraf uygulamasının, yayının, tarayıcının ya da fiziksel cihazın tüm özellikleri desteklemesi garanti edilmez.

## 15. Ekran görüntülerinin doğruluğu

[GitHub tanıtım galerisi](../README.md#gerçek-ekran-görüntüleri) imzalı APK'nın SHA-256 değeri ve kaynak commit ile ilişkilendirilmiş gerçek TV/telefon emülatör çekimlerini ve aynı APK'daki PWA Chromium görüntülerini içerir. Uygulama içindeki Hakkımızda ve Kullanım Kılavuzu ekranlarında galeri, en son doğrulanan görüntülerle güncellenir. Çekim tamamlanmadan yeni tasarımı gerçek cihaz görüntüsü diye sunmayız.
