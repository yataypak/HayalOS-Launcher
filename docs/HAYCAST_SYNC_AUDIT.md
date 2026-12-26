# HayCast / PWA / HayPlayer / Launcher senkronizasyon denetimi

İnceleme tabanı: 6d727f367977fcd83fae9bd98a40372897c2c343 (PR #30). PWA kaynak sürümü v75. Canlı yayın veya fiziksel cihaz doğrulaması sayılmaz.

| Bulgu | Düzeltme |
|---|---|
| Röle geçerli telefon oturumunu TV çevrimdışıyken bağlantı olarak gösteriyordu. | Oturum onayı ayrı, WebSocket TV varlığı ayrı; bağlantı kaybında PWA kontrol ve canlı akışı kapatır, oturumu unutmaz. |
| Tema sadece eşleştirme QR koduyla aktarılıyordu. | TV'nin geçerli tema kimliği durum API'sinde; 12 tema mevcut 9 kumanda stiline eşlenir. Otomatik izleme kapatılabilir. |
| Yerel TV durumunda telefonun tarayıcı adı cihaz adı olarak görülüyordu. | TV model adı veya bağlantı adresi gösterilir. |
| Player durumu dört ayrı değişkenden okunuyor, QR yeniden oluşturulduğunda siliniyordu. | Tek atomik durum nesnesi, oynatıcı yaşam döngüsüyle güncellenir; ses, sessiz ve kilit bilgileri eklenir. |
| PWA ses tuşları HayPlayer açıkken sistem sesine gidiyordu. | Player açıkken aynı Player ses kontrolüne, diğer sayfalarda sistem sesine yönelir. |
| Sadece kumanda yetkisi olan cihazlar canlı tema/sayfa durumunu alamıyordu. | Röle ve TV'de remote/player kapsamı; medya başlığı ve ses bilgileri sadece player kapsamında. |
| Uygulama açma komutu çocuk profili denetimini atlayabiliyordu. | HTTP liste ve açma denetimi ve Launcher çalıştırma anı kontrolü. |
| Kapalı Player/Book modüllerine bazı komutlar kabul ediliyordu. | Açık modül kontrolü, içerik kuyruğunda abone kontrolü; UI ilgili düğmeleri gizler. |
| Aynı komut gönderim aralığı Launcher tekrar bastırma penceresinden kısaydı. | PWA aralığı 90 ms; işlem kabul metni gerçek oynatma garantisi vermez. |
| Röle cihaz yenilemesi mevcut cihazın kapsamını güncellemiyordu. | Başarılı röle listesinden mevcut kapsam uzlaştırılır ve ekran izni kaldırılırsa canlı akış kapatılır. |

## Kontrol kapsamı
- Android ve üç PWA dağıtımı kaynak tutarlılığı, komut ve izin kapsamı.
- Node röle, oturum, SW cache ve DOM yerleşim testleri.
- Yeni 7 sözleşme testi; ilk 5 ve ek 2 önce başarısız, düzeltmeden sonra başarılı.
- Chromium testi mevcut oturumda tema ve bağlantı değişimini ayrıca sınar. Yerel tarayıcı/Android SDK bulunamazsa CI sonucu gerekli.

## Fiziksel doğrulama
Aynı Wi-Fi ve farklı ağ, Mi Box/Stick/Fire TV, Android/iOS PWA, WebRTC izinleri ve yeniden bağlanma, D-pad/klavye/touchpad/gamepad, EPG, kayıt/PIP, güvenli içerik onayı ve eşzamanlı iki telefon. Worker v75 dağıtımı ve APK güncellemesi yapılmadan canlı sistemin bu düzeltmeleri kullandığı söylenemez. Android'in erişilebilirlik ve yayın/codec izinleri cihaz modeline göre değişir.
