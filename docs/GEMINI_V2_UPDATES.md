# Gemini V2 özel depo güncellemeleri

## Cihaz kurulumu

1. İlk APK’yı [V2 sürümlerinden](https://github.com/yataypak/HayalOS-Gemini-V2/releases/tag/latest) depoya erişebilen GitHub hesabıyla indir. Farklı imzalı bir kurulumun üzerine yükleme yapma. Mevcut uygulamayı kaldırmak verileri silebilir.
2. GitHub’da [fine-grained personal access token](https://github.com/settings/personal-access-tokens/new) oluştur. Kaynak sahibi olarak `yataypak`, depo olarak yalnızca `HayalOS-Gemini-V2`, izin olarak **Contents → Read-only** seç. GitHub gerekli Metadata okuma iznini ekler. Kısa bir geçerlilik süresi belirle. Hesabın bu depoyu seçebilmesi gerekir.
3. **Güncelleme Merkezi → Ayarlar → Gemini V2 okuma anahtarını tanımla** bölümünde anahtarı gir. **Kaydet ve kontrol et** ile yayını sorgula. Anahtarı sohbete, hata raporuna, APK’ya veya kaynak koduna ekleme. Okuma izni özel kaynak dosyalarına da erişim sağlar. Yalnızca güvenilen cihazlarda kullan.
4. Otomatik kontrol, açılış kontrolü, bildirim ve Wi-Fi tercihlerini ayarla. Kurulum Android onayı gerektirir. Süresi geçen anahtarı aynı menüden değiştir. Cihaz el değiştirirse anahtarı GitHub’dan iptal et ve cihazdan sil.

Anahtar Android Keystore ile şifrelenir. Kimlik bilgisi yalnızca V2 sürüm ve dosya API’sine gider. Uygulama yönlendirmeleri anahtarsız izler. APK indirme ve dışa aktarma dosyanın boyutunu, SHA-256 değerini, paketini, sürüm kodunu ve kurulu uygulamanın imzasını doğrular.

## Yayın sırası

`main` üzerindeki Android değişiklikleri otomatik yayımlanır. Seçili bir dal için depo sahibi Actions → HayalOS → Run workflow üzerinden `publish` seçeneğiyle yayın isteyebilir. Aynı commit için HayalOS Android Tests başarılı olmalıdır. PR tek başına yayın yapmaz.

- Kalıcı V2 sertifikası SHA-256 `89ad589c3971e726de2d11501e6e68655df16c265fdde70c7f9b92d662db8a3f`. GitHub Secrets içindeki mevcut imzalama değerleri kullanılır.
- `latest` ve `latest-debug` başlıkları sürümü gösterir. APK dosyası numaralı `v4.4.0-ci.N` veya `v4.4.0-debug.N` etiketinden indirilir. Ses bileşeni `hayalos-components-v1` etiketindedir.
- HTTP 401, 403 veya 404 durumunda anahtarın süresini, izinlerini, API kotasını ve ilgili etiketin varlığını kontrol et.
