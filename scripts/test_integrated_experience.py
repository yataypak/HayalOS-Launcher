"""Cross-component integration guard, run on the final combined checkout."""
from pathlib import Path
import re, unittest
D=Path("app/src/main/java/com/hayalos/launcher")
class IntegratedExperienceTests(unittest.TestCase):
    def test_every_help_category_has_a_real_section(self):
        content=(D/"HayalInformationContent.kt").read_text()
        categories=re.search(r'val categories = listOf\(([^\n]*)\)',content)
        self.assertIsNotNone(categories)
        names=set(re.findall(r'"([^"]+)"',categories[1]))-{"Tümü"}
        actual=set(re.findall(r'GuideSection\("[^"]+", "([^"]+)"',content))
        self.assertEqual(names,actual)
    def test_diagnostic_share_is_preview_only_across_entry_points(self):
        for file in ("Pages.kt","Perf.kt","UpdateCenter.kt"):
            self.assertNotIn("HayalDiagnostics.createShareIntent", (D/file).read_text(),file)
        preview=(D/"HayalInformationUi.kt").read_text()
        self.assertIn("confirmButton = { TextButton(enabled = reviewed",preview)
        self.assertIn("createShareIntent(context, report)",preview)
    def test_promotion_uses_real_theme_catalog_and_official_links(self):
        ui=(D/"HayalInformationUi.kt").read_text()
        self.assertIn('Themes.forEach { item ->',ui)
        self.assertIn('about-theme-',ui)
        self.assertIn('HayalInformationContent.PROMOTION',ui)
        self.assertIn('HayalInformationContent.PWA',ui)
        self.assertIn('Doğrulanmış ekran galerisi',ui)
        promo=Path("docs/promotion/index.html").read_text()
        self.assertEqual(20,promo.count('<article class="theme">'))
        self.assertEqual(8,promo.count('<article class="shot">'))
        for path in re.findall(r'(?:src|data-src)="(assets/[^"]+)"',promo):
            self.assertTrue((Path("docs/promotion")/path).is_file(),path)
    def test_legacy_remote_url_uses_one_canonical_pwa(self):
        remote=(D/"HayTvPhoneRemote.kt").read_text()
        self.assertIn('path == "/" || path == "/legacy"',remote)
        self.assertIn('addHeader("Location", "/haycast/?pair=1")',remote)
        self.assertNotIn("private fun remotePage(", remote)
if __name__=="__main__": unittest.main()
