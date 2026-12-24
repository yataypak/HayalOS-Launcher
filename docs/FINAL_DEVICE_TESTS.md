# HayalOS Launcher — Nihai Fiziksel Cihaz ve Harici Erişim Test Planı

> **Son güncelleme:** 24 Aralık 2026  
> **Durum etiketleri:** `VERIFIED` · `CODED` · `FAILED` · `DEVICE_TEST_PENDING` · `EXTERNAL_ACCESS_PENDING`  
> **Not:** Bu belgedeki maddeler kaynak kod ve birim testleriyle doğrulanabilen alanların dışındaki fiziksel donanım, ağ, OAuth, canlı dağıtım ve lisans erişimi gerektiren son doğrulamaları içerir.

## 1. Android TV / TV Box / Gerçek Kumanda Testleri (`DEVICE_TEST_PENDING`)
- **Cihazlar:** Mi Box (Android 9), Mi Stick (düşük RAM), Google TV, Fire TV.
- **Adımlar:**
  1. Kalıcı release imzalı APK ile temiz kurulum ve eski sürüm üzerine yükseltme yap.
  2. Varsayılan ana ekran rolünü seç; `HOME`, `BACK`, `MENU` ve yön tuşlarıyla üst menü, dock, raflar ve Ayarlar Merkezi arasında geçiş yap.
  3. HayPlayer içinde **Klasik**, **Cinema Glass** ve **Canlı Merkez** modlarını değiştirip `760 × 520 dp` eşiğini, kanal geçişini ve **Bilgi paneli konumu** (`Sol / Sağ / Alt`) seçimini doğrula.
  4. Ayarlar Merkezi'nden yapılan `haytv_player` değişikliklerinin aktif oynatıcıda yeniden başlatmadan anında yansıdığını doğrula.
  5. Wi-Fi olmayan yalnızca Ethernet bağlı TV kutusunda uygulamanın kurulabildiğini (`android.hardware.wifi required="false"`) doğrula.
- **Beklenen sonuç:** Odak kaybı, arka planda sızıntılı ses, çökme veya ANR yok; tüm tercihler yeniden açılışta korunur.

## 2. Telefon / Tablet ve Adaptif Ekran Testleri (`DEVICE_TEST_PENDING`)
- **Cihazlar:** Dikey ve yatay telefon, tablet (split-screen ve döndürme dahil).
- **Adımlar:**
  1. Dar ekranda (`< 430.dp`) HayPlayer kontrol satırının taşmadan sarmalandığını kontrol et.
  2. Ayarlar Merkezi, HayBook sınav ekranı ve HayCast QR/eşleştirme ekranlarında döndürme ve arka plana alıp geri gelme sonrası durumun korunduğunu doğrula (sınav soruları/cevapları/işaretleri kaybolmamalı).
  3. Android 8/9 cihazlarda Ayarlar → Sistem kısayolları (**Gizlilik ve izin denetimi**, **Veri kullanımı**) çökmeden fallback ekranlarını açmalı.
- **Beklenen sonuç:** Taşma, kesilen yazı veya API 26–28 `ActivityNotFoundException` yok.

## 3. Fiziksel USB Kayıt ve DVR Dayanıklılık Testleri (`DEVICE_TEST_PENDING`)
- **Adımlar:**
  1. USB depolama takıp planlı/anlık canlı kayıt başlat; kayıt sırasında USB'yi çıkar ve yeniden başlatmayı dene.
  2. Disk alanı doluyken kayıt başlat ve yerel kaydın/hata mesajının doğruluğunu kontrol et.
  3. Drive hedefinde aktarım hatası oluştuğunda yerel kaydın korunduğunu ve kuyruk başarısızsa hata durumunun doğru raporlandığını doğrula.
- **Beklenen sonuç:** Yarım klasör artığı temizlenir, geçerli yerel kayıtlar korunur ve hatalar sessizce başarı diye işaretlenmez.

## 4. HayCast PWA v72 ve İki Cihazlı Ekran Paylaşımı (`DEVICE_TEST_PENDING`)
- **Adımlar:**
  1. TV ve telefonu aynı LAN üzerinde eşleştir; ayrıca HTTPS röle üzerinden ayrı ağda dene.
  2. İki farklı eşleştirilmiş telefondan dosya aktarımı başlat; ikinci telefonun birincinin `id` değeriyle `/transfer/chunk`, `/transfer/complete` veya `/transfer/cancel` çağıramadığını doğrula.
  3. WebRTC canlı ekran paylaşımı, bağlantı kopması, yeniden bağlanma, kalite profili geçişi, touchpad, klavye ve gamepad komutlarını test et.
  4. Eski önbellekli (`v71`) tarayıcıda güncelleme bildirimi ve `v72` geçişini kontrol et.
- **Beklenen sonuç:** Yetkisiz aktarım çağrıları reddedilir, canlı yayın kopma sonrası toparlanır, `v72` önbellek temizlenir.

## 5. Google Drive OAuth ve Gerçek Yedek/Yükleme Testleri (`EXTERNAL_ACCESS_PENDING` / `DEVICE_TEST_PENDING`)
- **Ön koşul:** Google Cloud Console Android OAuth Client ID + SHA-1 (`HAYALOS_GOOGLE_DRIVE_OAUTH_CLIENT_ID`).
- **Adımlar:**
  1. Gerçek hesapla bağlan, yedek oluştur ve geri yükle.
  2. Uzun bir DVR kaydı Drive'a yüklenirken erişim belirteci süresinin dolmasını (`HTTP 401`) simüle et; resumable oturum başlangıcında ve parça yüklemesinde tek seferlik yenileme ile aktarımın tamamlandığını doğrula.
- **Beklenen sonuç:** `401` sonrası gereksiz sıfırlama olmadan yükleme sürer ve MD5/boyut doğrulaması geçer.

## 6. HayBook TTS, Sesli Komutlar ve Çevrimdışı İndirme (`DEVICE_TEST_PENDING`)
- **Adımlar:**
  1. `editions.json` içindeki 62 eserden seçili kitapları uygulama içinden indir, aç, yer imi ve okuma ilerlemesini yeniden açılışta doğrula.
  2. Türkçe TTS seslerini ve `RECORD_AUDIO` iznini gerçek cihazda test et.
  3. Ehliyet deneme sınavında sesli `"Şık A"`, `"Sonraki soru"` ve `"Önceki soru"` komutlarını dene; sınav bitirmeden döndürme yap.
  4. Bozuk PDF/EPUB/CBZ dosyalarını içe aktarmayı dene.
- **Beklenen sonuç:** Sesli komutlar doğru şıkkı seçer ve önceki/sonraki soruya geçer; bozuk dosyalar çökmeden hata mesajı verir.

## 7. İmzalı ARM32/ARM64 Güncelleme, 16 KB Hizalama ve Performans (`DEVICE_TEST_PENDING` / `EXTERNAL_ACCESS_PENDING`)
- **Adımlar:**
  1. Release keystore ile imzalı ARM32 ve ARM64 APK üzerinde mevcut sürümden yerinde güncelleme yap.
  2. İsteğe bağlı `ocrcomponent`, `pdfcomponent`, `speechcomponent`, `translationcomponent` paketlerini kur, kaldır ve ana APK güncellemesi sonrası uyumluluğunu doğrula.
  3. Açılış süresi, boşta/oynatmada RAM, 2+ saat oynatma sonrası ısınma ve ağsız açılış davranışını ölç.
  4. **16 KB hizalama durumu (`VERIFIED` derleme/Lint, cihaz `DEVICE_TEST_PENDING`):** `speechcomponent` içinde `vosk-android:0.3.75`, `jna:5.18.1`, `useLegacyPackaging = false` uygulandı ve çakışan `extractNativeLibs="true"` kaldırıldı; `:speechcomponent:lintDebug` çıktısında `Aligned16KB` uyarısı kalktı ve 64-bit `arm64-v8a`/`x86_64` `.so` kütüphaneleri `0x4000` (16 KB) hizalı üretildi. Fiziksel Android 15+ 16 KB sayfa boyutlu cihazda çalışma zamanı testi beklenmektedir.

## 8. Harici Erişim ve Yayın Öncesi İşler (`EXTERNAL_ACCESS_PENDING`)
- **GitHub / CI:** `.git` geçmişi ve kimlik bilgisi bu ortamda bulunmadığından değişikliklerin dala işlenmesi, PR açılması, `HayalOS #165`/`#164`/`Android Tests #161` sonuçlarının kontrolü ve eski dalların değerlendirilmesi harici ortamda yapılmalıdır.
- **Cloudflare Relay:** v72, 24.12.2026 tarihinde deployment `8b65c0b2-182e-4190-ba50-c0ea78e700e1` ile %100 canlıya alındı. Bağımsız HTTP sağlık ve iki cihaz uçtan uca doğrulaması bekliyor. TURN isteğe bağlıdır ve ayrı sunucu/kimlik bilgisi gerektirir.
- **Yayıncı Yayın Hakları (`docs/ready_broadcast_rights.json`):** 144 TV / 690 radyo kataloğunda **0 belgelenmiş yayın izni** bulunmaktadır; izin belgesi olmayan hiçbir kayıt lisanslı diye işaretlenmemelidir.
- **Gerçek Ekran Görüntüleri:** Güncel TV/telefon ekran görüntüleri (`docs/promotion/` ve kılavuzlar için) kişisel veri ve eşleştirme kodu olmadan fiziksel cihaz veya emülatörden alınmalıdır.
