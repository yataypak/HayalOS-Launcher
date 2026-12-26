import unittest
from pathlib import Path
class PlayerVisualContract(unittest.TestCase):
    def test_atlas_and_signature_have_one_native_top_ribbon_and_real_video_viewport(self):
        s=Path("app/src/main/java/com/hayalos/launcher/HayTvPlayer.kt").read_text()
        self.assertIn("ReferencePlayerHeader(",s)
        self.assertIn("hayplayer_atlas_video",s)
        self.assertIn("!referenceSingleHeader",s)
    def test_prism_has_full_poster_strip_and_style_palettes(self):
        s=Path("app/src/main/java/com/hayalos/launcher/HayTvPlayer.kt").read_text()
        for token in ("prismPosterRail","hayplayer_prism_card","HayTvAdaptiveLayout.PRISM -> Color(0xFFFFC66B)","HayTvAdaptiveLayout.SIGNATURE -> Color(0xFFE7C58E)"):
            self.assertIn(token,s)
    def test_tv_reference_has_single_control_footer(self):
        s=Path("app/src/main/java/com/hayalos/launcher/HayTvPlayer.kt").read_text()
        self.assertIn("ReferencePlayerTvFooter(",s)
        self.assertIn("hayplayer_reference_tv_footer",s)
if __name__=="__main__":unittest.main()
