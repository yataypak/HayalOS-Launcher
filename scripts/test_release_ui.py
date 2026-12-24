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


class ReleaseSuiteSeparationTest(unittest.TestCase):
    def _run_suite(self, suite, verify_trailer_side_effect=None):
        import tempfile
        from pathlib import Path
        import verify_release_runtime as vrt

        with tempfile.TemporaryDirectory() as tmp:
            tmp_path = Path(tmp)
            apk = tmp_path / "HayalOS-4.4.0-ci.99.apk"
            apk.write_bytes(b"fake-apk")
            out_dir = tmp_path / "out"
            adb_results = {
                ("shell", "getprop", "ro.build.version.sdk"): vrt.subprocess.CompletedProcess(["adb"], 0, "33\n", ""),
                ("shell", "getprop", "ro.product.cpu.abi"): vrt.subprocess.CompletedProcess(["adb"], 0, "x86_64\n", ""),
                ("shell", "pidof", vrt.PACKAGE): vrt.subprocess.CompletedProcess(["adb"], 0, "4242\n", ""),
                ("logcat", "-d", "-v", "time"): vrt.subprocess.CompletedProcess(["adb"], 0, "I HayOS: clean\n", ""),
            }

            def fake_adb(args, check=True, timeout=120):
                return adb_results.get(tuple(args), vrt.subprocess.CompletedProcess(["adb", *args], 0, "", ""))

            def fake_shell(*args, check=True):
                if args[:2] == ("getprop", "ro.kernel.qemu"):
                    return "1"
                if args[:2] == ("pm", "path"):
                    return ""
                return ""

            wav = tmp_path / "HayAudio.wav"
            mp4 = tmp_path / "HayVideo.mp4"
            wav.write_bytes(b"wav")
            mp4.write_bytes(b"mp4" * 500)

            with (
                patch.object(vrt, "wait_for_boot"),
                patch.object(vrt, "adb", side_effect=fake_adb),
                patch.object(vrt, "save_screenshot"),
                patch.object(vrt, "generate_test_media", return_value={"audio": wav, "video": mp4}) as gen_media,
                patch.object(vrt, "push_and_index_media", return_value="content://media/1") as push_media,
                patch.object(vrt, "verify_picker") as picker_mock,
                patch.object(vrt, "verify_trailer", side_effect=verify_trailer_side_effect) as trailer_mock,
                patch.object(vrt.ui, "shell", side_effect=fake_shell),
                patch.object(vrt.ui, "launch"),
                patch.object(vrt.ui, "setup"),
                patch.object(vrt.ui, "wait"),
            ):
                rc = vrt.main(["--apk", str(apk), "--output-dir", str(out_dir), "--suite", suite])
                return rc, gen_media.call_count, push_media.call_count, picker_mock.call_count, trailer_mock.call_count, out_dir

    def test_core_suite_skips_trailers_and_writes_proof(self):
        rc, gen_cnt, push_cnt, pick_cnt, tr_cnt, out_dir = self._run_suite("core")
        self.assertEqual(rc, 0)
        self.assertEqual((gen_cnt, push_cnt, pick_cnt, tr_cnt), (1, 2, 2, 0))
        self.assertTrue((out_dir / "tested.sha256").is_file())

    def test_trailers_suite_fails_honestly_without_hiding_error(self):
        rc, gen_cnt, push_cnt, pick_cnt, tr_cnt, out_dir = self._run_suite(
            "trailers", verify_trailer_side_effect=RuntimeError("VIDEO_NOT_PLAYABLE_IN_EMBEDDED_PLAYER")
        )
        self.assertEqual(rc, 1)
        self.assertEqual((gen_cnt, push_cnt, pick_cnt, tr_cnt), (0, 0, 0, 2))
        self.assertFalse((out_dir / "tested.sha256").exists())
        self.assertIn("VIDEO_NOT_PLAYABLE_IN_EMBEDDED_PLAYER", (out_dir / "failed-stages.txt").read_text(encoding="utf-8"))

