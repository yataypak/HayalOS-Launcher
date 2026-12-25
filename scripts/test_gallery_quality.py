import unittest
from PIL import Image, ImageDraw
from gallery_quality import visually_duplicate

class GalleryQualityTest(unittest.TestCase):
    def test_small_status_change_does_not_count_as_a_new_screen(self):
        home = Image.new("RGB", (1440, 810), "navy")
        ImageDraw.Draw(home).rectangle((50, 50, 600, 300), fill="gold")
        mislabeled_control = home.copy()
        ImageDraw.Draw(mislabeled_control).rectangle((10, 10, 30, 20), fill="white")
        self.assertTrue(visually_duplicate(home, mislabeled_control))
        self.assertFalse(visually_duplicate(home, Image.new("RGB", home.size, "green")))

    def test_real_content_change_and_exact_duplicate(self):
        before = Image.new("RGB", (800, 450), "navy")
        after = before.copy()
        ImageDraw.Draw(after).rectangle((100, 100, 500, 350), fill="gold")
        self.assertTrue(visually_duplicate(before, before.copy()))
        self.assertFalse(visually_duplicate(before, after))
        self.assertFalse(visually_duplicate(before, Image.new("RGB", (450, 800), "navy")))

if __name__ == "__main__":
    unittest.main()
