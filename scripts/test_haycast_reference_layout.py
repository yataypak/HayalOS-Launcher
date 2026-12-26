import unittest
from pathlib import Path
class ReferenceRemoteContract(unittest.TestCase):
    def test_remote_repositions_real_controls_not_duplicate_markup(self):
        s=Path("haycast-pwa/index.html").read_text()
        for token in ("function arrangeReferenceControls(","reference-orbit-nav","reference-mosaic-grid","reference-frost-side","reference-shortcuts","refControlMoves","referenceMosaicMode"):
            self.assertIn(token,s)
        self.assertIn("marker.replaceWith(node)",s)
        self.assertIn("arrangeReferenceControls(shell,name)",s)
    def test_real_browser_asserts_distinct_primary_regions(self):
        s=Path("scripts/test_haycast_browser.py").read_text()
        self.assertIn("reference-orbit-nav",s)
        self.assertIn("reference-mosaic-grid",s)
        self.assertIn("reference-frost-side",s)
if __name__=="__main__":unittest.main()
