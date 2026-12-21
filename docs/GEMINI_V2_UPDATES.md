# HayalOS-Launcher güncellemeleri

## Cihaz kurulumu

1. [Resmi imzalı sürümü](https://github.com/yataypak/HayalOS-Launcher/releases/tag/latest) indir. Farklı imzalı kurulumun üzerine yükleme yapma. Uygulamayı kaldırmak yerel verileri silebilir.
2. Resmi depo herkese açıktır; güncelleme, bileşen ve HayBook indirmeleri için GitHub anahtarı zorunlu değildir.
3. API kotası nedeniyle ihtiyaç duyarsan GitHub'dan yalnız bu depoya Contents → Read-only izinli, kısa süreli fine-grained token oluştur. Güncelleme Merkezi → Ayarlar → İsteğe bağlı GitHub okuma anahtarı alanına gir. Anahtarı sohbete, APK'ya, kaynak koda veya loglara yazma. Anahtar Android Keystore ile şifreli saklanır; istediğinde silebilirsin.
4. Kurulum Android onayı gerektirir. APK paketi, sürüm, ABI, boyut, SHA-256 ve kurulu uygulamanın imzası doğrulanır. Kimlik bilgisi yalnız resmi GitHub API isteğine gider, CDN yönlendirmelerine eklenmez.

## Yayın sırası

`main` üzerindeki Android değişiklikleri otomatik yayımlanır. Seçili bir dal için depo sahibi Actions → HayalOS → Run workflow üzerinden `publish` seçeneğiyle yayın isteyebilir. Aynı commit için HayalOS Android Tests başarılı olmalıdır. PR tek başına yayın yapmaz.

- Kalıcı HayalOS sertifikası SHA-256 `89ad589c3971e726de2d11501e6e68655df16c265fdde70c7f9b92d662db8a3f`. GitHub Secrets içindeki mevcut imzalama değerleri kullanılır.
- `latest` ve `latest-debug` başlıkları sürümü gösterir. APK dosyası numaralı `v4.4.0-ci.N` veya `v4.4.0-debug.N` etiketinden indirilir. Ses, çeviri ve OCR bileşenleri `hayalos-components-v1` etiketindedir.
- HTTP 401/403 durumunda varsa anahtarın geçerliliğini, 403/429 için API kotasını, 404 için yayın etiketini kontrol et.

## APK ve isteğe bağlı içerik

- Beş release çıktısı için `./gradlew -PhayalAbiSplits=true assembleRelease` çalıştır. Kalıcı imza yalnızca mevcut mevcut HayalOS anahtarıyla oluşturulur. Son eki olmayan dosya evrenseldir. Diğer dosyalarda `armeabi-v7a`, `arm64-v8a`, `x86` veya `x86_64` son eki vardır. Tek APK kur. Eski sürümden geçişte uygulamayı silme.
- Güncelleyici Android'in bildirdiği işlemci sırasına uyar. Uyumlu sürüm yoksa evrensel dosyayı kullanır. Tüm çeşitler aynı sürüm kodunu ve imzayı taşır. Debug güncellemesi evrenseldir. Sıkıştırılmış yerel kitaplıklar kurulumda açıldığı için indirme boyutu ile cihazdaki alan kullanımı farklıdır.
- HayCast ve WebRTC ana APK'dadır. Kurulum ekranından veya özelliğe ilk girişte ses tanıma, çeviri ve OCR bileşenleri ayrı ayrı kurulabilir. Her biri kalıcı HayalOS imzasını ve Android onayını gerektirir. Çeviri modelleri bileşenin özel alanında saklanır. Önceki sürümde indirilmiş modeller için yeniden indirme gerekebilir. OCR sayfa görüntüsünü ağ üzerinden göndermez.
- HayBook kataloğunda **Tam kitabı indir** seçimiyle yalnızca ilgili kitap alınır. Önceden kurulan kitaplar yerinde kalır. Herkese açık resmi depoda `haybook-editions-v1` altında #25 baskıları bulunur. İlk yayında doğrulanmış #25 APK'sından çıkarılır. Her kitap APK içindeki SHA-256 ile karşılaştırılır. Arşive erişim yoksa mevcut Gutenberg ve Vikikaynak kaynakları kullanılabilir.
