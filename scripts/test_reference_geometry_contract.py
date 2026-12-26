import unittest
from pathlib import Path
B=Path("app/src/main/java/com/hayalos/launcher")
class GeometryContract(unittest.TestCase):
    def test_layout_budget_is_calculated_from_real_viewport(self):
        self.assertIn("fun referenceHeightFraction(",(B/"PremiumHomeLayout.kt").read_text())
        self.assertIn("premiumLayout.referenceHeightFraction", (B/"TvHome.kt").read_text())
    def test_showcase_has_compact_real_app_icons(self):
        self.assertIn("referenceCompact = premiumLayout.showcase",(B/"TvHome.kt").read_text())
        self.assertIn("if (referenceCompact) 30.dp else 82.dp",(B/"Widgets.kt").read_text())
    def test_geometry_instrumentation_compares_bounds(self):
        t=Path("app/src/androidTest/java/com/hayalos/launcher/PremiumHomeDashboardTest.kt").read_text()
        self.assertIn("boundsInRoot",t)
        self.assertIn("assertReferenceOrder",t)
if __name__=="__main__":unittest.main()
