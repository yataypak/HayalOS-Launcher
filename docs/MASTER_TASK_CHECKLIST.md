# HayalOS Launcher görev kaydı

## 15 ve 26.3.8 · HayFeed kalıcı olarak kapsam dışında

Son kullanıcı kararı, önceki dosyadaki HayFeed geliştirme talimatlarının tamamını iptal eder. Başka ad altında veya opsiyonel bileşen olarak geri eklenmeyecek. Bu karar tasarımlar, ekran görüntüleri ve tanıtım içerikleri için de geçerlidir.

- [x] Okuyucu, kaynak yönetimi, sosyal akış, servis, önbellek, ekran, kısayol ve PWA komutu dağıtım kapsamından çıkarıldı.
- [x] Ana daldaki eski rota adı kaldırıldı. Tanınmayan sayfalarda ortak ana ekran davranışı kullanılıyor.
- [x] Uygulama kaynaklarını, bileşenleri, PWA ve aktarıcı kodunu denetleyen regresyon testi eklendi.
- [ ] İmzalı paket ve eski yedekle fiziksel cihaz kontrolü bekliyor.

Kullanıcı dosyaları veya eski tercihler silinmez. HayBook, HayCast ve HayPlayer ile uygulamaların medya önerilerinde kullanılan ortak veri işleme ve ağ işlevleri korunur.

Kaynak denetimleri için `python3 scripts/check_launcher_regressions.py` ve `python3 scripts/check_haycast_remote.py` çalıştırılır. Diğer işlerin geçmişi [ana takip dosyasında](MASTER_GELISTIRME_TAKIBI.md) tutulur.
