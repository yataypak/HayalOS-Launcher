import unittest
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SRC = ROOT / "app/src/main/java/com/hayalos/launcher"
ANDROID = "{http://schemas.android.com/apk/res/android}"

class AmbientGalleryIntegration(unittest.TestCase):
    def test_system_dream_registered_with_system_only_bind(self):
        manifest = ET.parse(ROOT / "app/src/main/AndroidManifest.xml")
        service = manifest.find(".//service[@%sname='.HayalGalleryDreamService']" % ANDROID)
        self.assertIsNotNone(service, "Android has no HayalOS system dream")
        self.assertEqual(service.get(ANDROID+"permission"), "android.permission.BIND_DREAM_SERVICE")
        self.assertEqual(service.find("intent-filter/action").get(ANDROID+"name"), "android.service.dreams.DreamService")

    def test_manual_gallery_and_settings_entry(self):
        self.assertIn('"ambient_gallery" -> AmbientGallerySettingsPage', (SRC/"MainActivity.kt").read_text())
        self.assertIn('ui.go("ambient_gallery")', (SRC/"Pages.kt").read_text())
        self.assertIn('AmbientGallerySettingsPage', (SRC/"PersonalizationCenter.kt").read_text())
        self.assertIn('AmbientGalleryActivity::class.java', (SRC/"AmbientGallerySettings.kt").read_text())

    def test_native_gallery_has_real_lifecycle_and_local_photo_selection(self):
        renderer = (SRC/"AmbientGallery.kt").read_text()
        settings = (SRC/"AmbientGallerySettings.kt").read_text()
        self.assertIn("onDreamingStarted", renderer)
        self.assertIn("onDreamingStopped", renderer)
        self.assertIn("onDetachedFromWindow", renderer)
        self.assertIn("inSampleSize", renderer)
        self.assertIn("OpenMultipleDocuments", settings)
        self.assertIn("takePersistableUriPermission", renderer)

if __name__ == "__main__":
    unittest.main()
