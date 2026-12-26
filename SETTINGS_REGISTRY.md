# HayalOS Launcher — Ayarlar Kayıt Defteri (SETTINGS_REGISTRY)

Bu tablo Ayarlar Merkezi ve genişletilmiş katalog için Android ekran testinin beklediği satır sayılarını gösterir.

> [SettingsScreenAuditTest.kt](app/src/androidTest/java/com/hayalos/launcher/SettingsScreenAuditTest.kt) içinde 18 sekme için toplam **610 satır** denetlenir. Gizli uygulamalar ve yedekler gibi değişken kayıtlar cihazdaki sayıyı etkileyebilir.

---

## Genel özet ve sekme dağılımı

| Sekme ID | Ana Grup | Alt Kategori | Satır Sayısı | Kaynak Dosya | Birincil Depo / Mekanizma |
| ---: | --- | --- | ---: | --- | --- |
| 1 | Görünüm ve kişiselleştirme | Görünüm | 12 | `Pages.kt`, `Model.kt` | `hayalos_v2` |
| 2 | Görünüm ve kişiselleştirme | Ana ekran | 7 | `Pages.kt`, `Model.kt` | `hayalos_v2`, `hayalos_unified_home` |
| 19 | Görünüm ve kişiselleştirme | **Üst menü ve ikonlar** | **179** | `HayalSettingsCatalog.kt`, `TvHome.kt`, `TopIconAppearance.kt` | `hayalos_top_nav_buttons`, `hayalos_top_menu_buttons`, `hayalos_top_menu_frame`, `hayalos_top_icon_appearance` |
| 20 | Görünüm ve kişiselleştirme | **Raflar ve kartlar** | **225** | `HayalSettingsCatalog.kt`, `UnifiedHomeTheme.kt`, `TopIconAppearance.kt` | `hayalos_unified_home`, `hayalos_shelf_title_appearance` |
| 3 | Görünüm ve kişiselleştirme | Widget'ler | 19 | `Pages.kt`, `StudioHome.kt` | `hayalos_v2`, `WidgetLayoutState` (`HayalWidgetKeys`) |
| 5 | Görünüm ve kişiselleştirme | Dock | 24 | `Pages.kt`, `Model.kt`, `Widgets.kt` | `hayalos_v2`, `hayalos_dock_appearance` |
| 6 | Görünüm ve kişiselleştirme | Akıllı sahneler | 13 | `Pages.kt`, `Model.kt` | `hayalos_v2` |
| 4 | Uygulama yönetimi | Uygulamalar | 16 (+ gizli uygulamalar) | `Pages.kt`, `Model.kt` | `hayalos_v2` |
| 8 | Kumanda ve medya | Kumanda | 10 | `Pages.kt`, `FocusAppearance.kt` | `hayalos_remote_focus`, `advanced` |
| 9 | Kumanda ve medya | Ses ve medya | 8 | `Pages.kt`, `Advanced.kt` | `advanced` / Android `AudioManager` |
| 21 | Kumanda ve medya | **HayPlayer ve oynatma** | **15** | `HayalSettingsCatalog.kt`, `HayTvPlayer.kt` | `haytv_player` |
| 7 | Güvenlik ve gizlilik | Profiller ve güvenlik | 14 (2 + 12 çocuk kategorisi) | `Pages.kt`, `Advanced.kt` | `advanced` |
| 10 | Güvenlik ve gizlilik | Bildirim ve izin merkezi | 12 | `Pages.kt`, `NotificationUi.kt` | `hayalos_notifications`, `SystemAccessHelper` |
| 16 | Bağlantı ve aksesuarlar | Aksesuarlar | 5 | `Pages.kt` | Android Bluetooth / klavye / USB / HDMI / altyazı yöneticisi |
| 12 | Sistem ve bakım | Güncellemeler | 6 | `Pages.kt`, `HayalUpdateManager.kt` | `hayalos_update` |
| 13 | Sistem ve bakım | Yedekleme | 17 | `Pages.kt`, `HayalCloudBackup.kt` | `hayalos_backup_options`, `HayalDriveClient` |
| 14 | Sistem ve bakım | Sistem | 26 | `Pages.kt`, `HayalComponents.kt`, `HayalDiagnostics.kt` | `hayalos_v2`, Android `Settings.ACTION_*` |
| 18 | Cihaz bağlantısı | HayCast • Sistem Bağlantıları | 2 | `Pages.kt`, `PhoneEditCenter.kt` | `HayCast` eşleştirme deposu |
| — | **Toplam (ekran testi)** | **18 sekme (tümü dolu)** | **610** | — | — |

---

## Sekme 19 — Üst menü ve ikonlar (179 gerçek ayar)

**Kaynak:** `app/src/main/java/com/hayalos/launcher/HayalSettingsCatalog.kt` (`topMenuAndIconRows`)

### A. Üst gezinme düğme görünürlüğü (6 ayar)
- **Depo:** `hayalos_top_nav_buttons` (`TopNavButtonPrefs`)
- **Anahtarlar:** `home`, `tv` (HayPlayer), `haybook` (HayBook), `haycast`, `apps`, `search`
- **Değer aralığı:** `Boolean` (`Açık` / `Kapalı`)

### B. Üst durum düğme görünürlüğü (5 ayar)
- **Depo:** `hayalos_top_menu_buttons` (`TopMenuButtonPrefs`)
- **Anahtarlar:** `weather`, `prayer`, `adhan`, `clock`, `qr`
- **Değer aralığı:** `Boolean` (`Açık` / `Kapalı`)

### C. Üst menü çerçevesi (14 ayar)
- **Depo:** `hayalos_top_menu_frame` (`TopMenuFramePrefs` / `TopMenuFrameAppearance`)
- **Özellikler:**
  - `background` (Boolean), `outline` (Boolean), `shadow` (Boolean), `glow` (Boolean)
  - `radius` (0..4), `opacity` (0..4), `outlineWidth` (0..3 → 1..4 dp), `shape` (0..5)
  - `backgroundColor` (0..10), `outlineColor` (0..10), `gradientStyle` (0..4)
  - `widthScale` (0..4), `heightScale` (0..4), `imageOverlay` (0..4)

### D. 11 üst ikon × 14 görünüm özelliği (154 ayar)
- **Depo:** `hayalos_top_icon_appearance` (`TopIconAppearancePrefs` / `TopIconAppearance`)
- **İkonlar (11):** `home`, `tv`, `haybook`, `haycast`, `apps`, `search`, `weather`, `prayer`, `adhan`, `clock`, `qr`
- **Her ikon için 14 özellik:**
  - `shape` (0..5: Daire, Yumuşak, Düz, Kesik, Kare, Hap)
  - `color` (0..10: Tema + 10 renk)
  - `size` (0..6: Çok küçük .. En büyük)
  - `ring` (Boolean)
  - `iconBackground` (Boolean)
  - `backgroundColor` (0..10)
  - `backgroundOpacity` (0..5: 6 kademe)
  - `outline` (Boolean)
  - `outlineColor` (0..10)
  - `outlineWidth` (0..4 dp)
  - `shadow` (Boolean)
  - `iconStyle` (0..3: Standart, Dolu, İnce, Konturlu)
  - `iconOnly` (Boolean)
  - `labelVisible` (Boolean)

---

## Sekme 20 — Raflar ve kartlar (225 gerçek ayar)

**Kaynak:** `app/src/main/java/com/hayalos/launcher/HayalSettingsCatalog.kt` (`shelvesAndCardRows`)

### A. Ana ekran bölüm görünürlüğü (12 ayar)
- **Depo:** `hayalos_unified_home` (`UnifiedHomeSections`, tema kimliği kapsamlı)
- **Bölümler:** `top`, `poster`, `continue`, `movies`, `series`, `channels`, `favorite_tv`, `favorite_radio`, `radio`, `widgets`, `catalog_permission`, `dock`
- **Değer aralığı:** `Boolean` (`Açık` / `Kapalı`)

### B. Ana ekran bölüm yüksekliği/boyutu (10 ayar)
- **Depo:** `hayalos_unified_home` (`UnifiedHomeSections.sizePercent`)
- **Bölümler:** `widgets` ve `catalog_permission` hariç 10 bölüm
- **Değer aralığı:** `%80` – `%120` (10'ar adım)

### C. 6 medya rafı × 30 başlık/kategori/kart görünüm özelliği (180 ayar)
- **Depo:** `hayalos_shelf_title_appearance` (`ShelfTitleAppearancePrefs` / `ShelfTitleAppearance`)
- **Raflar (6):** `movies`, `series`, `channels`, `favorite_tv`, `favorite_radio`, `radio`
- **Her raf için 30 özellik:**
  - `background`, `outline`, `iconBackground`, `showCategoryDots`, `categoryBackground`, `categoryOutline`, `cardOverlay`, `cardOutline` (Boolean)
  - `radius`, `opacity`, `categoryRadius`, `cardRadius` (0..4)
  - `accent`, `categoryColor`, `cardColor` (-1..9: Tema + 10 renk)
  - `titleTextColor`, `iconColor`, `categoryTextColor`, `cardTextColor` (0..9)
  - `titleIcon` (-1..7: Otomatik + 8 simge)
  - `railWidth`, `cardWidth`, `cardHeight`, `categoryHeight`, `titleSize`, `iconSize`, `categoryTextSize`, `cardTextSize`, `cardGap` (0..4)
  - `fontFamily` (0..4: Varsayılan, Sans-Serif, Serif, Monospace, El yazısı)

### D. Raf sıralaması ve devam kartı (23 ayar)
- 7 adet taşınabilir raf sıralama satırı.
- İzlemeye Devam Et için `ContinueShelfPrefs` üzerinden gerçek 16 kart ve başlık ayarı.

---

## Sekme 21 — HayPlayer ve oynatma (15 gerçek ayar)

**Kaynak:** `app/src/main/java/com/hayalos/launcher/HayalSettingsCatalog.kt` (`hayPlayerRows`)  
**Depo:** `haytv_player` (`SharedPreferences`)

| Anahtar | Tür | Varsayılan | Aralık / Seçenekler |
| --- | --- | --- | --- |
| Tema kapsamlı arayüz seçimi | String | Tema varsayılanı | Tema düzeni, Klasik, Cinema Glass, Canlı Merkez |
| `start_with_favorites` | Boolean | `false` | Açık / Kapalı |
| `radio_screen_off` | Boolean | `false` | Açık / Kapalı |
| `controls_hide_seconds` | Int | `8` | `0` (sürekli açık), `5`, `8`, `12`, `20`, `30` sn |
| `seek_seconds` | Int | `10` | `5`, `10`, `15`, `30`, `60` sn |
| `player_aspect_mode` | Int | `0` | `0` Sığdır, `1` Kırp, `2` Genişlet |
| `subtitle_text_size` | Float | `18f` | `14f`, `18f`, `22f`, `26f`, `30f` sp |
| `info_panel_position` | String | `"left"` | `"left"`, `"right"`, `"bottom"` |
| `info_panel_scale` | Float | `1.0f` | `0.8f`, `0.9f`, `1.0f`, `1.1f`, `1.2f` |
| `remote_active_profile` | String | `"tv"` | `"tv"`, `"box"`, `"universal"`, `"gamepad"` |
| `remote_long_ms` | Int | `550` | `350`, `450`, `550`, `700`, `900`, `1200` ms |
| `remote_double_ms` | Int | `300` | `200`, `250`, `300`, `400`, `500`, `600` ms |
| `remote_auto_detect` | Boolean | `false` | Açık / Kapalı |
| `remote_joystick_enabled` | Boolean | `true` | Açık / Kapalı |
| `remote_joystick_threshold` | Float | `0.60f` | `0.40f`, `0.50f`, `0.60f`, `0.70f`, `0.85f` |

---

## Arama, sayım ve geri alma (Undo) davranışı

- **Ayar sayacı:** `SettingsPage` içindeki `tabCountMap` her ana grup ve alt kategori üzerinde gerçek satır sayısını gösterir; üst başlıkta toplam **`$totalIndexedCount gerçek ayar`** yer alır.
- **Görünüm alt alan filtresi:** Üst menü ayarları düğme görünürlüğü, çerçeve ve her bir ikon olarak; raf ayarları görünürlük/boyut, sıralama ve her rafın görünümü olarak ayrılır. Filtre satır eklemez veya gizli ayar oluşturmaz. Dock sekmesine mevcut gerçek renk, etiket boyutu ve kenarlık tercihleri (6 satır) eklenmiştir.
- **Kategoriler arası genel arama:** Arama kutusu boşken yalnızca aktif sekmenin satırları oluşturulur (düşük RAM performansı korunur). Arama metni girildiğinde `rowsForTab(tabId)` üzerinden görünür alt kategorilerin tamamı taranır (dinamik satırlar dahil; üç katalog sekmesinde 179 + 225 + 15 = 419 satır); başka sekmeden eşleşen sonuçlar **`[Sekme Adı] ...`** önekiyle listelenir ve tıklandığında ilgili ayar satırına gidilir ve odaklanır; işlem kullanıcı satırı seçtiğinde yürütülür. Arama aktifken kumandada **Geri** tuşu önce aramayı temizler.
- **Geri alma (`SettingsUndoStack`):** Katalog sekmelerindeki ve uzun basışlı **`UnifiedHomeEditor`** (14 kategori, 12 bileşen hedefi) içindeki her değişiklik gerçek geri alma geri çağrısıyla kaydedilir.
- **Düzenleyici ↔ Ayarlar eşliği:** `UnifiedHomeEditor.kt` doğrudan `TopMenuFramePrefs`, `TopIconAppearancePrefs`, `ShelfTitleAppearancePrefs`, `UnifiedHomeSections` ve `hayalos_v2` depolarını okur/yazar; iki ayrı kopya ayar yoktur.

---

## İlgili kaynak depoları

- `hayalos_v2` (`Model.kt`)
- `hayalos_top_nav_buttons` / `hayalos_top_menu_buttons` (`TvHome.kt`)
- `hayalos_top_menu_frame` / `hayalos_top_icon_appearance` / `hayalos_shelf_title_appearance` / `hayalos_theme_element_appearance` (`TopIconAppearance.kt`)
- `hayalos_unified_home` (`UnifiedHomeTheme.kt`)
- `hayalos_dock_appearance` (`Widgets.kt`)
- `hayalos_remote_focus` (`FocusAppearance.kt`)
- `hayalos_notifications` (`NotificationUi.kt`)
- `hayalos_backup_options` (`HayalCloudBackup.kt`)
- `hayalos_update` (`HayalUpdateManager.kt`)
- `haytv_player` (`HayTvPlayer.kt` / `Iptv.kt`)
- `hayalos_settings_center` (`SettingsCenterHelpers.kt`)
- `hayal_component_queue` (`HayalComponentMetadata.kt`)
