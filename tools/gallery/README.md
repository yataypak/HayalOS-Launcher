# Ek ekran görüntüsü araçları

`docs/screenshots-update` dalındaki araçlar bağımsız çalışır. İmzalı yayın ve ekran doğrulamasını yapan GitHub iş akışının yerini almaz. Komutları depo kökünde çalıştırın.

- `python3 tools/gallery/capture-haycast-pwa-screenshots.py` Playwright ve Chromium ile yerel örnek TV sunucusunu kullanır. Dört PNG ve bir JSON raporu üretir. Çıktı dizini için `HAYCAST_CAPTURE_DIR` kullanılabilir.
- `HAYALOS_VERSION=4.4.0-ci.152 python3 tools/gallery/capture-comprehensive-screenshots.py --mode tv --out captures/tv-152` yalnızca temiz Android emülatöründe çalıştırılmalıdır. ADB ve Pillow gerekir. Gerçek sürümü ve yeni bir çıktı dizinini seçin. Telefon için `--mode phone` kullanın. Araç uygulamayı yeniden başlatır ve kurulumu ilerletir. Paket imzasını ayrıca doğrulayın. Teste kullanıcı hesabı eklemeyin.
- Eksik ekranları ve sürüm bilgisini `screenshots.json` üzerinden kontrol edin. Android aracı eski etiketler içerebilir. Yayımlamadan önce her görüntünün doğru ekrana ait olduğunu ve kişisel bilgi içermediğini inceleyin.
