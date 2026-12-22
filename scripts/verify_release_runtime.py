#!/usr/bin/env python3
"""Install a signed HayalOS Release APK on an Android 13 emulator and verify
real launcher, HayCast, and HayPlayer video/audio playback startup via adb & logcat.

Uses real MediaStore content:// URIs pushed to the emulator (mirroring how users
select local video/music in HayCast and open them in HayPlayer) without weakening
HayCastMediaResolver SSRF protections.

Exits non-zero if:
  - Installation, MediaStore indexing, or app launch fails
  - The app process dies or shows a system crash dialog during any test step
  - HayPlayer reports that the shared media could not be opened
  - Logcat reports VerifyError, Verifier rejected class, register type mismatches,
    FATAL EXCEPTION, ANR, or missing class/method linkage errors for HayalOS.
"""

from __future__ import annotations

import argparse
import io
import math
import re
import shutil
import struct
import subprocess
import sys
import tempfile
import time
import wave
import xml.etree.ElementTree as ET
from pathlib import Path

PACKAGE = "com.hayalos.launcher"
MAIN_ACTIVITY = f"{PACKAGE}/.MainActivity"

FATAL_PATTERNS: list[tuple[str, re.Pattern[str]]] = [
    ("VerifyError", re.compile(r"\bVerifyError\b")),
    ("Verifier rejected class", re.compile(r"Verifier rejected class")),
    ("Register type mismatch", re.compile(r"register v\d+ has type .* expected ")),
    ("Expected Long (Low Half)", re.compile(r"expected Long \(Low Half\)")),
    ("FATAL EXCEPTION", re.compile(r"FATAL EXCEPTION")),
    ("AndroidRuntime crash", re.compile(rf"AndroidRuntime.*Process:\s*{re.escape(PACKAGE)}\b")),
    ("ANR", re.compile(rf"ANR in {re.escape(PACKAGE)}\b")),
    (
        "Linkage error",
        re.compile(
            rf"(ClassNotFoundException|NoClassDefFoundError|NoSuchMethodError|IllegalAccessError).*{re.escape(PACKAGE)}"
        ),
    ),
]

CRASH_DIALOG_MARKERS = (
    "keeps stopping",
    "isn't responding",
    "durduruldu",
    "yanıt vermiyor",
)

PLAYER_REJECT_MARKER = "açık bir video veya ses akışı bulunamadı"


def run(cmd: list[str], *, check: bool = True, timeout: int = 120) -> subprocess.CompletedProcess[str]:
    result = subprocess.run(cmd, text=True, capture_output=True, timeout=timeout)
    if check and result.returncode != 0:
        raise RuntimeError(
            f"Command failed ({result.returncode}): {' '.join(cmd)}\n"
            f"STDOUT:\n{result.stdout}\nSTDERR:\n{result.stderr}"
        )
    return result


def adb(args: list[str], *, check: bool = True, timeout: int = 120) -> subprocess.CompletedProcess[str]:
    return run(["adb", *args], check=check, timeout=timeout)


def generate_wav_bytes(duration_sec: float = 5.0, sample_rate: int = 44100) -> bytes:
    buf = io.BytesIO()
    with wave.open(buf, "wb") as wf:
        wf.setnchannels(1)
        wf.setsampwidth(2)
        wf.setframerate(sample_rate)
        frames = int(duration_sec * sample_rate)
        pcm = bytearray()
        for i in range(frames):
            sample = int(2000 * math.sin(2.0 * math.pi * 440.0 * i / sample_rate))
            pcm.extend(struct.pack("<h", sample))
        wf.writeframes(bytes(pcm))
    return buf.getvalue()


def generate_test_media(media_dir: Path) -> dict[str, Path]:
    wav_path = media_dir / "hayalos_verify_audio.wav"
    wav_path.write_bytes(generate_wav_bytes())
    assets: dict[str, Path] = {"audio": wav_path}

    ffmpeg = shutil.which("ffmpeg")
    if ffmpeg:
        mp4_path = media_dir / "hayalos_verify_video.mp4"
        proc = run(
            [
                ffmpeg,
                "-y",
                "-loglevel",
                "error",
                "-f",
                "lavfi",
                "-i",
                "color=c=#101A24:s=320x180:r=15:d=5",
                "-f",
                "lavfi",
                "-i",
                "sine=frequency=440:sample_rate=44100:duration=5",
                "-c:v",
                "libx264",
                "-pix_fmt",
                "yuv420p",
                "-c:a",
                "aac",
                "-b:a",
                "64k",
                "-movflags",
                "+faststart",
                str(mp4_path),
            ],
            check=False,
            timeout=60,
        )
        if proc.returncode == 0 and mp4_path.exists() and mp4_path.stat().st_size > 1024:
            assets["video"] = mp4_path
        else:
            print(f"::warning::ffmpeg video generation failed: {proc.stderr}", flush=True)
    else:
        print("::warning::ffmpeg is not installed; skipping generated MP4 video asset.", flush=True)
    return assets


def wait_for_boot(timeout_sec: int = 180) -> None:
    deadline = time.time() + timeout_sec
    while time.time() < deadline:
        proc = adb(["shell", "getprop", "sys.boot_completed"], check=False, timeout=15)
        if proc.returncode == 0 and proc.stdout.strip() == "1":
            adb(["shell", "wm", "dismiss-keyguard"], check=False, timeout=15)
            adb(["shell", "input", "keyevent", "KEYCODE_WAKEUP"], check=False, timeout=15)
            return
        time.sleep(2)
    raise RuntimeError("Android 13 emulator did not report sys.boot_completed=1 in time.")


def push_and_index_media(local_path: Path, device_path: str, table_uri: str) -> str:
    adb(["push", str(local_path), device_path])
    adb(
        [
            "shell",
            "am",
            "broadcast",
            "-a",
            "android.intent.action.MEDIA_SCANNER_SCAN_FILE",
            "-d",
            f"file://{device_path}",
        ],
        check=False,
    )
    # Use MediaStore scan_file call available on API 30+ as the primary indexer.
    adb(["shell", "content", "call", "--uri", "content://media", "--method", "scan_file", "--arg", device_path], check=False)

    filename = local_path.name
    deadline = time.time() + 20
    id_re = re.compile(r"_id=(\d+)")
    while time.time() < deadline:
        query = adb(
            [
                "shell",
                "content",
                "query",
                "--uri",
                table_uri,
                "--projection",
                "_id:_display_name",
                "--where",
                f"_display_name='{filename}'",
            ],
            check=False,
            timeout=20,
        )
        match = id_re.search(query.stdout)
        if match:
            return f"{table_uri}/{match.group(1)}"
        time.sleep(1)
    raise RuntimeError(f"Could not index media file {device_path} in MediaStore table {table_uri}.")


def dump_ui_xml() -> str:
    dump = adb(["shell", "uiautomator", "dump", "/sdcard/hayalos_ui.xml"], check=False, timeout=30)
    if dump.returncode != 0:
        return ""
    xml_proc = adb(["shell", "cat", "/sdcard/hayalos_ui.xml"], check=False, timeout=15)
    return xml_proc.stdout if xml_proc.returncode == 0 and xml_proc.stdout.strip().startswith("<") else ""


def assert_ui_healthy(step_name: str, *, reject_player_error: bool = False) -> str:
    xml_text = dump_ui_xml()
    lower = xml_text.lower()
    for marker in CRASH_DIALOG_MARKERS:
        if marker in lower:
            raise RuntimeError(f"Crash/ANR dialog detected ({marker}) during step: {step_name}")
    if reject_player_error and PLAYER_REJECT_MARKER in lower:
        raise RuntimeError(f"HayPlayer rejected media input during step: {step_name}")
    return xml_text


def assert_process_alive(step_name: str) -> str:
    proc = adb(["shell", "pidof", PACKAGE], check=False, timeout=15)
    pid = proc.stdout.strip()
    if not pid:
        raise RuntimeError(f"App process '{PACKAGE}' is not running after step: {step_name}")
    print(f"[ok] {step_name}: {PACKAGE} alive (pid={pid})", flush=True)
    return pid


def save_screenshot(output_dir: Path, name: str) -> None:
    dest = output_dir / f"{name}.png"
    result = subprocess.run(["adb", "exec-out", "screencap", "-p"], capture_output=True, timeout=30)
    if result.returncode == 0 and result.stdout.startswith(b"\x89PNG"):
        dest.write_bytes(result.stdout)


def find_node_center(xml_text: str, labels: list[str]) -> tuple[int, int] | None:
    if not xml_text:
        return None
    try:
        root = ET.fromstring(xml_text)
    except ET.ParseError:
        return None
    targets = {label.lower() for label in labels}
    bounds_re = re.compile(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]")
    for node in root.iter("node"):
        text = (node.attrib.get("text") or "").strip().lower()
        desc = (node.attrib.get("content-desc") or "").strip().lower()
        if text in targets or desc in targets or any(t in text or t in desc for t in targets):
            match = bounds_re.search(node.attrib.get("bounds", ""))
            if match:
                x1, y1, x2, y2 = map(int, match.groups())
                return ((x1 + x2) // 2, (y1 + y2) // 2)
    return None


def scan_logcat(log_text: str) -> list[tuple[str, str]]:
    findings: list[tuple[str, str]] = []
    for line in log_text.splitlines():
        for label, pattern in FATAL_PATTERNS:
            if pattern.search(line):
                findings.append((label, line))
                break
    return findings


def lookup_mapping_hints(mapping_path: Path | None, findings: list[tuple[str, str]]) -> list[str]:
    if not mapping_path or not mapping_path.is_file():
        return []
    class_re = re.compile(r"Verifier rejected class (com\.hayalos\.launcher\.[A-Za-z0-9_$]+)")
    obf_classes = sorted({m.group(1) for _, line in findings if (m := class_re.search(line))})
    if not obf_classes:
        return []
    hints: list[str] = []
    targets = {f"-> {cls}:" for cls in obf_classes}
    with mapping_path.open("r", encoding="utf-8", errors="replace") as fh:
        for line in fh:
            stripped = line.strip()
            if any(stripped.endswith(t) for t in targets):
                hints.append(stripped)
    return hints


def go_home_and_reset() -> None:
    adb(["shell", "input", "keyevent", "KEYCODE_BACK"], check=False)
    time.sleep(1.5)
    adb(["shell", "am", "start", "-W", "-n", MAIN_ACTIVITY])
    time.sleep(2.0)


def main() -> int:
    parser = argparse.ArgumentParser(description="Verify HayalOS signed Release APK on Android 13 emulator.")
    parser.add_argument("--apk", required=True, help="Path to the signed Release APK to install and test.")
    parser.add_argument("--output-dir", required=True, help="Directory for logcat, screenshots, and summary.")
    parser.add_argument("--mapping", default="", help="Optional path to R8 mapping.txt for error deobfuscation hints.")
    parser.add_argument(
        "--require-video",
        action="store_true",
        help="Fail if ffmpeg is unavailable and MP4 video playback cannot be tested.",
    )
    args = parser.parse_args()

    apk_path = Path(args.apk)
    if not apk_path.is_file() or apk_path.stat().st_size == 0:
        print(f"::error::Release APK not found or empty: {apk_path}", flush=True)
        return 1

    output_dir = Path(args.output_dir)
    output_dir.mkdir(parents=True, exist_ok=True)
    mapping_path = Path(args.mapping) if args.mapping else None
    logcat_path = output_dir / "release-runtime-logcat.txt"

    print(f"Starting Android 13 runtime verification for {apk_path.name}...", flush=True)
    wait_for_boot()
    api_level = adb(["shell", "getprop", "ro.build.version.sdk"]).stdout.strip()
    abi = adb(["shell", "getprop", "ro.product.cpu.abi"]).stdout.strip()
    print(f"Connected emulator: Android API {api_level}, ABI {abi}", flush=True)

    logcat_text = ""
    failure_message = ""
    steps_passed: list[str] = []

    with tempfile.TemporaryDirectory(prefix="hayalos_media_") as tmp:
        assets = generate_test_media(Path(tmp))
        if args.require_video and "video" not in assets:
            print("::error::MP4 video test asset could not be generated (ffmpeg required).", flush=True)
            return 1

        try:
            adb(["uninstall", PACKAGE], check=False)
            adb(["install", "-r", str(apk_path)], timeout=180)
            adb(["logcat", "-c"])

            # Index real local video & audio files into MediaStore for content:// playback tests.
            audio_uri = push_and_index_media(
                assets["audio"],
                f"/sdcard/Music/{assets['audio'].name}",
                "content://media/external/audio/media",
            )
            print(f"[ok] Indexed test audio URI: {audio_uri}", flush=True)

            video_uri = ""
            if "video" in assets:
                video_uri = push_and_index_media(
                    assets["video"],
                    f"/sdcard/Movies/{assets['video'].name}",
                    "content://media/external/video/media",
                )
                print(f"[ok] Indexed test video URI: {video_uri}", flush=True)

            # Step 1: Cold launch launcher home screen.
            adb(["shell", "am", "start", "-W", "-n", MAIN_ACTIVITY])
            time.sleep(6)
            assert_process_alive("launcher cold launch")
            home_xml = assert_ui_healthy("launcher cold launch")
            save_screenshot(output_dir, "01-home")
            steps_passed.append("launcher cold launch")

            # Step 2: Open HayCast screen when visible in launcher UI.
            haycast_coords = find_node_center(home_xml, ["HayCast", "HAYCAST"])
            if haycast_coords is not None:
                adb(["shell", "input", "tap", str(haycast_coords[0]), str(haycast_coords[1])])
                time.sleep(4)
                assert_process_alive("HayCast screen open")
                assert_ui_healthy("HayCast screen open")
                save_screenshot(output_dir, "02-haycast")
                steps_passed.append("HayCast UI open")
            else:
                print("::warning::HayCast navigation button not located via uiautomator; verifying HayCast share intents.", flush=True)

            # Step 3: Direct HayPlayer open via ACTION_VIEW video/mp4.
            if video_uri:
                go_home_and_reset()
                adb(
                    [
                        "shell",
                        "am",
                        "start",
                        "-W",
                        "--grant-read-uri-permission",
                        "-a",
                        "android.intent.action.VIEW",
                        "-d",
                        video_uri,
                        "-t",
                        "video/mp4",
                        MAIN_ACTIVITY,
                    ]
                )
                time.sleep(6)
                assert_process_alive("HayPlayer ACTION_VIEW video")
                assert_ui_healthy("HayPlayer ACTION_VIEW video", reject_player_error=True)
                save_screenshot(output_dir, "03-hayplayer-video")
                steps_passed.append("HayPlayer ACTION_VIEW video")

                # Step 4: HayCast-style video share via ACTION_SEND video/mp4.
                go_home_and_reset()
                adb(
                    [
                        "shell",
                        "am",
                        "start",
                        "-W",
                        "--grant-read-uri-permission",
                        "-a",
                        "android.intent.action.SEND",
                        "-t",
                        "video/mp4",
                        "--eu",
                        "android.intent.extra.STREAM",
                        video_uri,
                        MAIN_ACTIVITY,
                    ]
                )
                time.sleep(6)
                assert_process_alive("HayCast ACTION_SEND video")
                assert_ui_healthy("HayCast ACTION_SEND video", reject_player_error=True)
                save_screenshot(output_dir, "04-haycast-video-send")
                steps_passed.append("HayCast ACTION_SEND video")

            # Step 5: HayCast-style audio share via ACTION_SEND audio/wav.
            go_home_and_reset()
            adb(
                [
                    "shell",
                    "am",
                    "start",
                    "-W",
                    "--grant-read-uri-permission",
                    "-a",
                    "android.intent.action.SEND",
                    "-t",
                    "audio/wav",
                    "--eu",
                    "android.intent.extra.STREAM",
                    audio_uri,
                    MAIN_ACTIVITY,
                ]
            )
            time.sleep(6)
            assert_process_alive("HayCast ACTION_SEND audio")
            assert_ui_healthy("HayCast ACTION_SEND audio", reject_player_error=True)
            save_screenshot(output_dir, "05-haycast-audio-send")
            steps_passed.append("HayCast ACTION_SEND audio")

            # Step 6: Direct HayPlayer open via ACTION_VIEW audio/wav.
            go_home_and_reset()
            adb(
                [
                    "shell",
                    "am",
                    "start",
                    "-W",
                    "--grant-read-uri-permission",
                    "-a",
                    "android.intent.action.VIEW",
                    "-d",
                    audio_uri,
                    "-t",
                    "audio/wav",
                    MAIN_ACTIVITY,
                ]
            )
            time.sleep(6)
            assert_process_alive("HayPlayer ACTION_VIEW audio")
            assert_ui_healthy("HayPlayer ACTION_VIEW audio", reject_player_error=True)
            save_screenshot(output_dir, "06-hayplayer-audio")
            steps_passed.append("HayPlayer ACTION_VIEW audio")
        except Exception as exc:  # noqa: BLE001
            failure_message = str(exc)
        finally:
            logcat_proc = adb(["logcat", "-d", "-v", "time"], check=False, timeout=60)
            logcat_text = logcat_proc.stdout
            logcat_path.write_text(logcat_text, encoding="utf-8", errors="replace")

    findings = scan_logcat(logcat_text)
    if findings:
        print("::error::Fatal runtime or ART verifier errors detected in logcat:", flush=True)
        for label, line in findings[:60]:
            print(f"  [{label}] {line}", flush=True)
        hints = lookup_mapping_hints(mapping_path, findings)
        if hints:
            print("R8 mapping.txt candidates for rejected classes:", flush=True)
            for hint in hints:
                print(f"  {hint}", flush=True)
        return 1

    if failure_message:
        print(f"::error::Release runtime test failed: {failure_message}", flush=True)
        return 1

    summary = (
        f"Android API {api_level} ({abi}) runtime verification PASSED for {apk_path.name}. "
        f"Verified steps: {', '.join(steps_passed)}. "
        "Zero VerifyError / register mismatch / FATAL EXCEPTION entries found in logcat."
    )
    print(summary, flush=True)
    (output_dir / "summary.txt").write_text(summary + "\n", encoding="utf-8")
    return 0


if __name__ == "__main__":
    sys.exit(main())
