"""Install a complete, traceable screenshot set only after validating every image."""
import hashlib
import json
import os
import re
import shutil
from pathlib import Path
from gallery_catalog import required_screens

TARGET = Path("app/src/main/assets/guide/captures")

def validate_capture_set(root: Path, commit: str):
    if not re.fullmatch(r"[a-f0-9]{40}", commit):
        raise ValueError("Geçersiz APK commit kimliği")
    manifest, sources, apk_hashes, versions = [], {}, set(), set()
    for device in ("tv", "phone"):
        directory = root / ("gallery-" + device)
        rows = json.loads((directory / "screenshots.json").read_text())
        files = {name + ".webp" for name in required_screens(device)}
        if len(rows) != len(files) or {r["file"] for r in rows} != files:
            raise ValueError(f"Eksik veya yinelenen ekran ({device})")
        seen = set()
        for item in rows:
            row = dict(item)
            if row["device"] != device or row["commit"] != commit:
                raise ValueError("Kaynak veya cihaz uyuşmuyor")
            if not re.fullmatch(r"[a-f0-9]{64}", row["apk_sha256"]):
                raise ValueError("Geçersiz APK özeti")
            if not re.fullmatch(r"[a-f0-9]{64}", row["sha256"]):
                raise ValueError("Geçersiz ekran özeti")
            if row["sha256"] in seen:
                raise ValueError("Aynı ekran iki kez kaydedilmiş")
            seen.add(row["sha256"])
            if not row["version"] or not row["note"] or min(row["width"], row["height"]) < 320:
                raise ValueError("Çekim bilgileri eksik")
            apk_hashes.add(row["apk_sha256"])
            versions.add(row["version"])
            path = directory / row["file"]
            if hashlib.sha256(path.read_bytes()).hexdigest() != row["sha256"]:
                raise ValueError("Görüntü özeti uyuşmuyor")
            row["file"] = device + "-" + path.name
            sources[row["file"]] = path
            manifest.append(row)
    if len(apk_hashes) != 1 or len(versions) != 1:
        raise ValueError("Farklı APK'lardan galeri oluşturulamaz")
    return manifest, sources

def render_gallery(manifest, target):
    lines = [f'**{manifest[0]["version"]}** · APK commit `{manifest[0]["commit"][:8]}` · [Çekim ve bütünlük bilgileri]({target}/index.json)', ""]
    for device, label, width in (("tv","Android TV","520"),("phone","Telefon ve PWA","215")):
        rows = [row for row in manifest if row["device"] == device]
        lines += [f"### {label}", ""]
        # Show a preview of each primary interface, and retain all real screen links.
        featured = ("home","hayplayer","haybook","haycast","settings","health","ambient-preview") if device=="tv" else ("home","pwa","pwa-keyboard","pwa-files","pwa-nova-command","pwa-mosaic-pro","pwa-ivory-lounge")
        for name in featured:
            row = next(r for r in rows if r["file"] == f"{device}-{name}.webp")
            lines += [f'<a href="{target}/{row["file"]}"><img src="{target}/{row["file"]}" width="{width}" alt="{row["note"]}"></a>']
        lines += ["", "<details>", f"<summary>Tüm {len(rows)} ekranı göster</summary>", ""]
        for row in rows:
            lines += [f'[{row["note"]}]({target}/{row["file"]}) · {row["captured_at"][:10]} UTC  ']
        lines += ["", "</details>", ""]
    return "\n".join(lines)

def main():
    manifest, sources = validate_capture_set(Path("gallery"), os.environ["APK_SHA"])
    readme = Path("README.md")
    updated, count = re.subn(r"(?s)(?<=<!-- gallery-start -->).*?(?=<!-- gallery-end -->)",
        lambda _: "\n"+render_gallery(manifest,TARGET)+"\n", readme.read_text())
    if count != 1: raise ValueError("README galeri alanı eksik")
    # No published file changes until the full manifest + README replacement are validated.
    TARGET.mkdir(parents=True, exist_ok=True)
    prior_index = TARGET / "index.json"
    prior_names = set()
    if prior_index.is_file():
        prior_names = {r["file"] for r in json.loads(prior_index.read_text())
            if re.fullmatch(r"(tv|phone)-[a-z0-9-]+\.webp",r.get("file",""))}
    for name,path in sources.items():
        shutil.copyfile(path,TARGET/name)
    for obsolete in prior_names - sources.keys():
        (TARGET/obsolete).unlink(missing_ok=True)
    prior_index.write_text(json.dumps(manifest,ensure_ascii=False,indent=2)+"\n")
    readme.write_text(updated)

if __name__ == "__main__": main()
