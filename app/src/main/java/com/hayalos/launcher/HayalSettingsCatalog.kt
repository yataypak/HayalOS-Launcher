package com.hayalos.launcher

import android.content.Context

/**
 * Surfaces every real, persisted launcher preference that previously lived only inside
 * per-element popups or specialized screens so the Settings Center can browse, edit,
 * count, and globally search ALL settings from one authoritative catalog.
 * Zero placeholder toggles: every row reads and writes its exact backing SharedPreferences store.
 */
internal object HayalSettingsCatalog {
    const val TAB_TOP_MENU_ICONS = 19
    const val TAB_SHELVES_CARDS = 20
    const val TAB_PLAYER_MEDIA = 21

    private val shapeNames = listOf("Daire", "Yumuşak", "Düz", "Kesik", "Kare", "Hap")
    private val iconColorNames = listOf("Altın", "Buz", "Mor", "Yeşil", "Mercan", "Beyaz", "Pembe", "İndigo", "Turkuaz", "Turuncu")
    private val shelfFrameColorNames = listOf("Altın", "Buz", "Mor", "Yeşil", "Mercan", "Pembe", "İndigo", "Turkuaz", "Turuncu", "Beyaz")
    private val sizeNames = listOf("Çok küçük", "Küçük", "Hafif küçük", "Normal", "Büyük", "Daha büyük", "En büyük")
    private val iconStyleNames = listOf("Dolu", "İnce", "Kalın", "Yumuşak")
    private val fontNames = listOf("Varsayılan", "Sans-Serif", "Serif", "Monospace", "El yazısı")
    private val scaleNames = listOf("En küçük", "Küçük", "Dengeli", "Geniş", "En geniş")
    private val opacityNames = listOf("Çok hafif", "Hafif", "Dengeli", "Yoğun", "Tam")
    private val iconOpacityNames = listOf("Çok hafif", "Hafif", "Dengeli", "Yoğun", "Çok yoğun", "Tam")
    private val radiusNames = listOf("Keskin", "Hafif", "Dengeli", "Yumuşak", "Yuvarlak")
    private val gradientNames = listOf("Yok", "Yumuşak", "Çapraz", "Yatay", "Dikey")
    private val aspectNames = listOf("Sığdır", "Kırp", "Genişlet")

    val topIconLabels = listOf(
        "home" to "Ana",
        "tv" to "HayPlayer",
        "haybook" to "HayBook",
        "haycast" to "HayCast",
        "apps" to "Uygulamalar",
        "search" to "Ara",
        "weather" to "Hava",
        "prayer" to "Namaz",
        "adhan" to "Ezan",
        "clock" to "Saat",
        "qr" to "HayCast QR"
    )

    fun appearanceKeyForTopIcon(key: String): String = when (key) {
        "home" -> "nav_ana"
        "tv" -> "nav_hayplayer"
        "haybook" -> "nav_haybook"
        "haycast" -> "nav_haycast"
        "apps" -> "nav_uygulamalar"
        else -> key
    }

    val shelfLabels = listOf(
        "movies" to "Film İzle",
        "series" to "Dizi İzle",
        "channels" to "TV İzle",
        "favorite_tv" to "Favori TV",
        "favorite_radio" to "Favori Radyo",
        "radio" to "Radyo Dinle",
        "continue" to "İzlemeye Devam Et",
        "widgets" to "Widget Rafı"
    )

    val homeSectionLabels = listOf(
        "top" to "Üst menü",
        "poster" to "Büyük poster",
        "continue" to "İzlemeye devam et",
        "movies" to "Film İzle",
        "series" to "Dizi İzle",
        "channels" to "TV İzle",
        "favorite_tv" to "Favori TV",
        "favorite_radio" to "Favori Radyo",
        "radio" to "Radyo rafı",
        "radio_bar" to "Radyo Player barı",
        "widgets" to "Ek widget rafı",
        "catalog_permission" to "İçerik erişimi hatırlatması",
        "dock" to "Dock"
    )

    val sizedSectionLabels = homeSectionLabels.filter { it.first != "widgets" && it.first != "catalog_permission" && it.first != "radio_bar" }

    private fun onOff(v: Boolean) = if (v) "Açık" else "Kapalı"
    private fun iconColorLabel(i: Int) = if (i < 0) "Tema rengi" else iconColorNames.getOrElse(i) { "Tema rengi" }
    private fun shelfColorLabel(i: Int) = if (i < 0) "Tema rengi" else shelfFrameColorNames.getOrElse(i) { "Tema rengi" }

    /** Tab 19: Üst Menü Çerçevesi, Navigasyon/Durum Düğmeleri ve 11 İkon × 14 Görünüm Ayarı (179 gerçek ayar). */
    fun topMenuAndIconRows(
        ctx: Context,
        onMutate: (String, () -> Unit) -> Unit
    ): List<IndexedSettingRow> {
        val tabId = TAB_TOP_MENU_ICONS
        val tabLabel = "Üst menü ve ikonlar"
        val out = mutableListOf<IndexedSettingRow>()

        // Top nav & status button visibility (11)
        TopNavButtonPrefs.keys.forEach { key ->
            val label = topIconLabels.firstOrNull { it.first == key }?.second ?: key
            val visible = TopNavButtonPrefs.visible(ctx, key)
            out += IndexedSettingRow(tabId, tabLabel, "Üst gezinme: $label", "Üst çubukta $label düğmesini göster veya gizle", onOff(visible)) {
                val prev = visible
                onMutate("Üst gezinme: $label") { TopNavButtonPrefs.setVisible(ctx, key, prev) }
                TopNavButtonPrefs.setVisible(ctx, key, !prev)
            }
        }
        TopMenuButtonPrefs.keys.forEach { key ->
            val label = topIconLabels.firstOrNull { it.first == key }?.second ?: mapOf("wifi" to "Wi-Fi","sound" to "Ses","notifications" to "Bildirimler")[key] ?: key
            val visible = TopMenuButtonPrefs.visible(ctx, key)
            out += IndexedSettingRow(tabId, tabLabel, "Üst durum: $label", "Üst menüdeki $label göstergesini göster veya gizle", onOff(visible)) {
                val prev = visible
                onMutate("Üst durum: $label") { TopMenuButtonPrefs.setVisible(ctx, key, prev) }
                TopMenuButtonPrefs.setVisible(ctx, key, !prev)
            }
        }

        // TopMenuFramePrefs (14)
        val f = TopMenuFramePrefs.get(ctx)
        fun updateFrame(title: String, next: TopMenuFrameAppearance) {
            onMutate(title) { TopMenuFramePrefs.set(ctx, f) }
            TopMenuFramePrefs.set(ctx, next)
        }
        out += IndexedSettingRow(tabId, tabLabel, "Üst menü çerçeve zemini", "Üst menünün arka plan zeminini açar veya kapatır", onOff(f.background)) { updateFrame("Üst menü zemini", f.copy(background = !f.background)) }
        out += IndexedSettingRow(tabId, tabLabel, "Üst menü dış çerçevesi", "Üst menünün etrafındaki kontur çizgisini açar veya kapatır", onOff(f.outline)) { updateFrame("Üst menü konturu", f.copy(outline = !f.outline)) }
        out += IndexedSettingRow(tabId, tabLabel, "Üst menü köşe yuvarlaklığı", "Üst çubuğun köşe yarıçapını ayarlar", radiusNames[f.radius.coerceIn(0, 4)]) { updateFrame("Üst menü köşesi", f.copy(radius = (f.radius + 1) % 5)) }
        out += IndexedSettingRow(tabId, tabLabel, "Üst menü saydamlığı", "Üst menü yüzey yoğunluğunu değiştirir", opacityNames[f.opacity.coerceIn(0, 4)]) { updateFrame("Üst menü saydamlığı", f.copy(opacity = (f.opacity + 1) % 5)) }
        out += IndexedSettingRow(tabId, tabLabel, "Üst menü çerçeve kalınlığı", "Üst menü kontur çizgisinin kalınlığı", "${f.outlineWidth.coerceIn(0, 3) + 1} dp") { updateFrame("Çerçeve kalınlığı", f.copy(outlineWidth = (f.outlineWidth + 1) % 4)) }
        out += IndexedSettingRow(tabId, tabLabel, "Üst menü şekli", "Üst çubuğun geometrik çerçeve biçimini seçer", shapeNames[f.shape.coerceIn(0, 5)]) { updateFrame("Üst menü şekli", f.copy(shape = (f.shape + 1) % 6)) }
        out += IndexedSettingRow(tabId, tabLabel, "Üst menü zemin rengi", "Üst çubuğun ana arka plan tonunu seçer", shelfColorLabel(f.backgroundColor - 1)) { updateFrame("Üst menü zemin rengi", f.copy(backgroundColor = (f.backgroundColor + 1) % 11)) }
        out += IndexedSettingRow(tabId, tabLabel, "Üst menü çerçeve rengi", "Üst menü kontur çizgisinin rengini değiştirir", shelfColorLabel(f.outlineColor - 1)) { updateFrame("Üst menü çerçeve rengi", f.copy(outlineColor = (f.outlineColor + 1) % 11)) }
        out += IndexedSettingRow(tabId, tabLabel, "Üst menü geçiş stili", "Üst menü arka plan renk geçiş (gradyan) yönü", gradientNames[f.gradientStyle.coerceIn(0, 4)]) { updateFrame("Üst menü gradyan", f.copy(gradientStyle = (f.gradientStyle + 1) % 5)) }
        out += IndexedSettingRow(tabId, tabLabel, "Üst menü gölgesi", "Üst çubuk altındaki derinlik gölgesini yönetir", onOff(f.shadow)) { updateFrame("Üst menü gölgesi", f.copy(shadow = !f.shadow)) }
        out += IndexedSettingRow(tabId, tabLabel, "Üst menü parlaması", "Odak ve kenar ışık parlama efektini açar veya kapatır", onOff(f.glow)) { updateFrame("Üst menü parlaması", f.copy(glow = !f.glow)) }
        out += IndexedSettingRow(tabId, tabLabel, "Üst menü genişlik ölçeği", "Üst menü yatay alan oranını ayarlar", scaleNames[f.widthScale.coerceIn(0, 4)]) { updateFrame("Üst menü genişlik", f.copy(widthScale = (f.widthScale + 1) % 5)) }
        out += IndexedSettingRow(tabId, tabLabel, "Üst menü yükseklik ölçeği", "Üst menü dikey yüksekliğini ayarlar", scaleNames[f.heightScale.coerceIn(0, 4)]) { updateFrame("Üst menü yükseklik", f.copy(heightScale = (f.heightScale + 1) % 5)) }
        out += IndexedSettingRow(tabId, tabLabel, "Üst menü görsel karartma", "Özel görsel seçildiğinde üstteki karartma katmanı", opacityNames[f.imageOverlay.coerceIn(0, 4)]) { updateFrame("Üst menü karartma", f.copy(imageOverlay = (f.imageOverlay + 1) % 5)) }

        // Per-icon appearance (11 × 14 = 154)
        topIconLabels.forEach { (key, label) ->
            val appearanceKey = appearanceKeyForTopIcon(key)
            val a = TopIconAppearancePrefs.get(ctx, appearanceKey)
            fun updateIcon(prop: String, next: TopIconAppearance) {
                onMutate("$label: $prop") { TopIconAppearancePrefs.set(ctx, appearanceKey, a) }
                TopIconAppearancePrefs.set(ctx, appearanceKey, next)
            }
            out += IndexedSettingRow(tabId, tabLabel, "$label ikonu • Şekil", "$label simgesinin kapsayıcı biçimi", shapeNames[a.shape.coerceIn(0, 5)]) { updateIcon("Şekil", a.copy(shape = (a.shape + 1) % 6)) }
            out += IndexedSettingRow(tabId, tabLabel, "$label ikonu • Renk", "$label simgesinin ana rengi", iconColorLabel(a.color - 1)) { updateIcon("Renk", a.copy(color = (a.color + 1) % 11)) }
            out += IndexedSettingRow(tabId, tabLabel, "$label ikonu • Boyut", "$label simgesinin ölçek kademesi", sizeNames[a.size.coerceIn(0, 6)]) { updateIcon("Boyut", a.copy(size = (a.size + 1) % 7)) }
            out += IndexedSettingRow(tabId, tabLabel, "$label ikonu • Halka", "$label simgesi etrafında dekoratif halka", onOff(a.ring)) { updateIcon("Halka", a.copy(ring = !a.ring)) }
            out += IndexedSettingRow(tabId, tabLabel, "$label ikonu • Zemin", "$label simgesinin arka plan dolgusu", onOff(a.iconBackground)) { updateIcon("Zemin", a.copy(iconBackground = !a.iconBackground)) }
            out += IndexedSettingRow(tabId, tabLabel, "$label ikonu • Zemin rengi", "$label arka plan rengi", iconColorLabel(a.backgroundColor - 1)) { updateIcon("Zemin rengi", a.copy(backgroundColor = (a.backgroundColor + 1) % 11)) }
            out += IndexedSettingRow(tabId, tabLabel, "$label ikonu • Zemin saydamlığı", "$label arka plan opaklığı", iconOpacityNames[a.backgroundOpacity.coerceIn(0, 5)]) { updateIcon("Opaklık", a.copy(backgroundOpacity = (a.backgroundOpacity + 1) % 6)) }
            out += IndexedSettingRow(tabId, tabLabel, "$label ikonu • Çerçeve", "$label dış çizgi görünürlüğü", onOff(a.outline)) { updateIcon("Çerçeve", a.copy(outline = !a.outline)) }
            out += IndexedSettingRow(tabId, tabLabel, "$label ikonu • Çerçeve rengi", "$label kontur çizgisi rengi", iconColorLabel(a.outlineColor - 1)) { updateIcon("Çerçeve rengi", a.copy(outlineColor = (a.outlineColor + 1) % 11)) }
            out += IndexedSettingRow(tabId, tabLabel, "$label ikonu • Çerçeve kalınlığı", "$label kontur genişliği", "${a.outlineWidth.coerceIn(0, 4)} dp") { updateIcon("Kalınlık", a.copy(outlineWidth = (a.outlineWidth + 1) % 5)) }
            out += IndexedSettingRow(tabId, tabLabel, "$label ikonu • Gölge", "$label simgesi derinlik gölgesi", onOff(a.shadow)) { updateIcon("Gölge", a.copy(shadow = !a.shadow)) }
            out += IndexedSettingRow(tabId, tabLabel, "$label ikonu • Stil", "$label çizgi/dolgu stili", iconStyleNames[a.iconStyle.coerceIn(0, 3)]) { updateIcon("Stil", a.copy(iconStyle = (a.iconStyle + 1) % 4)) }
            out += IndexedSettingRow(tabId, tabLabel, "$label ikonu • Sadece simge", "$label etiketini gizleyip yalnız simgeyi göster", onOff(a.iconOnly)) { updateIcon("Sadece simge", a.copy(iconOnly = !a.iconOnly)) }
            out += IndexedSettingRow(tabId, tabLabel, "$label ikonu • Etiket görünür", "$label metin etiketinin görünürlüğü", onOff(a.labelVisible)) { updateIcon("Etiket", a.copy(labelVisible = !a.labelVisible)) }
        }
        return out
    }

    /** Tab 20: Ana ekran bölümleri, boyutları, raf sırası ve kart görünümü (225 gerçek ayar). */
    fun shelvesAndCardRows(
        ctx: Context,
        themeId: String,
        onMutate: (String, () -> Unit) -> Unit
    ): List<IndexedSettingRow> {
        val tabId = TAB_SHELVES_CARDS
        val tabLabel = "Raflar ve kartlar"
        val sections = UnifiedHomeSections(ctx, themeId)
        val out = mutableListOf<IndexedSettingRow>()

        // Section visibility (12) + size (10) = 22
        homeSectionLabels.forEach { (key, label) ->
            val vis = sections.visible(key)
            out += IndexedSettingRow(tabId, tabLabel, "Bölüm görünürlüğü: $label", "Ana ekranda $label alanını göster veya gizle", onOff(vis)) {
                onMutate("$label görünürlüğü") { sections.set(key, vis) }
                sections.set(key, !vis)
            }
        }
        sizedSectionLabels.forEach { (key, label) ->
            val pct = sections.sizePercent(key)
            out += IndexedSettingRow(tabId, tabLabel, "Bölüm boyutu: $label", "$label yüksekliğini %80–%120 aralığında döndürür", "%$pct") {
                val delta = if (pct >= 120) -40 else 10
                onMutate("$label boyutu") { sections.resize(key, -delta) }
                sections.resize(key, delta)
            }
        }

        // Every movable shelf can be placed at any position. Undo restores the entire order.
        UnifiedHomeSections.defaultShelfOrder.forEach { key ->
            val label = homeSectionLabels.first { it.first == key }.second
            val order = sections.shelfOrder()
            val index = order.indexOf(key)
            out += IndexedSettingRow(tabId, tabLabel, "Raf sırası: $label", "Her basışta bir sonraki sıraya taşır. Son sıradan ilk sıraya geçer.", "${index + 1} / ${order.size}") {
                val before = sections.shelfOrder()
                val from = before.indexOf(key)
                if (from >= 0) {
                    val next = (from + 1) % before.size
                    onMutate("$label raf sırası") { sections.setShelfOrder(before) }
                    sections.moveShelf(key, next - from)
                }
            }
        }

        // Six media shelves use ShelfTitleAppearancePrefs. Continue and widget layouts have their own consumers.
        shelfLabels.filterNot { it.first in setOf("continue", "widgets") }.forEach { (key, label) ->
            val a = ShelfTitleAppearancePrefs.get(ctx, key)
            fun updateShelf(prop: String, next: ShelfTitleAppearance) {
                onMutate("$label: $prop") { ShelfTitleAppearancePrefs.set(ctx, key, a) }
                ShelfTitleAppearancePrefs.set(ctx, key, next)
            }
            out += IndexedSettingRow(tabId, tabLabel, "$label • Başlık zemini", "$label başlık kartının arka plan dolgusu", onOff(a.background)) { updateShelf("Başlık zemini", a.copy(background = !a.background)) }
            out += IndexedSettingRow(tabId, tabLabel, "$label • Başlık çerçevesi", "$label başlık dış çizgisi", onOff(a.outline)) { updateShelf("Başlık çerçevesi", a.copy(outline = !a.outline)) }
            out += IndexedSettingRow(tabId, tabLabel, "$label • İkon zemini", "$label başlık ikonunun zemin dolgusu", onOff(a.iconBackground)) { updateShelf("İkon zemini", a.copy(iconBackground = !a.iconBackground)) }
            out += IndexedSettingRow(tabId, tabLabel, "$label • Köşe yuvarlaklığı", "$label başlık kartı köşe yarıçapı", radiusNames[a.radius.coerceIn(0, 4)]) { updateShelf("Köşe", a.copy(radius = (a.radius + 1) % 5)) }
            out += IndexedSettingRow(tabId, tabLabel, "$label • Yüzey saydamlığı", "$label başlık alanı opaklığı", opacityNames[a.opacity.coerceIn(0, 4)]) { updateShelf("Saydamlık", a.copy(opacity = (a.opacity + 1) % 5)) }
            out += IndexedSettingRow(tabId, tabLabel, "$label • Vurgu rengi", "$label başlık vurgu tonu", shelfColorLabel(a.accent)) { updateShelf("Vurgu rengi", a.copy(accent = if (a.accent >= 9) -1 else a.accent + 1)) }
            out += IndexedSettingRow(tabId, tabLabel, "$label • Raf genişliği", "$label başlık şeridi genişlik ölçeği", scaleNames[a.railWidth.coerceIn(0, 4)]) { updateShelf("Raf genişliği", a.copy(railWidth = (a.railWidth + 1) % 5)) }
            out += IndexedSettingRow(tabId, tabLabel, "$label • Kart genişliği", "$label içerik kartlarının yatay boyutu", scaleNames[a.cardWidth.coerceIn(0, 4)]) { updateShelf("Kart genişliği", a.copy(cardWidth = (a.cardWidth + 1) % 5)) }
            out += IndexedSettingRow(tabId, tabLabel, "$label • Kart yüksekliği", "$label içerik kartlarının dikey boyutu", scaleNames[a.cardHeight.coerceIn(0, 4)]) { updateShelf("Kart yüksekliği", a.copy(cardHeight = (a.cardHeight + 1) % 5)) }
            out += IndexedSettingRow(tabId, tabLabel, "$label • Kategori yüksekliği", "$label üst kategori çip yüksekliği", scaleNames[a.categoryHeight.coerceIn(0, 4)]) { updateShelf("Kategori yüksekliği", a.copy(categoryHeight = (a.categoryHeight + 1) % 5)) }
            out += IndexedSettingRow(tabId, tabLabel, "$label • Başlık yazı boyutu", "$label raf başlığı metin ölçeği", scaleNames[a.titleSize.coerceIn(0, 4)]) { updateShelf("Başlık boyutu", a.copy(titleSize = (a.titleSize + 1) % 5)) }
            out += IndexedSettingRow(tabId, tabLabel, "$label • İkon boyutu", "$label raf başlık ikonu ölçeği", scaleNames[a.iconSize.coerceIn(0, 4)]) { updateShelf("İkon boyutu", a.copy(iconSize = (a.iconSize + 1) % 5)) }
            out += IndexedSettingRow(tabId, tabLabel, "$label • Kategori yazı boyutu", "$label kategori çipleri metin ölçeği", scaleNames[a.categoryTextSize.coerceIn(0, 4)]) { updateShelf("Kategori yazısı", a.copy(categoryTextSize = (a.categoryTextSize + 1) % 5)) }
            out += IndexedSettingRow(tabId, tabLabel, "$label • Başlık yazı rengi", "$label raf başlık metni rengi", shelfColorLabel(a.titleTextColor)) { updateShelf("Başlık rengi", a.copy(titleTextColor = (a.titleTextColor + 1) % 10)) }
            out += IndexedSettingRow(tabId, tabLabel, "$label • Kategori rengi", "$label kategori çipleri vurgu rengi", shelfColorLabel(a.categoryColor)) { updateShelf("Kategori rengi", a.copy(categoryColor = if (a.categoryColor >= 9) -1 else a.categoryColor + 1)) }
            out += IndexedSettingRow(tabId, tabLabel, "$label • Kategori noktaları", "$label kategori çiplerinde renk göstergesi", onOff(a.showCategoryDots)) { updateShelf("Kategori noktaları", a.copy(showCategoryDots = !a.showCategoryDots)) }
            out += IndexedSettingRow(tabId, tabLabel, "$label • Kategori zemini", "$label kategori çiplerinin arka plan dolgusu", onOff(a.categoryBackground)) { updateShelf("Kategori zemini", a.copy(categoryBackground = !a.categoryBackground)) }
            out += IndexedSettingRow(tabId, tabLabel, "$label • Kategori çerçevesi", "$label kategori çiplerinin dış çizgisi", onOff(a.categoryOutline)) { updateShelf("Kategori çerçevesi", a.copy(categoryOutline = !a.categoryOutline)) }
            out += IndexedSettingRow(tabId, tabLabel, "$label • Kart köşesi", "$label içerik kartlarının köşe yuvarlaklığı", radiusNames[a.cardRadius.coerceIn(0, 4)]) { updateShelf("Kart köşesi", a.copy(cardRadius = (a.cardRadius + 1) % 5)) }
            out += IndexedSettingRow(tabId, tabLabel, "$label • Kart gölge katmanı", "$label kart afişi altındaki okunabilirlik karartması", onOff(a.cardOverlay)) { updateShelf("Kart gölge", a.copy(cardOverlay = !a.cardOverlay)) }
            out += IndexedSettingRow(tabId, tabLabel, "$label • Kart çerçevesi", "$label içerik kartı kenar çizgisi", onOff(a.cardOutline)) { updateShelf("Kart çerçevesi", a.copy(cardOutline = !a.cardOutline)) }
            out += IndexedSettingRow(tabId, tabLabel, "$label • Kart yazı tipi", "$label raf başlık ve kart yazı ailesi", fontNames[a.fontFamily.coerceIn(0, 4)]) { updateShelf("Yazı tipi", a.copy(fontFamily = (a.fontFamily + 1) % 5)) }
            out += IndexedSettingRow(tabId, tabLabel, "$label • Başlık ikonu", "$label raf başlığı sol simge stili", if (a.titleIcon < 0) "Otomatik" else "Simge ${a.titleIcon + 1}") { updateShelf("Başlık ikonu", a.copy(titleIcon = if (a.titleIcon >= 7) -1 else a.titleIcon + 1)) }
            out += IndexedSettingRow(tabId, tabLabel, "$label • İkon rengi", "$label raf başlık simgesinin rengi", shelfColorLabel(a.iconColor)) { updateShelf("İkon rengi", a.copy(iconColor = (a.iconColor + 1) % 10)) }
            out += IndexedSettingRow(tabId, tabLabel, "$label • Kategori köşesi", "$label kategori çiplerinin köşe yarıçapı", radiusNames[a.categoryRadius.coerceIn(0, 4)]) { updateShelf("Kategori köşesi", a.copy(categoryRadius = (a.categoryRadius + 1) % 5)) }
            out += IndexedSettingRow(tabId, tabLabel, "$label • Kategori yazı rengi", "$label kategori çipleri metin rengi", shelfColorLabel(a.categoryTextColor)) { updateShelf("Kategori yazı rengi", a.copy(categoryTextColor = (a.categoryTextColor + 1) % 10)) }
            out += IndexedSettingRow(tabId, tabLabel, "$label • Kart yazı boyutu", "$label içerik kartlarındaki metin ölçeği", scaleNames[a.cardTextSize.coerceIn(0, 4)]) { updateShelf("Kart yazı boyutu", a.copy(cardTextSize = (a.cardTextSize + 1) % 5)) }
            out += IndexedSettingRow(tabId, tabLabel, "$label • Kart boşluğu", "$label içerik kartları arasındaki yatay aralık", scaleNames[a.cardGap.coerceIn(0, 4)]) { updateShelf("Kart boşluğu", a.copy(cardGap = (a.cardGap + 1) % 5)) }
            out += IndexedSettingRow(tabId, tabLabel, "$label • Kart zemin rengi", "$label içerik kartı vurgu tonu", shelfColorLabel(a.cardColor)) { updateShelf("Kart zemin rengi", a.copy(cardColor = if (a.cardColor >= 9) -1 else a.cardColor + 1)) }
            out += IndexedSettingRow(tabId, tabLabel, "$label • Kart yazı rengi", "$label içerik kartı başlık rengi", shelfColorLabel(a.cardTextColor)) { updateShelf("Kart yazı rengi", a.copy(cardTextColor = (a.cardTextColor + 1) % 10)) }
        }
        // Continue shelf is rendered from ContinueShelfPrefs, not ShelfTitleAppearancePrefs.
        ContinueShelfPrefs.load(ctx)
        fun continueRow(key: String, label: String, value: Int, labels: List<String>, min: Int = 0) {
            val index = (value - min).coerceIn(labels.indices)
            out += IndexedSettingRow(tabId, tabLabel, "İzlemeye Devam Et • $label",
                "İzlemeye devam et rafının $label ayarını değiştirir", labels[index]) {
                onMutate("İzlemeye Devam Et: $label") { ContinueShelfPrefs.set(ctx, key, value) }
                ContinueShelfPrefs.set(ctx, key, min + (index + 1) % labels.size)
            }
        }
        val insets = listOf("0 dp", "2 dp", "4 dp", "6 dp", "9 dp")
        val corners = listOf("Kare", "4 dp", "8 dp", "12 dp", "18 dp", "26 dp")
        continueRow("count", "Kart sayısı", ContinueShelfPrefs.count.intValue, (1..10).map { it.toString() }, 1)
        continueRow("gap", "Kart boşluğu", ContinueShelfPrefs.gap.intValue, listOf("2 dp", "4 dp", "7 dp", "10 dp", "14 dp"))
        continueRow("radius", "Kart köşesi", ContinueShelfPrefs.radius.intValue, corners)
        continueRow("widthInset", "Kart yatay iç payı", ContinueShelfPrefs.widthInset.intValue, insets)
        continueRow("heightInset", "Kart dikey iç payı", ContinueShelfPrefs.heightInset.intValue, insets)
        continueRow("border", "Kart çerçeve kalınlığı", ContinueShelfPrefs.border.intValue, (0..3).map { "$it dp" })
        continueRow("textScale", "Kart yazı boyutu", ContinueShelfPrefs.textScale.intValue, scaleNames)
        continueRow("headingBackground", "Başlık zemini", ContinueShelfPrefs.headingBackground.intValue, listOf("Tema", "Gece mavi", "Lacivert", "Mor", "Turkuaz", "Bronz", "Bordo", "Siyah"))
        continueRow("headingTextColor", "Başlık yazı rengi", ContinueShelfPrefs.headingTextColor.intValue, listOf("Tema rengi", "Beyaz", "Altın", "Buz mavi", "Yeşil", "Mercan", "Koyu", "Siyah"))
        continueRow("headingSize", "Başlık yazı boyutu", ContinueShelfPrefs.headingSize.intValue, listOf("7 sp", "8 sp", "9 sp", "10 sp", "12 sp"))
        continueRow("headingWidth", "Başlık genişliği", ContinueShelfPrefs.headingWidth.intValue, listOf("108 dp", "138 dp", "168 dp", "198 dp"))
        continueRow("headingHeight", "Başlık yüksekliği", ContinueShelfPrefs.headingHeight.intValue, listOf("22 dp", "26 dp", "30 dp", "34 dp"))
        continueRow("headingRadius", "Başlık köşesi", ContinueShelfPrefs.headingRadius.intValue, corners)
        continueRow("headingX", "Başlık yatay konumu", ContinueShelfPrefs.headingX.intValue, listOf("0 dp", "6 dp", "12 dp", "18 dp"))
        continueRow("headingY", "Başlık dikey konumu", ContinueShelfPrefs.headingY.intValue, listOf("0 dp", "2 dp", "4 dp", "6 dp"))
        continueRow("headingWeight", "Başlık yazı kalınlığı", ContinueShelfPrefs.headingWeight.intValue, listOf("Normal", "Kalın", "Çok kalın"))
        return out
    }


    /** Dock settings backed by the exact palette/size keys consumed by AppDock and the side rail. */
    fun dockDetailedRows(
        ctx: Context,
        onMutate: (String, () -> Unit) -> Unit
    ): List<IndexedSettingRow> {
        val p = ctx.getSharedPreferences("hayalos_dock_appearance", Context.MODE_PRIVATE)
        fun row(key: String, title: String, description: String, values: List<Int>, labels: List<String>, default: Int): IndexedSettingRow {
            val previous = p.getInt(key, default)
            val index = values.indexOf(previous).takeIf { it >= 0 } ?: values.indexOf(default)
            return IndexedSettingRow(5, "Dock", title, description, labels[index]) {
                onMutate(title) { p.edit().putInt(key, previous).apply() }
                p.edit().putInt(key, values[(index + 1) % values.size]).apply()
            }
        }
        val colorValues = (-1..9).toList()
        val colors = listOf("Tema rengi") + shelfFrameColorNames
        return listOf(
            row("customBackgroundColor", "Dock zemin rengi", "Dock yüzeyinin gerçek arka plan rengini değiştirir", colorValues, colors, -1),
            row("customTileColor", "Dock simge kartı rengi", "Uygulama simgesinin çevresindeki kartın rengini değiştirir", colorValues, colors, -1),
            row("customBorderColor", "Dock çerçeve rengi", "Dock dış çerçevesinin gerçek rengini değiştirir", colorValues, colors, -1),
            row("customLabelColor", "Dock etiket rengi", "Gösterilen uygulama adlarının metin rengini değiştirir", colorValues, colors, -1),
            row("labelSize", "Dock etiket yazı boyutu", "Gösterilen uygulama adlarını 7–13 sp aralığında ayarlar", (0..6).toList(), (7..13).map { "$it sp" }, 4),
            row("borderWidth", "Dock çerçeve kalınlığı", "Dock kenarlığı açıkken çizgiyi 0–2 dp aralığında ayarlar", (0..4).toList(), listOf("0 dp", "0,5 dp", "1 dp", "1,5 dp", "2 dp"), 2)
        )
    }

    /** Tab 21: HayPlayer, Altyazı, Bilgi Paneli ve Kumanda Zamanlaması (14 gerçek ayar). */
    fun hayPlayerRows(ctx: Context, onMutate: (String, () -> Unit) -> Unit): List<IndexedSettingRow> =
        hayPlayerRows(ctx, "", onMutate)

    fun hayPlayerRows(
        ctx: Context,
        themeId: String,
        onMutate: (String, () -> Unit) -> Unit
    ): List<IndexedSettingRow> {
        val tabId = TAB_PLAYER_MEDIA
        val tabLabel = "HayPlayer ve oynatma"
        val p = ctx.getSharedPreferences("haytv_player", Context.MODE_PRIVATE)
        val out = mutableListOf<IndexedSettingRow>()

        val policy = HayTvApprovedPlayerPolicy
        val visualKey = policy.preferenceKey(themeId)
        val rawStyle = p.getString(visualKey, policy.defaultStyle(themeId))
        val visualStyle = policy.normalize(themeId, rawStyle)
        val approved = policy.approvedLayout(themeId)
        val availableStyles = (if (approved != null) listOf(policy.THEME_AUTO) else emptyList()) +
            policy.manualStyles
        val styleLabel = when (visualStyle) {
            "cinema" -> "Sinema Camı"
            "classic" -> "Klasik"
            "live_center" -> "Canlı Merkez"
            "atlas" -> "Atlas"
            "prism" -> "Prizma"
            "signature" -> "İmza"
            "content_adaptive" -> "İçeriğe Özel"
            "html_right" -> "Sağ Kanal Listesi"
            "html_theater" -> "Üç Sütunlu Sinema"
            else -> approved?.let { "${it.title} • Tema düzeni" } ?: "Klasik"
        }
        out += IndexedSettingRow(tabId, tabLabel, "HayPlayer arayüz tasarımı",
            if (approved != null) "Tema düzeni veya dokuz manuel görünümden birini seç. Bu tema için ayrı kaydedilir."
            else "Klasik, Sinema Camı, Canlı Merkez, Atlas, Prizma, İmza, İçeriğe Özel, Sağ Kanal Listesi ve Üç Sütunlu Sinema. Anında uygulanır.", styleLabel) {
            val hadValue = p.contains(visualKey)
            onMutate("HayPlayer arayüz tasarımı") {
                val editor = p.edit()
                if (hadValue) editor.putString(visualKey, rawStyle) else editor.remove(visualKey)
                editor.apply()
            }
            p.edit().putString(visualKey, availableStyles[(availableStyles.indexOf(visualStyle).coerceAtLeast(0) + 1) % availableStyles.size]).apply()
        }
        val startFav = p.getBoolean("start_with_favorites", false)
        out += IndexedSettingRow(tabId, tabLabel, "Favorilerle başlat", "HayPlayer açıldığında doğrudan favori kanallarla başlar", onOff(startFav)) {
            onMutate("Favorilerle başlat") { p.edit().putBoolean("start_with_favorites", startFav).apply() }
            p.edit().putBoolean("start_with_favorites", !startFav).apply()
        }
        val radioOff = p.getBoolean("radio_screen_off", false)
        out += IndexedSettingRow(tabId, tabLabel, "Radyo ekran karartma", "Radyo dinlerken ekran parlaklığını karartır", onOff(radioOff)) {
            onMutate("Radyo ekran karartma") { p.edit().putBoolean("radio_screen_off", radioOff).apply() }
            p.edit().putBoolean("radio_screen_off", !radioOff).apply()
        }
        val hideSec = p.getInt("controls_hide_seconds", 8).coerceIn(0, 60)
        out += IndexedSettingRow(tabId, tabLabel, "Kontrol gizleme süresi", "Oynatıcı panelinin otomatik kapanma süresi (0 = açık kalsın)", if (hideSec == 0) "Sürekli açık" else "$hideSec sn") {
            val steps = listOf(0, 5, 8, 12, 20, 30)
            val next = steps[(steps.indexOf(hideSec).coerceAtLeast(0) + 1) % steps.size]
            onMutate("Kontrol gizleme") { p.edit().putInt("controls_hide_seconds", hideSec).apply() }
            p.edit().putInt("controls_hide_seconds", next).apply()
        }
        val seekSec = p.getInt("seek_seconds", 10).coerceIn(5, 60)
        out += IndexedSettingRow(tabId, tabLabel, "İleri/geri sarma adımı", "Kumanda sol/sağ sarma süresi", "$seekSec sn") {
            val steps = listOf(5, 10, 15, 30, 60)
            val next = steps[(steps.indexOf(seekSec).coerceAtLeast(0) + 1) % steps.size]
            onMutate("Sarma adımı") { p.edit().putInt("seek_seconds", seekSec).apply() }
            p.edit().putInt("seek_seconds", next).apply()
        }
        val aspect = p.getInt("player_aspect_mode", 0).coerceIn(0, 2)
        out += IndexedSettingRow(tabId, tabLabel, "Görüntü en-boy oranı", "Video ölçekleme modu", aspectNames[aspect]) {
            onMutate("En-boy oranı") { p.edit().putInt("player_aspect_mode", aspect).apply() }
            p.edit().putInt("player_aspect_mode", (aspect + 1) % 3).apply()
        }
        val subSize = p.getFloat("subtitle_text_size", 18f).coerceIn(12f, 32f)
        out += IndexedSettingRow(tabId, tabLabel, "Altyazı boyutu", "HayPlayer gömülü altyazı yazı boyutu", "${subSize.toInt()} sp") {
            val steps = listOf(14f, 18f, 22f, 26f, 30f)
            val idx = steps.indexOfFirst { kotlin.math.abs(it - subSize) < 1.5f }.coerceAtLeast(0)
            val next = steps[(idx + 1) % steps.size]
            onMutate("Altyazı boyutu") { p.edit().putFloat("subtitle_text_size", subSize).apply() }
            p.edit().putFloat("subtitle_text_size", next).apply()
        }
        val panelPos = p.getString("info_panel_position", "left") ?: "left"
        out += IndexedSettingRow(tabId, tabLabel, "Bilgi paneli konumu", "Yayın bilgisi kartının ekrandaki hizası", when (panelPos) { "right" -> "Sağ"; "bottom" -> "Alt"; else -> "Sol" }) {
            val opts = listOf("left", "right", "bottom")
            val next = opts[(opts.indexOf(panelPos).coerceAtLeast(0) + 1) % opts.size]
            onMutate("Bilgi paneli konumu") { p.edit().putString("info_panel_position", panelPos).apply() }
            p.edit().putString("info_panel_position", next).apply()
        }
        val panelScale = p.getFloat("info_panel_scale", 1f).coerceIn(0.8f, 1.2f)
        out += IndexedSettingRow(tabId, tabLabel, "Bilgi paneli ölçeği", "Yayın bilgisi kartı boyutu", "${(panelScale * 100).toInt()}%") {
            val opts = listOf(0.8f, 0.9f, 1.0f, 1.1f, 1.2f)
            val idx = opts.indexOfFirst { kotlin.math.abs(it - panelScale) < 0.04f }.coerceAtLeast(0)
            val next = opts[(idx + 1) % opts.size]
            onMutate("Panel ölçeği") { p.edit().putFloat("info_panel_scale", panelScale).apply() }
            p.edit().putFloat("info_panel_scale", next).apply()
        }
        val profile = p.getString("remote_active_profile", "tv") ?: "tv"
        out += IndexedSettingRow(tabId, tabLabel, "Oynatıcı kumanda profili", "TV, Box, Evrensel veya Gamepad tuş profili", profile.uppercase()) {
            val opts = listOf("tv", "box", "universal", "gamepad")
            val next = opts[(opts.indexOf(profile).coerceAtLeast(0) + 1) % opts.size]
            onMutate("Kumanda profili") { p.edit().putString("remote_active_profile", profile).apply() }
            p.edit().putString("remote_active_profile", next).apply()
        }
        val longMs = p.getInt("remote_long_ms", 550).coerceIn(350, 1200)
        out += IndexedSettingRow(tabId, tabLabel, "Uzun basma algılama", "Kumandada uzun basış eşiği", "$longMs ms") {
            val opts = listOf(350, 450, 550, 700, 900, 1200)
            val next = opts[(opts.indexOf(longMs).coerceAtLeast(0) + 1) % opts.size]
            onMutate("Uzun basma eşiği") { p.edit().putInt("remote_long_ms", longMs).apply() }
            p.edit().putInt("remote_long_ms", next).apply()
        }
        val doubleMs = p.getInt("remote_double_ms", 300).coerceIn(200, 600)
        out += IndexedSettingRow(tabId, tabLabel, "Çift basma algılama", "Çift tıklama algılama penceresi", "$doubleMs ms") {
            val opts = listOf(200, 250, 300, 400, 500, 600)
            val next = opts[(opts.indexOf(doubleMs).coerceAtLeast(0) + 1) % opts.size]
            onMutate("Çift basma eşiği") { p.edit().putInt("remote_double_ms", doubleMs).apply() }
            p.edit().putInt("remote_double_ms", next).apply()
        }
        val autoDetect = p.getBoolean("remote_auto_detect", false)
        out += IndexedSettingRow(tabId, tabLabel, "Kumanda otomatik algılama", "Bağlı kumanda veya gamepad profilini otomatik seçer", onOff(autoDetect)) {
            onMutate("Otomatik algılama") { p.edit().putBoolean("remote_auto_detect", autoDetect).apply() }
            p.edit().putBoolean("remote_auto_detect", !autoDetect).apply()
        }
        val joyEnabled = p.getBoolean("remote_joystick_enabled", true)
        out += IndexedSettingRow(tabId, tabLabel, "Gamepad analog çubuk", "Analog çubukla kanal ve menü gezinmesini açar", onOff(joyEnabled)) {
            onMutate("Gamepad çubuğu") { p.edit().putBoolean("remote_joystick_enabled", joyEnabled).apply() }
            p.edit().putBoolean("remote_joystick_enabled", !joyEnabled).apply()
        }
        val joyThresh = p.getFloat("remote_joystick_threshold", 0.60f).coerceIn(0.40f, 0.85f)
        out += IndexedSettingRow(tabId, tabLabel, "Gamepad ölü bölge eşiği", "Yanlış hareketleri önlemek için analog hassasiyet eşiği", "${(joyThresh * 100).toInt()}%") {
            val opts = listOf(0.40f, 0.50f, 0.60f, 0.70f, 0.85f)
            val idx = opts.indexOfFirst { kotlin.math.abs(it - joyThresh) < 0.04f }.coerceAtLeast(0)
            val next = opts[(idx + 1) % opts.size]
            onMutate("Analog eşiği") { p.edit().putFloat("remote_joystick_threshold", joyThresh).apply() }
            p.edit().putFloat("remote_joystick_threshold", next).apply()
        }
        return out
    }
}
