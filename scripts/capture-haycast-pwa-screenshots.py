#!/usr/bin/env python3
"""Capture the real HayCast PWA UI in Chromium; backend responses are an explicit test mock."""
from datetime import datetime, timezone
from http.server import SimpleHTTPRequestHandler, ThreadingHTTPServer
import json
import os
from pathlib import Path
import threading

from playwright.sync_api import sync_playwright

ROOT = Path("haycast-pwa").resolve()
OUT = Path(os.environ.get("HAYCAST_CAPTURE_DIR", "docs/screenshots/captures/haycast-pwa"))
OUT.mkdir(parents=True, exist_ok=True)
CALLS = []
FAILURES = []


class Handler(SimpleHTTPRequestHandler):
    def __init__(self, *args, **kwargs):
        super().__init__(*args, directory=str(ROOT), **kwargs)

    def log_message(self, *_args):
        pass

    def reply(self, obj):
        raw = json.dumps(obj).encode()
        self.send_response(200)
        self.send_header("Content-Type", "application/json")
        self.send_header("Content-Length", str(len(raw)))
        self.end_headers()
        self.wfile.write(raw)

    def do_GET(self):
        path = self.path.split("?")[0]
        if path == "/pairing-status":
            return self.reply({"approved": True, "connected": True,
                               "scopes": ["remote", "screen", "apps", "player", "content", "media"],
                               "token": "capture-mock-token"})
        if path == "/installed-apps":
            return self.reply({"items": [{"packageName": "mock.youtube", "label": "YouTube"},
                                          {"packageName": "mock.other", "label": "Other TV App"}]})
        if path == "/status":
            return self.reply({"title": "Mock TV", "playing": False})
        return super().do_GET()

    def do_POST(self):
        path = self.path.split("?")[0]
        raw = self.rfile.read(int(self.headers.get("Content-Length", "0")))
        try:
            CALLS.append((path, json.loads(raw or b"{}")))
        except Exception:
            CALLS.append((path, {}))
        self.reply({"ok": True})


def save(page, name, description, device="Android phone viewport 360x800 CSS px, DPR 3"):
    target = OUT / (name + ".webp")
    page.screenshot(path=str(target), type="webp", quality=100, scale="device")
    print("CAPTURED", target, page.evaluate("[innerWidth, innerHeight, devicePixelRatio]"))
    return {"file": target.name, "description": description, "resolution": "1080x2400",
            "browser": "Chromium", "viewport_css": "360x800", "device_scale_factor": 3,
            "backend": "Local test-only mock TV; not paired to a physical HayalOS device.",
            "app_version": os.environ.get("HAYALOS_VERSION", "unknown"),
            "apk_sha256": os.environ.get("HAYALOS_APK_SHA256", "unknown"),
            "apk_source_commit": os.environ.get("HAYALOS_SOURCE_COMMIT", "unknown"),
            "build_run_id": os.environ.get("HAYALOS_BUILD_RUN_ID", "unknown"),
            "pwa_source_commit": os.environ.get("GITHUB_SHA", "unknown"),
            "captured_utc": datetime.now(timezone.utc).isoformat(timespec="seconds")}


def main():
    server = ThreadingHTTPServer(("127.0.0.1", 0), Handler)
    threading.Thread(target=server.serve_forever, daemon=True).start()
    url = f"http://127.0.0.1:{server.server_port}/index.html?token=capture-mock-token"
    results = []
    try:
        with sync_playwright() as p:
            launch_options = {"headless": True, "args": ["--no-sandbox"]}
            if os.environ.get("PLAYWRIGHT_CHROMIUM_EXECUTABLE_PATH"):
                launch_options["executable_path"] = os.environ["PLAYWRIGHT_CHROMIUM_EXECUTABLE_PATH"]
            browser = p.chromium.launch(**launch_options)
            context = browser.new_context(viewport={"width": 360, "height": 800}, device_scale_factor=3,
                                         is_mobile=True, has_touch=True, service_workers="block")
            page = context.new_page()
            page_errors = []
            page.on("pageerror", lambda err: page_errors.append(str(err)))
            page.goto(url, wait_until="networkidle")
            page.locator("#shortcuts button").first.wait_for(timeout=15000)
            if page.locator("#haycastInstallNotice").is_visible():
                page.locator("#haycastInstallLater").click()
            page.wait_for_function("document.getElementById('remoteFeedback').textContent.includes('Mock TV') || document.getElementById('remoteFeedback').textContent.includes('TV bağlı')", timeout=15000)
            results.append(save(page, "haycast-pwa-01-kumanda", "HayCast PWA gerçek ana kumanda görünümü; test backend'i Mock TV olarak açıkça belirtir."))

            page.locator("#inputToggle").click()
            page.locator("#inputFold").wait_for(state="visible")
            page.wait_for_timeout(250)
            results.append(save(page, "haycast-pwa-02-klavye", "PWA sanal klavye ve yazı girişi paneli; aynı gerçek arayüzde açıldı."))

            touchpad = page.locator(".touchpad").first
            touchpad.scroll_into_view_if_needed()
            box = touchpad.bounding_box()
            if box:
                page.mouse.move(box["x"] + box["width"] * 0.63, box["y"] + box["height"] * 0.55)
                page.mouse.down()
                page.mouse.move(box["x"] + box["width"] * 0.68, box["y"] + box["height"] * 0.61, steps=4)
                page.mouse.up()
            page.wait_for_timeout(250)
            results.append(save(page, "haycast-pwa-03-touchpad", "PWA touchpad yüzeyi, fare/dokunma hareketiyle gerçek UI üzerinde etkileştirildi."))

            page.locator("#pwaEdge").click()
            page.locator("#pwaDrawer [data-open=gamepad]").click()
            page.locator(".v8deck").wait_for(state="visible", timeout=8000)
            page.wait_for_timeout(250)
            results.append(save(page, "haycast-pwa-04-gamepad-pro", "HayCast PWA Gamepad Pro görünümü; sanal analog ve D-pad; fiziksel gamepad bağlantısı iddia edilmez."))
            if page_errors:
                FAILURES.extend({"kind": "pageerror", "message": err} for err in page_errors)
            if len(results) != 4:
                raise RuntimeError(f"Dört PWA ekranından {len(results)} tanesi alındı.")
            browser.close()
    finally:
        server.shutdown()

    manifest = {
        "source": "Real HayCast PWA HTML/JavaScript from this repository rendered in Chromium; screenshots are not AI-generated.",
        "app_version": os.environ.get("HAYALOS_VERSION", "unknown"),
        "android_signed_apk_sha256": os.environ.get("HAYALOS_APK_SHA256", "unknown"),
        "android_release_source_commit": os.environ.get("HAYALOS_SOURCE_COMMIT", "unknown"),
        "android_build_run_id": os.environ.get("HAYALOS_BUILD_RUN_ID", "unknown"),
        "pwa_source_commit": os.environ.get("GITHUB_SHA", "unknown"),
        "capture_utc": datetime.now(timezone.utc).isoformat(timespec="seconds"),
        "screenshots": results, "failures": FAILURES,
        "notes": ["The PWA visual source is the actual haycast-pwa/index.html shipped by the repository.",
                  "A local mock TV backend returned a mock connected/approved state only for UI rendering; no physical TV, Wi-Fi pairing, live command, Android receiver, or gamepad hardware was used.",
                  "Gamepad Pro shows the real virtual controller UI, not a connected physical gamepad."]
    }
    (OUT / "screenshots.json").write_text(json.dumps(manifest, ensure_ascii=False, indent=2), encoding="utf-8")
    if len(results) != 4:
        raise SystemExit("PWA capture incomplete.")
    print("PWA_SCREENSHOTS=4")


if __name__ == "__main__":
    main()
