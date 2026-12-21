"""Export the verified full editions once, outside APK assets. Never overwrite a published book."""
import hashlib
import json
import re
import subprocess
import sys
import tempfile
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1] / "app/src/main/assets/haybook"
TAG = "haybook-editions-v1"
APK = "HayalOS-4.4.0-ci.25.apk"
SHA = "b685c7e53bf868b86e71c4d83813c1514665ef179345649c554ef1e618a16b70"


def export(apk, target):
    with apk.open("rb") as src:
        if hashlib.file_digest(src, "sha256").hexdigest() != SHA:
            raise ValueError("Kaynak APK özeti değişti")
    with zipfile.ZipFile(apk) as archive:
        for row in INDEX.values():
            name = row["file"]
            if not re.fullmatch(r"(pg[0-9]+\.txt|wiki[0-9]+\.epub)", name):
                raise ValueError(name)
            data = archive.read("assets/haybook/starter/" + name)
            if hashlib.sha256(data).hexdigest() != row["sha256"]:
                raise ValueError(name)
            (target / name).write_bytes(data)


def gh(*args):
    return subprocess.check_output(["gh", "release", *args], text=True)


def publish(target):
    # Only a missing tag needs bootstrapping. The old APK is not a runtime dependency.
    tags = json.loads(gh("list", "--limit", "1000", "--json", "tagName"))
    exists = any(row["tagName"] == TAG for row in tags)
    assets = json.loads(gh("view", TAG, "--json", "assets"))["assets"] if exists else []
    present = {a["name"] for a in assets if a["state"] == "uploaded"}
    missing = [v["file"] for v in INDEX.values() if v["file"] not in present]
    if not missing:
        return
    gh("download", "v4.4.0-ci.25", "--pattern", APK, "--dir", str(target))
    export(target / APK, target)
    if not exists:
        gh("create", TAG, "--prerelease", "--latest=false", "--title", "HayBook • Tam kitaplar",
           "--notes", "HayBook kataloğundan seçilen basımlar ayrı ayrı indirilir.")
    for i in range(0, len(missing), 6):
        gh("upload", TAG, *(str(target / name) for name in missing[i:i+6]))


INDEX = json.loads((ROOT / "editions.json").read_text())
if __name__ == "__main__":
    plan = json.loads((ROOT / "starter_plan.json").read_text())
    assert set(INDEX) == {str(row["id"]) for row in plan}
    with tempfile.TemporaryDirectory() as directory:
        if sys.argv[1] == "--publish":
            publish(Path(directory))
        else:
            export(Path(sys.argv[1]), Path(directory))
    print(len(INDEX), "HayBook basımı")
