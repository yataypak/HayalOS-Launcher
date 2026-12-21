# HayalOS — Android Güvenlik ve Google Play Protect Denetim Raporu

**Paket adı:** `com.hayalos.launcher` (debug: `com.hayalos.launcher.debug`)  
**Sürüm:** `4.4.0` (`minSdk = 26`, `targetSdk = 34`, `compileSdk = 36`)  
**Durum:** Manifest temizliği ve gizlilik sertleştirmesi uygulandı. **Gerçek cihazda Play Protect kurulum testi yapılmadan engelin kalktığı iddia edilmez.**

---

## 1. Kaldırılan Kullanılmayan İzinler

Kaynak kodu taraması (`app/src/`, `updater/src/`, `scripts/`) sonucunda hiçbir yerde kullanılmadığı doğrulanan şu üç izin `app/src/main/AndroidManifest.xml` dosyasından kaldırıldı:

| İzin | Neden Kaldırıldı |
|---|---|
| `android.permission.KILL_BACKGROUND_PROCESSES` | `killBackgroundProcesses` çağrısı kod tabanında bulunmuyor. |
| `android.permission.CHANGE_NETWORK_STATE` | Ağ yapılandırması değiştirme çağrısı kod tabanında bulunmuyor. |
| `android.permission.FOREGROUND_SERVICE_CONNECTED_DEVICE` | Hiçbir servis `connectedDevice` foregroundServiceType beyan etmiyor. |

---

## 2. Hassas ve Korunan İzin Denetimi

| İzin / Yetki | Kaynak Modül / Kullanım | Zorunlu mu? | Google Güvenlik Uyumluluğu ve Gizlilik Notu |
|---|---|---|---|
| `BIND_ACCESSIBILITY_SERVICE` (`HayalRemoteAccessibilityService`) | HayCast uzaktan kumanda, metin girişi, kullanıcı isteğiyle sistem Ayarları üzerinden durdurma ve son kullanılanlar | Hayır (isteğe bağlı) | Parola ve hassas `InputType` alanları gizlenir; ekran görüntüsü parola alanında engellenir. `event.source` düğümleri `finally` bloğunda geri verilir. **Not:** Google Play Creator Program ve genel Play Store erişilebilirlik politikaları bu izni sıkı denetler; harici dağıtım (sideload) APK'larda Play Protect uyarısını tetikleyen başlıca faktördür. |
| `BIND_ACCESSIBILITY_SERVICE` (`FireTvHomeRedirectService`) | Yalnızca Amazon Fire TV cihazlarında Amazon Home pencere açılışında HayalOS'u öne getirir | Hayır (isteğe bağlı) | `android:canRetrieveWindowContent="false"`; pencere içeriği okumaz. |
| `BIND_NOTIFICATION_LISTENER_SERVICE` (`HayalNotificationListener`) | Bildirim merkezi ve Şu An Ne Çalıyor (`MediaSession`) | Hayır (isteğe bağlı) | Bildirimler yalnızca cihaz içinde işlenir; kullanıcı onayı olmadan dışarı aktarılmaz. Play Protect / Play Creator Program tarafından hassas erişim olarak sınıflandırılır. |
| `WRITE_SECURE_SETTINGS` | `Advanced.kt` içinde yalnızca `canManageAdb` / `setAdbEnabled` (ADB'nin kullanıcı tarafından açıkça verildiği durumlarda) | Hayır (sistem/ADB) | Normal uygulama izni değildir; UI üzerinden talep edilemez. Yalnızca kullanıcının açık ADB komutuyla verilir. |
| `PACKAGE_USAGE_STATS` | Son kullanılan uygulamalar sırası | Hayır (isteğe bağlı) | Özel AppOps iznidir; reddedildiğinde uygulama çökmeden ilgili sıralama devre dışı kalır. |
| `REQUEST_INSTALL_PACKAGES` | `:app` ve `:updater` modülleri — imzalı HayalOS güncellemeleri ve isteğe bağlı bileşen APK kurulumları | Hayır (isteğe bağlı) | SHA-256 sertifika doğrulaması ve Android `PackageInstaller` kullanıcı onayı zorunludur. Play Protect / Play Creator Program tarafından yüksek riskli sideload izni olarak değerlendirilir. |
| `RECORD_AUDIO` | HayPlayer canlı altyazı, sesli komut ve HayBook sesli özellikler | Hayır (isteğe bağlı) | İzin tek başına kayıt başlatmaz; API 34+ `microphone` FGS türü ile korunur. |
| `SCHEDULE_EXACT_ALARM` | Namaz/ezan vakitleri ve zamanlanmış yayın hatırlatmaları | Hayır (isteğe bağlı) | API 31+ kullanıcı izni ister; kapalıysa esnek zamanlamaya güvenli dönüş yapılır. |

---

## 3. Diğer Manifest ve Birleşmiş Manifest Bulguları

- `android:usesCleartextTraffic="true"`: Yerel ağdaki HayCast HTTP/WS sunucusu ve HTTP IPTV yayınları için gereklidir. Dış sunucu iletişimlerinde HTTPS tercih edilmelidir.
- `READ_MEDIA_AUDIO`, `READ_MEDIA_IMAGES`, `READ_MEDIA_VIDEO`, `READ_MEDIA_VISUAL_USER_SELECTED`: `AccessMedia.kt` ve `SystemAccessHelper.kt` içinde yerel medya erişimi ve kısmi seçim kontrolü için tanımlıdır. Gelecek Play Store sürümünde genel depolama/medya izinleri yerine sıfır izinli Android Photo Picker tercih edilmelidir.
- `android.permission.INTERACT_ACROSS_USERS_FULL` (`ShizukuProvider` üzerinde): Shizuku servis sağlayıcısının (`rikka.shizuku.ShizukuProvider`) kendi çağrı güvenliği kısıtıdır; uygulamanın talep ettiği normal bir izin değildir.
- `moe.shizuku.manager.permission.API_V23`: `dev.rikka.shizuku:api` kütüphanesinden birleşir; Shizuku yalnızca kullanıcı isteğiyle bağlanır.
- `androidx.work.impl.foreground.SystemForegroundService`: Hem `:app` hem `:updater` manifestlerinde `tools:node="merge"` ile `dataSync` tanımlandığı için birleşmiş manifestte `dataSync|dataSync` olarak görünür; işlevsel etkisi yoktur ancak `:app` manifestindeki regresyon testi korunduğu için bırakılmıştır.
- `android:allowBackup="false"` ve `@xml/data_extraction_rules`: Tüm otomatik bulut yedekleri ve cihaz aktarımları kapalıdır.

---

## 4. Google Play Protect İnceleme Özeti (Başvuru Taslağı)

Harici kaynaklardan (GitHub Release APK) yüklenen `com.hayalos.launcher` APK'sının Play Protect tarafından işaretlenmesi aşağıdaki birleşimin doğal sonucudur:
1. Sideload (Play Store dışı) dağıtım + `REQUEST_INSTALL_PACKAGES`
2. İki adet `AccessibilityService` (`BIND_ACCESSIBILITY_SERVICE`)
3. `NotificationListenerService` (`BIND_NOTIFICATION_LISTENER_SERVICE`)
4. `WRITE_SECURE_SETTINGS` ve `PACKAGE_USAGE_STATS`

**Kalıcı Çözüm İçin Önerilen Yol:**
1. Gerçek bir Android/Android TV cihazında imzalı release APK kurularak Play Protect uyarı mesajı (varsa engelleme nedeni kodu) kaydedilmelidir.
2. Google Play Protect itiraz/inceleme formuna (`https://support.google.com/googleplay/android-developer/contact/protectappeals`) uygulama paket adı, SHA-256 sertifika özeti (`89ad589c3971e726de2d11501e6e68655df16c265fdde70c7f9b92d662db8a3f`), resmi GitHub deposu ve her hassas iznin kullanıcı onaylı işlev açıklaması iletilmelidir.
3. Gerekirse Play Store uyumlu ayrı bir sürüm için `BIND_ACCESSIBILITY_SERVICE`, `BIND_NOTIFICATION_LISTENER_SERVICE` ve `REQUEST_INSTALL_PACKAGES` içermeyen bir dağıtım hattı değerlendirilmelidir.
