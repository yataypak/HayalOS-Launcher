"""Wiring regression for the local, non-mutating capability dashboard."""
from pathlib import Path
import unittest
D=Path("app/src/main/java/com/hayalos/launcher")
class ReadinessWiring(unittest.TestCase):
    def test_dashboard_is_reachable_from_perf(self):
        self.assertIn("HayalExperienceReadinessPanel(ui", (D/"Perf.kt").read_text())
        self.assertIn('ui.go("perf")', (D/"Pages.kt").read_text())
    def test_facts_are_observed_not_fabricated(self):
        p=D/"HayalExperienceReadiness.kt"
        self.assertTrue(p.is_file())
        s=p.read_text()
        for actual in ("evaluateSystemPermissions(ctx)", "HayTvPhoneRemote.pairedDevices()", "HayCastRelayClient.isConnected()", "HayCastWebRtcCaptureService.isStreaming(ctx)", "HayCastPhoneShareActivity.isActive()", 'HayalSections.enabled(ctx, "cast")'):
            self.assertIn(actual,s)
        self.assertNotIn("currentPairingUrl()",s)
        self.assertNotIn("accessToken",s)
        self.assertNotIn("deviceName",s)
    def test_permission_actions_remain_explicit(self):
        p=D/"HayalExperienceReadiness.kt"
        self.assertTrue(p.is_file())
        s=p.read_text()
        for route in ('"phone_edit"', '"permissions"', '"recent"'):
            self.assertIn(route,s)
        self.assertIn("ui.go(card.route)",s)
        self.assertNotIn("requestPermissions(",s)
        self.assertNotIn("forceStop(",s)
if __name__=="__main__": unittest.main()
