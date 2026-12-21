# Kalıcı zamanlı kayıt

HayalOSLauncher deposundaki feee7dcf740e800cdd50be8e172d5306f376903b değişikliği, Gemini V2 ana dalındaki mevcut kayıt arayüzü ve yeni imza korunarak aktarılmıştır.

- Saat, EPG veya hızlı plan; kullanıcı kayıt hakkını onaylar.
- WorkManager ile ağ bağlantısı olduğunda uygulama ekranı kapalıyken de zamanlı HLS kaydı planlanabilir. Tek plan, en çok iki saat ve 2 GB; ebeveyn kilitli, oturum gerektiren portal ve desteklenmeyen yayınlar reddedilir.
- Kayıtlarım ekranında plan durumu ve iptal; kayıt sırasında Android bildirimi.
- Android uyku, pil, ağ ve ön plan hizmeti kısıtları nedeniyle kesin başlangıç garantisi yoktur. CI ve fiziksel Android TV/telefon doğrulaması beklenmektedir.
