import math
import os
from PIL import Image, ImageDraw, ImageFilter, ImageFont

BASE_DIR = "/Users/user/antigravity/RetroToon-TV"
STORE_DIR = os.path.join(BASE_DIR, "play_store_assets", "store_listing")
ARTIFACT_DIR = "/Users/user/.gemini/antigravity/brain/fe590e46-c065-434c-b5f7-27dad1656f9b"
os.makedirs(STORE_DIR, exist_ok=True)


def load_font(size, bold=True):
    candidates = [
        ("/System/Library/Fonts/Supplemental/Futura.ttc", 2 if bold else 0),
        ("/System/Library/Fonts/Avenir Next.ttc", 8 if bold else 5),
        ("/System/Library/Fonts/HelveticaNeue.ttc", 1 if bold else 0),
        ("/System/Library/Fonts/Supplemental/Arial Bold.ttf", 0),
    ]
    for path, index in candidates:
        if os.path.exists(path):
            try:
                return ImageFont.truetype(path, size, index=index)
            except Exception:
                try:
                    return ImageFont.truetype(path, size)
                except Exception:
                    pass
    return ImageFont.load_default()


def make_radial_background(w: int, h: int, cx_ratio: float = 0.5, cy_ratio: float = 0.5) -> Image.Image:
    """Generates an atmospheric 1930s Broadway cinema spotlight background."""
    bg = Image.new("RGBA", (w, h), (0, 0, 0, 255))
    draw = ImageDraw.Draw(bg)
    cx, cy = w * cx_ratio, h * cy_ratio
    max_dist = math.hypot(max(cx, w - cx), max(cy, h - cy)) * 1.05

    c_center = (42, 28, 56)      # Deep warm amethyst spotlight
    c_mid = (24, 18, 38)         # Obsidian theater velvet
    c_edge = (9, 8, 15)          # Deep cinema black

    steps = 140
    for i in range(steps, -1, -1):
        frac = i / float(steps)
        r = max_dist * frac
        if frac < 0.45:
            t = frac / 0.45
            r_c = int(c_center[0] + (c_mid[0] - c_center[0]) * t)
            g_c = int(c_center[1] + (c_mid[1] - c_center[1]) * t)
            b_c = int(c_center[2] + (c_mid[2] - c_center[2]) * t)
        else:
            t = (frac - 0.45) / 0.55
            r_c = int(c_mid[0] + (c_edge[0] - c_mid[0]) * t)
            g_c = int(c_mid[1] + (c_edge[1] - c_mid[1]) * t)
            b_c = int(c_mid[2] + (c_edge[2] - c_mid[2]) * t)
        draw.ellipse([cx - r, cy - r, cx + r, cy + r], fill=(r_c, g_c, b_c, 255))

    return bg


def draw_diamond(draw: ImageDraw.Draw, x: float, y: float, size: float, color):
    draw.polygon([(x, y - size), (x + size, y), (x, y + size), (x - size, y)], fill=color)


def draw_vintage_tv(base_img: Image.Image, cx: float, cy: float, scale: float) -> Image.Image:
    """Draws the signature 1930s-1950s Ruby Bakelite CRT Television onto base_img."""
    w, h = base_img.size

    def pt(x, y):
        return (cx + (x - 54.0) * scale, cy + (y - 54.0) * scale)

    # Layer 1: Soft ambient spotlight halo
    halo_layer = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    hdraw = ImageDraw.Draw(halo_layer)
    halo_r1 = 32.0 * scale
    halo_r2 = 24.0 * scale
    hdraw.ellipse(
        [cx - halo_r1, cy - halo_r1, cx + halo_r1, cy + halo_r1],
        fill=(255, 200, 87, 40),
        outline=(255, 200, 87, 95),
        width=max(1, int(1.0 * scale)),
    )
    hdraw.ellipse(
        [cx - halo_r2, cy - halo_r2, cx + halo_r2, cy + halo_r2],
        fill=(230, 57, 70, 45),
    )
    img = Image.alpha_composite(base_img, halo_layer)

    # Layer 2: Drop shadow
    shadow_layer = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    sdraw = ImageDraw.Draw(shadow_layer)
    sx0, sy0 = pt(25.5, 41.0)
    sx1, sy1 = pt(85.5, 82.5)
    sdraw.rounded_rectangle([sx0, sy0, sx1, sy1], radius=8.0 * scale, fill=(0, 0, 0, 160))
    shadow_layer = shadow_layer.filter(ImageFilter.GaussianBlur(radius=max(1, int(1.6 * scale))))
    img = Image.alpha_composite(img, shadow_layer)

    # Layer 3: TV elements
    tv_layer = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    draw = ImageDraw.Draw(tv_layer)

    # Rabbit-ear antennas
    draw.line([pt(54, 38), pt(40, 24)], fill=(255, 200, 87, 255), width=max(2, int(3.2 * scale)))
    draw.line([pt(54, 38), pt(68, 24)], fill=(255, 200, 87, 255), width=max(2, int(3.2 * scale)))

    # Antenna base dome
    bx0, by0 = pt(47.5, 35.0)
    bx1, by1 = pt(60.5, 41.5)
    draw.pieslice([bx0, by0, bx1, by1], start=180, end=360, fill=(255, 200, 87, 255))

    # Antenna tips
    for tx, ty in [(40, 24), (68, 24)]:
        px, py = pt(tx, ty)
        tr = 3.3 * scale
        draw.ellipse([px - tr, py - tr, px + tr, py + tr], fill=(255, 224, 138, 255))

    # Wooden legs
    draw.line([pt(37, 79), pt(32.5, 85.5)], fill=(176, 114, 70, 255), width=max(2, int(4.0 * scale)))
    draw.line([pt(71, 79), pt(75.5, 85.5)], fill=(176, 114, 70, 255), width=max(2, int(4.0 * scale)))

    # Ruby Bakelite TV Cabinet
    cx0, cy0 = pt(24.0, 38.0)
    cx1, cy1 = pt(84.0, 80.0)
    draw.rounded_rectangle(
        [cx0, cy0, cx1, cy1],
        radius=8.0 * scale,
        fill=(230, 57, 70, 255),
        outline=(255, 200, 87, 255),
        width=max(1, int(1.8 * scale)),
    )

    # Top cabinet highlight
    draw.line([pt(32.5, 40.3), pt(75.5, 40.3)], fill=(255, 165, 170, 220), width=max(1, int(1.3 * scale)))

    # CRT Dark Bezel
    bz0 = pt(27.5, 42.0)
    bz1 = pt(70.5, 76.0)
    draw.rounded_rectangle([bz0[0], bz0[1], bz1[0], bz1[1]], radius=5.0 * scale, fill=(22, 19, 34, 255))

    # Warm Amber Phosphor Screen
    sc0 = pt(30.5, 44.2)
    sc1 = pt(67.5, 73.8)
    draw.rounded_rectangle([sc0[0], sc0[1], sc1[0], sc1[1]], radius=3.6 * scale, fill=(252, 228, 156, 255))

    # Subtle scanlines inside screen
    y_scan = sc0[1] + 2.5 * scale
    while y_scan < sc1[1] - 1.5 * scale:
        draw.line(
            [(sc0[0] + 1.5 * scale, y_scan), (sc1[0] - 1.5 * scale, y_scan)],
            fill=(232, 204, 130, 255),
            width=max(1, int(0.7 * scale)),
        )
        y_scan += 2.8 * scale

    # CRT Glass Glint
    draw.line([pt(34.5, 46.8), pt(45.5, 46.8)], fill=(255, 250, 235, 255), width=max(1, int(1.5 * scale)))

    # 1930s Rubber-Hose Pie Eyes
    for ex in [43.5, 54.5]:
        ecx, ecy = pt(ex, 55.2)
        erx, ery = 4.3 * scale, 5.0 * scale
        draw.ellipse([ecx - erx, ecy - ery, ecx + erx, ecy + ery], fill=(22, 19, 34, 255))
        draw.polygon(
            [
                (ecx, ecy),
                (ecx + erx * math.cos(math.radians(305)), ecy + ery * math.sin(math.radians(305))),
                (ecx + erx * math.cos(math.radians(355)), ecy + ery * math.sin(math.radians(355))),
            ],
            fill=(252, 228, 156, 255),
        )

    # Whimsical smile
    draw.arc(
        [pt(43.5, 60.5)[0], pt(43.5, 60.5)[1], pt(54.5, 69.5)[0], pt(54.5, 69.5)[1]],
        start=15,
        end=165,
        fill=(22, 19, 34, 255),
        width=max(1, int(1.8 * scale)),
    )
    # Smile dimple cheeks
    draw.line([pt(42.5, 62.0), pt(41.5, 64.5)], fill=(22, 19, 34, 255), width=max(1, int(1.3 * scale)))
    draw.line([pt(55.5, 62.0), pt(56.5, 64.5)], fill=(22, 19, 34, 255), width=max(1, int(1.3 * scale)))

    # Brass rotary knobs & speaker grill
    for ky in [47.5, 56.5]:
        kcx, kcy = pt(77.2, ky)
        kr = 3.2 * scale
        draw.ellipse([kcx - kr, kcy - kr, kcx + kr, kcy + kr], fill=(255, 200, 87, 255))
        draw.ellipse([kcx - kr * 0.7, kcy - kr * 0.7, kcx + kr * 0.7, kcy + kr * 0.7], fill=(180, 130, 40, 255))
        draw.line([kcx - kr * 0.5, kcy, kcx + kr * 0.5, kcy], fill=(255, 240, 180, 255), width=max(1, int(0.9 * scale)))

    for gy in [65.0, 68.5, 72.0]:
        draw.line([pt(74.0, gy), pt(80.5, gy)], fill=(120, 24, 32, 255), width=max(1, int(1.2 * scale)))

    img = Image.alpha_composite(img, tv_layer)
    return img


def generate_play_store_icon():
    """Generates the official 512x512 Google Play Store app icon."""
    size = 512
    # Circular squircle badge with subtle drop shadow
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)

    # Outer squircle background
    margin = 20
    draw.rounded_rectangle(
        [margin, margin, size - margin, size - margin],
        radius=110,
        fill=(18, 14, 26, 255),
        outline=(255, 200, 87, 240),
        width=6,
    )
    # Inner gold border
    draw.rounded_rectangle(
        [margin + 12, margin + 12, size - margin - 12, size - margin - 12],
        radius=98,
        outline=(255, 200, 87, 80),
        width=2,
    )

    # Ambient spotlight glow inside squircle
    spot = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    sdraw = ImageDraw.Draw(spot)
    sdraw.ellipse([size * 0.15, size * 0.18, size * 0.85, size * 0.88], fill=(255, 200, 87, 30))
    spot = spot.filter(ImageFilter.GaussianBlur(radius=30))
    img = Image.alpha_composite(img, spot)

    # Draw centered Vintage TV
    img = draw_vintage_tv(img, cx=size / 2, cy=size / 2 + 6, scale=4.6)

    # Save outputs
    out_path = os.path.join(STORE_DIR, "app_icon_512.png")
    img.save(out_path, "PNG")
    img.save(os.path.join(BASE_DIR, "play_store_assets", "app_icon_512.png"), "PNG")
    img.save(os.path.join(ARTIFACT_DIR, "app_icon_512.png"), "PNG")
    print(f"Generated 512x512 Play Store icon: {out_path}")


def generate_tv_banner_store():
    """Generates the official 1280x720 16:9 Android TV store listing banner."""
    W, H = 1280, 720
    img = make_radial_background(W, H, cx_ratio=0.25, cy_ratio=0.52)

    # Diagonal projector light beam
    beam_overlay = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    ImageDraw.Draw(beam_overlay).polygon([(0, 80), (W, 0), (W, 560), (0, 380)], fill=(255, 200, 87, 22))
    beam_overlay = beam_overlay.filter(ImageFilter.GaussianBlur(radius=32))
    img = Image.alpha_composite(img, beam_overlay)

    # Draw Vintage TV on left
    img = draw_vintage_tv(img, cx=258, cy=366, scale=5.15)

    # Overlay layer for marquee borders, bulbs, pills, and typography
    ui_layer = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    draw = ImageDraw.Draw(ui_layer)

    m_out, m_in = 22, 38
    draw.rounded_rectangle(
        [m_out, m_out, W - m_out, H - m_out],
        radius=26,
        outline=(255, 200, 87, 230),
        width=4,
    )
    draw.rounded_rectangle(
        [m_in, m_in, W - m_in, H - m_in],
        radius=18,
        outline=(255, 200, 87, 115),
        width=2,
    )

    # Warm Theater Marquee Bulbs along top & bottom rails
    bulb_glow = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    gdraw = ImageDraw.Draw(bulb_glow)
    bulb_r = 4.2
    for bx in range(66, W - 60, 44):
        for by in [30, H - 30]:
            gdraw.ellipse([bx - 9, by - 9, bx + 9, by + 9], fill=(255, 200, 87, 65))
            draw.ellipse([bx - bulb_r, by - bulb_r, bx + bulb_r, by + bulb_r], fill=(255, 232, 160, 255))

    img = Image.alpha_composite(img, bulb_glow)

    tx = 468

    # Top pill badge
    pill_font = load_font(20, bold=True)
    pill_text = "1930s - 1950s PUBLIC DOMAIN THEATER"
    pbox = draw.textbbox((0, 0), pill_text, font=pill_font)
    pw, ph = pbox[2] - pbox[0], pbox[3] - pbox[1]
    py = 172
    pill_w = pw + 72
    pill_h = ph + 20
    draw.rounded_rectangle(
        [tx, py, tx + pill_w, py + pill_h],
        radius=14,
        fill=(26, 20, 42, 235),
        outline=(255, 200, 87, 190),
        width=2,
    )
    draw_diamond(draw, tx + 20, py + pill_h / 2, 6, (230, 57, 70, 255))
    draw_diamond(draw, tx + pill_w - 20, py + pill_h / 2, 6, (230, 57, 70, 255))
    draw.text((tx + 36 - pbox[0], py + 10 - pbox[1]), pill_text, font=pill_font, fill=(255, 208, 105, 255))

    # Main Title: "RETROTOON" + Ruby "TV" badge
    title_font = load_font(78, bold=True)
    title_text = "RETROTOON"
    ty = 246
    draw.text((tx + 4, ty + 5), title_text, font=title_font, fill=(0, 0, 0, 200))
    draw.text((tx, ty), title_text, font=title_font, fill=(255, 200, 87, 255))

    tbox = draw.textbbox((tx, ty), title_text, font=title_font)
    tv_badge_x = tbox[2] + 18
    tv_badge_y = tbox[1] - 4
    tv_badge_w = 128
    tv_badge_h = (tbox[3] - tbox[1]) + 8
    draw.rounded_rectangle(
        [tv_badge_x + 4, tv_badge_y + 5, tv_badge_x + tv_badge_w + 4, tv_badge_y + tv_badge_h + 5],
        radius=15,
        fill=(0, 0, 0, 175),
    )
    draw.rounded_rectangle(
        [tv_badge_x, tv_badge_y, tv_badge_x + tv_badge_w, tv_badge_y + tv_badge_h],
        radius=15,
        fill=(230, 57, 70, 255),
        outline=(255, 224, 138, 245),
        width=3,
    )
    tv_font = load_font(52, bold=True)
    tv_tbox = draw.textbbox((0, 0), "TV", font=tv_font)
    tv_tw, tv_th = tv_tbox[2] - tv_tbox[0], tv_tbox[3] - tv_tbox[1]
    draw.text(
        (tv_badge_x + (tv_badge_w - tv_tw) / 2 - tv_tbox[0], tv_badge_y + (tv_badge_h - tv_th) / 2 - tv_tbox[1]),
        "TV",
        font=tv_font,
        fill=(255, 255, 255, 255),
    )

    # Subtitle
    sub_font = load_font(31, bold=True)
    sub_y = 374
    draw.text(
        (tx, sub_y),
        "CLASSIC CARTOONS & SERIAL SHORTS",
        font=sub_font,
        fill=(255, 248, 232, 245),
    )

    # Art Deco divider line
    div_y = 436
    div_end = 1176
    draw.line([(tx, div_y), (div_end, div_y)], fill=(255, 200, 87, 150), width=3)

    # Featured Legends Row
    meta_font = load_font(22, bold=True)
    draw.text(
        (tx, 460),
        "SUPERMAN   •   POPEYE   •   BETTY BOOP   •   FELIX THE CAT",
        font=meta_font,
        fill=(255, 200, 87, 225),
    )

    # Live TV & D-Pad Remote Ready pill
    lean_font = load_font(18, bold=True)
    lean_text = "FULL D-PAD NAVIGATION  •  NO ADS  •  100% FREE PUBLIC DOMAIN"
    draw.text(
        (tx, 510),
        lean_text,
        font=lean_font,
        fill=(255, 255, 255, 175),
    )

    img = Image.alpha_composite(img, ui_layer)

    out_path = os.path.join(STORE_DIR, "tv_banner_1280x720.png")
    img.save(out_path, "PNG")
    img.save(os.path.join(BASE_DIR, "play_store_assets", "tv_banner_1280x720.png"), "PNG")
    img.save(os.path.join(ARTIFACT_DIR, "tv_banner_1280x720.png"), "PNG")
    print(f"Generated 1280x720 TV banner: {out_path}")


def generate_feature_graphic():
    """Generates the official 1024x500 Google Play Store feature graphic."""
    W, H = 1024, 500
    img = make_radial_background(W, H, cx_ratio=0.22, cy_ratio=0.52)

    # Cinematic projector spotlight beam
    beam_overlay = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    bdraw = ImageDraw.Draw(beam_overlay)
    bdraw.polygon([(0, 40), (W, 0), (W, 420), (0, 300)], fill=(255, 200, 87, 26))
    beam_overlay = beam_overlay.filter(ImageFilter.GaussianBlur(radius=28))
    img = Image.alpha_composite(img, beam_overlay)

    # Draw 35mm film strip sprockets on the left and right borders
    sprocket_layer = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    sdraw = ImageDraw.Draw(sprocket_layer)
    for sx in [8, W - 24]:
        for sy in range(16, H - 16, 28):
            sdraw.rounded_rectangle([sx, sy, sx + 16, sy + 18], radius=3, fill=(255, 200, 87, 45))
    img = Image.alpha_composite(img, sprocket_layer)

    # Draw Vintage Ruby Bakelite TV Mascot on left
    img = draw_vintage_tv(img, cx=210, cy=255, scale=4.0)

    # Foreground typography & UI elements
    ui_layer = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    draw = ImageDraw.Draw(ui_layer)

    tx = 388

    # Top Pill: 1930s-1950s Public Domain Theater
    pill_font = load_font(15, bold=True)
    pill_text = "1930s – 1950s PUBLIC DOMAIN THEATER"
    pbox = draw.textbbox((0, 0), pill_text, font=pill_font)
    pw, ph = pbox[2] - pbox[0], pbox[3] - pbox[1]
    py = 88
    pill_w = pw + 48
    pill_h = ph + 16
    draw.rounded_rectangle(
        [tx, py, tx + pill_w, py + pill_h],
        radius=10,
        fill=(26, 20, 42, 235),
        outline=(255, 200, 87, 210),
        width=2,
    )
    draw_diamond(draw, tx + 14, py + pill_h / 2, 4.5, (230, 57, 70, 255))
    draw_diamond(draw, tx + pill_w - 14, py + pill_h / 2, 4.5, (230, 57, 70, 255))
    draw.text((tx + 24 - pbox[0], py + 8 - pbox[1]), pill_text, font=pill_font, fill=(255, 208, 105, 255))

    # Main Title: "RETROTOON" + Ruby "TV" Badge
    title_font = load_font(64, bold=True)
    title_text = "RETROTOON"
    ty = 144
    draw.text((tx + 3, ty + 4), title_text, font=title_font, fill=(0, 0, 0, 210))
    draw.text((tx, ty), title_text, font=title_font, fill=(255, 200, 87, 255))

    tbox = draw.textbbox((tx, ty), title_text, font=title_font)
    tv_badge_x = tbox[2] + 14
    tv_badge_y = tbox[1] - 2
    tv_badge_w = 98
    tv_badge_h = (tbox[3] - tbox[1]) + 6
    draw.rounded_rectangle(
        [tv_badge_x + 3, tv_badge_y + 4, tv_badge_x + tv_badge_w + 3, tv_badge_y + tv_badge_h + 4],
        radius=12,
        fill=(0, 0, 0, 180),
    )
    draw.rounded_rectangle(
        [int(tv_badge_x), int(tv_badge_y), int(tv_badge_x + tv_badge_w), int(tv_badge_y + tv_badge_h)],
        radius=12,
        fill=(230, 57, 70, 255),
        outline=(255, 224, 138, 245),
        width=2,
    )
    tv_font = load_font(42, bold=True)
    tv_tbox = draw.textbbox((0, 0), "TV", font=tv_font)
    tv_tw, tv_th = tv_tbox[2] - tv_tbox[0], tv_tbox[3] - tv_tbox[1]
    draw.text(
        (tv_badge_x + (tv_badge_w - tv_tw) / 2 - tv_tbox[0], tv_badge_y + (tv_badge_h - tv_th) / 2 - tv_tbox[1]),
        "TV",
        font=tv_font,
        fill=(255, 255, 255, 255),
    )

    # Subtitle
    sub_font = load_font(23, bold=True)
    sub_y = 250
    draw.text(
        (tx, sub_y),
        "CLASSIC ANIMATION & SERIAL COMEDIES",
        font=sub_font,
        fill=(255, 248, 232, 245),
    )

    # Gold Divider line
    div_y = 296
    div_end = 970
    draw.line([(tx, div_y), (div_end, div_y)], fill=(255, 200, 87, 160), width=2)

    # Legends line
    leg_font = load_font(18, bold=True)
    draw.text(
        (tx, 316),
        "SUPERMAN  •  POPEYE  •  BETTY BOOP  •  FELIX THE CAT",
        font=leg_font,
        fill=(255, 200, 87, 230),
    )

    # Feature Badges row
    badge_font = load_font(14, bold=True)
    badges = [
        ("✨ 100% FREE", (255, 200, 87, 30), (255, 200, 87, 180)),
        ("🚫 NO ADS", (230, 57, 70, 30), (230, 57, 70, 190)),
        ("📺 ANDROID TV & MOBILE", (56, 189, 248, 25), (56, 189, 248, 180)),
        ("📻 LIVE TV GUIDE", (42, 157, 143, 25), (42, 157, 143, 180)),
    ]
    bx = tx
    by = 366
    for b_text, b_bg, b_border in badges:
        bbox = draw.textbbox((0, 0), b_text, font=badge_font)
        bw = bbox[2] - bbox[0] + 20
        bh = bbox[3] - bbox[1] + 14
        draw.rounded_rectangle([int(bx), int(by), int(bx + bw), int(by + bh)], radius=8, fill=b_bg, outline=b_border, width=1)
        draw.text((bx + 10 - bbox[0], by + 7 - bbox[1]), b_text, font=badge_font, fill=(255, 255, 255, 240))
        bx += bw + 12

    img = Image.alpha_composite(img, ui_layer)

    # Google Play requires RGB (no alpha) for feature graphic, 1024x500
    rgb_img = img.convert("RGB")
    out_path = os.path.join(STORE_DIR, "feature_graphic_1024x500.png")
    rgb_img.save(out_path, "PNG")
    rgb_img.save(os.path.join(BASE_DIR, "play_store_assets", "feature_graphic_1024x500.png"), "PNG")
    rgb_img.save(os.path.join(ARTIFACT_DIR, "feature_graphic_1024x500.png"), "PNG")
    print(f"Generated 1024x500 Feature Graphic: {out_path}")


if __name__ == "__main__":
    generate_play_store_icon()
    generate_tv_banner_store()
    generate_feature_graphic()
    print("All store listing assets generated successfully!")

