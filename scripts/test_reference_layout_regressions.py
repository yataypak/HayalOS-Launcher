import unittest
from pathlib import Path
BASE=Path("app/src/main/java/com/hayalos/launcher")
TEST=Path("app/src/androidTest/java/com/hayalos/launcher")
def source(name):return (BASE/name).read_text()
class ReferenceLayoutRegressions(unittest.TestCase):
    def test_default_shelves_are_reference_specific_and_do_not_render_classic_rails_by_default(self):
        self.assertIn("fun referenceShelfDefault(",source("PremiumHomeLayout.kt"))
        self.assertIn("referenceShelfDefault(key)",source("TvThemeCatalog.kt"))
        self.assertIn("premium-home-reference-quick-links",source("TvHome.kt"))
    def test_app_dock_has_real_emulator_apps_and_theme_defaults(self):
        gallery=(TEST/"LauncherGalleryTest.kt").read_text()
        self.assertIn("loadApps(context)",gallery)
        self.assertIn("dockOrientation(Themes[index].id)",gallery)
        self.assertIn("CustomHomeShelfPreferences.save(context",gallery)
    def test_external_radio_is_not_blocked_by_builtin_consent(self):
        player=source("HayTvPlayer.kt")
        guard=player.index("if (!HayTvRadioDirectoryPolicy.shouldLoad(")
        self.assertGreater(player.index("HayTvSourceConsent.builtInAllowed(context,radioSource)",guard),guard)
    def test_reference_radio_and_controls_have_separate_bytecode_boundaries(self):
        player=source("HayTvPlayer.kt")
        self.assertIn("private fun HayTvRadioStationStage(",player)
        self.assertIn("HayTvUiSection { // Player navigation and information",player)
        self.assertIn("HayTvUiSection { // Player transport",player)
    def test_book_has_content_first_if_history_is_empty(self):
        book=source("HayBookPage.kt")
        self.assertIn("val recommendationsFirst",book)
        self.assertIn("bookLayout.posterShelf || history.isEmpty()",book)
if __name__=="__main__": unittest.main()
