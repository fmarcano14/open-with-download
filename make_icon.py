#!/usr/bin/env python3
"""Generate launcher icons for Open With Download using Pillow."""

import os
from PIL import Image, ImageDraw

BG_COLOR = (0x1A, 0x56, 0xDB, 255)  # #1A56DB dark blue
FG_COLOR = (255, 255, 255, 255)     # crisp white
SCALE = 4


def render_icon(target_size: int) -> Image.Image:
    s = target_size * SCALE
    img = Image.new("RGBA", (s, s), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)

    # Filled dark-blue circle with slight anti-aliased padding inside bounds
    pad = s * 0.04
    draw.ellipse([pad, pad, s - pad, s - pad], fill=BG_COLOR)

    # White download arrow: vertical stem with rounded top + triangular head
    cx = s * 0.50
    stem_half_w = s * 0.062
    stem_top = s * 0.24
    stem_bottom = s * 0.53
    draw.rounded_rectangle(
        [cx - stem_half_w, stem_top, cx + stem_half_w, stem_bottom],
        radius=s * 0.032,
        fill=FG_COLOR,
    )

    arrow_half_w = s * 0.195
    arrow_top = s * 0.465
    arrow_tip_y = s * 0.655
    draw.polygon(
        [
            (cx - arrow_half_w, arrow_top),
            (cx + arrow_half_w, arrow_top),
            (cx, arrow_tip_y),
        ],
        fill=FG_COLOR,
    )

    # Horizontal tray bar underneath the arrow
    tray_half_w = s * 0.235
    tray_top = s * 0.705
    tray_bottom = s * 0.778
    draw.rounded_rectangle(
        [cx - tray_half_w, tray_top, cx + tray_half_w, tray_bottom],
        radius=s * 0.036,
        fill=FG_COLOR,
    )

    return img.resize((target_size, target_size), Image.Resampling.LANCZOS)


def main() -> None:
    base_dir = os.path.dirname(os.path.abspath(__file__))
    targets = [
        (os.path.join(base_dir, "res", "mipmap-mdpi", "ic_launcher.png"), 48),
        (os.path.join(base_dir, "res", "mipmap-hdpi", "ic_launcher.png"), 72),
        (os.path.join(base_dir, "res", "mipmap-xhdpi", "ic_launcher.png"), 96),
        (os.path.join(base_dir, "res", "mipmap-xxhdpi", "ic_launcher.png"), 144),
        (os.path.join(base_dir, "res", "mipmap-xxxhdpi", "ic_launcher.png"), 192),
    ]
    for path, size in targets:
        os.makedirs(os.path.dirname(path), exist_ok=True)
        icon = render_icon(size)
        icon.save(path, format="PNG", optimize=True)
        print(f"Generated {path} ({size}x{size})")


if __name__ == "__main__":
    main()
