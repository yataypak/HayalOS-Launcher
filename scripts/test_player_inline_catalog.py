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
    def test_prism_has_distinct_card_and_channel_semantic_nodes(self):
        s=CODE.read_text()
        self.assertIn('Box(Modifier.fillMaxSize().testTag("hayplayer_prism_card"))',s)
        self.assertNotIn('Box(cardModifier.testTag("hayplayer_prism_card"))',s)
    def test_live_guide_is_compact_except_signature_program_column(self):
        s=CODE.read_text()
        self.assertIn('ReferenceCompactLiveGuide(',s)
        self.assertIn('hayplayer_compact_live_guide',s)
    def test_reference_home_preserves_three_primary_shelves_in_visible_viewport(self):
        s=HOME.read_text()
        self.assertIn('classicReferenceCompact',s)
        self.assertIn('referenceClassicShelfHeight',s)

if __name__=='__main__': unittest.main()
