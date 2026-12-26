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
    # Android 13 can lose an accessibility child during a window transition.
    # Limit traversal to important nodes and never reuse a stale XML snapshot.
    for attempt in range(3):
        if attempt:
            time.sleep(0.35 * attempt)
        path = f"/sdcard/hayalos-window-{time.monotonic_ns()}.xml"
        try:
            result = shell("uiautomator", "dump", "--compressed", path, check=False)
            if "dumped to" in result:
                root = ElementTree.fromstring(shell("cat", path, check=False))
                if root.tag == "hierarchy" and root.find("node") is not None:
                    return root
        except (ElementTree.ParseError, subprocess.TimeoutExpired):
            pass
        finally:
            shell("rm", "-f", path, check=False)
    return None


DETAIL_HEADERS = {
    "movie": ("HayalOS • Film", "HayalOS  •  Film"),
    "series": ("HayalOS • Dizi", "HayalOS  •  Dizi"),
    "live": ("HayalOS • Canlı TV", "HayalOS  •  Canlı TV"),
}


def _norm(value):
    return re.sub(r"\s+", " ", (value or "")).strip().casefold()


def detail_headers(kind, title=""):
    headers = DETAIL_HEADERS.get(kind)
    if headers:
        return headers
    return (title,) if title else ()


def _is_effectively_clickable(node, parent_of, target_pkg):
    cur = node
    while cur is not None:
        if target_pkg and cur.get("package", "") != target_pkg:
            break
        if cur.get("clickable") == "true":
            return True
        cur = parent_of.get(cur)
    return False


def locate(root, labels, picker=False, *, package=PACKAGE, prefer_clickable=False):
    if root is None:
        return None
    wanted = {_norm(label): idx for idx, label in enumerate(labels) if label}
    parent_of = {child: parent for parent in root.iter("node") for child in parent} if prefer_clickable else {}
    best = None
    best_rank = None
    for n in root.iter("node"):
        pkg = n.get("package", "")
        if not (pkg in ("com.android.documentsui", "com.google.android.documentsui") if picker else pkg == package):
            continue
        if n.get("enabled") != "true":
            continue
        values = {_norm(n.get(attr, "")) for attr in ("text", "content-desc")}
        matched = [wanted[v] for v in values if v in wanted]
        if not matched:
            continue
        bounds = list(map(int, re.findall(r"-?\d+", n.get("bounds", ""))))
        if len(bounds) == 4:
            x, y, right, bottom = bounds
            if right > x >= 0 and bottom > y >= 0:
                clickable = _is_effectively_clickable(n, parent_of, pkg) if prefer_clickable else True
                rank = (0 if clickable else 1, min(matched))
                if best_rank is None or rank < best_rank:
                    best_rank = rank
                    best = ((x + right) // 2, (y + bottom) // 2)
                    if rank == (0, 0):
                        return best
    return best


def is_pixel_launcher_anr(root, *, close=False):
    """Identify only the separate stock Pixel Launcher ANR, never HayalOS."""
    if root is None:
        return None
    texts = [
        ((n.get("text") or "") + " " + (n.get("content-desc") or "")).casefold()
        for n in root.iter("node")
        if n.get("package") == "android"
    ]
    joined = " ".join(texts)
    if "pixel launcher" not in joined or ("isn't responding" not in joined and "yanıt vermiyor" not in joined):
        return None
    return locate(root, ("Close app", "Uygulamayı kapat") if close else ("Wait", "Bekle"), package="android", prefer_clickable=True)


def wait(*labels, tap=False, picker=False, timeout=45, prefer_clickable=None):
    deadline = time.monotonic() + timeout
    use_clickable = tap if prefer_clickable is None else prefer_clickable
    pixel_anr_dismissals = 0
    while time.monotonic() < deadline:
        root = tree()
        # Android 13 shows a one-time navigation tutorial above immersive apps.
        # Only acknowledge this named system tip, never permissions or security prompts.
        if locate(root, ("Viewing full screen",), package="android"):
            ok = locate(root, ("Got it",), package="android", prefer_clickable=True)
            if ok:
                shell("input", "tap", *ok)
                time.sleep(.6)
                continue
        # On headless swiftshader cold boot, Pixel Launcher can briefly trigger an ANR
        # dialog above the app under test. If waiting repeatedly fails, dismiss
        # only the stock Pixel Launcher process; never close HayalOS or skip a step.
        if pixel_anr_dismissals < 5:
            close_stock = pixel_anr_dismissals >= 2
            button = is_pixel_launcher_anr(root, close=close_stock) or is_pixel_launcher_anr(root)
            if button:
                print("::warning::Dismissing unrelated Pixel Launcher ANR dialog.", flush=True)
                shell("input", "tap", *button)
                pixel_anr_dismissals += 1
                time.sleep(2)
                continue
        point = locate(root, labels, picker, prefer_clickable=use_clickable)
        if point:
            if tap:
                shell("input", "tap", *point)
                time.sleep(.6)
            return
        time.sleep(.4)
    visible = [(n.get("text") or n.get("content-desc"))[:60] for n in root.iter("node")
               if n.get("text") or n.get("content-desc")] if root is not None else ["UIAutomator dump alınamadı"]
    raise RuntimeError(f"Arayüz öğesi bulunamadı: {labels}. Görünen: {visible[:30]}")


def choose_media_file(filename, kind):
    """Select the real fixture in DocumentsUI, even if Recent shows only videos."""
    picker_labels = (filename, filename.rsplit(".", 1)[0])
    try:
        wait(*picker_labels, picker=True, tap=True, timeout=8)
        return
    except RuntimeError:
        pass
    # Some DocumentsUI versions keep the previous media filter when reopened.
    root = tree()
    chip = locate(root, ("Audio", "Ses", "Music", "Müzik") if kind == "audio" else ("Videos", "Videolar"), picker=True, prefer_clickable=True)
    if chip:
        shell("input", "tap", *chip)
        try:
            wait(*picker_labels, picker=True, tap=True, timeout=10)
            return
        except RuntimeError:
            pass
    # Both fixtures live in Downloads; switch to the actual storage root rather
    # than trusting the asynchronous Recent view. Never use a substitute intent.
    wait("Show roots", "Kökleri göster", "Gezinme çekmecesini aç", picker=True, tap=True, timeout=15)
    wait("Downloads", "İndirilenler", picker=True, tap=True, timeout=15)
    wait(*picker_labels, picker=True, tap=True, timeout=30)


def setup(capture=None):
    # Short displays omit SetupHero. The chapter heading remains visible.
    titles = ("HayalOS'a hoş geldiniz", "Donanım ve sistem profili", "Görünümünüzü belirleyin",
              "Kumanda ve giriş yöntemi", "Özelliklerinizi hazırlayın", "Gelişmelerden haberdar olun",
              "Modüler bileşenler", "Bileşen kurulum merkezi", "HayalOS ile başlayın", "HayalOS hazır")
    for step, title in enumerate(titles, 1):
        wait(f"ADIM {step} / 10", title)
        if capture:
            capture(f"kurulum-{step:02}", f"Kurulum {step}/10")
        wait("Başla" if step == 1 else "HayalOS'u aç" if step == 10 else "Devam et", tap=True)
    wait("HayPlayer")


def home():
    # Restart this task on the clean CI emulator without clearing preferences.
    shell("am", "force-stop", PACKAGE)
    launch()
    wait("HayCast")


def scroll_to(*labels, tap=False, attempts=5):
    """Scroll inside the current application window, never over a system prompt."""
    for attempt in range(attempts + 1):
        root = tree()
        point = locate(root, labels, prefer_clickable=tap)
        if point:
            if tap:
                shell("input", "tap", *point)
                time.sleep(.6)
            return
        if attempt == attempts or root is None:
            continue
        node = next((n for n in root.iter("node") if n.get("package") == PACKAGE), None)
        if node is None:
            break
        left, top, right, bottom = map(int, re.findall(r"-?\d+", node.get("bounds")))
        x = left + (right-left)*2//3
        y = top + (bottom-top)*3//4
        shell("input", "swipe", x, y, x, (top+bottom)//2, 420)
    raise RuntimeError(f"Kaydırma sonrası bulunamadı: {labels}")


def open_detail(kind, title, card_index=0):
    home()
    time.sleep(3)
    w, h = map(int, re.findall(r"(\d+)x(\d+)", shell("wm", "size"))[-1])
    headers = detail_headers(kind, title)
    for attempt in range(14):
        remaining = card_index
        root = tree()
        if root is not None:
            for node in root.iter("node"):
                if node.get("resource-id") != "hayal-card-" + kind:
                    continue
                x1, y1, x2, y2 = map(int, re.findall(r"\d+", node.get("bounds")))
                if y2-y1 < 35 or x2-x1 < 35:
                    continue
                if remaining:
                    remaining -= 1
                    continue
                shell("input", "tap", (x1+x2)//2, (y1+y2)//2)
                wait(*headers)
                scroll_to("Oynat", "Devam et", "Yayın yerini ara")
                return
        if attempt in (0, 3, 6):
            time.sleep(5)
        else:
            shell("input", "swipe", w//2, h*3//4, w//2, h*2//5, 500)
    raise RuntimeError(f"{title} kartı bulunamadı")
