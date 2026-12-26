import unittest, hashlib, json
from pathlib import Path
D=Path("app/src/main/java/com/hayalos/launcher")
REF=Path("docs/promotion/approved-html")
class ApprovedHtmlThemes(unittest.TestCase):
    def test_frozen_source_and_native_modules(self):
        rows=json.loads((REF/"manifest.json").read_text())
        self.assertEqual(len(rows),6)
        for row in rows:
            self.assertEqual(hashlib.sha256((REF/row["file"]).read_bytes()).hexdigest(),row["sha256"])
            for name in ("Themes.kt","PremiumHomeLayout.kt","HayBookThemeLayout.kt","HayCastApprovedLayout.kt","HayTvApprovedPlayerPolicy.kt","ReferenceSettingsLanding.kt"):
                self.assertIn(row["id"],(D/name).read_text(),name)
            self.assertIn(row["title"],(D/"Themes.kt").read_text())
    def test_real_native_home_regions(self):
        code=(D/"ApprovedHtmlHome.kt").read_text()
        for layout in ("ECLIPSE","TERRA","GOLD_AURORA","SKY","NEON","THEATER"):
            self.assertIn("PremiumHomeLayout."+layout,code)
        self.assertIn("hero()",code)
        self.assertIn("catalog()",code)
        self.assertIn("radio()",code)
        self.assertIn("apps()",code)
if __name__=="__main__":unittest.main()
