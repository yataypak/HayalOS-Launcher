"""Quality guard for real screenshots: reject visually near-identical captures."""
from PIL import Image, ImageChops, ImageStat

def visually_duplicate(first: Image.Image, second: Image.Image) -> bool:
    # Compare only equal geometry within the same device capture set.
    if first.size != second.size:
        return False
    diff = ImageChops.difference(first.convert("RGB"), second.convert("RGB"))
    # The known mislabeled control-center capture differs from home by
    # about 0.13/255 average channel units (clock/status only).
    return sum(ImageStat.Stat(diff).mean) / 3.0 < 0.25
