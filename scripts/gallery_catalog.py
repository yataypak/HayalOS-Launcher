"""One authoritative checklist for signed APK screenshot capture and publishing."""
BASE_SCREENS = (
    "home","movie","series","hayplayer","haybook","haycast","settings","apps","search","recent",
    "guide","permissions","control","updates","health","about","contact","diagnostics","themes","wallpaper","ambient","ambient-preview","haycast-files",
)
SETUP_SCREENS = tuple(f"kurulum-{i:02}" for i in range(1,11))
TV_THEME_NAMES = (
    ("skin-nature","Doğa"),("skin-islamic","İslami"),("skin-space","Uzay"),
    ("skin-aurora-glass","Aurora Glass"),("skin-obsidian-cinema","Obsidian Cinema"),
    ("skin-solar-luxe","Solar Luxe"),("skin-nova-command","Nova Command"),
    ("skin-mosaic-pro","Mosaic Pro"),("skin-ivory-lounge","Ivory Lounge"),
    ("skin-aurora-tv","Hayal Aurora TV"),("skin-gold-vista","Hayal Gold Vista"),
    ("skin-web-aurora-experience","Aurora Experience"),("skin-web-signature-studio","Signature Studio"),
)
PREMIUM_IDS = ("skin-nova-command","skin-mosaic-pro","skin-ivory-lounge","skin-aurora-tv","skin-gold-vista","skin-web-aurora-experience","skin-web-signature-studio")
PWA_STYLES = ("orbit","mosaic","frost","nova-command","mosaic-pro","ivory-lounge")
def required_screens(device):
    if device not in ("tv","phone"): raise ValueError(f"Unknown capture target: {device}")
    common = BASE_SCREENS + SETUP_SCREENS
    if device == "tv":
        return common + tuple("theme-"+id.removeprefix("skin-") for id,_ in TV_THEME_NAMES) + tuple(
            "theme-"+id.removeprefix("skin-")+"-"+section for id in PREMIUM_IDS for section in ("hayplayer","haybook","haycast"))
    return common + ("pwa","pwa-keyboard","pwa-files") + tuple("pwa-"+style for style in PWA_STYLES)
