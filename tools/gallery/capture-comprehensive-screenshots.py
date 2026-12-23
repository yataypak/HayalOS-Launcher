#!/usr/bin/env python3
"""Capture verified HayalOS screens from the installed signed APK on Android emulators."""
import argparse
import json
import os
import re
import subprocess
import sys
import time
from datetime import datetime, timezone
from io import BytesIO
from pathlib import Path
import xml.etree.ElementTree as ET
from PIL import Image

parser = argparse.ArgumentParser()
parser.add_argument("--mode", choices=("tv", "phone"), required=True)
parser.add_argument("--out", required=True)
args = parser.parse_args()
OUT = Path(args.out)
OUT.mkdir(parents=True, exist_ok=False)
PKG = os.environ.get("HAYALOS_PACKAGE", "com.hayalos.launcher")
ACTIVITY = os.environ.get("HAYALOS_ACTIVITY", "com.hayalos.launcher.MainActivity")
COMPONENT = f"{PKG}/{ACTIVITY}"
VERSION = os.environ.get("HAYALOS_VERSION", "unknown")
APK_SHA256 = os.environ.get("HAYALOS_APK_SHA256", "unknown")
SOURCE_COMMIT = os.environ.get("HAYALOS_SOURCE_COMMIT", "unknown")
BUILD_RUN_ID = os.environ.get("HAYALOS_BUILD_RUN_ID", "unknown")
CAPTURE_UTC = datetime.now(timezone.utc).isoformat(timespec="seconds")
records, failures = [], []


def adb(args, capture=False, check=True, timeout=25):
    proc = subprocess.run(["adb", *args], stdout=subprocess.PIPE if capture else None,
                          stderr=subprocess.PIPE if capture else None, timeout=timeout)
    if check and proc.returncode:
        err = proc.stderr.decode("utf-8", "replace") if capture and proc.stderr else ""
        raise subprocess.CalledProcessError(proc.returncode, proc.args, proc.stdout, err)
    return proc.stdout if capture else b""


def text(raw):
    return raw.decode("utf-8", "replace").strip()


def getprop(key):
    return text(adb(["shell", "getprop", key], capture=True, check=False, timeout=10)) or "unknown"


def foreground():
    raw = text(adb(["shell", "dumpsys", "activity", "activities"], capture=True, check=False, timeout=15))
    match = re.search(r"(?:mResumedActivity|topResumedActivity).*?([\w.]+/[^\s}]+)", raw)
    return match.group(1) if match else ""


def ui_tree():
    try:
        adb(["shell", "uiautomator", "dump", "/sdcard/hayalos-capture-window.xml"], timeout=22)
        raw = adb(["shell", "cat", "/sdcard/hayalos-capture-window.xml"], capture=True, timeout=10)
        root = ET.fromstring(raw.decode("utf-8", "replace"))
        parents = {child: parent for parent in root.iter() for child in list(parent)}
        return root, parents
    except Exception as exc:
        print("WARN UI hierarchy:", str(exc)[:200])
        return None, {}


def visible_texts():
    root, _ = ui_tree()
    if root is None:
        return []
    return [" ".join((node.attrib.get("text", ""), node.attrib.get("content-desc", ""))).strip()
            for node in root.iter("node") if (node.attrib.get("text") or node.attrib.get("content-desc"))]


def bounds_center(bounds):
    match = re.fullmatch(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", bounds or "")
    if not match:
        return None
    x1, y1, x2, y2 = map(int, match.groups())
    return ((x1+x2)//2, (y1+y2)//2) if x2 > x1 and y2 > y1 else None


def swipe_for_search(attempt):
    size = text(adb(["shell", "wm", "size"], capture=True, check=False))
    match = re.search(r"(?:Physical|Override) size:\s*(\d+)x(\d+)", size)
    width, height = map(int, match.groups()) if match else ((1920, 1080) if args.mode == "tv" else (1080, 2400))
    if attempt % 3 == 0:
        x = int(width * (0.18 if attempt % 2 == 0 else 0.78))
        adb(["shell", "input", "swipe", str(x), str(int(height*.78)), str(x), str(int(height*.35)), "350"], check=False, timeout=10)
    elif attempt % 3 == 1:
        y = int(height * .45)
        adb(["shell", "input", "swipe", str(int(width*.82)), str(y), str(int(width*.22)), str(y), "350"], check=False, timeout=10)
    else:
        y = int(height * .45)
        adb(["shell", "input", "swipe", str(int(width*.22)), str(y), str(int(width*.82)), str(y), "350"], check=False, timeout=10)


def tap(labels, timeout=7):
    if isinstance(labels, str):
        labels = [labels]
    deadline = time.monotonic() + timeout
    attempt = 0
    needle_list = [label.casefold() for label in labels]
    while time.monotonic() < deadline:
        root, parents = ui_tree()
        if root is not None:
            if not foreground().startswith(PKG + "/"):
                return False
            candidates = []
            for node in root.iter("node"):
                if node.get("package") != PKG:
                    continue
                value = (node.attrib.get("text") or node.attrib.get("content-desc") or "").strip()
                folded = value.casefold()
                score = next((0 if folded == needle else 1 for needle in needle_list if folded == needle), None)
                if score is None:
                    score = next((2 for needle in needle_list if needle in folded), None)
                if score is None:
                    continue
                current, chosen = node, node
                while current is not None:
                    if current.attrib.get("clickable") == "true" and bounds_center(current.attrib.get("bounds")):
                        chosen = current
                        break
                    current = parents.get(current)
                point = bounds_center(chosen.attrib.get("bounds"))
                if point:
                    candidates.append((score, point, value))
            if candidates:
                _, (x, y), found = sorted(candidates, key=lambda item: item[0])[0]
                adb(["shell", "input", "tap", str(x), str(y)], timeout=10)
                time.sleep(.65)
                print("TAPPED", labels[0], "=>", found)
                return True
        if not foreground().startswith(PKG + "/"):
            return False
        swipe_for_search(attempt)
        attempt += 1
        time.sleep(.2)
    print("WARN label not found:", " | ".join(labels))
    return False


def back():
    adb(["shell", "input", "keyevent", "4"], check=False, timeout=8)
    time.sleep(.5)


def note_failure(name, reason):
    failures.append({"file": name, "reason": str(reason)[:400]})
    print("FAILED_SCREEN", name, str(reason)[:220])


def shot(name, description, expected=None, require_expected=False):
    try:
        current = foreground()
        if not current.startswith(PKG + "/"):
            raise RuntimeError("HayalOS ön planda değil: " + (current or "bilinmiyor"))
        labels = visible_texts()
        normalized = "\n".join(labels).casefold()
        if require_expected and expected and not any(item.casefold() in normalized for item in expected):
            raise RuntimeError("Beklenen ekran işareti görünmüyor: " + " / ".join(expected))
        raw = adb(["exec-out", "screencap", "-p"], capture=True, timeout=30)
        image = Image.open(BytesIO(raw)).convert("RGB")
        if image.width < 640 or image.height < 360:
            raise RuntimeError(f"Beklenmeyen boyut: {image.width}x{image.height}")
        path = OUT / (name + ".webp")
        image.save(path, "WEBP", lossless=True, method=6)
        records.append({"file": path.name, "resolution": f"{image.width}x{image.height}",
                        "activity": current, "description": description,
                        "expected_markers": expected or [],
                        "app_version": VERSION, "apk_sha256": APK_SHA256,
                        "apk_source_commit": SOURCE_COMMIT, "build_run_id": BUILD_RUN_ID,
                        "captured_utc": datetime.now(timezone.utc).isoformat(timespec="seconds")})
        print("CAPTURED", path, f"{image.width}x{image.height}")
        return True
    except Exception as exc:
        note_failure(name + ".webp", exc)
        return False


def tap_capture(label, name, description, markers=None, return_back=True):
    if not tap(label):
        note_failure(name + ".webp", "Ekran erişim etiketi bulunamadı: " + str(label))
        return False
    ok = shot(name, description, markers or ([label] if isinstance(label, str) else label), require_expected=True)
    if return_back:
        back()
    return ok


def launch_app():
    adb(["shell", "am", "force-stop", PKG], check=False)
    adb(["shell", "am", "start", "-W", "-n", COMPONENT], check=False, timeout=50)
    deadline = time.monotonic() + 60
    while time.monotonic() < deadline:
        if foreground().startswith(PKG + "/"):
            return
        time.sleep(1)
    raise RuntimeError("HayalOS imzalı APK olarak ön plana gelmedi: " + (foreground() or "bilinmiyor"))


def run_setup_capture():
    stages = [
        ("kurulum-01-hos-geldiniz", "HayalOS'a hoş geldiniz"),
        ("kurulum-02-cihaz-profili", "Donanım ve sistem profili"),
        ("kurulum-03-tema-secimi", "Görünümünüzü belirleyin"),
        ("kurulum-04-kumanda-giris", "Kumanda ve giriş yöntemi"),
        ("kurulum-05-gerekli-izinler", "Özelliklerinizi hazırlayın"),
        ("kurulum-06-bildirim-izni", "Gelişmelerden haberdar olun"),
        ("kurulum-07-bilesen-secimi", "Modüler bileşenler"),
        ("kurulum-08-bilesen-indirme", "Bileşen kurulum merkezi"),
        ("kurulum-09-launcher-ayari", "HayalOS ile başlayın"),
        ("kurulum-10-tamamlandi", "HayalOS hazır"),
    ]
    current_text = "\n".join(visible_texts()).casefold()
    if not any(title.casefold() in current_text for _, title in stages):
        note_failure("kurulum", "Temiz açılışta kurulum sihirbazı gösterilmedi; ilk kurulum aşamaları erişilemedi.")
        return False
    for index, (name, title) in enumerate(stages):
        shot(name, f"İmzalı APK kurulum sihirbazı aşaması {index+1}/10: {title}.", [title], True)
        if index < len(stages) - 1:
            button = ["Başla"] if index == 0 else ["Devam et"]
            if not tap(button, timeout=10):
                note_failure(name, "Sonraki kurulum aşamasına geçiş düğmesi bulunamadı.")
                return False
    if not tap(["HayalOS'u aç", "HayalOS’u aç"], timeout=10):
        note_failure("kurulum-finish", "Kurulumun son aşaması tamamlanamadı; kalan modül çekimleri atlandı.")
        return False
    time.sleep(2)
    return True


def capture_settings():
    if not tap(["Ayarlar", "Ayarlar Merkezi", "AYAR"]):
        note_failure("ayarlar", "Ana ekrandan Ayarlar Merkezi açılamadı.")
        return
    shot("ayarlar-ana", "İmzalı APK Ayarlar Merkezi giriş görünümü.")
    categories = [
        "Görünüm", "Ana ekran", "Üst menü ve ikonlar", "Raflar ve kartlar", "Widget'ler", "Dock", "Akıllı sahneler",
        "Uygulamalar", "Kumanda", "Ses ve medya", "HayPlayer ve oynatma", "Profiller ve güvenlik",
        "Bildirim ve izin merkezi", "Aksesuarlar", "Güncellemeler", "Yedekleme", "Sistem", "HayCast • Sistem Bağlantıları",
    ]
    groups = ["Görünüm ve kişiselleştirme", "Uygulama yönetimi", "Kumanda ve medya", "Güvenlik ve gizlilik",
              "Bağlantı ve aksesuarlar", "Sistem ve bakım", "Cihaz bağlantısı"]
    for label in groups + categories:
        safe = re.sub(r"[^a-z0-9]+", "-", label.lower()).strip("-")
        if tap(label, timeout=3):
            shot("ayar-" + safe, f"Ayarlar kategorisi: {label}.", [label], True)
        else:
            note_failure("ayar-" + safe + ".webp", "Ayarlar kategorisi görünür UI ağacında bulunamadı: " + label)
    back()


def capture_home_editor():
    if not tap(["ANA", "Ana ekran", "Ana"]):
        note_failure("ana-ekran", "Ana ekrana dönülemedi.")
        return
    if not tap(["Ana Ekranı Düzenle", "Ana ekranı düzenle", "Düzenle"]):
        note_failure("ozellestirme", "Ana ekran editörü açma düğmesi bulunamadı.")
        return
    shot("ozellestirme-tum-ekran", "Ana ekran özelleştirme/editör penceresi, mevcut ayarları değiştirmeden.")
    targets = ["Tüm ekran", "Üst menü", "Dock", "Film rafı", "Dizi rafı", "TV rafı", "Favori TV", "Favori Radyo",
               "Radyo rafı", "İzlemeye devam et", "Büyük poster", "Widget rafı"]
    tabs = ["Genel", "Boyut", "Konum ve yerleşim", "Renkler", "Arka plan", "İkonlar", "Yazılar ve fontlar",
            "Çerçeve", "Gölge ve ışık", "Animasyon", "Kumanda odağı", "İçerik ve kaynaklar", "Hazır tasarımlar", "Yönetim ve sıfırlama"]
    for target in targets:
        target_slug = re.sub(r"[^a-z0-9]+", "-", target.lower()).strip("-")
        if not tap(target, timeout=4):
            note_failure("editor-hedef-" + target_slug, "Özelleştirme hedefi bulunamadı: " + target)
            continue
        shot("editor-hedef-" + target_slug, f"Ana ekran editörü hedefi: {target}; değer değiştirilmedi.", [target], True)
        for tab in tabs:
            tab_slug = re.sub(r"[^a-z0-9]+", "-", tab.lower()).strip("-")
            if tap(tab, timeout=2):
                shot("editor-" + target_slug + "-" + tab_slug,
                     f"Özelleştirme hedefi '{target}', sekme '{tab}'; yalnızca sekme gezinmesi, değer değiştirilmedi.",
                     [tab], True)
            else:
                # Target-specific layouts intentionally omit unsupported tabs.
                print("INFO editor tab absent for target:", target, tab)
    back()


def capture_other_screens():
    # Capture an honest clean-state view; no personal playlist/account/media source is added.
    surfaces = [
        (["HayPlayer", "Canlı TV", "TV"], "modul-hayplayer", "HayPlayer / Canlı TV modülü; test cihazında kişisel kaynak eklenmedi."),
        (["HayBook"], "modul-haybook", "HayBook modülü, temiz test cihazındaki gerçek durum."),
        (["HayCast"], "modul-haycast", "HayCast yerel bağlantı merkezi; pairing/session başlatılmadan gerçek temiz durum."),
        (["Uygulamalar", "Uygulama Merkezi"], "uygulama-merkezi", "Kurulu uygulamalara göre oluşturulmuş gerçek Uygulama Merkezi."),
        (["Favoriler"], "favoriler", "Gerçek Favoriler ekranı; temiz profilde boş olabilir."),
        (["İzin Merkezi", "Bildirim ve izin merkezi"], "izin-merkezi", "Uygulamanın gerçek izin durumu; test profili."),
    ]
    for labels, name, description in surfaces:
        tap(["ANA", "Ana ekran", "Ana"], timeout=4)
        tap_capture(labels, name, description, markers=None)


def capture_control_center():
    # Open the actual quick settings overlay from its Wi-Fi status button.
    if tap(["Wi-Fi"], timeout=4):
        shot("hizli-ayarlar", "Uygulamanın gerçek Hızlı Ayarlar paneli.", ["Hızlı ayarlar"], True)
        if tap(["Tüm kontrol merkezi"], timeout=5):
            shot("kontrol-merkezi", "Uygulama içi tüm Kontrol Merkezi; gerçek Hızlı Ayarlar eyleminden açıldı.",
                 ["Kontrol Merkezi", "Tüm kontrol merkezi"], True)
            back()
        else:
            note_failure("kontrol-merkezi.webp", "Hızlı Ayarlar panelinde gerçek Kontrol Merkezi bağlantısı bulunamadı.")
        back()
    else:
        note_failure("kontrol-merkezi.webp", "Kontrol merkezi için görünür bir gerçek UI girişi bulunamadı; ekran uydurulmadı.")


def main():
    if getprop("ro.kernel.qemu") != "1" and getprop("ro.boot.qemu") != "1":
        sys.exit("Yalnızca temiz bir Android emülatörü desteklenir.")
    installed = text(adb(["shell", "pm", "list", "packages", PKG], capture=True, check=False))
    if "package:" + PKG not in installed:
        raise RuntimeError(f"İmzalı HayalOS paketi kurulu değil: {PKG}")
    package_dump = text(adb(["shell", "dumpsys", "package", PKG], capture=True, check=False))
    version_match = re.search(r"versionName=([^\s]+)", package_dump)
    installed_version = version_match.group(1) if version_match else "unknown"
    if VERSION != "unknown" and installed_version != VERSION:
        raise RuntimeError(f"Sürüm uyuşmazlığı: beklenen {VERSION}, kurulu {installed_version}")
    if installed_version == "unknown" or VERSION == "unknown":
        sys.exit("Kurulu paket ve HAYALOS_VERSION gerekli.")
    launch_app()
    run_setup_capture()
    if not foreground().startswith(PKG + "/"):
        launch_app()
    setup_titles = ["HayalOS'a hoş geldiniz", "Donanım ve sistem profili", "Görünümünüzü belirleyin",
                    "Kumanda ve giriş yöntemi", "Özelliklerinizi hazırlayın", "Gelişmelerden haberdar olun",
                    "Modüler bileşenler", "Bileşen kurulum merkezi", "HayalOS ile başlayın", "HayalOS hazır"]
    current_text = "\n".join(visible_texts()).casefold()
    setup_still_open = any(title.casefold() in current_text for title in setup_titles)
    if setup_still_open:
        note_failure("launcher-pages", "Kurulum sihirbazı hâlâ ön planda; ana ekran/modül ekranları yanlış etiketlenmemesi için atlandı.")
    else:
        home_ok = shot("ana-ekran", "HayalOS ana ekranı, imzalı release APK'sının temiz emülatör profili.",
                       ["HayPlayer", "HayBook", "HayCast"], True)
        if home_ok:
            capture_control_center()
            capture_settings()
            capture_other_screens()
            capture_home_editor()
    device = {
        "manufacturer": getprop("ro.product.manufacturer"), "model": getprop("ro.product.model"),
        "android_release": getprop("ro.build.version.release"), "api_level": getprop("ro.build.version.sdk"),
        "abi": getprop("ro.product.cpu.abi"), "resolution": text(adb(["shell", "wm", "size"], capture=True)),
        "density": text(adb(["shell", "wm", "density"], capture=True)), "profile": args.mode,
    }
    manifest = {
        "source": "Screenshots captured directly from the installed signed HayalOS APK; no AI-generated or composited images.",
        "app_package": PKG, "app_version": installed_version, "apk_sha256": APK_SHA256,
        "source_commit": SOURCE_COMMIT, "android_build_run_id": BUILD_RUN_ID,
        "capture_utc": CAPTURE_UTC, "device": device, "screenshots": records, "failures": failures,
        "notes": ["UI pages were captured only when HayalOS was foreground.",
                  "No IPTV playlist, account, personal media, or HayCast pairing session was configured.",
                  "Customize editor navigation changes no setting values."]
    }
    (OUT / "screenshots.json").write_text(json.dumps(manifest, ensure_ascii=False, indent=2), encoding="utf-8")
    print(f"VERSION={installed_version} MODE={args.mode} API={device['api_level']} ABI={device['abi']} RESOLUTION={device['resolution']}")
    print(f"TOTAL_SCREENSHOTS={len(records)} FAILED_SCREENS={len(failures)}")
    if failures:
        sys.exit("Eksik ekranlar screenshots.json içinde listelendi.")
    if not any(s["file"] == "ana-ekran.webp" for s in records):
        sys.exit("Ana ekran doğrulanamadı; bu capture koşusu geçersiz.")


if __name__ == "__main__":
    main()
