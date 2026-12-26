import unittest
from pathlib import Path
class PlayerCategoryBug(unittest.TestCase):
    def test_provider_composite_groups_are_not_added_as_duplicate_categories(self):
        s=Path('app/src/main/java/com/hayalos/launcher/HayTvPlayer.kt').read_text()
        self.assertIn('HayTvLiveCategoryPolicy.catalogKeys(entry.group)',s)
        self.assertNotIn('keys.addAll(matched)\n                if (matched.isEmpty()) keys.add("Diğer")\n                keys.add(entry.group.trim())',s)
    def test_prism_side_mode_panel_reserves_actual_category_rail_and_footer(self):
        s=Path('app/src/main/java/com/hayalos/launcher/HayTvPlayer.kt').read_text()
        self.assertIn('HayTvPrismGeometry.sideHeight(',s)
        self.assertIn('heightIn(max = prismModeHeight)',s)
        self.assertIn('HayTvPrismGeometry.CATEGORY_HEIGHT.dp',s)
    def test_real_channel_logo_is_inset_in_prism_poster(self):
        s=Path('app/src/main/java/com/hayalos/launcher/HayTvPlayer.kt').read_text()
        self.assertIn('Modifier.fillMaxWidth(.82f).fillMaxHeight(.68f).align(Alignment.TopCenter)',s)
if __name__=='__main__':unittest.main()
