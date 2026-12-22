"""UIAutomator helpers shared by the signed APK test and gallery."""
import re
import subprocess
import time
from xml.etree import ElementTree

PACKAGE = "com.hayalos.launcher"


def shell(*args, check=True):
    return subprocess.run(["adb", "shell", *map(str, args)], check=check,
                          text=True, capture_output=True, timeout=35).stdout.strip()


def launch():
    shell("am", "start", "-W", "-n", PACKAGE + "/.MainActivity")


def tree():
    # A failed dump must never leave a previous screen available for matching.
    path = "/sdcard/hayalos-window.xml"
    result = shell("uiautomator", "dump", path, check=False)
    if "dumped to" not in result:
        return None
    return ElementTree.fromstring(shell("cat", path))


def locate(root, labels, picker=False):
    if root is None:
        return None
    for n in root.iter("node"):
        pkg = n.get("package", "")
        if not (pkg in ("com.android.documentsui", "com.google.android.documentsui") if picker else pkg == PACKAGE):
            continue
        if n.get("enabled") != "true":
            continue
        values = {n.get(attr, "").strip().casefold() for attr in ("text", "content-desc")}
        if not any(label.casefold() in values for label in labels):
            continue
        bounds = list(map(int, re.findall(r"-?\d+", n.get("bounds", ""))))
        if len(bounds) == 4:
            x, y, right, bottom = bounds
            if right > x >= 0 and bottom > y >= 0:
                return ((x + right) // 2, (y + bottom) // 2)
    return None


def wait(*labels, tap=False, picker=False, timeout=45):
    deadline = time.monotonic() + timeout
    while time.monotonic() < deadline:
        point = locate(tree(), labels, picker)
        if point:
            if tap:
                shell("input", "tap", *point)
                time.sleep(.6)
            return
        time.sleep(.4)
    raise RuntimeError(f"Arayüz öğesi bulunamadı: {labels}")


def setup(capture=None):
    for step in range(1, 11):
        wait(f"ADIM {step} / 10")
        if capture:
            capture(f"kurulum-{step:02}", f"Kurulum {step}/10")
        wait("Başla" if step == 1 else "HayalOS'u aç" if step == 10 else "Devam et", tap=True)
    wait("HayPlayer")


def home():
    # Restart this task on the clean CI emulator without clearing preferences.
    shell("am", "force-stop", PACKAGE)
    launch()
    wait("HayCast")
