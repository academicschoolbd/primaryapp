"""Render a static PNG mockup of the NBGPS home screen.

Used to show stakeholders what the screen looks like without having to
build the APK. Outputs `docs/home_preview.png`.

This mockup reflects the latest design:
  - Emerald + amber school palette (no more corporate blue copy-paste).
  - Solid emerald top bar with school crest in the title.
  - Greeting hero with asymmetric corners + decorative cutout.
  - Find Result CTA card.
  - Chip-style section headers with emoji.
  - Single-column horizontal module cards with leading accent stripes.
  - Per-class WhatsApp group join card (replaces the generic socials).

Run: python3 scripts/render_home_preview.py
"""
from __future__ import annotations

import os
from PIL import Image, ImageDraw, ImageFont

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, "..", "docs", "home_preview.png")
FONT_DIR = os.path.join(HERE, "..", "app", "src", "main", "res", "font")
TIRO = os.path.join(FONT_DIR, "tiro_bangla.ttf")

# Phone-shaped canvas (2x density for crispness)
W, H = 720, 1850
SCALE = 2


def font(size):
    return ImageFont.truetype(TIRO, size * SCALE)


def hex_to_rgb(h):
    h = h.lstrip("#")
    return tuple(int(h[i : i + 2], 16) for i in (0, 2, 4))


def rounded_rect(box, radius_tl, radius_tr, radius_br, radius_bl, fill, gradient=None):
    x0, y0, x1, y1 = box
    # Asymmetric rounded rect via a mask + filled image
    layer = Image.new("RGBA", (x1 - x0, y1 - y0), (0, 0, 0, 0))
    ld = ImageDraw.Draw(layer)
    if gradient:
        # vertical gradient
        for y in range(y1 - y0):
            t = y / max(1, y1 - y0 - 1)
            segs = len(gradient) - 1
            local = t * segs
            seg = min(int(local), segs - 1)
            tt = local - seg
            a, b = gradient[seg], gradient[seg + 1]
            r = int(a[0] + (b[0] - a[0]) * tt)
            g = int(a[1] + (b[1] - a[1]) * tt)
            bl = int(a[2] + (b[2] - a[2]) * tt)
            ld.line([(0, y), (x1 - x0, y)], fill=(r, g, bl, 255))
    else:
        ld.rectangle([0, 0, x1 - x0, y1 - y0], fill=fill + (255,))
    # Build mask with asymmetric corners using ellipse + rectangle composition
    mask = Image.new("L", (x1 - x0, y1 - y0), 0)
    md = ImageDraw.Draw(mask)
    md.rectangle([0, 0, x1 - x0, y1 - y0], fill=255)
    # Cut corners by drawing transparent over each corner
    cuts = [
        (0, 0, radius_tl, "tl"),
        (x1 - x0 - radius_tr, 0, radius_tr, "tr"),
        (0, y1 - y0 - radius_bl, radius_bl, "bl"),
        (x1 - x0 - radius_br, y1 - y0 - radius_br, radius_br, "br"),
    ]
    cut = Image.new("L", (x1 - x0, y1 - y0), 0)
    cd = ImageDraw.Draw(cut)
    for cx, cy, r, _ in cuts:
        if r <= 0:
            continue
        cd.rectangle([cx, cy, cx + r, cy + r], fill=255)
    # ellipse for each rounded corner
    rounds = Image.new("L", (x1 - x0, y1 - y0), 0)
    rd = ImageDraw.Draw(rounds)
    if radius_tl:
        rd.ellipse([0, 0, 2 * radius_tl, 2 * radius_tl], fill=255)
    if radius_tr:
        rd.ellipse([x1 - x0 - 2 * radius_tr, 0, x1 - x0, 2 * radius_tr], fill=255)
    if radius_bl:
        rd.ellipse([0, y1 - y0 - 2 * radius_bl, 2 * radius_bl, y1 - y0], fill=255)
    if radius_br:
        rd.ellipse([x1 - x0 - 2 * radius_br, y1 - y0 - 2 * radius_br, x1 - x0, y1 - y0], fill=255)
    # final mask = full - cut + rounds
    from PIL import ImageChops
    mask = ImageChops.subtract(mask, cut)
    mask = ImageChops.add(mask, rounds)

    img.paste(layer, (x0, y0), mask)


def text_left(xy, label, fnt, fill):
    draw.text(xy, label, font=fnt, fill=fill)


def text_centered(xy, label, fnt, fill):
    bbox = draw.textbbox((0, 0), label, font=fnt)
    tw = bbox[2] - bbox[0]
    th = bbox[3] - bbox[1]
    draw.text((xy[0] - tw // 2, xy[1] - th // 2), label, font=fnt, fill=fill)


# ------------------------------------------------------------------
img = Image.new("RGB", (W * SCALE, H * SCALE), hex_to_rgb("FAF8F4"))
draw = ImageDraw.Draw(img)

WHITE = hex_to_rgb("FFFFFF")
INK = hex_to_rgb("111827")
INK_SOFT = hex_to_rgb("4B5563")

EMERALD = hex_to_rgb("0F766E")
EMERALD_DARK = hex_to_rgb("064E3B")
AMBER = hex_to_rgb("F59E0B")
PINK = hex_to_rgb("EC4899")

ACCENT_EMERALD = hex_to_rgb("059669")
ACCENT_SKY = hex_to_rgb("0284C7")
ACCENT_AMBER = hex_to_rgb("D97706")
ACCENT_VIOLET = hex_to_rgb("7C3AED")
ACCENT_ROSE = hex_to_rgb("E11D48")
ACCENT_TEAL = hex_to_rgb("0D9488")
ACCENT_INDIGO = hex_to_rgb("4F46E5")
WA_GREEN = hex_to_rgb("25D366")
WA_GREEN_DARK = hex_to_rgb("128C7E")

# Status bar
draw.rectangle([0, 0, W * SCALE, 28 * SCALE], fill=EMERALD_DARK)
text_left((20 * SCALE, 7 * SCALE), "9:41", font(11), WHITE)
text_left(((W - 60) * SCALE, 7 * SCALE), "100%", font(10), WHITE)

# Top bar (solid emerald — different from blue gradient)
draw.rectangle([0, 28 * SCALE, W * SCALE, 100 * SCALE], fill=EMERALD)
# Hamburger
for y in (54, 61, 68):
    draw.rectangle([18 * SCALE, y * SCALE, 38 * SCALE, (y + 2) * SCALE], fill=WHITE)
# School crest circle
draw.ellipse(
    [54 * SCALE, 50 * SCALE, 90 * SCALE, 86 * SCALE],
    fill=hex_to_rgb("0F766E"), outline=hex_to_rgb("d6f5ec"), width=2,
)
text_centered((72 * SCALE, 68 * SCALE), "📚", font(14), WHITE)
# School name
text_left((100 * SCALE, 50 * SCALE), "NBGPS", font(15), WHITE)
text_left((100 * SCALE, 72 * SCALE), "Pratomik Bidyalay", font(10), hex_to_rgb("ddffee"))
# Right icons
draw.ellipse(
    [(W - 100) * SCALE, 56 * SCALE, (W - 80) * SCALE, 76 * SCALE],
    outline=WHITE, width=2,
)
draw.ellipse(
    [(W - 60) * SCALE, 56 * SCALE, (W - 40) * SCALE, 76 * SCALE],
    outline=WHITE, width=2,
)
draw.ellipse(
    [(W - 45) * SCALE, 53 * SCALE, (W - 36) * SCALE, 62 * SCALE],
    fill=hex_to_rgb("FFE082"),
)

# ----------------------------------------------------------------
# Greeting hero with asymmetric corners
PAD = 16
hero_y0, hero_y1 = 120, 290
rounded_rect(
    [PAD * SCALE, hero_y0 * SCALE, (W - PAD) * SCALE, hero_y1 * SCALE],
    radius_tl=28 * SCALE,
    radius_tr=28 * SCALE,
    radius_br=24 * SCALE,
    radius_bl=60 * SCALE,
    fill=EMERALD,
    gradient=[EMERALD, EMERALD_DARK],
)
# Decorative cutout circle
overlay = Image.new("RGBA", img.size, (0, 0, 0, 0))
od = ImageDraw.Draw(overlay)
od.ellipse(
    [(W - 70) * SCALE, (hero_y0 - 50) * SCALE,
     (W + 80) * SCALE, (hero_y0 + 100) * SCALE],
    fill=(255, 255, 255, 18),
)
img.paste(overlay, (0, 0), overlay)

text_left(((PAD + 18) * SCALE, (hero_y0 + 22) * SCALE), "Nomoshkar!", font(20), WHITE)
text_left(((PAD + 18) * SCALE, (hero_y0 + 56) * SCALE),
          "Apnar shontaner shokol", font(13), hex_to_rgb("e8fff5"))
text_left(((PAD + 18) * SCALE, (hero_y0 + 76) * SCALE),
          "totthho, folafol o pathyoboi —", font(13), hex_to_rgb("e8fff5"))
text_left(((PAD + 18) * SCALE, (hero_y0 + 96) * SCALE),
          "ek jaygay", font(13), hex_to_rgb("e8fff5"))
# Star pill
draw.rounded_rectangle(
    [(PAD + 18) * SCALE, (hero_y0 + 124) * SCALE,
     (PAD + 184) * SCALE, (hero_y0 + 152) * SCALE],
    radius=16 * SCALE, fill=hex_to_rgb("0a544e"),
)
text_left(((PAD + 30) * SCALE, (hero_y0 + 130) * SCALE),
          "★ Class 1 — Class 5", font(11), WHITE)

# ----------------------------------------------------------------
# Find Result CTA card
cta_y = hero_y1 + 14
rounded_rect(
    [PAD * SCALE, cta_y * SCALE, (W - PAD) * SCALE, (cta_y + 88) * SCALE],
    radius_tl=20 * SCALE, radius_tr=20 * SCALE,
    radius_br=20 * SCALE, radius_bl=20 * SCALE,
    fill=WHITE,
)
# Icon circle (amber tint)
draw.ellipse(
    [(PAD + 16) * SCALE, (cta_y + 16) * SCALE,
     (PAD + 70) * SCALE, (cta_y + 70) * SCALE],
    fill=hex_to_rgb("FEF3C7"),
)
text_centered(((PAD + 43) * SCALE, (cta_y + 43) * SCALE), "🔍", font(20), AMBER)
# Title
text_left(((PAD + 86) * SCALE, (cta_y + 22) * SCALE),
          "Folafol Khujun", font(15), INK)
text_left(((PAD + 86) * SCALE, (cta_y + 48) * SCALE),
          "Class, shakha, roll diye khujun", font(11), INK_SOFT)
# Right arrow circle
draw.ellipse(
    [(W - PAD - 50) * SCALE, (cta_y + 28) * SCALE,
     (W - PAD - 14) * SCALE, (cta_y + 64) * SCALE],
    fill=EMERALD,
)
text_centered(((W - PAD - 32) * SCALE, (cta_y + 46) * SCALE), "›", font(20), WHITE)

# ----------------------------------------------------------------
# Section header chip
sh_y = cta_y + 108
draw.rounded_rectangle(
    [PAD * SCALE, sh_y * SCALE, (PAD + 240) * SCALE, (sh_y + 32) * SCALE],
    radius=16 * SCALE,
    fill=tuple(int(c + (255 - c) * 0.88) for c in EMERALD),
)
text_left(((PAD + 14) * SCALE, (sh_y + 8) * SCALE),
          "📚 Academic Sheba", font(13), EMERALD)

# ----------------------------------------------------------------
# Module list tiles (single column horizontal cards)
mods = [
    ("Folafol Khujun", "Class-wise marksheet", ACCENT_EMERALD, "📋"),
    ("Class Routine", "Daily class routine", ACCENT_SKY, "🗓"),
    ("Probeshpotro", "Exam admit card", ACCENT_AMBER, "🎫"),
    ("Pathyoboi", "NCTB textbooks", ACCENT_VIOLET, "📖"),
    ("Mojar Quiz", "Bilingual MCQ", ACCENT_ROSE, "🎲"),
    ("Shikkhokmondoli", "Teachers directory", ACCENT_TEAL, "👨‍🏫"),
    ("Shikkharthi ID", "Digital ID card", ACCENT_INDIGO, "🪪"),
]
mod_y = sh_y + 44
for i, (title, sub, accent, emoji) in enumerate(mods):
    y0 = mod_y + i * 90
    y1 = y0 + 78
    # Card body
    rounded_rect(
        [PAD * SCALE, y0 * SCALE, (W - PAD) * SCALE, y1 * SCALE],
        radius_tl=18 * SCALE, radius_tr=18 * SCALE,
        radius_br=18 * SCALE, radius_bl=18 * SCALE,
        fill=WHITE,
    )
    # Leading accent stripe
    draw.rectangle(
        [PAD * SCALE, y0 * SCALE, (PAD + 5) * SCALE, y1 * SCALE],
        fill=accent,
    )
    # Icon circle (tinted)
    draw.ellipse(
        [(PAD + 22) * SCALE, (y0 + 18) * SCALE,
         (PAD + 64) * SCALE, (y0 + 60) * SCALE],
        fill=tuple(int(c + (255 - c) * 0.86) for c in accent),
    )
    text_centered(((PAD + 43) * SCALE, (y0 + 39) * SCALE), emoji, font(16), accent)
    # Title + subtitle
    text_left(((PAD + 78) * SCALE, (y0 + 18) * SCALE), title, font(13), INK)
    text_left(((PAD + 78) * SCALE, (y0 + 42) * SCALE), sub, font(10), INK_SOFT)
    # Trailing chevron
    text_centered(((W - PAD - 22) * SCALE, (y0 + 39) * SCALE), "›", font(16),
                  hex_to_rgb("9CA3AF"))

# ----------------------------------------------------------------
# Per-class WhatsApp group card
wa_y0 = mod_y + len(mods) * 90 + 14
wa_card_h = 60 + len(["Class 1", "Class 2", "Class 3", "Class 4", "Class 5"]) * 56 + 12
rounded_rect(
    [PAD * SCALE, wa_y0 * SCALE, (W - PAD) * SCALE, (wa_y0 + wa_card_h) * SCALE],
    radius_tl=20 * SCALE, radius_tr=20 * SCALE,
    radius_br=20 * SCALE, radius_bl=20 * SCALE,
    fill=WHITE,
)
# Header row
draw.ellipse(
    [(PAD + 18) * SCALE, (wa_y0 + 16) * SCALE,
     (PAD + 60) * SCALE, (wa_y0 + 58) * SCALE],
    fill=tuple(int(c + (255 - c) * 0.86) for c in WA_GREEN),
)
text_centered(((PAD + 39) * SCALE, (wa_y0 + 37) * SCALE), "📞", font(16), WA_GREEN)
text_left(((PAD + 72) * SCALE, (wa_y0 + 18) * SCALE),
          "Class-bhittik WhatsApp Group", font(13), INK)
text_left(((PAD + 72) * SCALE, (wa_y0 + 42) * SCALE),
          "Apnar shontaner gruup-e jog din", font(10), INK_SOFT)

# 5 class buttons
classes = [
    ("Class 1", "Prothom Sreni", True),
    ("Class 2", "Dwitiya Sreni", True),
    ("Class 3", "Tritiya Sreni", False),
    ("Class 4", "Chaturtho Sreni", False),
    ("Class 5", "Pancham Sreni / PEC", False),
]
btn_y = wa_y0 + 76
for i, (cls, sub, enabled) in enumerate(classes):
    by0 = btn_y + i * 56
    by1 = by0 + 50
    bg = (
        tuple(int(c + (255 - c) * 0.92) for c in WA_GREEN)
        if enabled else hex_to_rgb("F3F4F6")
    )
    draw.rounded_rectangle(
        [(PAD + 12) * SCALE, by0 * SCALE,
         (W - PAD - 12) * SCALE, by1 * SCALE],
        radius=14 * SCALE, fill=bg,
    )
    # Avatar circle
    draw.ellipse(
        [(PAD + 22) * SCALE, (by0 + 5) * SCALE,
         (PAD + 62) * SCALE, (by0 + 45) * SCALE],
        fill=WA_GREEN if enabled else hex_to_rgb("D1D5DB"),
    )
    text_centered(((PAD + 42) * SCALE, (by0 + 25) * SCALE), "✆", font(16), WHITE)
    # Title + subtitle
    title_color = INK if enabled else hex_to_rgb("9CA3AF")
    text_left(((PAD + 74) * SCALE, (by0 + 6) * SCALE),
              f"{cls} — {sub}", font(11), title_color)
    text_left(((PAD + 74) * SCALE, (by0 + 28) * SCALE),
              "WhatsApp gruup-e jog din" if enabled else "Shighroi ashche",
              font(9),
              WA_GREEN_DARK if enabled else hex_to_rgb("9CA3AF"))
    # Trailing pill
    pill_color = WA_GREEN if enabled else hex_to_rgb("9CA3AF")
    draw.rounded_rectangle(
        [(W - PAD - 80) * SCALE, (by0 + 13) * SCALE,
         (W - PAD - 22) * SCALE, (by0 + 37) * SCALE],
        radius=10 * SCALE, fill=pill_color,
    )
    text_centered(((W - PAD - 51) * SCALE, (by0 + 25) * SCALE),
                  "Jog din ›" if enabled else "Bondho",
                  font(9), WHITE)

# Resize for smooth output
final = img.resize((W, H), Image.LANCZOS)
final.save(OUT, optimize=True)
print(f"Wrote {OUT}  ({final.size[0]}x{final.size[1]})")
