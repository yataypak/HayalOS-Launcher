import unittest
from unittest.mock import patch
import release_ui
from verify_release_runtime import scan_logcat


class ReleaseDumpTest(unittest.TestCase):
    @patch("release_ui.time.sleep")
    @patch("release_ui.shell")
    def test_stale_and_truncated(self, shell, sleep):
        shell.side_effect = ["failed", "", "dumped to", "<hierarchy>", "",
                             "dumped to", "<hierarchy><node text='TV'/></hierarchy>", ""]
        self.assertEqual("TV", release_ui.tree()[0].get("text"))
        paths = [c.args[-1] for c in shell.call_args_list if c.args[0] == "uiautomator"]
        self.assertEqual(len(set(paths)), 3)
        self.assertEqual([c.args[-1] for c in shell.call_args_list if c.args[0] == "rm"], paths)

    @patch("release_ui.time.sleep")
    @patch("release_ui.shell", return_value="failed")
    def test_failure_stays_visible(self, shell, sleep):
        self.assertIsNone(release_ui.tree())
        self.assertTrue(scan_logcat("E AndroidRuntime: FATAL EXCEPTION: main"))
        self.assertTrue(scan_logcat("java.lang.VerifyError: Verifier rejected class test"))
