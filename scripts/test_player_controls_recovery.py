import re
import unittest
from pathlib import Path

SRC=Path("app/src/main/java/com/hayalos/launcher/HayTvPlayer.kt").read_text()
class TestPlayerRecovery(unittest.TestCase):
    def test_native_video_has_an_independent_touch_target(self):
        self.assertIn('testTag("hayplayer-video-gesture-surface")', SRC)
        self.assertRegex(SRC,r'Box\(videoViewport.*?testTag\("hayplayer-video-gesture-surface"\)',)
    def test_auto_hide_respects_playable_state_and_browsing(self):
        self.assertIn("HayPlayerControlPolicy.canAutoHide(",SRC)
        settings=SRC[SRC.index("fun setMediaMode("):SRC.index("LaunchedEffect(mediaMode, selectedRadioSource")]
        self.assertIn("browseModeHold",settings)
        self.assertIn('adaptiveTray = "none"', settings)
    def test_settings_sections_have_one_visible_content_group(self):
        self.assertIn("hayplayer-settings-navigation",SRC)
        for section in ("general", "appearance", "remote", "audio", "favorites", "sleep", "network"):
            self.assertIn('adaptiveSettingsSection == "'+section+'"', SRC)
    def test_vod_footer_does_not_repeat_generic_tools(self):
        self.assertIn('if (expandedGuide && !mosaicPanel && (!contextWide||contentKind==HayTvAdaptiveKind.RADIO))',SRC)
if __name__=="__main__":unittest.main()
