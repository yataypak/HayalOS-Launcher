"""Check both remote distributions and the server-side action/permission contract."""
from pathlib import Path
import re

base = Path("haycast-pwa")
embedded = Path("app/src/main/assets/haycast")
for name in ("index.html", "sw.js", "manifest.webmanifest", "icon.svg"):
    assert (base / name).read_bytes() == (embedded / name).read_bytes(), f"HayCast copies differ: {name}"
html = (base / "index.html").read_text(encoding="utf-8")
server = Path("app/src/main/java/com/hayalos/launcher/HayTvPhoneRemote.kt").read_text(encoding="utf-8")
def kotlin_set(name):
    match = re.search(r"\b" + name + r"\s*=\s*setOf\(([^)]*)\)", server)
    assert match, name
    return set(re.findall(r'"([^"]+)"', match.group(1)))
allowed = kotlin_set("ALLOWED_ACTIONS")
buttons = set(re.findall(r'data-action="([a-z_]+)"', html))
assert buttons <= allowed, f"Unrecognized button commands: {buttons - allowed}"
scope = re.search(r"const playerCommandScopes=new Set\(\[([^\]]*)\]\)", html)
assert scope
assert set(re.findall(r"'([^']+)'", scope.group(1))) == kotlin_set("PLAYER_ACTIONS"), "Player scope mismatch"
assert "command('digit_'+i)" in html
assert 'action.startsWith("digit_")' in server
assert "mutableCommands.subscriptionCount.value == 0" in server
scripts = re.findall(r"<script>(.*?)</script>", html, flags=re.S)
assert len(scripts) in (1, 2)
Path("/tmp/haycast-inline.js").write_text("\n;\n".join(scripts), encoding="utf-8")
import json
worker = Path("cloudflare/haycast-relay/src/index.ts").read_text(encoding="utf-8")
for constant, filename in (("UI_HTML", "index.html"), ("UI_MANIFEST", "manifest.webmanifest"), ("UI_SW", "sw.js"), ("UI_ICON", "icon.svg")):
    line = next(line for line in worker.splitlines() if line.startswith("const " + constant + " = "))
    assert json.loads(line.split(" = ", 1)[1].removesuffix(";")) == (base / filename).read_text(encoding="utf-8"), f"Relay serves stale {filename}"
assert "beforeinstallprompt" in html and "appinstalled" in html and "updateViaCache" in html
print(f"Validated {len(buttons)} static controls, numeric keys, permission scopes and matching PWA copies.")

# PWA settings and drawer controls have concrete bindings, not demo-only callbacks.
for button in ("pwaClose","pwaRemote","pwaFull","pwaShortcuts","pwaUpdate","pwaInstall","pwaPermissions","pwaAbout","pwaGuide","pwaContact","pwaReport"):
    assert f'id="{button}"' in html and f"$('{button}').onclick=" in html, f"Unbound drawer button: {button}"
for preference in ("size","radius","gap","style","theme","background","labels","motion","haptics","layout","padHeight","keyHeight","openInput","longPress","doubleTap","deadzone","repeat","reconnect","autoUpdate","physicalKeys"):
    assert f"'{preference}'," in html, f"Missing settings editor: {preference}"
assert "localStorage.setItem(prefsKey" in html and "normalizePrefs" in html and "applyPrefs()" in html
sw_text = (base / "sw.js").read_text(encoding="utf-8")
sw_ver = re.search(r'CACHE\s*=\s*PREFIX\s*\+\s*"v(\d+)"', sw_text)
pwa_ver = re.search(r"const pwaVersion='(\d+)'", html)
assert sw_ver and pwa_ver and sw_ver.group(1) == pwa_ver.group(1), f"PWA version mismatch: sw={sw_ver and sw_ver.group(1)} html={pwa_ver and pwa_ver.group(1)}"
print("Validated advanced preferences, local persistence and drawer bindings.")

# V8 groups, keyboard and Android section routes.
for token in ('v8system','v8main','v8split','v8numbers','v8apps','v8input','v8media','v8tools','v8deck','v8lcd','v8SettingsTabs','v8LastCheck'):
    assert token in html, token
assert "[1,2,3,4,5,6,7,8,9,'←',0,'OK']" in html
for action in ('open_haytv','open_hayapps','open_haygame','open_haybook','open_notifications'):
    assert action in allowed and action in buttons, action
assert 'open_hayfeed' not in allowed and 'open_hayfeed' not in buttons and 'HayFeed' not in html, 'HayFeed residue found in HayCast'
assert set(re.findall(r'data-vp="([a-z_0-9]+)"',html)) <= allowed | kotlin_set("NATIVE_GAMEPAD_ACTIONS")
print("Validated V8 grouping, numeric order, gamepad actions and section shortcuts.")

assert "isNativeGamepadAction" in server and "dispatchNativeRemoteGamepad" in Path("app/src/main/java/com/hayalos/launcher/MainActivity.kt").read_text(encoding="utf-8")
assert "gamepad_l3" in html and "axis_" in html

# Premium layouts must retain every control group and restore the original order.
assert "function arrangeRemote(style)" in html
assert "arrangeRemote(p.style)" in html
layouts = ("classic", "orbit", "mosaic", "frost", "nova-command", "mosaic-pro", "ivory-lounge")
orders = []
for mode in layouts:
    match = re.search(r"(?:\b|['\"])" + re.escape(mode) + r"(?:['\"])?\s*:\[([^\]]+)\]", html)
    assert match, mode
    groups = re.findall(r"'([^']+)'", match.group(1))
    assert len(groups) == 9 and len(set(groups)) == 9, mode
    orders.append(tuple(groups))
    assert set(groups) == {".session", ".v8system", ".v8main", ".v8split", ".v8input", ".v8media", "#haybookRemote", ".v8tools", ".remote-feedback"}, mode

assert len(set(orders)) == len(layouts), "Premium layouts must have different reading orders"
styles = re.search(r"prefChoices=\{style:\[([^\]]+)\]", html)
assert styles and set(re.findall(r"'([^']+)'", styles.group(1))) == {
    "3d", "flat", "glass", "orbit", "mosaic", "frost", "nova-command", "mosaic-pro", "ivory-lounge"
}
for mode in layouts[-3:]:
    assert f'data-premium-layout="{mode}"' in html
    assert f"['{mode}','" in html, f"Missing saved/visible style option: {mode}"
    assert f'"skin-{mode}"' in Path("app/src/main/java/com/hayalos/launcher/HayCastApprovedLayout.kt").read_text(encoding="utf-8")
assert 'localPair' in html and 'preferredStyle' in html
assert 'HayCastApprovedLayout.pairingUrl' in Path("app/src/main/java/com/hayalos/launcher/PhoneEditCenter.kt").read_text(encoding="utf-8")
print("Validated nine remote styles, seven distinct control orders, and theme-aware QR links.")

# Automatic preview must honor TV preferences without disabling manual captures.
assert "api('/screen?preview=1')" in html
assert "mirrorTimer=setTimeout(tick,interval)" in html
assert 'automatic && !settings.enabled' in server
assert 'X-HayCast-Preview-Interval' in server
assert 'x-haycast-preview-interval' in server
capture_service = Path("app/src/main/java/com/hayalos/launcher/service/HayalRemoteAccessibilityService.kt").read_text(encoding="utf-8")
assert "HayCastPreviewPrefs.read(this@HayalRemoteAccessibilityService).quality" in capture_service

assert 'id="frostPadMode"' in html and "function arrangeFrostPad" in html, "Frost requires a real primary pad and D-pad switch"
