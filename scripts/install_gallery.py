"""Install the complete verified screenshot set for README and the next APK."""
import hashlib
import json
import os
import re
import shutil
from pathlib import Path

target = Path("app/src/main/assets/guide/captures")
screens = ["home", "movie", "series", "hayplayer", "haybook", "haycast", "settings", "apps", "search", "recent", "guide", "permissions"]
screens += [f"kurulum-{step:02}" for step in range(1, 11)]
manifest = []
hashes = set()
for device in ("tv", "phone"):
    source = Path("gallery/gallery-" + device)
    rows = json.loads((source / "screenshots.json").read_text())
    names = screens + (["pwa", "pwa-keyboard"] if device == "phone" else [])
    files = {name + ".webp" for name in names}
    if len(rows) != len(files) or {r["file"] for r in rows} != files:
        raise ValueError(f"Eksik veya yinelenen ekran ({device})")
    for row in rows:
        if row["device"] != device or row["commit"] != os.environ["APK_SHA"]:
            raise ValueError("Kaynak veya cihaz uyuşmuyor")
        hashes.add(row["apk_sha256"])
        path = source / row["file"]
        if hashlib.sha256(path.read_bytes()).hexdigest() != row["sha256"]:
            raise ValueError("Görüntü özeti uyuşmuyor")
        target.mkdir(parents=True, exist_ok=True)
        row["file"] = device + "-" + path.name
        shutil.copyfile(path, target / row["file"])
        manifest.append(row)
if len(hashes) != 1:
    raise ValueError("Farklı APK'lardan galeri oluşturulamaz")
(target / "index.json").write_text(json.dumps(manifest, ensure_ascii=False, indent=2) + "\n")
readme = Path("README.md")
lines = [f'**{manifest[0]["version"]}** · [Çekim bilgileri]({target}/index.json)', ""]
for device, label in (("tv", "Android TV"), ("phone", "Telefon")):
    lines += ["### " + label, ""]
    for row in manifest:
        if row["device"] == device:
            lines += [f'[{row["note"]}]({target}/{row["file"]}) · {row["captured_at"][:10]} UTC · `{row["commit"][:8]}`  ']
    lines += [""]
lines.insert(2, f'![Ana ekran]({target}/tv-home.webp)\n')
updated, count = re.subn(r"(?s)(?<=<!-- gallery-start -->).*?(?=<!-- gallery-end -->)",
                         lambda _: "\n"+"\n".join(lines)+"\n", readme.read_text())
if count != 1:
    raise ValueError("README galeri alanı eksik")
readme.write_text(updated)
