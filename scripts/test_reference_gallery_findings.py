import unittest
from pathlib import Path
B=Path("app/src/main/java/com/hayalos/launcher")
class ReferenceGalleryFindings(unittest.TestCase):
    def test_tv_module_card_is_independent_of_classic_channel_shelf(self):
        s=(B/"TvHome.kt").read_text()
        start=s.index("val premiumShortcuts = buildList")
        end=s.index("val shortcutTile",start)
        self.assertNotIn('sections.visible("channels")',s[start:end])
        self.assertIn('TopNavButtonPrefs.visible(context, "tv")',s[start:end])
    def test_ivory_has_left_status_even_without_selected_book(self):
        s=(B/"HayBookPage.kt").read_text()
        self.assertIn('haybook-reference-reading-sidebar',s)
        self.assertIn('Henüz okumaya başlamadın',s)
        self.assertNotIn('&&!drawerOpen&&book!=null',s)
        self.assertIn('posterCardHeight',(B/"HayBookReferenceShelves.kt").read_text())
    def test_cast_has_real_seven_card_dashboard_and_device_storage_sections(self):
        s=(B/"HayCastApprovedLayout.kt").read_text()
        for tag in ("haycast-reference-seven-actions","haycast-reference-storage","haycast-reference-devices","haycast-reference-quick"):
            self.assertIn(tag,s)
        p=(B/"PhoneEditCenter.kt").read_text()
        self.assertIn('StatFs(',p);self.assertIn('recordAnchor.bringIntoView()',p)
if __name__=="__main__":unittest.main()
