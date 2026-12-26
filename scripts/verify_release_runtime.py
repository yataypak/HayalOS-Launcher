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
import hashlib
import datetime
import json
import os
import release_ui as ui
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


def generate_wav_bytes(duration_sec: float = 30.0, sample_rate: int = 44100) -> bytes:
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
    wav_path = media_dir / "HayAudio.wav"
    wav_path.write_bytes(generate_wav_bytes())
    assets: dict[str, Path] = {"audio": wav_path}

    ffmpeg = shutil.which("ffmpeg")
    if ffmpeg:
        mp4_path = media_dir / "HayVideo.mp4"
        proc = run(
            [
                ffmpeg,
                "-y",
                "-loglevel",
                "error",
                "-f",
                "lavfi",
                "-i",
                "color=c=#101A24:s=320x180:r=15:d=30",
                "-f",
                "lavfi",
                "-i",
                "sine=frequency=440:sample_rate=44100:duration=30",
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
            anim = adb(["shell", "getprop", "init.svc.bootanim"], check=False, timeout=15)
            pm_ready = adb(["shell", "pm", "path", "android"], check=False, timeout=15)
            if anim.stdout.strip() in ("", "stopped") and pm_ready.returncode == 0 and "package:" in pm_ready.stdout:
                adb(["shell", "wm", "dismiss-keyguard"], check=False, timeout=15)
                adb(["shell", "input", "keyevent", "KEYCODE_WAKEUP"], check=False, timeout=15)
                adb(["shell", "settings", "put", "global", "window_animation_scale", "0"], check=False, timeout=15)
                adb(["shell", "settings", "put", "global", "transition_animation_scale", "0"], check=False, timeout=15)
                adb(["shell", "settings", "put", "global", "animator_duration_scale", "0"], check=False, timeout=15)
                # Give Pixel Launcher and system services a short settle window after first boot
                # to reduce spurious emulator cold-boot ANR dialogs.
                time.sleep(3)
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
                f"\"_display_name='{filename}'\"",
            ],
            check=False,
            timeout=20,
        )
        match = id_re.search(query.stdout)
        if match:
            return f"{table_uri}/{match.group(1)}"
        time.sleep(1)
    raise RuntimeError(f"Could not index media file {device_path} in MediaStore table {table_uri}.")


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
        version = re.search(r"versionName=(\S+)", ui.shell("dumpsys", "package", PACKAGE))
        if not version:
            raise RuntimeError("APK sürümü okunamadı")
        dest.with_suffix(".json").write_text(json.dumps({
            "version": version.group(1), "commit": os.environ.get("GITHUB_SHA") or run(["git","rev-parse","HEAD"]).stdout.strip(),
            "capturedAt": datetime.datetime.now(datetime.timezone.utc).isoformat(),
            "file": dest.name, "sha256": hashlib.sha256(result.stdout).hexdigest()
        }, indent=2))
    else:
        raise RuntimeError("Ekran görüntüsü alınamadı")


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
    class_re = re.compile(r"Verifier rejected class ([A-Za-z0-9_.$]+)")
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


def progressed(log: str, kind: str) -> bool:
    positions = [int(n) for n in re.findall(rf"local={kind} playing positionMs=(\d+)", log)]
    return len(positions) >= 2 and positions[-1] - positions[0] >= 2000


def open_haycast_for_picker() -> None:
    # Wait for the actual destination, not merely for a tapped accessibility node.
    # Retry a missed touch only when the launcher home is still visible; never
    # dismiss an application error, permission dialog, or unrelated screen.
    ready = ("Video / müzik aç", "Video ve müzik", "Eşleştirmeyi aç",
             "Eşleştirme ayarları", "Eşleştirme", "Telefonu bağla")
    for attempt in range(3):
        ui.wait("HayCast", tap=True, timeout=20)
        try:
            ui.wait(*ready, timeout=15 if attempt < 2 else 30)
            return
        except RuntimeError:
            root = ui.tree()
            if attempt == 2 or not ui.locate(root, ("HayCast",), prefer_clickable=True) or not ui.locate(root, ("İzlemeye devam et", "ÖNE ÇIKAN")):
                raise
            print("::warning::HayCast tap did not navigate; retrying verified home entry.", flush=True)


def verify_picker(kind: str, file: Path, output_dir: Path) -> None:
    ui.home()
    pid = assert_process_alive("home")
    open_haycast_for_picker()
    save_screenshot(output_dir, "haycast-connection-center")
    try:
        ui.wait("Video / müzik aç", "Video ve müzik", tap=True, timeout=8)
    except RuntimeError:
        ui.scroll_to("Videolar" if kind=="video" else "Müzikler",tap=True,attempts=8)
    ui.choose_media_file(file.name, kind)
    ui.wait("Kaynaklar", "Oynat / duraklat", "HAYTV KAYNAK MERKEZİ", timeout=45)
    deadline = time.monotonic() + 45
    while time.monotonic() < deadline:
        if ui.shell("pidof", PACKAGE, check=False) != pid:
            raise RuntimeError("HayPlayer işlem kimliği değişti")
        log = adb(["logcat", "-d", "--pid", pid, "-s", "HayPlayer:I"]).stdout
        if progressed(log, kind):
            save_screenshot(output_dir, "haycast-" + kind)
            print(log, flush=True)
            return
        time.sleep(1)
    diagnostics = adb(["logcat", "-d", "--pid", pid, "-s", "HayPlayer:I"]).stdout
    (output_dir / f"haycast-{kind}-diagnostics.txt").write_text(diagnostics, encoding="utf-8")
    print(diagnostics[-16000:], flush=True)
    save_screenshot(output_dir, "haycast-" + kind + "-failed")
    raise RuntimeError(f"{kind}: en az iki saniye ilerleme doğrulanamadı")


def verify_trailer(kind: str, title: str, output_dir: Path) -> None:
    pid = ""
    baseline = ""

    def events():
        if ui.shell("pidof", PACKAGE, check=False) != pid:
            raise RuntimeError(f"{title} oynatıcı işlemi değişti")
        return adb(["logcat", "-d", "--pid", pid, "-s", "HayTrailer:I"]).stdout.removeprefix(baseline)

    def control(label: str, expected: str):
        count = events().count(expected)
        ui.scroll_to(label, tap=True)
        deadline = time.monotonic() + 18
        while time.monotonic() < deadline:
            if events().count(expected) > count:
                return
            time.sleep(.5)
        raise RuntimeError(f"{title} • {label} oynatıcı tarafından doğrulanamadı")

    def save_trailer_diagnostics(reason: str) -> None:
        try:
            diag = adb(["logcat", "-d", "--pid", pid, "-s", "HayTrailer:I"], check=False).stdout
            (output_dir / f"trailer-{kind}-diagnostics.txt").write_text(diag, encoding="utf-8")
            print(f"[trailer-diag {kind}] {reason}\n{diag[-8000:]}", flush=True)
        except Exception as diag_err:
            print(f"[trailer-diag {kind}] logcat read failed: {diag_err}", flush=True)

    try:
        # The catalogue changes daily. Retry a different title only for a
        # publisher-blocked embed, after confirming the app offered YouTube.
        for index in range(3):
            ui.open_detail(kind, title, card_index=index)
            pid = assert_process_alive(kind)
            baseline = ""
            baseline = events()
            ui.wait("Fragmanı oynat", "Fragman", tap=True, timeout=75)
            deadline = time.monotonic() + 75
            progressed = False
            while time.monotonic() < deadline:
                log = events()
                samples = {}
                for second, video_id in re.findall(r"playing second=(\d+) videoId=([A-Za-z0-9_-]{5,16})", log):
                    samples.setdefault(video_id, set()).add(int(second))
                if any(len(times) >= 3 and max(times) - min(times) >= 2 for times in samples.values()):
                    progressed = True
                    break
                time.sleep(1)
            if progressed:
                break
            errors = re.findall(r"(?:YouTube|Dailymotion) error=(\S+) videoId=([A-Za-z0-9_-]{5,16})", log)
            summary = ", ".join(f"{video_id}: {code}" for code, video_id in dict.fromkeys(errors))
            if samples or {code for code, _ in errors} != {"VIDEO_NOT_PLAYABLE_IN_EMBEDDED_PLAYER"}:
                raise RuntimeError(f"{title} fragmanında oynatma konumu ilerlemedi" + (f" ({summary})" if summary else ""))
            ui.wait("YouTube'da aç", "Dailymotion'da aç", timeout=8)
            save_screenshot(output_dir, f"blocked-{kind}-{index}")
            print(f"{title} • yayıncı gömülü oynatmayı engelledi (101/150), başlık {index+1}", flush=True)
        else:
            raise RuntimeError(f"{title} için oynatılabilen gömülü fragman bulunamadı")
        save_screenshot(output_dir, "trailer-" + kind)
        control("Fragmanı duraklat", "state=PAUSED")
        control("Fragmanı sürdür", "state=PLAYING")
        control("10 saniye ileri", "position change=forward")
        time.sleep(1.5)
        control("10 saniye geri", "position change=rewind")
        # The Android player exposes no volume callback. Assert the UI state only.
        ui.scroll_to("Sessiz", tap=True)
        ui.wait("Sesi aç", tap=True)
        ui.wait("Sessiz")
        control("Tam ekran", "state=PLAYING")
        ui.wait("Tam ekrandan çık")
        save_screenshot(output_dir, "fullscreen-" + kind)
        control("Tam ekrandan çık", "state=PLAYING")
        count = events().count("released")
        ui.shell("input", "keyevent", "KEYCODE_BACK")
        ui.wait("HayPlayer")
        time.sleep(2)
        log = events()
        if log.count("released") <= count or "state=PLAYING" in log.rsplit("released", 1)[-1]:
            raise RuntimeError(f"{title} detayından çıkıldığında oynatıcı kapanmadı")
        print(log, flush=True)
    except Exception as exc:
        save_trailer_diagnostics(str(exc))
        raise


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description="Verify HayalOS signed Release APK on Android 13 emulator.")
    parser.add_argument("--apk", required=True, help="Path to the signed Release APK to install and test.")
    parser.add_argument("--output-dir", required=True, help="Directory for logcat, screenshots, and summary.")
    parser.add_argument("--mapping", default="", help="Optional path to R8 mapping.txt for error deobfuscation hints.")
    parser.add_argument(
        "--suite",
        choices=("all", "core", "trailers"),
        default="all",
        help="Verification scope: 'core' (Home/HayPlayer/HayCast), 'trailers' (film/series embedded playback), or 'all'.",
    )
    args = parser.parse_args(argv)

    apk_path = Path(args.apk)
    if not apk_path.is_file() or apk_path.stat().st_size == 0:
        print(f"::error::Release APK not found or empty: {apk_path}", flush=True)
        return 1

    output_dir = Path(args.output_dir)
    output_dir.mkdir(parents=True, exist_ok=True)
    mapping_path = Path(args.mapping) if args.mapping else None
    if mapping_path and (not mapping_path.is_file() or not mapping_path.stat().st_size):
        raise RuntimeError("Eksik R8 mapping.txt")
    logcat_path = output_dir / "release-runtime-logcat.txt"

    print(f"Starting Android 13 runtime verification ({args.suite}) for {apk_path.name}...", flush=True)
    wait_for_boot()
    api_level = adb(["shell", "getprop", "ro.build.version.sdk"]).stdout.strip()
    abi = adb(["shell", "getprop", "ro.product.cpu.abi"]).stdout.strip()
    print(f"Connected emulator: Android API {api_level}, ABI {abi}", flush=True)

    if api_level != "33" or "1" not in (ui.shell("getprop", "ro.kernel.qemu"), ui.shell("getprop", "ro.boot.qemu")):
        raise RuntimeError("Bu test için temiz Android 13 emülatörü gerekli")
    if ui.shell("pm", "path", PACKAGE, check=False):
        raise RuntimeError("Kurulu uygulamanın verilerine dokunulmadı. Boş emülatör gerekli.")
    logcat_text = ""
    failure_message = ""
    stage_failures: list[str] = []
    steps_passed: list[str] = []
    run_core = args.suite in ("all", "core")
    run_trailers = args.suite in ("all", "trailers")

    with tempfile.TemporaryDirectory(prefix="hayalos_media_") as tmp:
        assets: dict[str, Path] = {}
        if run_core:
            assets = generate_test_media(Path(tmp))
            if "video" not in assets:
                print("::error::MP4 video test asset could not be generated (ffmpeg required).", flush=True)
                return 1

        try:
            adb(["install", str(apk_path)], timeout=180)
            adb(["logcat", "-c"])
            ui.launch()
            ui.setup(lambda name, note: save_screenshot(output_dir, name))
            save_screenshot(output_dir, "home")
            steps_passed.append("Home + Setup")

            if run_core:
                ui.wait("HayPlayer", tap=True)
                ui.wait("HAYTV KAYNAK MERKEZİ", "Kaynaklar", "Oynat / duraklat")
                assert_process_alive("HayPlayer")
                save_screenshot(output_dir, "hayplayer")
                steps_passed.append("HayPlayer via main menu")
                # Index both files before opening DocumentsUI: its Recent provider may cache
                # the first listing. A missing file is still a test failure, never a skip.
                indexed = set()
                for kind in ("video", "audio"):
                    try:
                        file = assets[kind]
                        push_and_index_media(file, f"/sdcard/Download/{file.name}",
                                             f"content://media/external/{kind}/media")
                        indexed.add(kind)
                    except Exception as exc:
                        stage_failures.append(f"HayCast {kind} indeks: {exc}")
                        print(f"[failed] {stage_failures[-1]}", flush=True)
                # Run all independent stages even if one fails. Any failure still blocks publication.
                for kind in ("video", "audio"):
                    if kind not in indexed:
                        continue
                    try:
                        file = assets[kind]
                        verify_picker(kind, file, output_dir)
                        steps_passed.append(f"HayCast DocumentsUI {kind} + playback")
                    except Exception as exc:
                        stage_failures.append(f"HayCast {kind}: {exc}")
                        print(f"[failed] {stage_failures[-1]}", flush=True)
                        try:
                            save_screenshot(output_dir, f"failure-{kind}")
                        except Exception as capture_error:
                            print(capture_error, flush=True)

            if run_trailers:
                for kind, title in (("movie", "FİLM"), ("series", "DİZİ")):
                    try:
                        verify_trailer(kind, title, output_dir)
                        steps_passed.append(f"HayPlayer {kind} trailer + playback")
                    except Exception as exc:
                        stage_failures.append(f"{title} fragman: {exc}")
                        print(f"[failed] {stage_failures[-1]}", flush=True)
                        try:
                            save_screenshot(output_dir, f"failure-{kind}")
                        except Exception as capture_error:
                            print(capture_error, flush=True)

            if stage_failures:
                raise RuntimeError("; ".join(stage_failures))
        except Exception as exc:  # noqa: BLE001
            failure_message = str(exc)
            try:
                save_screenshot(output_dir, "failure")
            except Exception as capture_error:
                print(capture_error, flush=True)
        finally:
            logcat_proc = adb(["logcat", "-d", "-v", "time"], check=False, timeout=60)
            logcat_text = logcat_proc.stdout
            logcat_path.write_text(logcat_text, encoding="utf-8", errors="replace")

    if logcat_proc.returncode or not logcat_text.strip():
        raise RuntimeError("Logcat okunamadı")
    if failure_message:
        (output_dir / "failed-stages.txt").write_text("Başarılı: " + ", ".join(steps_passed) + "\nHatalar: " + failure_message + "\n", encoding="utf-8")
        print(f"::error::Release runtime test failed: {failure_message}", flush=True)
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
        return 1

    summary = (
        f"Android API {api_level} ({abi}) runtime verification ({args.suite}) PASSED for {apk_path.name}. "
        f"Verified steps: {', '.join(steps_passed)}. "
        "Zero VerifyError / register mismatch / FATAL EXCEPTION entries found in logcat."
    )
    print(summary, flush=True)
    (output_dir / "summary.txt").write_text(summary + "\n", encoding="utf-8")
    (output_dir / "tested.sha256").write_text(hashlib.sha256(apk_path.read_bytes()).hexdigest())
    return 0


if __name__ == "__main__":
    sys.exit(main())
