import unittest
from pathlib import Path
class NavigationReferenceTest(unittest.TestCase):
    def test_signature_has_its_own_sidebar_items_and_nova_has_live_tv(self):
        s=Path("app/src/main/java/com/hayalos/launcher/TvHome.kt").read_text()
        self.assertIn("premium-home-web-signature-nav",s)
        self.assertIn('Triple("live","Canlı TV",Icons.Rounded.LiveTv)',s)
        self.assertIn('Triple("radio","HayRadyo",Icons.Rounded.Radio)',s)
    def test_ivory_brand_and_vertical_icon_labels(self):
        s=Path("app/src/main/java/com/hayalos/launcher/TvHome.kt").read_text()
        self.assertIn("premium-home-ivory-brand",s)
        self.assertIn("premium-home-ivory-nav-icon",s)
if __name__=="__main__":unittest.main()
