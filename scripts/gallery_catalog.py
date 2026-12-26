"""One authoritative checklist for signed APK screenshot capture and publishing."""
BASE_SCREENS = (
    "home","movie","series","hayplayer","haybook","haycast","settings","apps","search","recent",
    "guide","permissions","control","updates","health","about","contact","diagnostics","themes","wallpaper","ambient","ambient-preview","haycast-files",
)
SETUP_SCREENS = tuple(f"kurulum-{i:02}" for i in range(1,11))
TV_THEME_NAMES = (
    ("skin-nature","Doğa"),("skin-islamic","İslami"),("skin-space","Uzay"),
    ("skin-aurora-glass","Kuzey Işığı Camı"),("skin-obsidian-cinema","Obsidyen Sinema"),
    ("skin-solar-luxe","Güneş Işıltısı"),("skin-nova-command","Yıldız Komuta"),
    ("skin-mosaic-pro","Mozaik"),("skin-ivory-lounge","Fildişi Salonu"),
    ("skin-aurora-tv","Kuzey Işığı TV"),("skin-gold-vista","Altın Manzara"),
    ("skin-web-aurora-experience","Kuzey Işığı Deneyimi"),("skin-web-signature-studio","İmza Stüdyosu"),
    ("skin-eclipse-orbit","Tutulma Yörüngesi"),
    ("skin-terra-atelier","Toprak Atölyesi"),
    ("skin-gold-aurora","Altın Şafak"),
    ("skin-sky-cloud","Bulut Gökyüzü"),
    ("skin-neon-circuit","Neon Devre"),
    ("skin-grand-theater","Büyük Perde"),
)
PREMIUM_IDS = tuple(id for id, _ in TV_THEME_NAMES)
PWA_STYLES = ("orbit","mosaic","frost","nova-command","mosaic-pro","ivory-lounge")
def required_screens(device):
    if device not in ("tv","phone"): raise ValueError(f"Unknown capture target: {device}")
    common = BASE_SCREENS + SETUP_SCREENS
    if device == "tv":
        return common + tuple("theme-"+id.removeprefix("skin-") for id,_ in TV_THEME_NAMES) + tuple(
            "theme-"+id.removeprefix("skin-")+"-"+section for id in PREMIUM_IDS for section in ("hayplayer","haybook","haycast"))
    return common + ("pwa","pwa-keyboard","pwa-files") + tuple("pwa-"+style for style in PWA_STYLES)
