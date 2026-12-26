package com.hayalos.launcher

import java.text.Normalizer
import java.util.Locale

/** Information is shipped offline; service URLs are the official project endpoints only. */
internal object HayalInformationContent {
    const val WEBSITE = "https://hayalos.tech"
    const val EMAIL = "info@hayalos.tech"
    const val REPOSITORY = "https://github.com/yataypak/HayalOS-Launcher"
    const val RELEASES = REPOSITORY + "/releases"
    const val ISSUES = REPOSITORY + "/issues"
    const val NEW_ISSUE = ISSUES + "/new"
    const val PROMOTION = REPOSITORY + "/blob/main/docs/promotion/README_TR.md"
    const val PWA = RELEASES + "/tag/latest-pwa"
    const val GUIDE = REPOSITORY + "/blob/main/docs/HAYALOS-TAM-UYGULAMA-REHBERI.md"

    data class GuideSection(val id: String, val category: String, val title: String, val steps: List<String>)
    val categories = listOf("Tümü", "Başlangıç", "Ana ekran", "Ayarlar", "Kumanda", "HayPlayer", "HayBook", "HayCast", "İzinler", "Güncellemeler", "Sorun giderme")

    val sections = listOf(
        GuideSection("setup", "Başlangıç", "İlk kurulum ve ana ekran", listOf(
            "Kurulum sihirbazında cihaz bilgilerini kontrol et. İsteğe bağlı izin ve bileşenleri yalnızca ihtiyaç duyduğunda aç.",
            "Varsayılan ana ekranı değiştirmek için Android ayarlarının sunduğu HOME / başlangıç uygulaması seçicisini kullan. Bazı TV ve Fire TV üreticileri bu seçimi sınırlar.",
            "Kumandada yön tuşları odağı taşır, OK/Enter seçer, BACK geri döner. HOME ve MENU davranışı cihazın sistemine ve ayarlanan tuş eşlemesine bağlıdır.",
            "Kontrol merkezi, kurulum, izinler, uygulamalar ve kişiselleştirme alanlarına hızlı bağlantılarını kullan."
        )),
        GuideSection("home", "Ana ekran", "Ana ekran, poster, raflar ve widget'lar", listOf(
            "HayalOS'un temaları ortak özellikleri paylaşır; Nova Command, Mosaic Pro, Ivory Lounge, Hayal Aurora TV ve Hayal Gold Vista gibi düzenlerde kart, poster, yan alan ve gezinme yerleşimi farklı olabilir.",
            "Ana ekran kartlarında OK/Enter ile aç, desteklenen kartlarda uzun basarak görünüm ve yönetim seçeneklerini kullan. Sağ/sol aynı rafta, yukarı/aşağı raflar arasında gezinir.",
            "Ana ekranın uygun öğelerinde uzun basarak renk, boyut, yazı, çerçeve ve simge ayarlarına ulaş. Seçili öğenin ayarları otomatik kaydedilir; sunulan Geri al düğmesiyle son değişiklikleri geri alabilirsin.",
            "Saat, hava durumu, namaz, takvim, zamanlayıcı, Kur’an, medya ve devam gibi mevcut widget'ları seç. İçerik erişimi uygulamanın paylaştığı veri, cihaz ve ağ desteğine bağlıdır.",
            "Hayal Galeri & Uyku alanında yerel görselleri önizle, galeriyi başlat veya desteklenen durumda ana ekran arka planı olarak kullan. Ekran kapatma/sistem uyku davranışı cihaz ve Android izinlerine bağlıdır.",
            "Film/dizi kartları içerik keşfi veya kendi kaynakların için erişim noktalarıdır; hazır ücretli yayın erişimi veya abonelik sağlamaz."
        )),
        GuideSection("appearance", "Ayarlar", "Tema, görünüm ve kişiselleştirme", listOf(
            "Ayarlar → Görünüm bölümünden cihazında sunulan temayı seç. Üst menü, ikonlar, dock ve rafların alt alan filtreleri ilgili kontrolü bulmayı kolaylaştırır.",
            "Genel veya gelişmiş ayar görünümünü seç. Ayar araması tüm kategorileri tarar ve sonucu seçtiğinde ilgili ayara götürür; değişiklik yapmak için yine ilgili ayarı seç.",
            "Dock'ta uygulama kaynağı, simge boyutu, etiket, köşe, zemin ve çerçeve tercihlerini düzenle. Bir temanın görünümü diğer bir temanın tüm öğelerini aynı biçimde değiştirmeyebilir.",
            "Özel uygulama adlarını, favorileri, gizli uygulamaları, sıralamayı ve profilleri Uygulamalar veya Ayarlar bölümünden yönet.",
            "Akıllı sahneler hazır düzenler uygular: örneğin Sinema, Oyun, Gece, Minimal ve Tasarruf. Sıfırlama seçeneğinde hangi verilerin etkileneceğini gösteren onayı oku."
        )),
        GuideSection("app_management", "Ayarlar", "Açık pencereler, süreçler ve uygulamalar", listOf(
            "Açık pencereler alanında süreç kanıtı, bildirim/medya, son kullanım, durdurulan ve belirsiz uygulamalar farklı sekmelerdir. Son kullanım gerçek çalışan işlem değildir.",
            "Ana kullanıcı uygun uygulamayı seçip Android uygulama bilgisine gidebilir. Yetkilendirilmiş Shizuku köprüsü varsa uygun ve korumasız süreçleri onayla durdur, Android durumunu doğrula.",
            "Kapatma kaydedilmemiş veriyi etkileyebilir. Korumalı paketler, launcher, sistem servisleri ve çocuk/misafir profili sınırlarına dikkat et."
        )),
        GuideSection("ambient", "Ana ekran", "Hayal Galeri, fotoğraflar ve uyku", listOf(
            "Tablo modu veya Kişiselleştirme merkezinden yerel sanat, çerçeve, renk ve fotoğraf slaytlarını seç. Kişisel fotoğrafları Android belge seçici ile izin vererek ekle.",
            "Galeriyi başlat ile tam ekran önizle; D-pad, Geri veya dokunarak çık. Android ekran koruyucu seçimi üretici desteğine bağlıdır.",
            "Parlaklık, piksel kaydırma, süre ve karartma tercihleri görüntü yanması riskini azaltabilir; siyah ekran cihazı fiziksel olarak kapatmaz."
        )),
        GuideSection("remote", "Kumanda", "Kumanda, gamepad ve odak", listOf(
            "Ayarlar → Kumanda bölümünde desteklenen tuş eşlemelerini değiştir. Tuş test ekranında fiziksel kumandanın gerçekten gönderdiği kodu kontrol et.",
            "OK ile öğe seç; uzun basma, çift basış ve desteklenen diğer kombinasyonlar atanan eyleme bağlıdır. HOME gibi sistem tuşlarını her Android sürümünde yakalamak mümkün olmayabilir.",
            "TV, telefon ve yatay/dikey ekranlar farklı odak ve dokunma düzenleri kullanabilir. Gamepad desteği bağlanan giriş cihazına ve seçili uygulamaya bağlıdır."
        )),
        GuideSection("player", "HayPlayer", "HayPlayer kaynaklar, yayın ve oynatma", listOf(
            "Kaynak Merkezi'nden yalnızca kullanım hakkına sahip olduğun M3U, URL, Xtream, desteklenen portal veya dosya kaynağını ekle. Topluluk TV/radyo dizinleri lisans garantisi değildir; kişisel ekleme onayı yayın hakkının yerini tutmaz.",
            "Canlı TV, film, dizi ve radyo raflarından uygun içeriğe geç. Kumanda ve dokunmatik oynatıcı kontrolleriyle kanal, ses, altyazı, ekran oranı ve gerçek mevcut kalite seçeneklerini yönet.",
            "Player görünümünden Atlas, Prism, Signature veya İçeriğe Özel seç. Canlı TV için EPG ve kanal listesi, film için içerik ve ilerleme, dizi için gerçek sezon/bölüm verilerine göre kontroller değişir.",
            "HayRadio Mini desteklenen radyo istasyonlarını HayalOS içinde üst, alt, sol ve sağ konumlarda dinlemene izin verir. Gece ve uyku ayarı, bildirim alarmı, sesli komut ve izinli HayCast kontrolü cihaz desteğine bağlıdır.",
            "Kaynak Merkezi dört sekmede kaynakları, hazır kaynakları, ekleme ve sağlık bilgilerini sunar. Sunucu erişim testi yayın kalitesini veya lisansı doğrulamaz. EPG hatırlatıcıları bildirim izni ve gerçek program bilgisine bağlıdır.",
            "Kalite, altyazı ve ses dilleri akışın gerçekten sunduğu seçeneklere bağlıdır. Fragmanlar ve gömülü YouTube içerikleri yayıncının izinlerine, ağa ve bölge koşullarına bağlıdır.",
            "Kayıt ve zaman kaydırma yalnız uygun akışlarda ve yeterli cihaz alanı/izinleriyle çalışır. Zamanlı kayıt; kaynağın oturum, protokol ve yayın özelliklerine bağlıdır. Kayıt, kopyalama ve paylaşım için ayrıca yetkin olmalıdır.",
            "Bir kanal başlamıyorsa kaynağın geçerli olduğundan, bağlantının gerçek bir medya akışı sunduğundan ve cihazın ağ/codec desteğinden emin ol. Parola veya erişim belirteci içeren kaynak adreslerini destek mesajına ekleme."
        )),
        GuideSection("book", "HayBook", "HayBook kitaplık, okuma ve sınavlar", listOf(
            "HayBook bölümünden kitaplığını aç, desteklenen yerel kitabı seç, okuma konumunu ve yer imlerini yönet. Kitabın özgün kaynağını ve lisans koşullarını koru.",
            "Sesli anlatım, OCR, PDF metni, çeviri ve konuşma tanıma özellikleri ilgili isteğe bağlı bileşenin kurulu olması ve dil/cihaz desteğine bağlıdır.",
            "Sınav alanında mevcut deneme içeriğini kullan; örnek soruları resmî sınav sonucu veya garanti olarak değerlendirme. Kişisel notlar ve dosyalar senin kontrolündedir."
        )),
        GuideSection("cast", "HayCast", "HayCast bağlantı, telefon ve aktarım", listOf(
            "HayCast'ı aç, telefonda gösterilen QR kodunu tara. TV üzerindeki eşleştirme isteğini doğrula ve yalnızca ihtiyacın olan yetkileri ver.",
            "Desteklenen cihazlarda telefon kumandası, klavye, touchpad, gamepad, uygulama kontrolü ve medya aktarımını kullan. Tarayıcıya, izinlere, eşleştirmeye ve ağ durumuna göre kullanılabilirlik değişir.",
            "Yerel ağ bağlantısı HTTP kullanabilir; güvensiz ortak ağlarda açma. HTTPS rölesi kullanılabiliyorsa şifreli bağlantıyı tercih et. Her iki cihaz ağ erişimini sürdürmelidir.",
            "TV'den telefona ve telefondan TV'ye seçili yetkili cihazlar arasında film, ses, resim, belge, APK ve bağlantı paylaş. Dosya başına 512 MB sınırı vardır; depolama ve tarayıcı desteği ayrıca sınırlayabilir.",
            "APK'yı açmak Android yükleyicisi ve kullanıcı onayı gerektirir; otomatik kurulum yapılmaz. Tanımadığın dosyaları açma.",
            "TV ekranı → telefon ve telefon ekranı → TV için ayrı Android/tarayıcı onayları gerekir. WebRTC desteği ve ağ koşulları ile korunan içerik sınırlamaları geçerlidir. İzin kaldırılsa veya oturum sona erse ekran paylaşımı durur.",
            "PWA görünümünde TV temasını otomatik izleme veya bağımsız kumanda stilini seç; Player ses ve oynatma durumu uygun kapsam verildiğinde güncellenir.",
            "Eşleştirilmiş cihazlar bölümünden kapsamları düzenle, QR anahtarını yenile veya oturumu iptal et. PWA kurulumu ve çevrimdışı davranış telefon tarayıcısının desteğine bağlıdır."
        )),
        GuideSection("privacy", "İzinler", "İzinler, aile ve gizlilik", listOf(
            "İzin merkezi cihazda verilen, eksik veya desteklenmeyen izinleri gösterir. Kamera, mikrofon, ekran paylaşımı, bildirim, konum ve dosya erişimi yalnız ilgili işlev için ve kullanıcı onayıyla verilir.",
            "Çocuk veya misafir profilleri ile ebeveyn PIN'i ve uygulama görünürlüğünü düzenle. Android sistem güvenlik sınırları ve üretici kısıtlamaları devam eder.",
            "Namaz vakti ve ezan için doğru şehri, bildirim ve gerekiyorsa kesin alarm erişimini kontrol et. Pil tasarrufu ve arka plan kısıtlamaları zamanlamayı etkileyebilir.",
            "Şifreli yedek ve dışa aktarma seçeneklerinde hangi verilerin saklandığını kontrol et. Yedek parolanı, kaynak şifreni veya eşleştirme anahtarını destekle paylaşma."
        )),
        GuideSection("update", "Güncellemeler", "Güncelleme, indirme ve güvenli kurulum", listOf(
            "Güncelleme Merkezi kurulu sürümü ve uygun GitHub yayın kanalını kontrol eder. Yayımlanmamış bir derlemeyi hazır sürüm olarak göstermez.",
            "APK'yı yalnız resmi depodan ve doğru ABI/Android sürümü için indir. Uygulama içi güncelleme paketin bütünlüğünü ve imza uyumunu kontrol eder; Android kurulum onayı gerekebilir.",
            "Debug ve normal dağıtım kanalları birbirinin yerine geçmeyebilir. İmza uyumsuzluğu olduğunda verileri silmeden önce yedeğini al ve doğru imzalı yayınla devam et.",
            "Güncelleme hatası, indirme durumu ve hata açıklaması Raporlar/Güncelleme Geçmişi alanında görünür. GitHub okuma anahtarı isteğe bağlıdır; herkese açık sürümlere erişim için normalde gerekli değildir."
        )),
        GuideSection("troubleshoot", "Sorun giderme", "Sorun giderme, performans ve destek", listOf(
            "Ana ekranda boş içerik veya yüklenmeyen widget için ağ bağlantısını, ilgili özelliğin açık olduğunu ve gereken cihaz izinlerini kontrol et.",
            "Düşük bellekli TV'de Performans Laboratuvarını aç, mevcut ölçümleri incele ve tasarruf tercihlerini dene. Bu ölçümler her cihazda aynı kapsamda olmayabilir.",
            "Tekrarlanan çökmede uygulamayı yeniden açıp yerel tanılama kaydını incele. Güvenli mod varsa ağır öğeleri geçici olarak azaltır; sorun düzelmeden güvenli modu kapatmak tekrar çökmeye yol açabilir.",
            "Hata bildiriminde sürüm, cihaz modeli, Android, kullanılan tema, beklenen sonuç ve yeniden üretim adımlarını yaz. Kişisel bilgiler, hesap şifreleri, VPN/IPTV bağlantı kodları veya eşleştirme anahtarları göndermemelisin.",
            "Tanılama raporu cihazda kalır. Paylaşmadan önce maskelenmiş raporu incele ve ancak açıkça onayladığında Android paylaşım ekranını aç."
        ))
    )

    private fun fold(value: String): String = Normalizer.normalize(value.lowercase(Locale.forLanguageTag("tr-TR")), Normalizer.Form.NFD)
        .replace(Regex("\\p{M}+"), "")
        .replace('ı', 'i')

    fun filter(query: String, category: String): List<GuideSection> {
        val terms = fold(query.trim()).split(Regex("\\s+")).filter(String::isNotBlank)
        return sections.filter { section ->
            (category == "Tümü" || section.category == category) &&
                terms.all { term -> fold(section.title + " " + section.steps.joinToString(" ")).contains(term) }
        }
    }

    /** Read the bundled Service Worker version, not a guessed live website version. */
    fun parsePwaCacheVersion(source: String): String? =
        Regex("""const\s+CACHE\s*=\s*PREFIX\s*\+\s*"v(\d{1,6})"\s*;""")
            .find(source)?.groupValues?.get(1)?.let { "v$it" }

    /** Extra conservative support-export scrubbing, in addition to the crash collector redactor. */
    fun redactSupportExport(value: String): String {
        var result = value
        result = result.replace(Regex("""(?i)\b(?:https?|ftp|rtsp|file|content|vless|vmess|trojan|ss|socks5)://[^\s<>"']+"""), "[bağlantı gizlendi]")
        result = result.replace(Regex("""(?i)\b(?:authorization|proxy-authorization|cookie|set-cookie|password|passwd|token|access_token|refresh_token|api[_-]?key|secret|pin|uuid|ssid|bssid)\b["']?\s*[:=]\s*[^\r\n,;]+"""), "[hassas alan gizlendi]")
        result = result.replace(Regex("""(?i)\b(?:bearer|basic)\s+[A-Za-z0-9._~+\-/=]+"""), "[erişim anahtarı gizlendi]")
        result = result.replace(Regex("""\b[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}\b"""), "[e-posta gizlendi]")
        result = result.replace(Regex("""\b(?:\d{1,3}\.){3}\d{1,3}\b"""), "[ağ adresi gizlendi]")
        result = result.replace(Regex("""(?i)\b(?:[0-9a-f]{2}:){5}[0-9a-f]{2}\b"""), "[ağ kimliği gizlendi]")
        result = result.replace(Regex("""(?i)\b[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\b"""), "[kimlik gizlendi]")
        result = result.replace(Regex("""(?i)(?:/storage/emulated/\d+|/sdcard|/data/user(?:_de)?/\d+|/data/data|/home)/[^\s<>"']+"""), "[dosya yolu gizlendi]")
        result = result.replace(Regex("""(?i)\b(?:[0-9a-f]{1,4}:){2,}[0-9a-f:]+\b"""), "[ağ adresi gizlendi]")
        return result
    }
}
