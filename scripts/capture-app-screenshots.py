#!/usr/bin/env python3
"""Capture a signed release on a fresh emulator. Never clear an existing installation."""
import hashlib
import io
import json
import os
import re
import subprocess
import tempfile
import time
import zipfile
from datetime import datetime, timezone
from pathlib import Path

from PIL import Image, ImageStat
import release_ui as ui
from gallery_quality import visually_duplicate

APK = Path(os.environ["APK_PATH"])
PROFILE = os.environ["PROFILE"]
OUT = Path("captures") / PROFILE
OUT.mkdir(parents=True, exist_ok=False)
records = []
metadata = {}


def record(name, note, raw):
    image = Image.open(io.BytesIO(raw)).convert("RGB")
    if min(image.size) < 320 or max(ImageStat.Stat(image).stddev) < 5:
        raise RuntimeError(f"Boş veya küçük ekran: {name}")
    image.thumbnail((1440, 1440))
    path = OUT / (name + ".webp")
    image.save(path, quality=88, method=6)
    digest = hashlib.sha256(path.read_bytes()).hexdigest()
    duplicate = None
    with Image.open(path) as encoded:
        for previous in records:
            with Image.open(OUT / previous["file"]) as prior:
                if previous["sha256"] == digest or visually_duplicate(prior, encoded):
                    duplicate = previous["file"]
                    break
    if duplicate:
        path.unlink(missing_ok=True)
        raise RuntimeError(f"Yinelenen veya görünüşte aynı ekran: {name} / {duplicate}")
    records.append(dict(metadata, file=path.name, note=note, sha256=digest,
                        captured_at=datetime.now(timezone.utc).isoformat(),
                        width=image.width, height=image.height))
    (OUT / "screenshots.json").write_text(json.dumps(records, indent=2, ensure_ascii=False))
    print("Kaydedildi", name, flush=True)


def shot(name, note):
    time.sleep(1)
    focus = ui.shell("dumpsys", "window")
    if not re.search(r"mCurrentFocus=.*?\scom\.hayalos\.launcher/", focus):
        raise RuntimeError(f"HayalOS ön planda değil: {name}")
    record(name, note, subprocess.check_output(["adb", "exec-out", "screencap", "-p"], timeout=30))


def page(name, note, labels, expected):
    ui.home()
    ui.wait(*labels, tap=True)
    ui.wait(*expected)
    shot(name, note)


def details(kind, title):
    ui.open_detail(kind, title)
    time.sleep(5)
    shot(kind, title + " • İçerik ayrıntıları")


def pwa():
    # The unpaired remote comes from the installed release's assets. No simulated TV.
    from functools import partial
    from http.server import SimpleHTTPRequestHandler, ThreadingHTTPServer
    from threading import Thread
    from playwright.sync_api import sync_playwright
    with tempfile.TemporaryDirectory() as d, zipfile.ZipFile(APK) as archive, sync_playwright() as pw:
        for file in ("index.html", "sw.js", "manifest.webmanifest", "icon.svg"):
            (Path(d) / file).write_bytes(archive.read("assets/haycast/" + file))
        version = re.search(r'PREFIX \+ "(v\d+)"', (Path(d) / "sw.js").read_text())[1]
        with ThreadingHTTPServer(("127.0.0.1", 0), partial(SimpleHTTPRequestHandler, directory=d)) as http:
            Thread(target=http.serve_forever, daemon=True).start()
            browser = pw.chromium.launch()
            try:
                tab = browser.new_page(viewport={"width": 390, "height": 844})
                tab.goto(f"http://127.0.0.1:{http.server_port}/index.html")
                tab.locator("#numbers button").first.wait_for()
                tab.locator("[data-action=home]").first.wait_for()
                if tab.locator("#haycastInstallNotice").is_visible():
                    tab.locator("#haycastInstallLater").click()
                record("pwa", f"HayCast {version} • Chromium, eşleştirme öncesi", tab.screenshot())
                tab.locator("#inputToggle").click()
                tab.locator("#row1 button").first.wait_for()
                tab.locator("#inputFold").scroll_into_view_if_needed()
                record("pwa-keyboard", f"HayCast {version} • Klavye, Chromium", tab.screenshot())
            finally:
                browser.close()
                http.shutdown()


def main():
    if "1" not in (ui.shell("getprop", "ro.kernel.qemu"), ui.shell("getprop", "ro.boot.qemu")) or ui.shell("pm", "path", ui.PACKAGE, check=False):
        raise RuntimeError("Boş bir emülatör gerekli")
    subprocess.run(["adb", "install", str(APK)], check=True, timeout=180)
    package = ui.shell("dumpsys", "package", ui.PACKAGE)
    version = re.search(r"versionName=(\S+)", package)[1]
    if version != os.environ["APK_VERSION"]:
        raise RuntimeError(f"Sürüm uyuşmazlığı: {version}")
    metadata.update(version=version, package=ui.PACKAGE, commit=os.environ["APK_SHA"],
                    apk_sha256=hashlib.sha256(APK.read_bytes()).hexdigest(),
                    device=PROFILE, android=ui.shell("getprop", "ro.build.version.release"))
    ui.launch()
    ui.setup(shot)
    shot("home", "Ana ekran")
    page("hayplayer", "HayPlayer", ["HayPlayer"], ["HAYTV KAYNAK MERKEZİ", "Kaynaklar", "Oynat / duraklat"])
    page("haybook", "HayBook", ["HayBook"], ["Kütüphanem", "Kitap veya yazar ara", "Dijital Kütüphane"])
    page("haycast", "HayCast", ["HayCast"], ["Video / müzik aç"])
    page("search", "Arama", ["Ara"], ["Uygulama adını yaz"])
    page("recent", "Açık uygulamalar", ["AÇIKLAR"], ["Arka Plan ve Uygulama Yönetimi"])
    if PROFILE == "phone":
        pwa()
    ui.home()
    ui.shell("input", "keyevent", "KEYCODE_MENU")
    ui.wait("Uygulama ara", "Tüm uygulamalar", "Tümü")
    shot("apps", "Uygulama merkezi")
    # In the applications header a long press opens Settings.
    point = ui.locate(ui.tree(), ["HayPlayer"])
    if not point:
        raise RuntimeError("Uygulama üst menüsü görünmüyor")
    ui.shell("input", "swipe", *point, *point, 900)
    ui.wait("Ayar ara", "Tema galerisi")
    shot("settings", "Ayarlar")
    ui.wait("Yardım", tap=True)
    ui.wait("HAYALOS • KULLANIM KILAVUZU")
    shot("guide", "Çevrimdışı kullanım kılavuzu")
    ui.scroll_to("İzin merkezi", tap=True)
    ui.wait("İzin ve erişim merkezi")
    shot("permissions", "İzin ve erişim merkezi")
    details("movie", "FİLM")
    details("series", "DİZİ")


if __name__ == "__main__":
    main()
