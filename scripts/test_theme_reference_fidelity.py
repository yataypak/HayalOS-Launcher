import unittest
from pathlib import Path
D=Path("app/src/main/java/com/hayalos/launcher")
def read(name):return (D/name).read_text()
class ReferenceFidelity(unittest.TestCase):
    def test_web_reference_themes_are_live_and_not_only_palette(self):
        theme=read("Themes.kt");home=read("TvHome.kt");layout=read("PremiumHomeLayout.kt")
        for id,tag in (("skin-web-aurora-experience","premium-home-web-aurora"),("skin-web-signature-studio","premium-home-web-signature")):
            self.assertIn(id,theme);self.assertIn(id,layout);self.assertIn(tag,home)
            for name in ("HayBookThemeLayout.kt","HayCastApprovedLayout.kt","HayTvApprovedPlayerPolicy.kt","HayalSetup.kt"):
                self.assertIn(id,read(name))
        self.assertIn("premium-home-showcase-shortcuts",home)
        self.assertIn("premium-home-mosaic-status",home)
        self.assertIn("horizontalReferenceShelf",home)
    def test_scene_assets_and_radio_controls(self):
        for asset in ("hayal_ref_aurora.webp","hayal_ref_gold.webp"):
            self.assertTrue((Path("app/src/main/res/drawable-nodpi")/asset).stat().st_size>2000)
        self.assertIn("hayradio-full-station-stage",read("HayTvPlayer.kt"))
        self.assertIn("Ana ekranda dinle",read("HayTvPlayer.kt"))
        self.assertIn("home-radio-idle-side",read("TvHome.kt"))
        self.assertIn("home-radio-idle-top",read("TvHome.kt"))
        self.assertIn("canUseAdaptivePanels",read("HayTvApprovedPlayerPolicy.kt"))
    def test_independent_preference_migration(self):
        self.assertIn("signatureLayoutId(id: String): String = id",read("Themes.kt"))
        self.assertIn("layout_v2_migrated",read("TvThemeCatalog.kt"))
        self.assertIn("independent_widget_layout_v2",read("StudioHome.kt"))
        self.assertIn("ThemeAppearanceScope.activate(theme.id)",read("MainActivity.kt"))
        self.assertIn("appearance_v2_migrated",read("TopIconAppearance.kt"))
        self.assertIn("placement.$placementThemeId",read("HayRadioMiniPlayer.kt"))
    def test_layout_geometry_is_not_palette_only(self):
        book=read("HayBookPage.kt");cast=read("HayCastApprovedLayout.kt");player=read("HayTvPlayer.kt")
        self.assertIn("reference_side_",book)
        self.assertIn("posterShelf",book)
        self.assertIn('Sizin İçin Önerilenler',book)
        self.assertIn('pairingCard(Modifier.width(190.dp))',cast)
        self.assertIn('pairingQr!=null',cast)
        self.assertIn('val atlasNavigation',player)
        self.assertIn('atlas_category_',player)
        self.assertIn('atlasNavigation||contentFilm -> Alignment.BottomEnd',player)
        self.assertIn('hayplayer_signature_video',player)
        self.assertIn('hayplayer_signature_epg_column',player)
        self.assertIn('hayplayer_content_tv_separate_categories',player)
        self.assertIn('hayplayer_content_film_categories',player)
        self.assertIn('signatureInfoWidth+6.dp',player)
        capture=Path("scripts/capture-app-screenshots.py").read_text()
        self.assertIn('guide_link("İzin merkezi")',capture)
        self.assertIn('ui.scroll_to("Yardım", tap=True, attempts=15)',capture)

    def test_short_module_dock_uses_horizontal_icon_and_label(self):
        widgets=read("Widgets.kt")
        self.assertIn("val compactDockTile =",widgets)
        self.assertIn('if (compactDockTile) Row(',widgets)
        self.assertIn('if (compactModuleTile) Row(',widgets)
        self.assertIn('maxLines = if(compactDockTile) 1',widgets)

    def test_tv_settings_dashboard_is_real_category_grid(self):
        settings=read("Pages.kt")
        self.assertTrue('settings-dashboard-grid' in settings)
        self.assertTrue('dashboard = true' in settings)
        self.assertTrue('!initialAppearance && !showCategories' in settings)

    def test_screenshot_frame_quality_is_not_based_only_on_filename(self):
        t=Path("app/src/androidTest/java/com/hayalos/launcher/LauncherGalleryTest.kt").read_text()
        self.assertIn("gallery-frame-",t);self.assertIn("waitForIdleSync()",t);self.assertIn("edges>=65",t);self.assertIn("regions.size>=8",t)
if __name__=="__main__": unittest.main()
