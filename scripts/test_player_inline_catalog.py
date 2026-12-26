import unittest
from pathlib import Path

CODE = Path('app/src/main/java/com/hayalos/launcher/HayTvPlayer.kt')
HOME = Path('app/src/main/java/com/hayalos/launcher/TvHome.kt')

class InlineCatalogContract(unittest.TestCase):
    def test_categories_are_inline_next_to_catalog_in_every_panel(self):
        s=CODE.read_text()
        for placement in ('atlas','signature','prism','nova','ivory','bottom','side'):
            self.assertIn('"'+placement+'"',s)
        self.assertIn('private fun ReferenceInlineCategories(',s)
        self.assertIn('hayplayer_inline_categories_',s)
        self.assertIn('hayplayer_inline_category_',s)
        self.assertIn('hayplayer_channel_',s)
    def test_reference_home_preserves_three_primary_shelves_in_visible_viewport(self):
        s=HOME.read_text()
        self.assertIn('classicReferenceCompact',s)
        self.assertIn('referenceClassicShelfHeight',s)

if __name__=='__main__': unittest.main()
