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
from gallery_catalog import required_screens, TV_THEME_NAMES, PREMIUM_IDS, PWA_STYLES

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


def open_guide():
    ui.home()
    ui.shell("input", "keyevent", "KEYCODE_MENU")
    ui.wait("Uygulama ara", "Tüm uygulamalar", "Tümü")
    point = ui.locate(ui.tree(), ["HayPlayer"], prefer_clickable=True)
    if not point:
        raise RuntimeError("Uygulama üst menüsü görünmüyor")
    ui.shell("input", "swipe", *point, *point, 900)
    ui.wait("Ayar ara", "Ayarlar Merkezi", "Görünüm ve kişiselleştirme")
    ui.scroll_to("Yardım", tap=True, attempts=15)
    ui.wait("HAYALOS • KULLANIM KILAVUZU")


def guide_link(*labels):
    # Real user-facing quick shortcuts are horizontal on TV, and may wrap on phones.
    open_guide()
    ui.scroll_to("Hızlı bağlantılar",attempts=7)
    width,_ = map(int,re.findall(r"(\d+)x(\d+)",ui.shell("wm","size"))[-1])
    anchors = ("Kurulum sihirbazı","Ayarlar Merkezi","İzin merkezi","Kontrol merkezi",
               "Güncellemeler","Performans","Hakkımızda","Temalar","Tablo modu","İletişim","Modüller","Kumanda testi")
    for attempt in range(9):
        root = ui.tree()
        point = ui.locate(root,labels,prefer_clickable=True)
        if point:
            ui.shell("input","tap",*point)
            time.sleep(.6)
            return
        anchor = ui.locate(root,anchors,prefer_clickable=True)
        if not anchor:
            break
        ui.shell("input","swipe",int(width*.84),anchor[1],int(width*.19),anchor[1],440)
        time.sleep(.4)
    ui.scroll_to(*labels,tap=True,attempts=7)


def guide_page(name,note,labels,expected):
    guide_link(*labels)
    ui.wait(*expected)
    shot(name,note)


def theme_card(theme_id,title):
    guide_link("Temalar","Tema galerisi")
    ui.wait("Tema galerisi")
    width,_ = map(int,re.findall(r"(\d+)x(\d+)",ui.shell("wm","size"))[-1])
    tag = "hayal-theme-"+theme_id
    for attempt in range(12):
        root=ui.tree()
        if root is not None:
            cards=[n for n in root.iter("node") if (n.get("resource-id") or "").endswith(tag)]
            point=ui.locate(root,[title],prefer_clickable=True)
            if cards:
                x1,y1,x2,y2=map(int,re.findall(r"-?\d+",cards[0].get("bounds")))
                point=((x1+x2)//2,(y1+y2)//2)
            if point:
                ui.shell("input","tap",*point)
                time.sleep(.8)
                updated=ui.tree()
                if updated is not None:
                    match=next((n for n in updated.iter("node") if (n.get("resource-id") or "").endswith(tag) and n.get("selected")=="true"),None)
                    # Accessibility selected state is on the card; failure is never replaced by a guessed screenshot.
                    if match is not None:
                        ui.wait("Tamam",tap=True)
                        ui.home()
                        return
            anchor=ui.locate(root,("SEÇİLİ",*([t for _,t in TV_THEME_NAMES]),"HayalOS"))
            if anchor:
                ui.shell("input","swipe",int(width*.86),anchor[1],int(width*.17),anchor[1],470)
                time.sleep(.35)
                continue
        raise RuntimeError(f"Tema kartı seçilemedi: {title}")
    raise RuntimeError(f"Tema seçimi doğrulanamadı: {title}")


def extra_themes():
    if PROFILE != "tv": return
    for theme_id,title in TV_THEME_NAMES:
        theme_card(theme_id,title)
        name="theme-"+theme_id.removeprefix("skin-")
        shot(name,title+" • Ana ekran")
        if theme_id in PREMIUM_IDS:
            page(name+"-hayplayer",title+" • HayPlayer",["HayPlayer","Canlı TV"],["HAYTV KAYNAK MERKEZİ","Kaynaklar","Oynat / duraklat"])
            page(name+"-haybook",title+" • HayBook",["HayBook"],["Kütüphanem","Kitap veya yazar ara","Dijital Kütüphane"])
            page(name+"-haycast",title+" • HayCast",["HayCast"],["Video / müzik aç"])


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
                tab.locator("#inputToggle").click()
                tab.locator('[data-open="files"]').click()
                tab.locator("#fileInput").wait_for()
                record("pwa-files",f"HayCast {version} • Dosya gönder/al (eşleştirme öncesi)",tab.screenshot())
                tab.locator("#close").click()
                for style in PWA_STYLES:
                    tab.locator("#pwaEdge").click()
                    tab.locator("#pwaDrawer [data-open=settings]").click()
                    if tab.locator("#pref_followTvStyle").is_checked(): tab.locator("#pref_followTvStyle").uncheck()
                    tab.locator("#pref_style").select_option(style)
                    tab.locator("#savePwaPrefs").click()
                    tab.locator("#close").click()
                    tab.wait_for_function("(style)=>document.documentElement.dataset.keyStyle===style", arg=style)
                    tab.evaluate("window.scrollTo(0,0)")
                    record("pwa-"+style,f"HayCast {version} • {style} • Chromium, eşleştirme öncesi",tab.screenshot())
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
    page("recent", "Açık uygulamalar", ["AÇIKLAR"], ["Açık pencereler ve uygulamalar", "Arka Plan ve Uygulama Yönetimi"])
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
    ui.scroll_to("Yardım", tap=True, attempts=15)
    ui.wait("HAYALOS • KULLANIM KILAVUZU")
    shot("guide", "Çevrimdışı kullanım kılavuzu")
    guide_link("İzin merkezi")
    ui.wait("İzin ve erişim merkezi")
    shot("permissions", "İzin ve erişim merkezi")
    details("movie", "FİLM")
    details("series", "DİZİ")
    guide_page("control","Kontrol merkezi",["Kontrol merkezi"],["Kontrol merkezi"])
    guide_page("updates","Güncelleme merkezi",["Güncellemeler"],["GÜNCELLEME MERKEZİ","Güncelleme merkezi"])
    guide_page("health","Sistem sağlık merkezi",["Performans","Sistem sağlık merkezi"],["Sistem sağlık merkezi","Cihaz hazırlık merkezi"])
    guide_page("about","Hakkımızda",["Hakkımızda"],["HAKKIMIZDA","HAYALOS LAUNCHER"])
    guide_page("contact","İletişim ve destek",["İletişim"],["İLETİŞİM VE DESTEK","İletişim ve destek","İletişim"])
    ui.scroll_to("Raporu incele",tap=True,attempts=15)
    ui.wait("Tanılama raporu önizlemesi")
    shot("diagnostics","Yerel, maskelenmiş tanılama önizlemesi")
    ui.wait("Vazgeç",tap=True)
    ui.home()
    ui.wait("HayCast",tap=True)
    ui.scroll_to("HAYCAST • DOSYA VE İÇERİK PAYLAŞIMI",attempts=20)
    shot("haycast-files","HayCast dosya ve bağlantı paylaşımı • eşleştirme öncesi")
    guide_page("themes","Tema galerisi",["Temalar"],["Tema galerisi"])
    guide_link("Temalar")
    ui.wait("Duvar kâğıdı",tap=True)
    ui.wait("Wallpaper Center","Duvar kâğıdı")
    shot("wallpaper","Duvar kâğıdı merkezi")
    guide_page("ambient","Hayal Galeri ve Uyku",["Tablo modu","Hayal Galeri"],["Hayal Galeri & Uyku"])
    ui.scroll_to("Galeriyi başlat",tap=True)
    deadline=time.monotonic()+20
    while time.monotonic()<deadline:
        if "AmbientGalleryActivity" in ui.shell("dumpsys","window"):
            break
        time.sleep(.5)
    else:
        raise RuntimeError("Gerçek galeri önizleme etkinliği açılmadı")
    shot("ambient-preview","Hayal Galeri • yerel özgün sanat önizlemesi")
    ui.shell("input","keyevent","KEYCODE_BACK")
    extra_themes()
    actual={r["file"].removesuffix(".webp") for r in records}
    expected=set(required_screens(PROFILE))
    if actual != expected:
        raise RuntimeError(f"Ekran seti eksik: {expected-actual}; fazla: {actual-expected}")


if __name__ == "__main__":
    main()
