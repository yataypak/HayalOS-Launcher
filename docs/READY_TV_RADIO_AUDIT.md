# Hazır TV ve radyo — yayıncı ve kalite denetimi

## Durum (23 Aralık 2026)

`app/src/main/assets/turkiye.json` içinde 144 TV ve 690 radyo kaydı mevcut. Kaynaklar IPTV Nexus, IPTV-ORG ve Radio Browser topluluk dizinleridir. Bu sayı çalışır/yetkili yayın sayısı değildir. Liste açık erişilebilirlikten hareketle oluşturulmuştur; hak sahiplerinin izni tek tek belgelenmemiştir. Yeni lisanslı yayın eklenmiş sayılmaz.

## Araştırma

| Kaynak | Bulgular | HayalOS kararı |
|---|---|---|
| [tabii / Play Store](https://play.google.com/store/apps/details?id=com.trt.tabii.android) | TRT canlı kanalları ve lisanslı içerikler, kendi hizmeti | Özel API veya erişim anahtarı kopyalanmaz. Yayıncı entegrasyon izni gerekir. |
| [TRT Dinle](https://sso.trt.com.tr/trt-dinle-uygulamasi) | TRT'nin 13 radyo istasyonu | Resmi hizmet; üçüncü taraf entegrasyon koşulları doğrulanmalı. |
| [TRT kullanım koşulları](https://www.trt.net.tr/kurumsal/kullanim-kosullari) | Site içeriğinin başka mecralarda kullanılmasına ilişkin sınırlamalar | Yazılı izin olmadan TRT kanallarına lisanslı etiketi verilmez. |
| [TRT radyo kullanım şartları](https://radyo.trt.net.tr/bilgi/kullanim-sartlari) | Hizmete özel kurallar | Radyo dinleme ile yeniden iletim hakları ayrılır. |
| [RadiiGo / Play Store](https://play.google.com/store/apps/details?id=com.md.radiigo) | Çok sayıda ulusal ve yerel istasyon listelediğini bildirir | Kullanım deneyimi karşılaştırması; lisans sözleşmelerinin varlığı varsayılmaz. |
| [Media3 uyarlanabilir seçim](https://developer.android.com/reference/androidx/media3/exoplayer/trackselection/AdaptiveTrackSelection) | Bant genişliği ve tampon durumuna göre kalite seçimi | Kaynağın gerçek parça bilgisi ve cihaz desteği esas alınır. |
| [6112 sayılı Kanun](https://cdn.tbmm.gov.tr/KKBSPublicFile/D23/Y4/T1/KanunMetni/5340f517-f32c-4424-a932-d92637ac22f5.html) | Yayın hizmeti/yeniden iletim düzenlemesi | Türkiye'deki uygulama modeline uygun hak ve yetkilendirme değerlendirmesi gerekir. |

## Yayıncı izin kayıtları (aday, henüz onaylanmadı)

Her aday için ayrı olarak: yayıncı adı, resmi sayfa, izin verilen entegrasyon yöntemi, yazılı lisans/izin kaynağı ve tarihi, bölge, logo/EPG hakları, varsa bitiş tarihi, gerçek cihaz testi ve geri çekme durumu.

- TV: TRT 1, TRT Haber, TRT Spor, TRT Çocuk, TRT Belgesel, ATV, Kanal D, Show TV, Star TV, NOW, TV8, Kanal 7, NTV, CNN Türk, yerel ve tematik kanallar.
- Radyo: TRT Radyo 1/3/FM, Kral FM, Kral Pop, Power FM, Power Türk, Süper FM, Metro FM, Slow Türk, Radyo D ve yerel radyolar.

Bunların hiçbirinin HayalOS'a özel yazılı entegrasyon izni bu kayıtta doğrulanmadı. Üçüncü taraf logosu veya EPG verisi ayrıca incelenir. Telif bildirimi izin yerine geçmez.

## Teknik değişiklik ve doğrulama

- Hazır kaynak okuması ve yenileme birleştirmesinde geçersiz, yinelenen, kimlik bilgili, bazı yerel host ve geçici oturum parametreli bağlantılar filtrelenir. Bu filtre tek başına DNS/redirect güvenliği ya da yayın izni garantisi değildir.
- Son yedi gün içinde gerçekten oynatılan ve katalogda hâlâ bulunan akışa öncelik verilir; URL yerine SHA-256 özeti yerelde saklanır.
- Kaynak dizininin çözünürlük iddiası gerçek oynatma ölçümü olarak kullanılmaz. Oynatıcıda gerçek video boyutu, bitrate, FPS ve ilk ölçülen ilerleme süresi izlenebilir.
- Mevcut topluluk kataloğu, kullanıcı kaynakları ve otomatik/manuel kalite seçenekleri korunur. Üçüncü taraf kaynakların yayıncı izinleri henüz doğrulanmadığından yeni izinli yayıncı entegrasyonu yapılmış sayılmaz.
- Sonraki aşama: yayıncı onaylı ayrı hazır katalog, sürümlü imza/geri çekme, gerçek ağ ve cihaz sağlığı testleri; ilk kare/ses başlangıcı ve kanal geçiş p50/p95, yeniden tamponlama ve bitrate raporları. Hiçbir DRM, coğrafi kısıt ya da ücretli erişim atlatılmaz.

İş takibi: https://github.com/yataypak/HayalOS-Launcher/issues/9

## Ek önbellek ve oynatma düzeltmeleri

- Kullanıcı onayı bulunan hazır dizinler ana sayfanın mevcut 12 saatlik yenileme akışına bağlanır. Ağ hatasında yedi güne kadar son keşif önbelleği korunur; bu süre yayın izni veya yayın sağlığı garantisi değildir.
- Ses odağı verilmediyse medya başlatılmaz. Radyo için eski film devam konumu uygulanmaz. Yeniden tamponlama sırasında ilk oynatma ilerlemesi örneği sıfırlanır.

## Makine tarafından okunabilir izin kaydı ve CI denetimi

`docs/ready_broadcast_rights.json` başlangıçta boş tutulur; gerçek yazılı izin belgesi olmadan onay kaydı oluşturulmaz. Her izin, yayın kimliği ve tam akış adresinin SHA-256 özetiyle eşleştirilir. Alanlar: channel_id, stream_sha256, status, publisher, scopes, territories, evidence_url, reviewed_on, expires_on. Gömülü oynatma için embedded_playback kapsamı ve TR bölgesi gerekir. Logo, EPG, kayıt gibi haklar ayrıca incelenir. Geri çekilmiş, süresi dolmuş veya kapsam dışı kayıt onaylı sayılmaz.

PR doğrulamasında `scripts/audit_ready_catalog.py` bağlantı biçimini ve belge durumunu ayrı ayrı raporlar. Raporda akış adresleri/oturum verisi yer almaz, ağ isteği yapılmaz. Bu adım mevcut topluluk kataloğunu otomatik olarak lisanslı yapmaz ve gerçek cihaz oynatma testinin yerine geçmez. TRT kullanım koşulları: https://www.trt.net.tr/kurumsal/kullanim-kosullari ; Radio Browser alan tanımları: https://docs.radio-browser.info/ ; Media3 oynatma analitiği: https://developer.android.com/media/media3/exoplayer/analytics .
