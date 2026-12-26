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
    def test_player_heavy_initializers_have_independent_dex_method_boundaries(self):
        s=Path("app/src/main/java/com/hayalos/launcher/HayTvPlayer.kt").read_text()
        main=s.split("private fun HayTvPlayerSession.PlayerContent(",1)[1].split("private class PlayerRecordingActions",1)[0]
        for helper in ("rememberPlayerEngine()","rememberPlayerRecordingActions(scope)","rememberPlayerFileActions()","rememberPlayerGuide(programs,currentChannel,guideSource)"):
            self.assertIn(helper,main)
        for initializer in ("ExoPlayer.Builder(context)","recordDriveConsent=rememberLauncherForActivityResult","val captionPermissionLauncher = rememberLauncherForActivityResult","val epgIndex = remember(programs)"):
            self.assertNotIn(initializer,main)
            self.assertIn(initializer,s)
        self.assertIn("guide.channelPrograms",main)
        self.assertIn("PlayerGuideSnapshot",s)
if __name__=="__main__":unittest.main()
