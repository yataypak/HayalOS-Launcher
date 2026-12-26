import pathlib
import re
import unittest
import xml.etree.ElementTree as ET

ROOT=pathlib.Path(__file__).resolve().parents[1]
PKG=ROOT/"app/src/main/java/com/hayalos/launcher"
class HayRadioMiniContracts(unittest.TestCase):
    def test_delegated_radio_properties_do_not_share_jvm_setter_signatures(self):
        mini=(PKG/"HayRadioMiniPlayer.kt").read_text()
        controller=mini.split("internal object HayRadioMini",1)[1].split("@Composable",1)[0]
        properties=re.findall(r"^\s+var (\w+) by mutable\w*StateOf\(",controller,re.M)
        self.assertTrue({"volume","night","collapsed","autoCollapse"}.issubset(properties))
        for prop in properties:
            setter="set"+prop[0].upper()+prop[1:]
            self.assertNotRegex(controller,r"fun\s+"+setter+r"\s*\(")
    def test_handoff_stops_full_player_before_start(self):
        player=(PKG/"HayTvPlayer.kt").read_text()
        fn=player.split("fun minimizeRadioTo",1)[1].split("fun exitPlayerPlayback",1)[0]
        self.assertLess(fn.index("player.stop()"),fn.index("HayRadioMini.open"))
        self.assertIn("isEntryLocked(item)",fn)
        self.assertIn("HayRadioMini.eligible",fn)
    def test_mini_uses_permission_and_lifecycle_guards(self):
        mini=(PKG/"HayRadioMiniPlayer.kt").read_text()
        self.assertIn("HayalProfile.MAIN",mini)
        self.assertIn("HayTvSourceConsent.builtInAllowed",mini)
        self.assertIn("Lifecycle.Event.ON_STOP)HayRadioMini.close()",mini)
        self.assertIn("Owner.RADIO_MINI",mini)
        self.assertNotIn(".seekTo(",mini)
        self.assertIn("visualizer.release()",mini)
    def test_alarm_has_no_exposed_receiver_or_background_audio(self):
        alarm=(PKG/"HayRadioAlarm.kt").read_text()
        self.assertNotIn("ExoPlayer",alarm)
        self.assertIn("setAndAllowWhileIdle",alarm)
        self.assertIn("click_token",alarm)
        tree=ET.parse(ROOT/"app/src/main/AndroidManifest.xml")
        ns="{http://schemas.android.com/apk/res/android}"
        receivers=tree.findall(".//receiver")
        receiver=next(r for r in receivers if r.get(ns+"name")==".HayRadioAlarmReceiver")
        self.assertEqual(receiver.get(ns+"exported"),"false")
    def test_launcher_and_remote_route_to_mini(self):
        activity=(PKG/"MainActivity.kt").read_text()
        self.assertIn("HayRadioMiniLifecycle(radioAllowed,radioPlayerPage)",activity)
        self.assertIn("HayRadioMiniBar(onExpand",activity)
        self.assertIn('in setOf("player","remote")',activity)
        self.assertIn("HayRadioMini.command(action)",activity)
    def test_radio_has_distinct_responsive_presentations_and_safe_collapse(self):
        mini=(PKG/"HayRadioMiniPlayer.kt").read_text()
        self.assertIn("HayRadioMiniLayout.HORIZONTAL_WIDE",mini)
        self.assertIn("HayRadioMiniLayout.SIDE_PANEL",mini)
        self.assertIn("HayRadioMiniLayout.HORIZONTAL_COMPACT",mini)
        self.assertIn("HayRadioMiniPolicy.canAutoCollapse",mini)
        self.assertIn("HayRadioMiniPolicy.statusLabel",mini)
        self.assertIn("HayRadioMini.changeVolume",mini)
        self.assertIn("Radyo çubuğunu aç",mini)
        self.assertIn("Radyo çubuğunu küçült",mini)
        self.assertIn("Modifier.focusRequester(collapseFocus)",mini)
        self.assertIn("HayTvAlertDialog",mini)
    def test_home_radio_reserves_space_and_keeps_header_dock_usable(self):
        home=(PKG/"TvHome.kt").read_text()
        activity=(PKG/"MainActivity.kt").read_text()
        self.assertIn("if (radioTop)",home)
        self.assertIn("if (radioBottom)",home)
        self.assertIn("radioSideSpace",home)
        self.assertIn("dockAvailableWidth - radioSideSpace",home)
        self.assertIn('page != "home" && pageEnabled',activity)
if __name__=="__main__":unittest.main()
