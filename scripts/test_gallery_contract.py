"""Verify the real capture/installation contract without fabricating screenshots."""
from pathlib import Path
import unittest
class GalleryContractTest(unittest.TestCase):
    def test_readme_has_single_managed_gallery(self):
        source=Path("README.md").read_text()
        self.assertEqual(source.count("<!-- gallery-start -->"),1)
        self.assertEqual(source.count("<!-- gallery-end -->"),1)
    def test_capture_and_installer_share_section_manifest(self):
        import gallery_catalog as c
        for name in ("about","contact","updates","health","control","ambient","themes","wallpaper","hayplayer","haybook","haycast"):
            self.assertIn(name,c.required_screens("tv"))
            self.assertIn(name,c.required_screens("phone"))
        self.assertEqual(len(c.TV_THEME_NAMES),19)  # main layout is already captured as home
        for theme_id,_ in c.TV_THEME_NAMES:
            for section in ("hayplayer","haybook","haycast"):
                self.assertIn("theme-"+theme_id.removeprefix("skin-")+"-"+section,c.required_screens("tv"))
        self.assertIn("pwa-ivory-lounge",c.required_screens("phone"))
        self.assertNotIn("pwa",c.required_screens("tv"))
        self.assertEqual(len(c.required_screens("tv")),len(set(c.required_screens("tv"))))
        self.assertIn("from gallery_catalog import",Path("scripts/install_gallery.py").read_text())
        self.assertIn("from gallery_catalog import",Path("scripts/capture-app-screenshots.py").read_text())
    def test_install_verifies_before_update_and_keeps_source_provenance(self):
        s=Path("scripts/install_gallery.py").read_text()
        self.assertIn('validate_capture_set',s)
        self.assertIn('apk_sha256',s)
        self.assertIn('sha256',s)
        self.assertIn("gallery-start",s)

class GalleryValidationTest(unittest.TestCase):
    def test_incomplete_capture_does_not_validate(self):
        import tempfile,json
        from install_gallery import validate_capture_set
        with tempfile.TemporaryDirectory() as d:
            root=Path(d)
            (root/"gallery-tv").mkdir()
            (root/"gallery-tv/screenshots.json").write_text("[]")
            with self.assertRaisesRegex(ValueError,"Eksik"):
                validate_capture_set(root,"a"*40)

if __name__=="__main__": unittest.main()
