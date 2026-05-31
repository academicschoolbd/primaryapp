"""Generate simple launcher PNG icons for NBGPS app.

Run: python3 scripts/gen_icons.py
"""
from PIL import Image, ImageDraw
import os

HERE = os.path.dirname(os.path.abspath(__file__))
OUT_BASE = os.path.join(HERE, "..", "app", "src", "main", "res")

DENSITIES = [
    ("mipmap-mdpi", 48),
    ("mipmap-hdpi", 72),
    ("mipmap-xhdpi", 96),
    ("mipmap-xxhdpi", 144),
    ("mipmap-xxxhdpi", 192),
]

BG_COLOR = (25, 118, 210, 255)
FG_COLOR = (255, 255, 255, 255)


def draw_icon(size: int, round_icon: bool = False) -> Image.Image:
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    if round_icon:
        draw.ellipse([0, 0, size - 1, size - 1], fill=BG_COLOR)
    else:
        r = max(2, size // 12)
        draw.rounded_rectangle([0, 0, size - 1, size - 1], radius=r, fill=BG_COLOR)

    pad = size * 0.22
    x0, y0, x1, y1 = pad, pad, size - pad, size - pad
    rr = max(2, int(size * 0.04))
    draw.rounded_rectangle([x0, y0, x1, y1], radius=rr, fill=FG_COLOR)
    line_h = max(2, size // 28)
    cx0 = x0 + (x1 - x0) * 0.12
    cx1 = x1 - (x1 - x0) * 0.12
    n_lines = 4
    spacing = (y1 - y0 - 2 * line_h) / (n_lines + 1)
    for i in range(1, n_lines + 1):
        ly = y0 + spacing * i
        right = cx1 - (i - 1) * (size * 0.04)
        draw.rounded_rectangle(
            [cx0, ly, max(cx0 + line_h, right), ly + line_h],
            radius=line_h // 2,
            fill=BG_COLOR,
        )
    return img


def main() -> None:
    for folder, size in DENSITIES:
        outdir = os.path.join(OUT_BASE, folder)
        os.makedirs(outdir, exist_ok=True)
        draw_icon(size, False).save(os.path.join(outdir, "ic_launcher.png"))
        draw_icon(size, True).save(os.path.join(outdir, "ic_launcher_round.png"))
        print(f"Wrote {folder} icons ({size}x{size})")


if __name__ == "__main__":
    main()
