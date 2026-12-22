"""Check the packaged ABI matrix, catalogs and optional engine boundaries."""
import hashlib
import os
from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED

ABIS = {"armeabi-v7a", "arm64-v8a", "x86", "x86_64"}
FORBIDDEN = {"liblibretrodroid.so", "libopenvpn.so",
             "libovpnexec.so", "libovpnutil.so", "libtranslate_jni.so", "libmlkit_google_ocr_pipeline.so", "libquickjs.so"}
ROOT = Path("app/build/outputs/apk")


def check(apk, expected):
    with ZipFile(apk) as archive:
        files = archive.namelist()
        libs = [name for name in files if name.startswith("lib/") and name.endswith(".so")]
        assert {name.split("/")[1] for name in libs} == expected, apk
        assert not FORBIDDEN.intersection(name.split("/")[-1] for name in libs), apk
        assert not any(name.startswith("assets/haybook/starter/") for name in files), apk
        for name in ("catalog.json", "starter_plan.json", "editions.json", "turkish_children.json"):
            path = "assets/haybook/" + name
            assert archive.read(path) == (Path("app/src/main") / path).read_bytes(), path
        assert "assets/vosk-model-small-tr-0.3.zip" in files, apk
        for abi in expected:
            assert f"lib/{abi}/libvosk.so" in libs, apk
            assert f"lib/{abi}/libjnidispatch.so" in libs, apk
        rtc = 0
        for abi in expected:
            info = archive.getinfo(f"lib/{abi}/libjingle_peerconnection_so.so")
            assert info.compress_type == ZIP_DEFLATED
            rtc += info.compress_size
        groups = {}
        for entry in archive.infolist():
            if entry.file_size > 0:
                groups.setdefault((entry.file_size, entry.CRC), []).append(entry)
        seen = set()
        duplicate = 0
        for group in groups.values():
            if len(group) > 1:
                for entry in group:
                    key = hashlib.sha256(archive.read(entry)).digest()
                    if key in seen:
                        duplicate += entry.compress_size
                    seen.add(key)
        print(f"{apk.name} | {apk.stat().st_size/1e6:.3f} MB | WebRTC {rtc/1e6:.3f} MB | tekrar {duplicate} bayt")


if __name__ == "__main__":
    debug = list((ROOT / "debug").glob("HayalOS-debug-*.apk"))
    assert len(debug) == 1
    check(debug[0], ABIS)
    releases = list((ROOT / "release").glob("HayalOS-*.apk"))
    if os.environ["SIGNED"] == "true":
        assert len(releases) == 5
        prefix = "HayalOS-4.4.0-ci." + os.environ["GITHUB_RUN_NUMBER"]
        check(ROOT / "release" / (prefix + ".apk"), ABIS)
        for abi in sorted(ABIS):
            check(ROOT / "release" / f"{prefix}-{abi}.apk", {abi})
